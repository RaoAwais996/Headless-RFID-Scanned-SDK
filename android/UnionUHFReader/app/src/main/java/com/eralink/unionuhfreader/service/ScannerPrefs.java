package com.eralink.unionuhfreader.service;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import android.util.Log;

/**
 * Persisted scanner configuration. Defaults come from ScannerConfig; values survive restarts so
 * the discovered serial port is reused and a unit can be re-pointed without a rebuild.
 * All getters are safe to call before init() — they return the compiled-in defaults.
 */
public final class ScannerPrefs {

    private static final String TAG = "RfidScanner";
    private static final String PREFS_NAME = "rfid_scanner_prefs";
    private static final String KEY_PORT = "serial_port";
    private static final String KEY_KIOSK_ID = "kiosk_id";
    private static final String KEY_SERVER_URL = "server_base_url";

    private static volatile SharedPreferences prefs;
    private static volatile String cachedPort = "";
    private static volatile String cachedKioskId = ScannerConfig.KIOSK_ID;
    private static volatile String cachedServerUrl = ScannerConfig.SERVER_BASE_URL;

    private ScannerPrefs() {
    }

    public static void init(Context context) {
        try {
            if (prefs != null || context == null) {
                return;
            }
            prefs = context.getApplicationContext()
                    .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            cachedPort = prefs.getString(KEY_PORT, "");
            cachedKioskId = nonEmpty(prefs.getString(KEY_KIOSK_ID, null), ScannerConfig.KIOSK_ID);
            cachedServerUrl = normalizeUrl(
                    nonEmpty(prefs.getString(KEY_SERVER_URL, null), ScannerConfig.SERVER_BASE_URL));
        } catch (Throwable t) {
            Log.w(TAG, "ScannerPrefs init failed — using defaults", t);
        }
    }

    /** Last serial port that answered the probe; "" if none saved yet. */
    public static String getSavedPort() {
        String p = cachedPort;
        return p != null ? p : "";
    }

    public static void savePort(String port) {
        try {
            cachedPort = port != null ? port : "";
            persist(KEY_PORT, cachedPort);
        } catch (Throwable t) {
            Log.w(TAG, "savePort failed", t);
        }
    }

    public static String getKioskId() {
        return nonEmpty(cachedKioskId, ScannerConfig.KIOSK_ID);
    }

    public static void setKioskId(String kioskId) {
        try {
            cachedKioskId = nonEmpty(kioskId, ScannerConfig.KIOSK_ID);
            persist(KEY_KIOSK_ID, cachedKioskId);
        } catch (Throwable t) {
            Log.w(TAG, "setKioskId failed", t);
        }
    }

    public static String getServerBaseUrl() {
        return nonEmpty(cachedServerUrl, ScannerConfig.SERVER_BASE_URL);
    }

    public static void setServerBaseUrl(String url) {
        try {
            cachedServerUrl = normalizeUrl(nonEmpty(url, ScannerConfig.SERVER_BASE_URL));
            persist(KEY_SERVER_URL, cachedServerUrl);
        } catch (Throwable t) {
            Log.w(TAG, "setServerBaseUrl failed", t);
        }
    }

    private static void persist(String key, String value) {
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putString(key, value).apply();
        }
    }

    private static String nonEmpty(String value, String fallback) {
        return TextUtils.isEmpty(value) ? fallback : value.trim();
    }

    private static String normalizeUrl(String url) {
        String u = url != null ? url.trim() : "";
        while (u.endsWith("/")) {
            u = u.substring(0, u.length() - 1);
        }
        return u;
    }

    /** Visible to unit tests in the same package. */
    static void resetForTest() {
        prefs = null;
        cachedPort = "";
        cachedKioskId = ScannerConfig.KIOSK_ID;
        cachedServerUrl = ScannerConfig.SERVER_BASE_URL;
    }
}
