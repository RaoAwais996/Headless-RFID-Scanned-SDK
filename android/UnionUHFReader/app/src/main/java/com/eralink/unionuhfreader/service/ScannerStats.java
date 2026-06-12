package com.eralink.unionuhfreader.service;

import java.util.concurrent.atomic.AtomicLong;

/** Live counters + last action for diagnostics UI (v4 debug). */
public final class ScannerStats {

    private static final AtomicLong sdkReportTotal = new AtomicLong();
    private static final AtomicLong inventoryReportTotal = new AtomicLong();
    private static final AtomicLong commBreakTotal = new AtomicLong();
    private static final AtomicLong reportDroppedShort = new AtomicLong();
    private static final AtomicLong reportDroppedNull = new AtomicLong();
    private static final AtomicLong handlerEpcMessages = new AtomicLong();
    private static final AtomicLong parseEmptyEpc = new AtomicLong();
    private static final AtomicLong epcSeenTotal = new AtomicLong();
    private static final AtomicLong sweepTotal = new AtomicLong();
    private static final AtomicLong reinventoryTotal = new AtomicLong();
    private static final AtomicLong postScanAttempts = new AtomicLong();
    private static final AtomicLong postScanSuccess = new AtomicLong();
    private static final AtomicLong postClearAttempts = new AtomicLong();
    private static final AtomicLong postClearSuccess = new AtomicLong();

    private static volatile String lastAction = "(starting)";
    private static volatile String lastEpc = "—";
    private static volatile String readerState = "init";
    private static volatile String readerProbe = "—";
    private static volatile String readMode = "inventory";
    private static volatile String activePort = "—";
    private static volatile int tagsInBin;

    private ScannerStats() {
    }

    static void setReaderState(String state) {
        try {
            readerState = state != null ? state : "?";
        } catch (Throwable ignored) {
        }
    }

    static void setReaderProbe(String probe) {
        try {
            readerProbe = probe != null ? probe : "—";
        } catch (Throwable ignored) {
        }
    }

    static String getReaderProbe() {
        return readerProbe;
    }

    static void setReadMode(String mode) {
        try {
            readMode = mode != null ? mode : "?";
        } catch (Throwable ignored) {
        }
    }

    static String getReadMode() {
        return readMode;
    }

    static void setActivePort(String port) {
        try {
            activePort = port != null ? port : "—";
        } catch (Throwable ignored) {
        }
    }

    public static String getActivePort() {
        return activePort;
    }

    static void setLastAction(String action) {
        try {
            lastAction = action != null ? action : "?";
        } catch (Throwable ignored) {
        }
    }

    static void setLastEpc(String epc) {
        try {
            lastEpc = (epc != null && !epc.isEmpty()) ? epc : "—";
        } catch (Throwable ignored) {
        }
    }

    static void setTagsInBin(int count) {
        tagsInBin = Math.max(0, count);
    }

    static void incSdkReport() {
        sdkReportTotal.incrementAndGet();
    }

    static long getSdkReportTotal() {
        return sdkReportTotal.get();
    }

    static long incInventoryReport() {
        return inventoryReportTotal.incrementAndGet();
    }

    static long getInventoryReportTotal() {
        return inventoryReportTotal.get();
    }

    static void incCommBreak() {
        commBreakTotal.incrementAndGet();
    }

    static void incReportDroppedShort() {
        reportDroppedShort.incrementAndGet();
    }

    static void incReportDroppedNull() {
        reportDroppedNull.incrementAndGet();
    }

    static void incHandlerEpcMessage() {
        handlerEpcMessages.incrementAndGet();
    }

    static void incParseEmptyEpc() {
        parseEmptyEpc.incrementAndGet();
    }

    static long incEpcSeen() {
        return epcSeenTotal.incrementAndGet();
    }

    static void incSweep() {
        sweepTotal.incrementAndGet();
    }

    static void incReinventory() {
        reinventoryTotal.incrementAndGet();
    }

    static long getReinventoryTotal() {
        return reinventoryTotal.get();
    }

    static void incPostScanAttempt() {
        postScanAttempts.incrementAndGet();
    }

    static void incPostScanSuccess() {
        postScanSuccess.incrementAndGet();
    }

    static void incPostClearAttempt() {
        postClearAttempts.incrementAndGet();
    }

    static void incPostClearSuccess() {
        postClearSuccess.incrementAndGet();
    }

    public static String formatLivePanel() {
        return "LIVE v10"
                + "\nReader: " + readerState
                + " · Port: " + getActivePort()
                + "\nProbe: " + getReaderProbe()
                + "\nReadMode: " + getReadMode()
                + " · Tags in bin: " + tagsInBin
                + "\nSDK reports: " + sdkReportTotal.get()
                + " (inventory " + inventoryReportTotal.get()
                + ", comm-break " + commBreakTotal.get() + ")"
                + "\nEPC seen: " + epcSeenTotal.get()
                + " · Handler msgs: " + handlerEpcMessages.get()
                + " · Dropped short: " + reportDroppedShort.get()
                + "\nPOST scan: " + postScanSuccess.get() + "/" + postScanAttempts.get()
                + " · POST clear: " + postClearSuccess.get() + "/" + postClearAttempts.get()
                + " · Sweeps: " + sweepTotal.get()
                + " · Re-inv: " + reinventoryTotal.get()
                + "\nLast EPC: " + lastEpc
                + "\nLast action: " + lastAction;
    }

    static void resetForTest() {
        sdkReportTotal.set(0);
        inventoryReportTotal.set(0);
        commBreakTotal.set(0);
        reportDroppedShort.set(0);
        reportDroppedNull.set(0);
        handlerEpcMessages.set(0);
        parseEmptyEpc.set(0);
        epcSeenTotal.set(0);
        sweepTotal.set(0);
        reinventoryTotal.set(0);
        postScanAttempts.set(0);
        postScanSuccess.set(0);
        postClearAttempts.set(0);
        postClearSuccess.set(0);
        lastAction = "(reset)";
        lastEpc = "—";
        readerState = "init";
        readerProbe = "—";
        readMode = "inventory";
        activePort = "—";
        tagsInBin = 0;
    }
}
