package com.eralink.unionuhfreader;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.eralink.unionuhfreader.service.ScannerServiceStarter;

public class LauncherActivity extends AppCompatActivity {

    private static final String TAG = "RfidScanner";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        try {
            super.onCreate(savedInstanceState);
            ScannerServiceStarter.start(this);
            startActivity(new Intent(this, DiagnosticsActivity.class));
        } catch (Throwable t) {
            Log.e(TAG, "LauncherActivity failed", t);
            try {
                startActivity(new Intent(this, DiagnosticsActivity.class));
            } catch (Throwable t2) {
                Log.e(TAG, "DiagnosticsActivity fallback failed", t2);
            }
        } finally {
            try {
                finish();
            } catch (Throwable t) {
                Log.e(TAG, "LauncherActivity finish failed", t);
            }
        }
    }
}
