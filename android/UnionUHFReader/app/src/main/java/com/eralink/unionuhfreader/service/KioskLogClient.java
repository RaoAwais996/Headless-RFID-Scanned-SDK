package com.eralink.unionuhfreader.service;

import android.util.Log;

import com.lzy.okgo.OkGo;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Batched remote log shipping. Failures log to logcat ONLY — never ScannerLog
 * (anti-recursion: ScannerLog → enqueue → flush failure must not re-enter queue).
 */
final class KioskLogClient {

    private static final String TAG = "KioskLogClient";

    static final int QUEUE_CAP = 300;
    static final int FLUSH_THRESHOLD = 50;
    static final int FLUSH_MAX_LINES = 100;
    static final int MSG_MAX_LEN = 500;
    static final long FLUSH_INTERVAL_MS = 30_000;

    private static String logUrl() {
        return ScannerPrefs.getServerBaseUrl() + "/api/kiosk/log";
    }

    private static final ConcurrentLinkedQueue<LogLine> queue = new ConcurrentLinkedQueue<>();
    private static final AtomicBoolean flushPending = new AtomicBoolean(false);

    private static volatile ExecutorService logPostExecutor;
    private static volatile ScheduledExecutorService flushTimer;
    private static volatile LogPoster poster = KioskLogClient::postJson;

    interface LogPoster {
        boolean post(String jsonBody);
    }

    static final class LogLine {
        final long ts;
        final String level;
        final String msg;

        LogLine(long ts, String level, String msg) {
            this.ts = ts;
            this.level = level;
            this.msg = msg;
        }
    }

    private KioskLogClient() {
    }

