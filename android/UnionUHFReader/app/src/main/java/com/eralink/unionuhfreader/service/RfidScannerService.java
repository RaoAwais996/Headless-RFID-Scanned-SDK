package com.eralink.unionuhfreader.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.eralink.uhfreaderlib.EraLinkUHFReaderCmdCode;
import com.eralink.uhfreaderlib.EraLinkUHFReaderInterface;
import com.eralink.uhfreaderlib.EraLinkUHFReaderReportCallback;
import com.eralink.unionuhfreader.DiagnosticsActivity;
import com.eralink.unionuhfreader.bean.EPCBean;
import com.eralink.unionuhfreader.util.CacheNode;
import com.eralink.unionuhfreader.util.CachePool;
import com.eralink.unionuhfreader.util.EPCReportDataParseUtil;
import com.eralink.unionuhfreader.util.EralinkApiErrDefinition;
import com.jiayuan.casher.R;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class RfidScannerService extends Service implements EraLinkUHFReaderReportCallback {

    private static final String TAG = "RfidScanner";
    private static final int NOTIFICATION_ID = 1001;
    private static final String CHANNEL_ID = "rfid_scanner";
    private static final int CMD_UPDATE_EPC = 0x01;
    private static final int CMD_READER_DISCONNECTED = 0x02;
    private static final int CMD_RECONNECT_READER = 0x03;

    private final Object initLock = new Object();
    private final Object readerLock = new Object();
    private volatile boolean initialized;
    private volatile boolean readerConnected;
    private volatile boolean reconnectScheduled;
    private volatile long lastHeartbeatMs;
    private volatile long inventoryStartMs;
    private volatile boolean fallbackOnceTried;
    private volatile boolean fallbackAutoReadTried;
    private volatile boolean readLadderDone;

    private EraLinkUHFReaderInterface uhfReaderInterface;
    private final Handler epcReportHandler = new EpcReportHandler(this);
    private final BinPresenceTracker presenceTracker = BinPresenceTracker.fromScannerConfig();
    private final KioskScanApi kioskScanClient = new KioskScanClient();

    private ScheduledExecutorService sweepExecutor;
    private ExecutorService scanPostExecutor;
    private ExecutorService clearPostExecutor;

    private boolean notificationChannelCreated;

    private final ScannerLog.Listener logListener = (title, text, isError) ->
            updateNotification(title, text, isError);

    @Override
    public void onCreate() {
        super.onCreate();
        try {
            ScannerPrefs.init(this);
            ScannerLog.setListener(logListener);
            ScannerStats.setReaderState("service-created");
            ScannerStats.setLastAction("onCreate");
        } catch (Throwable t) {
            Log.e(TAG, "ScannerLog listener setup failed", t);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        ScannerStats.setLastAction("onStartCommand startId=" + startId);
        try {
            safeStartForeground();
        } catch (Throwable t) {
            Log.e(TAG, "startForeground failed — service continues", t);
            ScannerLog.e("startForeground failed: " + t.getMessage());
        }

        if (!initialized) {
            synchronized (initLock) {
                if (!initialized) {
                    try {
                        startScannerWork();
                        initialized = true;
                    } catch (Throwable t) {
                        Log.e(TAG, "startScannerWork failed — will retry on next start", t);
                        ScannerLog.e("Scanner init failed: " + t.getMessage());
                        ScannerStats.setReaderState("init-failed");
                        scheduleReaderReconnect(ScannerConfig.READER_RECONNECT_DELAY_MS);
                    }
                }
            }
        } else {
            ScannerLog.i("onStartCommand: already initialized (no double-connect)");
        }
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void safeStartForeground() {
        startForeground(NOTIFICATION_ID, buildNotification(
                ScannerLog.getStatusTitle(), ScannerLog.getStatusText(), false));
        ScannerLog.i("startForeground OK");
    }

    private void startScannerWork() {
        ScannerStats.setReaderState("starting");
        ScannerStats.setLastAction("startScannerWork");
        ScannerLog.i("RfidScannerService starting (v10 production — kiosk "
                + ScannerPrefs.getKioskId() + ")");

        sweepExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "rfid-sweep");
            t.setDaemon(true);
            return t;
        });
        scanPostExecutor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "rfid-scan-post");
            t.setDaemon(true);
            return t;
        });
        clearPostExecutor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "rfid-clear-post");
            t.setDaemon(true);
            return t;
        });
        ScannerLog.i("executors ready: sweep + scan-post + clear-post");

        KioskLogClient.start();
        ScannerLog.i("KioskLogClient started");

        sweepExecutor.scheduleAtFixedRate(
                this::sweepPresenceSafe,
                ScannerConfig.SWEEP_INTERVAL_MS,
                ScannerConfig.SWEEP_INTERVAL_MS,
                TimeUnit.MILLISECONDS);
        ScannerLog.i("sweep timer every " + ScannerConfig.SWEEP_INTERVAL_MS + "ms");
        sweepExecutor.scheduleAtFixedRate(
                this::reinventoryTick,
                ScannerConfig.REINVENTORY_INTERVAL_MS,
                ScannerConfig.REINVENTORY_INTERVAL_MS,
                TimeUnit.MILLISECONDS);
        ScannerLog.i("re-inventory tick every " + ScannerConfig.REINVENTORY_INTERVAL_MS + "ms");
        submitConnect();
    }

    private void reinventoryTick() {
        try {
            synchronized (readerLock) {
                if (readerConnected && uhfReaderInterface != null
                        && ScannerStats.getInventoryReportTotal() == 0) {
                    uhfReaderInterface.inventory(ScannerConfig.READER_ID);
                    ScannerStats.incReinventory();
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "reinventory tick failed", t);
        }
    }

    private void runReadFallbackLadder() {
        try {
            if (readLadderDone || inventoryStartMs == 0) return;
            synchronized (readerLock) {
                if (!readerConnected || uhfReaderInterface == null) return;
                if (ScannerStats.getSdkReportTotal() > 0) {        // something is coming in — lock in current mode
                    readLadderDone = true;
                    ScannerLog.i("read ladder: reports flowing in mode=" + ScannerStats.getReadMode());
                    return;
                }
                long elapsed = System.currentTimeMillis() - inventoryStartMs;
                if (!fallbackOnceTried && elapsed > ScannerConfig.READ_FALLBACK_ONCE_MS) {
                    fallbackOnceTried = true;
                    ScannerStats.setReadMode("inventoryOnce");
                    ScannerLog.w("read ladder: 0 reports — trying inventoryOnce()");
                    try { uhfReaderInterface.inventoryOnce(ScannerConfig.READER_ID); } catch (Throwable t) { ScannerLog.e("inventoryOnce err: " + t.getMessage()); }
                } else if (!fallbackAutoReadTried && elapsed > ScannerConfig.READ_FALLBACK_AUTOREAD_MS) {
                    fallbackAutoReadTried = true;
                    ScannerStats.setReadMode("startAutoRead");
                    ScannerLog.w("read ladder: still 0 — trying startAutoRead()");
                    try { uhfReaderInterface.startAutoRead(ScannerConfig.READER_ID); } catch (Throwable t) { ScannerLog.e("startAutoRead err: " + t.getMessage()); }
                } else if (elapsed > ScannerConfig.READ_FALLBACK_GIVEUP_MS) {
                    readLadderDone = true;
                    ScannerStats.setReadMode("NONE-worked");
                    ScannerLog.e("read ladder: no read command produced any report — reader sends nothing");
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "read ladder error", t);
        }
    }

    private void sweepPresenceSafe() {
        try {
            ScannerStats.incSweep();
            runReadFallbackLadder();
            maybeLogHeartbeat();
            sweepPresence();
            ScannerStats.setTagsInBin(presenceTracker.currentSnapshot().size());
        } catch (Throwable t) {
            Log.e(TAG, "sweepPresence error", t);
            ScannerLog.e("sweep error: " + t.getMessage());
        }
    }

    private void maybeLogHeartbeat() {
        long now = System.currentTimeMillis();
        if (now - lastHeartbeatMs < ScannerConfig.HEARTBEAT_LOG_MS) {
            return;
        }
        lastHeartbeatMs = now;
        int n = presenceTracker.currentSnapshot().size();
        ScannerStats.setTagsInBin(n);
        ScannerLog.i("♥ heartbeat: reader=" + (readerConnected ? "connected" : "down")
                + " tagsInBin=" + n + " " + ScannerStats.formatLivePanel().replace('\n', ' '));
    }

    /** Connect can block for many seconds (multi-port probe) — never run it on the main thread. */
    private void submitConnect() {
        ScheduledExecutorService executor = sweepExecutor;
        if (executor != null) {
            try {
                executor.execute(this::connectAndStartInventory);
                return;
            } catch (Throwable t) {
                Log.w(TAG, "submitConnect rejected — running inline", t);
            }
        }
        connectAndStartInventory();
    }

    /**
     * The reader port varies per kiosk unit. Try the persisted port from the last successful
     * probe first (warm start connects in <2s with no scan), then fall back to the full candidate
     * scan. Open each candidate, probe with an ACK-required command, lock onto the port that
     * answers. Returns the chosen port, or null if none answered (caller falls back to default).
     */
    private String findResponsivePort() {
        List<String> candidates = new ArrayList<>();
        String saved = ScannerPrefs.getSavedPort();
        if (!TextUtils.isEmpty(saved)) {
            ScannerLog.i("port scan: trying saved port " + saved + " first");
            candidates.add(saved);
        }
        for (String port : ScannerConfig.SERIAL_PORT_CANDIDATES) {
            if (!candidates.contains(port)) {
                candidates.add(port);
            }
        }
        for (String port : candidates) {
            String connectStr = String.format(Locale.getDefault(),
                    "CommType=COM;ComPath=%s;Address=1;Baud=%d;Databits=8;Stopbits=1;Parity=0",
                    port, ScannerConfig.BAUD);
            ScannerLog.i("port scan: trying " + port);
            ScannerStats.setReaderState("scanning " + port);

            uhfReaderInterface = new EraLinkUHFReaderInterface();
            int rc = uhfReaderInterface.connect(connectStr, this);
            if (rc != EralinkApiErrDefinition.ErrNoError) {
                ScannerLog.w("port scan: open failed rc=" + rc + " on " + port);
                closeReaderQuietly();
                continue;
            }

            // Let the port settle, clear any stale inventory left by a force-stopped owner.
            try { Thread.sleep(ScannerConfig.READER_SETTLE_MS); } catch (InterruptedException ignore) {}
            try { uhfReaderInterface.stopInventory(ScannerConfig.READER_ID); } catch (Throwable ignore) {}
            try { Thread.sleep(150); } catch (InterruptedException ignore) {}

            if (probeReader(port)) {
                ScannerLog.i("port scan: READER FOUND on " + port);
                if (!port.equals(saved)) {
                    ScannerPrefs.savePort(port);
                    ScannerLog.i("port scan: saved " + port + " for future starts");
                }
                return port;
            }
            ScannerLog.w("port scan: no answer on " + port + " — closing");
            closeReaderQuietly();
        }
        return null;
    }

    /** ACK-required probe (getFirmwareVersion), with one resetReader + re-probe on failure. */
    private boolean probeReader(String port) {
        try {
            String[] fw = new String[1];
            int prc = uhfReaderInterface.getFirmwareVersion(ScannerConfig.READER_ID, fw);
            if (prc == EralinkApiErrDefinition.ErrNoError) {
                ScannerStats.setReaderProbe("OK " + port + " fw=" + (fw[0] == null ? "?" : fw[0]));
                ScannerLog.i("probe OK on " + port + " fw=" + fw[0]);
                return true;
            }
            ScannerLog.w("probe rc=" + prc + (prc == 6 ? " (timeout)" : "") + " on " + port
                    + " — resetReader() then re-probe");
            try { uhfReaderInterface.resetReader(ScannerConfig.READER_ID); } catch (Throwable ignore) {}
            try { Thread.sleep(800); } catch (InterruptedException ignore) {}
            String[] fw2 = new String[1];
            int prc2 = uhfReaderInterface.getFirmwareVersion(ScannerConfig.READER_ID, fw2);
            if (prc2 == EralinkApiErrDefinition.ErrNoError) {
                ScannerStats.setReaderProbe("OK-after-reset " + port + " fw=" + fw2[0]);
                ScannerLog.i("probe OK after reset on " + port + " fw=" + fw2[0]);
                return true;
            }
            ScannerLog.w("re-probe rc=" + prc2 + " on " + port);
            return false;
        } catch (Throwable t) {
            ScannerLog.e("probe exception on " + port + ": " + t.getMessage());
            return false;
        }
    }

    private void connectAndStartInventory() {
        synchronized (readerLock) {
            try {
                ScannerStats.setLastAction("connectAndStartInventory");
                ScannerStats.setReaderState("connecting");
                closeReaderQuietly();

                String port = findResponsivePort();
                if (port == null) {
                    // No port answered the probe — fall back blind (saved port if any, else the
                    // default) so the read ladder still gets a chance; flag it loudly on the panel.
                    String fallbackPort = !TextUtils.isEmpty(ScannerPrefs.getSavedPort())
                            ? ScannerPrefs.getSavedPort() : ScannerConfig.SERIAL_PORT;
                    ScannerStats.setReaderProbe("NO PORT ANSWERED");
                    ScannerLog.e("port scan: no candidate port answered probe — falling back to "
                            + fallbackPort + " blind");
                    String connectStr = String.format(Locale.getDefault(),
                            "CommType=COM;ComPath=%s;Address=1;Baud=%d;Databits=8;Stopbits=1;Parity=0",
                            fallbackPort, ScannerConfig.BAUD);
                    uhfReaderInterface = new EraLinkUHFReaderInterface();
                    int crc = uhfReaderInterface.connect(connectStr, this);
                    if (crc != EralinkApiErrDefinition.ErrNoError) {
                        readerConnected = false;
                        ScannerStats.setReaderState("connect-failed-rc" + crc);
                        ScannerLog.e("fallback connect failed, rc=" + crc);
                        scheduleReaderReconnect(ScannerConfig.READER_RECONNECT_DELAY_MS);
                        return;
                    }
                    port = fallbackPort + " (blind)";
                }

                readerConnected = true;
                reconnectScheduled = false;
                ScannerStats.setActivePort(port);
                ScannerStats.setReaderState("connected");
                ScannerLog.i("RFID reader connected on " + port);
                ScannerLog.setOkStatus("Reader connected — starting inventory…");

                ScannerLog.i("calling inventory(reader_id=" + ScannerConfig.READER_ID + ")");
                int rc = uhfReaderInterface.inventory(ScannerConfig.READER_ID);
                if (rc != EralinkApiErrDefinition.ErrNoError) {
                    readerConnected = false;
                    ScannerStats.setReaderState("inventory-failed-rc" + rc);
                    ScannerLog.e("inventory failed, rc=" + rc);
                    scheduleReaderReconnect(ScannerConfig.READER_RECONNECT_DELAY_MS);
                } else {
                    ScannerStats.setReaderState("inventory-running");
                    ScannerStats.setLastAction("inventory started");
                    inventoryStartMs = System.currentTimeMillis();
                    fallbackOnceTried = false;
                    fallbackAutoReadTried = false;
                    readLadderDone = false;
                    ScannerStats.setReadMode("inventory");
                    ScannerLog.i("continuous inventory started — waiting for SDK report() callbacks");
                    ScannerLog.setOkStatus("Scanning bin tags…");
                }
            } catch (Throwable t) {
                readerConnected = false;
                ScannerStats.setReaderState("connect-exception");
                Log.e(TAG, "connectAndStartInventory failed", t);
                ScannerLog.e("Reader connect error: " + t.getMessage());
                scheduleReaderReconnect(ScannerConfig.READER_RECONNECT_DELAY_MS);
            }
        }
    }

    private void scheduleReaderReconnect(long delayMs) {
        if (reconnectScheduled) {
            ScannerLog.i("reconnect already scheduled — skip");
            return;
        }
        reconnectScheduled = true;
        ScannerStats.setLastAction("reconnect in " + delayMs + "ms");
        ScannerLog.w("scheduling reader reconnect in " + delayMs + "ms");
        epcReportHandler.sendMessageDelayed(
                epcReportHandler.obtainMessage(CMD_RECONNECT_READER), delayMs);
    }

    private void closeReaderQuietly() {
        if (uhfReaderInterface == null) {
            return;
        }
        ScannerLog.i("closing reader (stopInventory + close)");
        try {
            uhfReaderInterface.stopInventory(ScannerConfig.READER_ID);
        } catch (Throwable t) {
            Log.w(TAG, "stopInventory during close", t);
            ScannerLog.w("stopInventory on close: " + t.getMessage());
        }
        try {
            uhfReaderInterface.close();
        } catch (Throwable t) {
            Log.w(TAG, "close during close", t);
            ScannerLog.w("close on close: " + t.getMessage());
        }
        uhfReaderInterface = null;
        readerConnected = false;
    }

    @Override
    public void report(byte reader_id, int report_cmd_code, byte[] report_data, int report_data_len) {
        try {
            ScannerStats.incSdkReport();
            if (report_cmd_code == EraLinkUHFReaderCmdCode.CmdInventoryOnce
                    || report_cmd_code == EraLinkUHFReaderCmdCode.CmdStartInventory) {
                long n = ScannerStats.incInventoryReport();
                if (shouldLogSdkReport(n)) {
                    // Sampled + local-only: panel/logcat see it, remote log does not (see ScannerLog.v)
                    ScannerLog.v("SDK report() inventory cmd=0x"
                            + Integer.toHexString(report_cmd_code)
                            + " reader=" + reader_id + " len=" + report_data_len
                            + " (#" + n + ")");
                }
                reportForInventory(reader_id, report_data, report_data_len);
            } else if (report_cmd_code == EraLinkUHFReaderCmdCode.CmdReaderCommunicationBreak) {
                ScannerStats.incCommBreak();
                ScannerLog.e("SDK report() COMM BREAK reader=" + reader_id);
                Message message = epcReportHandler.obtainMessage(CMD_READER_DISCONNECTED);
                message.arg1 = reader_id;
                epcReportHandler.sendMessage(message);
            } else {
                ScannerLog.w("SDK report() unknown cmd=0x"
                        + Integer.toHexString(report_cmd_code) + " len=" + report_data_len);
            }
        } catch (Throwable t) {
            Log.e(TAG, "report callback error", t);
            ScannerLog.e("report() error: " + t.getMessage());
        }
    }

    private static boolean shouldLogSdkReport(long count) {
        int every = ScannerConfig.LOG_EVERY_N_SDK_REPORTS;
        if (every <= 1) {
            return true;
        }
        return count <= 20 || count % every == 0;
    }

    private void reportForInventory(byte reader_id, byte[] report_data, int report_data_len) {
        if (report_data == null) {
            ScannerStats.incReportDroppedNull();
            ScannerLog.w("report dropped: null data");
            return;
        }
        if (report_data_len < 9) {
            ScannerStats.incReportDroppedShort();
            ScannerLog.w("report dropped: short len=" + report_data_len + " (need >=9)");
            return;
        }

        CacheNode cacheNode = null;
        try {
            cacheNode = CachePool.getInstance().obtain(1 + report_data_len);
            if (cacheNode == null || cacheNode.getBuffer() == null) {
                ScannerLog.e("report dropped: CachePool.obtain failed");
                return;
            }
            cacheNode.getBuffer()[0] = reader_id;
            System.arraycopy(report_data, 0, cacheNode.getBuffer(), 1, report_data_len);
            cacheNode.setBufferSize(1 + report_data_len);

            Message message = epcReportHandler.obtainMessage(CMD_UPDATE_EPC, cacheNode);
            epcReportHandler.sendMessage(message);
        } catch (Throwable t) {
            Log.e(TAG, "reportForInventory error", t);
            ScannerLog.e("reportForInventory error: " + t.getMessage());
            if (cacheNode != null) {
                try {
                    CachePool.getInstance().release(cacheNode);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    void onEpcSeen(String epc) {
        try {
            if (TextUtils.isEmpty(epc)) {
                ScannerStats.incParseEmptyEpc();
                ScannerLog.w("parse yielded EMPTY epc — check tag data / parser");
                return;
            }
            long n = ScannerStats.incEpcSeen();
            ScannerStats.setLastEpc(epc);
            ScannerStats.setLastAction("EPC #" + n);
            presenceTracker.onEpcSeen(epc, System.currentTimeMillis());
            ScannerStats.setTagsInBin(presenceTracker.currentSnapshot().size());
            if (shouldLogSdkReport(n)) {
                ScannerLog.v("TAG EPC: " + epc + " (total reads " + n + ")");
            }
        } catch (Throwable t) {
            Log.e(TAG, "onEpcSeen error", t);
            ScannerLog.e("onEpcSeen error: " + t.getMessage());
        }
    }

    private void sweepPresence() {
        BinPresenceTracker.Action action = presenceTracker.sweep(System.currentTimeMillis());
        if (action == null) {
            return;
        }
        switch (action.type) {
            case POST_SCAN:
                if (action.epcs != null && !action.epcs.isEmpty()) {
                    ScannerStats.setLastAction("sweep→POST_SCAN " + action.epcs.size() + " tags");
                    ScannerLog.i("sweep: POST_SCAN " + action.epcs.size()
                            + " epcs → " + summarizeEpcs(action.epcs));
                    postScanAsync(action.epcs);
                } else {
                    ScannerLog.w("sweep: POST_SCAN but empty epc list");
                }
                break;
            case POST_CLEAR:
                ScannerStats.setLastAction("sweep→POST_CLEAR");
                ScannerLog.i("sweep: POST_CLEAR (bin empty 5s)");
                postClearSessionAsync();
                break;
            case NONE:
            default:
                break;
        }
    }

    private static String summarizeEpcs(List<String> epcs) {
        if (epcs == null || epcs.isEmpty()) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[");
        int show = Math.min(3, epcs.size());
        for (int i = 0; i < show; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(epcs.get(i));
        }
        if (epcs.size() > show) {
            sb.append(", +").append(epcs.size() - show).append(" more");
        }
        sb.append(']');
        return sb.toString();
    }

    private void postScanAsync(final List<String> snapshot) {
        if (snapshot == null) {
            ScannerLog.e("postScanAsync: null snapshot");
            return;
        }
        if (scanPostExecutor == null) {
            ScannerLog.e("postScanAsync: scanPostExecutor null — cannot POST");
            return;
        }
        final List<String> copy = new ArrayList<>(snapshot);
        ScannerStats.incPostScanAttempt();
        ScannerLog.i("HTTP → POST /api/kiosk/scan (" + copy.size() + " epcs) "
                + summarizeEpcs(copy));
        try {
            scanPostExecutor.execute(() -> {
                try {
                    if (kioskScanClient.postScan(ScannerPrefs.getKioskId(), copy)) {
                        presenceTracker.onScanPostSucceeded(copy);
                        ScannerStats.incPostScanSuccess();
                        ScannerStats.setLastAction("POST scan OK");
                        ScannerLog.i("posted scan snapshot (" + copy.size() + " epcs) "
                                + summarizeEpcs(copy));
                        ScannerLog.setOkStatus("Scanning — " + copy.size() + " tag(s) in bin");
                    } else {
                        ScannerStats.setLastAction("POST scan FAILED");
                        ScannerLog.e("scan snapshot dropped after retry (" + copy.size()
                                + " epcs) " + summarizeEpcs(copy));
                    }
                } catch (Throwable t) {
                    Log.e(TAG, "scan POST task error", t);
                    ScannerLog.e("scan POST error: " + t.getMessage());
                }
            });
        } catch (RejectedExecutionException e) {
            Log.w(TAG, "scan POST rejected — executor shutting down", e);
            ScannerLog.e("scan POST rejected: executor shutting down");
        }
    }

    private void postClearSessionAsync() {
        if (clearPostExecutor == null) {
            ScannerLog.e("postClearSessionAsync: clearPostExecutor null");
            return;
        }
        ScannerStats.incPostClearAttempt();
        ScannerLog.i("HTTP → POST /api/kiosk/clear-session");
        try {
            clearPostExecutor.execute(() -> {
                try {
                    if (kioskScanClient.postClearSession(ScannerPrefs.getKioskId())) {
                        presenceTracker.onClearPostSucceeded();
                        ScannerStats.incPostClearSuccess();
                        ScannerStats.setLastAction("POST clear OK");
                        ScannerLog.i("posted clear-session");
                        ScannerLog.setOkStatus("Bin empty — session cleared");
                    } else {
                        presenceTracker.onClearPostFailed();
                        ScannerStats.setLastAction("POST clear FAILED");
                        ScannerLog.e("clear-session dropped after retry");
                    }
                } catch (Throwable t) {
                    presenceTracker.onClearPostFailed();
                    Log.e(TAG, "clear-session POST task error", t);
                    ScannerLog.e("clear-session error: " + t.getMessage());
                }
            });
        } catch (RejectedExecutionException e) {
            Log.w(TAG, "clear POST rejected — executor shutting down", e);
            ScannerLog.e("clear POST rejected: executor shutting down");
        }
    }

    private void updateNotification(String title, String text, boolean isError) {
        try {
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) {
                nm.notify(NOTIFICATION_ID, buildNotification(title, text, isError));
            }
        } catch (Throwable t) {
            Log.w(TAG, "updateNotification failed", t);
        }
    }

    private void ensureNotificationChannel(NotificationManager nm) {
        if (notificationChannelCreated || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        try {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID, "RFID Scanner", NotificationManager.IMPORTANCE_DEFAULT);
            ch.setDescription("Tap for diagnostics log");
            nm.createNotificationChannel(ch);
            notificationChannelCreated = true;
        } catch (Throwable t) {
            Log.w(TAG, "createNotificationChannel failed", t);
        }
    }

    private Notification buildNotification(String title, String text, boolean isError) {
        String safeTitle = title != null ? title : "RFID Scanner";
        String safeText = text != null ? text : "Running";

        try {
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) {
                ensureNotificationChannel(nm);
            }

            Intent diagnosticsIntent = new Intent(this, DiagnosticsActivity.class);
            diagnosticsIntent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            int pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                pendingFlags |= PendingIntent.FLAG_IMMUTABLE;
            }
            PendingIntent contentIntent = PendingIntent.getActivity(
                    this, 0, diagnosticsIntent, pendingFlags);

            return new NotificationCompat.Builder(this, CHANNEL_ID)
                    .setContentTitle(safeTitle)
                    .setContentText(safeText)
                    .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                    .setSmallIcon(R.mipmap.logo)
                    .setOngoing(true)
                    .setContentIntent(contentIntent)
                    .setColor(isError ? 0xFFB00020 : 0xFF2E7D32)
                    .build();
        } catch (Throwable t) {
            Log.w(TAG, "buildNotification failed — using minimal fallback", t);
            return new NotificationCompat.Builder(this, CHANNEL_ID)
                    .setContentTitle(safeTitle)
                    .setContentText(safeText)
                    .setSmallIcon(android.R.drawable.ic_menu_info_details)
                    .setOngoing(true)
                    .build();
        }
    }

    private static class EpcReportHandler extends Handler {
        private final WeakReference<RfidScannerService> serviceRef;

        EpcReportHandler(RfidScannerService service) {
            super(Looper.getMainLooper());
            serviceRef = new WeakReference<>(service);
        }

        @Override
        public void handleMessage(Message msg) {
            RfidScannerService service = serviceRef.get();
            if (service == null) {
                return;
            }

            try {
                if (msg.what == CMD_READER_DISCONNECTED) {
                    service.readerConnected = false;
                    ScannerStats.setReaderState("comm-break");
                    ScannerStats.setLastAction("reader disconnected");
                    ScannerLog.e("reader disconnected, reader_id=" + msg.arg1);
                    service.scheduleReaderReconnect(ScannerConfig.READER_RECONNECT_DELAY_MS);
                    return;
                }

                if (msg.what == CMD_RECONNECT_READER) {
                    service.reconnectScheduled = false;
                    ScannerStats.setLastAction("reconnecting now");
                    ScannerLog.w("retrying reader connect…");
                    service.submitConnect();
                    return;
                }

                if (msg.what != CMD_UPDATE_EPC) {
                    ScannerLog.w("handler: unknown msg what=" + msg.what);
                    return;
                }

                ScannerStats.incHandlerEpcMessage();
                CacheNode cacheNode = (CacheNode) msg.obj;
                if (cacheNode == null) {
                    ScannerLog.e("handler: null CacheNode");
                    return;
                }
                try {
                    EPCBean epcBean = new EPCBean();
                    EPCReportDataParseUtil.parseInventoryEPCReport(cacheNode, epcBean);
                    service.onEpcSeen(epcBean.getEPC());
                } catch (Throwable t) {
                    ScannerLog.e("EPC parse error: " + t.getMessage());
                    throw t;
                } finally {
                    try {
                        CachePool.getInstance().release(cacheNode);
                    } catch (Throwable t) {
                        Log.w(TAG, "CacheNode release failed", t);
                    }
                }
            } catch (Throwable t) {
                Log.e(TAG, "EpcReportHandler error", t);
                ScannerLog.e("EpcReportHandler error: " + t.getMessage());
            }
        }
    }

    @Override
    public void onDestroy() {
        try {
            ScannerLog.clearListener();
            ScannerStats.setReaderState("stopping");
            ScannerLog.i("RfidScannerService stopping");
        } catch (Throwable t) {
            Log.w(TAG, "ScannerLog cleanup failed", t);
        }

        epcReportHandler.removeCallbacksAndMessages(null);

        KioskLogClient.stop();

        shutdownExecutor(sweepExecutor);
        sweepExecutor = null;
        shutdownExecutor(scanPostExecutor);
        scanPostExecutor = null;
        shutdownExecutor(clearPostExecutor);
        clearPostExecutor = null;

        synchronized (readerLock) {
            closeReaderQuietly();
        }

        initialized = false;
        reconnectScheduled = false;
        super.onDestroy();
    }

    private static void shutdownExecutor(ExecutorService executor) {
        if (executor == null) {
            return;
        }
        try {
            executor.shutdownNow();
        } catch (Throwable t) {
            Log.w(TAG, "executor shutdown failed", t);
        }
    }
}
