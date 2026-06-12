package com.eralink.unionuhfreader.service;

/** Tunable scanner constants shared by service and tests. */
public final class ScannerConfig {

    public static final String SERIAL_PORT = "/dev/ttyS1";

    /**
     * The reader port varies per kiosk unit (the vendor app stores it in settings). The port is
     * auto-detected by probing each candidate; the winner persists in ScannerPrefs and is tried
     * first on later starts. ttyS4 leads because the validated China unit uses it.
     */
    public static final String[] SERIAL_PORT_CANDIDATES = {
            "/dev/ttyS4", "/dev/ttyS1", "/dev/ttyS0", "/dev/ttyS2", "/dev/ttyS3", "/dev/ttyUSB0"
    };
    public static final int BAUD = 115200;
    public static final byte READER_ID = 0;
    public static final String KIOSK_ID = "GT3SYDM2EH";
    public static final String SERVER_BASE_URL =
            "https://rfid-bin-loader-production.up.railway.app";

    public static final long PRESENCE_TIMEOUT_MS = 1500;
    public static final long SWEEP_INTERVAL_MS = 250;
    public static final long POST_DEBOUNCE_MS = 600;
    /** Max wait while tags keep changing before forcing a scan POST anyway. */
    public static final long POST_MAX_WAIT_MS = 3000;
    public static final long EMPTY_CLEAR_MS = 5000;

    /** Delay before retrying serial connect after failure or comm break. */
    public static final long READER_RECONNECT_DELAY_MS = 10_000;

    /** Heartbeat + stats line (shipped remotely — also keys server-side "online" status). */
    public static final long HEARTBEAT_LOG_MS = 30_000;

    /** Sample raw SDK/EPC log lines: first 10 always, then 1-in-N (1 = log all). */
    public static final int LOG_EVERY_N_SDK_REPORTS = 50;

    /**
     * Debug firehose: when true, per-read SDK/EPC lines are also shipped to /api/kiosk/log and
     * sampling is disabled. Keep false in production — state changes/errors/heartbeats still ship.
     */
    public static final boolean VERBOSE_LOGGING = false;

    /** Re-issue continuous inventory on this cadence (vendor ReadRfidTime). Start cmd is fire-and-forget. */
    public static final long REINVENTORY_INTERVAL_MS = 1000;

    /** v7: settle delay after serial open before talking to the reader. */
    public static final long READER_SETTLE_MS = 300;

    public static final long READ_FALLBACK_ONCE_MS = 4000;      // if 0 reports this long after inventory(), try inventoryOnce()
    public static final long READ_FALLBACK_AUTOREAD_MS = 7000;  // then try startAutoRead()
    public static final long READ_FALLBACK_GIVEUP_MS = 10000;   // then declare none worked

    private ScannerConfig() {
    }
}