    static void start() {
        try {
            if (logPostExecutor != null) {
                return;
            }
            logPostExecutor = Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "rfid-log-post");
                t.setDaemon(true);
                return t;
            });
            flushTimer = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "rfid-log-flush");
                t.setDaemon(true);
                return t;
            });
            flushTimer.scheduleAtFixedRate(
                    KioskLogClient::scheduleFlush,
                    FLUSH_INTERVAL_MS,
                    FLUSH_INTERVAL_MS,
                    TimeUnit.MILLISECONDS);
        } catch (Throwable t) {
            Log.e(TAG, "start failed", t);
        }
    }

    static void stop() {
        try {
            ScheduledExecutorService timer = flushTimer;
            flushTimer = null;
            if (timer != null) {
                try {
                    timer.shutdownNow();
                } catch (Throwable t) {
                    Log.w(TAG, "flush timer shutdown failed", t);
                }
            }
            ExecutorService executor = logPostExecutor;
            logPostExecutor = null;
            if (executor != null) {
                try {
                    executor.execute(KioskLogClient::flushOnce);
                } catch (RejectedExecutionException e) {
                    Log.w(TAG, "final flush rejected", e);
                } catch (Throwable t) {
                    Log.w(TAG, "final flush submit failed", t);
                }
                try {
                    executor.shutdownNow();
                } catch (Throwable t) {
                    Log.w(TAG, "log executor shutdown failed", t);
                }
            }
            flushPending.set(false);
        } catch (Throwable t) {
            Log.e(TAG, "stop failed", t);
        }
    }

    static void enqueue(long ts, String level, String msg) {
        try {
            String safeLevel = normalizeLevel(level);
            String safeMsg = truncateMsg(msg);
            LogLine line = new LogLine(ts, safeLevel, safeMsg);
            if (queue.size() >= QUEUE_CAP) {
                queue.poll();
            }
            queue.offer(line);
            if (queue.size() >= FLUSH_THRESHOLD) {
                scheduleFlush();
            }
        } catch (Throwable t) {
            Log.w(TAG, "enqueue failed", t);
        }
    }

    static String truncateMsg(String msg) {
        try {
            if (msg == null) {
                return "";
            }
            String oneLine = msg.replace('\n', ' ').replace('\r', ' ');
            if (oneLine.length() <= MSG_MAX_LEN) {
                return oneLine;
            }
            return oneLine.substring(0, MSG_MAX_LEN);
        } catch (Throwable t) {
            Log.w(TAG, "truncateMsg failed", t);
            return "";
        }
    }

    static int queueSize() {
        return queue.size();
    }

    static void resetForTest() {
        queue.clear();
        flushPending.set(false);
        poster = KioskLogClient::postJson;
        ScheduledExecutorService timer = flushTimer;
        flushTimer = null;
        if (timer != null) {
            try {
                timer.shutdownNow();
            } catch (Throwable ignored) {
            }
        }
        ExecutorService executor = logPostExecutor;
        logPostExecutor = null;
        if (executor != null) {
            try {
                executor.shutdownNow();
            } catch (Throwable ignored) {
            }
        }
    }

    static void setPosterForTest(LogPoster testPoster) {
        poster = testPoster != null ? testPoster : KioskLogClient::postJson;
    }

    /** Drains up to max lines from the queue (for unit tests). */
    static int drainBatch(List<LogLine> out, int max) {
        if (out == null || max <= 0) {
            return 0;
        }
        int count = 0;
        while (count < max) {
            LogLine line = queue.poll();
            if (line == null) {
                break;
            }
            out.add(line);
            count++;
        }
        return count;
    }

    /** Runs one flush synchronously on the calling thread (for unit tests). */
    static void flushOnceForTest() {
        flushOnce();
    }

    private static void scheduleFlush() {
        try {
            if (queue.isEmpty()) {
                return;
            }
            if (!flushPending.compareAndSet(false, true)) {
                return;
            }
            ExecutorService executor = logPostExecutor;
            if (executor == null) {
                flushPending.set(false);
                return;
            }
            try {
                executor.execute(() -> {
                    try {
                        flushOnce();
                    } finally {
                        flushPending.set(false);
                        if (queue.size() >= FLUSH_THRESHOLD) {
                            scheduleFlush();
                        }
                    }
                });
            } catch (RejectedExecutionException e) {
                flushPending.set(false);
                Log.w(TAG, "flush task rejected", e);
            }
        } catch (Throwable t) {
            flushPending.set(false);
            Log.w(TAG, "scheduleFlush failed", t);
        }
    }

    private static void flushOnce() {
        try {
            List<LogLine> batch = new ArrayList<>(FLUSH_MAX_LINES);
            drainBatch(batch, FLUSH_MAX_LINES);
            if (batch.isEmpty()) {
                return;
            }
            String json = KioskLogPayload.logJson(ScannerPrefs.getKioskId(), batch);
            LogPoster activePoster = poster;
            if (activePoster == null) {
                Log.w(TAG, "flush: no poster — dropping " + batch.size() + " lines");
                return;
            }
            if (!activePoster.post(json)) {
                if (!activePoster.post(json)) {
                    Log.w(TAG, "log POST failed after retry — dropping " + batch.size() + " lines");
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "flushOnce failed", t);
        }
    }

    private static boolean postJson(String jsonBody) {
        try (Response response = OkGo.post(logUrl())
                .upJson(jsonBody != null ? jsonBody : "{}")
                .execute()) {
            int status = response.code();
            ResponseBody body = response.body();
            String responseBody = body != null ? body.string() : "";
            if (response.isSuccessful()) {
                Log.d(TAG, "log POST OK status=" + status + " body=" + responseBody);
                return true;
            }
            Log.w(TAG, "log POST FAILED status=" + status + " body=" + responseBody);
            return false;
        } catch (Throwable t) {
            Log.w(TAG, "log POST error", t);
            return false;
        }
    }

    private static String normalizeLevel(String level) {
        if (level == null) {
            return "I";
        }
        if ("W".equals(level) || "E".equals(level)) {
            return level;
        }
        if ("I".equals(level)) {
            return "I";
        }
        return "I";
    }
}
