package com.eralink.unionuhfreader.service;

import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Thread-safe rolling in-app log (last 200 lines) + logcat mirror for diagnostics. */
public final class ScannerLog {

    private static final String TAG = "RfidScanner";
    private static final int MAX_LINES = 500;

    private static final Object LOCK = new Object();
    private static final List<String> lines = new ArrayList<>(MAX_LINES);

    private static volatile String statusTitle = "RFID Scanner";
    private static volatile String statusText = "Starting…";
    private static volatile boolean errorState;

    private static volatile Listener listener;

    public interface Listener {
        void onStatusChanged(String title, String text, boolean isError);
    }

    private ScannerLog() {
    }

    /** Visible to unit tests in the same package. */
    static void resetForTest() {
        synchronized (LOCK) {
            lines.clear();
            statusTitle = "RFID Scanner";
            statusText = "Starting…";
            errorState = false;
            listener = null;
        }
    }

    public static void setListener(Listener listener) {
        try {
            ScannerLog.listener = listener;
            notifyListener();
        } catch (Throwable t) {
            Log.w(TAG, "setListener failed", t);
        }
    }

    public static void clearListener() {
        listener = null;
    }

    public static void i(String message) {
        try {
            append("I", message);
            Log.i(TAG, safe(message));
        } catch (Throwable t) {
            Log.w(TAG, "log i failed", t);
        }
    }

    /**
     * Verbose line: shown on the on-device panel + logcat but NOT shipped remotely
     * (unless ScannerConfig.VERBOSE_LOGGING). Use for per-read firehose lines.
     */
    public static void v(String message) {
        try {
            if (ScannerConfig.VERBOSE_LOGGING) {
                i(message);
                return;
            }
            appendLocalOnly("I", message);
            Log.d(TAG, safe(message));
        } catch (Throwable t) {
            Log.w(TAG, "log v failed", t);
        }
    }

    public static void w(String message) {
        try {
            append("W", message);
            Log.w(TAG, safe(message));
            setErrorStatus(message);
        } catch (Throwable t) {
            Log.w(TAG, "log w failed", t);
        }
    }

    public static void e(String message) {
        try {
            append("E", message);
            Log.e(TAG, safe(message));
            setErrorStatus(message);
        } catch (Throwable t) {
            Log.w(TAG, "log e failed", t);
        }
    }

    public static void e(String message, Throwable t) {
        try {
            String detail = message;
            if (t != null && t.getMessage() != null) {
                detail = message + " (" + t.getMessage() + ")";
            }
            append("E", detail);
            Log.e(TAG, safe(message), t);
            setErrorStatus(message);
        } catch (Throwable err) {
            Log.w(TAG, "log e+throwable failed", err);
        }
    }

    /** Operational OK state — clears error flag and updates notification text. */
    public static void setOkStatus(String text) {
        try {
            synchronized (LOCK) {
                statusTitle = "RFID Scanner";
                statusText = safe(text);
                errorState = false;
            }
            notifyListener();
        } catch (Throwable t) {
            Log.w(TAG, "setOkStatus failed", t);
        }
    }

    public static void setErrorStatus(String errorMessage) {
        try {
            synchronized (LOCK) {
                statusTitle = "RFID Scanner — Error";
                statusText = truncate(safe(errorMessage), 120);
                errorState = true;
            }
            notifyListener();
        } catch (Throwable t) {
            Log.w(TAG, "setErrorStatus failed", t);
        }
    }

    public static List<String> snapshot() {
        try {
            synchronized (LOCK) {
                return new ArrayList<>(lines);
            }
        } catch (Throwable t) {
            Log.w(TAG, "snapshot failed", t);
            return new ArrayList<>();
        }
    }

    public static String getStatusTitle() {
        return statusTitle != null ? statusTitle : "RFID Scanner";
    }

    public static String getStatusText() {
        return statusText != null ? statusText : "";
    }

    public static boolean isErrorState() {
        return errorState;
    }

    private static void append(String level, String message) {
        long ts = System.currentTimeMillis();
        String safeMsg = safe(message);
        appendToBuffer(formatLine(level, safeMsg));
        shipLine(ts, level, safeMsg);
    }

    private static void appendLocalOnly(String level, String message) {
        appendToBuffer(formatLine(level, safe(message)));
    }

    private static void appendToBuffer(String line) {
        synchronized (LOCK) {
            lines.add(line);
            while (lines.size() > MAX_LINES) {
                lines.remove(0);
            }
        }
    }

    private static void shipLine(long ts, String level, String msg) {
        try {
            KioskLogClient.enqueue(ts, level, msg);
        } catch (Throwable t) {
            Log.w(TAG, "log ship enqueue failed", t);
        }
    }

    private static String formatLine(String level, String message) {
        try {
            String time = new SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(new Date());
            return time + " " + level + "/ " + safe(message);
        } catch (Throwable t) {
            return level + "/ " + safe(message);
        }
    }

    private static String safe(String s) {
        return s != null ? s : "";
    }

    private static String truncate(String s, int max) {
        if (s == null) {
            return "";
        }
        String oneLine = s.replace('\n', ' ');
        return oneLine.length() <= max ? oneLine : oneLine.substring(0, max - 3) + "...";
    }

    private static void notifyListener() {
        try {
            Listener l = listener;
            if (l != null) {
                l.onStatusChanged(getStatusTitle(), getStatusText(), isErrorState());
            }
        } catch (Throwable t) {
            Log.w(TAG, "notifyListener failed", t);
        }
    }
}
