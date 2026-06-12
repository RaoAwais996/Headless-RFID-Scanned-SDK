package com.eralink.unionuhfreader.service;

import android.util.Log;

import com.lzy.okgo.OkGo;

import java.util.List;

import okhttp3.Response;
import okhttp3.ResponseBody;

final class KioskScanClient implements KioskScanApi {

    private static final String TAG = "RfidScanner";

    private static String scanUrl() {
        return ScannerPrefs.getServerBaseUrl() + "/api/kiosk/scan";
    }

    private static String clearUrl() {
        return ScannerPrefs.getServerBaseUrl() + "/api/kiosk/clear-session";
    }

    @Override
    public boolean postScan(String kioskId, List<String> epcs) {
        try {
            if (kioskId == null || kioskId.isEmpty()) {
                Log.e(TAG, "postScan: missing kiosk_id");
                return false;
            }
            String json = KioskScanPayload.scanJson(kioskId, epcs);
            return postWithRetry(scanUrl(), json, "scan");
        } catch (Throwable t) {
            Log.e(TAG, "postScan failed", t);
            ScannerLog.e("postScan error: " + t.getMessage());
            return false;
        }
    }

    @Override
    public boolean postClearSession(String kioskId) {
        try {
            if (kioskId == null || kioskId.isEmpty()) {
                Log.e(TAG, "postClearSession: missing kiosk_id");
                return false;
            }
            String json = KioskScanPayload.clearSessionJson(kioskId);
            return postWithRetry(clearUrl(), json, "clear-session");
        } catch (Throwable t) {
            Log.e(TAG, "postClearSession failed", t);
            ScannerLog.e("postClearSession error: " + t.getMessage());
            return false;
        }
    }

    private boolean postWithRetry(String url, String jsonBody, String label) {
        if (executePost(url, jsonBody, label, false)) {
            return true;
        }
        ScannerLog.w("POST " + label + " failed, retrying once");
        return executePost(url, jsonBody, label, true);
    }

    private boolean executePost(String url, String jsonBody, String label, boolean isRetry) {
        try (Response response = OkGo.post(url)
                .upJson(jsonBody != null ? jsonBody : "{}")
                .execute()) {
            int status = response.code();
            ResponseBody body = response.body();
            String responseBody = body != null ? body.string() : "";
            if (response.isSuccessful()) {
                ScannerLog.i("POST " + label + " OK status=" + status
                        + (isRetry ? " (retry)" : ""));
                return true;
            }
            logPostFailure(label, url, jsonBody, status, responseBody, isRetry, null);
            return false;
        } catch (Throwable e) {
            logPostFailure(label, url, jsonBody, -1, null, isRetry, e);
            return false;
        }
    }

    private void logPostFailure(String label, String url, String jsonBody, int statusCode,
                                String responseBody, boolean isRetry, Throwable error) {
        try {
            StringBuilder msg = new StringBuilder();
            msg.append("POST ").append(label).append(" FAILED");
            if (isRetry) {
                msg.append(" (after retry)");
            }
            msg.append("\n  url: ").append(url);
            msg.append("\n  status: ").append(statusCode);
            if ("scan".equals(label)) {
                msg.append("\n  request: {kiosk_id, epcs:[...]}");
            } else {
                msg.append("\n  request: ").append(jsonBody);
            }
            if (responseBody != null) {
                msg.append("\n  response: ").append(responseBody);
            }
            if (error != null) {
                ScannerLog.e(msg.toString(), error);
            } else {
                ScannerLog.e(msg.toString());
            }
        } catch (Throwable t) {
            Log.e(TAG, "logPostFailure failed", t);
        }
    }
}
