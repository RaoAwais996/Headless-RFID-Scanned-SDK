package com.eralink.unionuhfreader.service;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.core.content.ContextCompat;

public final class ScannerServiceStarter {

    private static final String TAG = "RfidScanner";

    private ScannerServiceStarter() {
    }

    public static void start(Context context) {
        if (context == null) {
            Log.e(TAG, "start: null context");
            return;
        }
        try {
            Context appContext = context.getApplicationContext();
            Intent intent = new Intent(appContext, RfidScannerService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ContextCompat.startForegroundService(appContext, intent);
            } else {
                appContext.startService(intent);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to start RfidScannerService", t);
            try {
                ScannerLog.e("Service start failed: " + t.getMessage());
            } catch (Throwable ignored) {
            }
        }
    }
}
