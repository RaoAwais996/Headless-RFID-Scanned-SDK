package com.eralink.unionuhfreader.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.eralink.unionuhfreader.service.ScannerLog;
import com.eralink.unionuhfreader.service.ScannerServiceStarter;

/** Auto-starts the scanner service on boot (incl. HTC/quickboot variants) and after app updates. */
public class BootReceiver extends BroadcastReceiver {

    private static final String TAG = "RfidScanner";

    private static final String ACTION_QUICKBOOT = "android.intent.action.QUICKBOOT_POWERON";
    private static final String ACTION_QUICKBOOT_HTC = "com.htc.intent.action.QUICKBOOT_POWERON";

    @Override
    public void onReceive(Context context, Intent intent) {
        try {
            if (context == null || intent == null) {
                return;
            }
            String action = intent.getAction();
            boolean shouldStart = Intent.ACTION_BOOT_COMPLETED.equals(action)
                    || ACTION_QUICKBOOT.equals(action)
                    || ACTION_QUICKBOOT_HTC.equals(action)
                    || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action);
            if (!shouldStart) {
                return;
            }
            ScannerLog.i(action + " — starting RfidScannerService");
            ScannerServiceStarter.start(context.getApplicationContext());
        } catch (Throwable t) {
            Log.e(TAG, "BootReceiver failed", t);
        }
    }
}
