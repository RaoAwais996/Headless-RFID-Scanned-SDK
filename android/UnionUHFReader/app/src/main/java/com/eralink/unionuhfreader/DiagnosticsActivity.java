package com.eralink.unionuhfreader;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.eralink.unionuhfreader.service.RfidScannerService;
import com.eralink.unionuhfreader.service.ScannerLog;
import com.eralink.unionuhfreader.service.ScannerPrefs;
import com.eralink.unionuhfreader.service.ScannerServiceStarter;
import com.eralink.unionuhfreader.service.ScannerStats;
import com.jiayuan.casher.R;

import java.util.List;

public class DiagnosticsActivity extends AppCompatActivity {

    private static final String TAG = "RfidScanner";
    private static final long REFRESH_MS = 800;

    private TextView tvStatusTitle;
    private TextView tvStatusDetail;
    private TextView tvLiveStats;
    private TextView tvLog;
    private ScrollView scrollLog;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable refreshRunnable = new Runnable() {
        @Override
        public void run() {
            refreshUi();
            handler.postDelayed(this, REFRESH_MS);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            ScannerPrefs.init(this);
            setContentView(R.layout.activity_diagnostics);
            tvStatusTitle = findViewById(R.id.tv_status_title);
            tvStatusDetail = findViewById(R.id.tv_status_detail);
            tvLiveStats = findViewById(R.id.tv_live_stats);
            tvLog = findViewById(R.id.tv_log);
            scrollLog = findViewById(R.id.scroll_log);
            Button btnConfig = findViewById(R.id.btn_config);
            if (btnConfig != null) {
                btnConfig.setOnClickListener(v -> showConfigDialog());
            }
            refreshUi();
        } catch (Throwable t) {
            Log.e(TAG, "DiagnosticsActivity onCreate failed", t);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            handler.post(refreshRunnable);
        } catch (Throwable t) {
            Log.w(TAG, "onResume refresh start failed", t);
        }
    }

    @Override
    protected void onPause() {
        try {
            handler.removeCallbacks(refreshRunnable);
        } catch (Throwable t) {
            Log.w(TAG, "onPause refresh stop failed", t);
        }
        super.onPause();
    }

    private void refreshUi() {
        try {
            if (tvStatusTitle != null) {
                tvStatusTitle.setText(ScannerLog.getStatusTitle());
                int errorColor = ScannerLog.isErrorState() ? 0xFFB00020 : 0xFF2E7D32;
                tvStatusTitle.setTextColor(errorColor);
            }
            if (tvStatusDetail != null) {
                tvStatusDetail.setText(ScannerLog.getStatusText()
                        + "\nKiosk: " + ScannerPrefs.getKioskId()
                        + " · Serial: " + ScannerStats.getActivePort()
                        + " · v10"
                        + "\nBack minimizes — scanner keeps running.");
            }
            if (tvLiveStats != null) {
                tvLiveStats.setText(ScannerStats.formatLivePanel());
            }
            if (tvLog != null) {
                List<String> lines = ScannerLog.snapshot();
                StringBuilder sb = new StringBuilder();
                for (String line : lines) {
                    sb.append(line).append('\n');
                }
                if (sb.length() == 0) {
                    sb.append("(no log entries yet)");
                }
                tvLog.setText(sb.toString());
            }
            if (scrollLog != null) {
                scrollLog.post(() -> {
                    try {
                        scrollLog.fullScroll(ScrollView.FOCUS_DOWN);
                    } catch (Throwable t) {
                        Log.w(TAG, "scroll failed", t);
                    }
                });
            }
        } catch (Throwable t) {
            Log.e(TAG, "refreshUi failed", t);
        }
    }

    /** View/edit kiosk id, server URL and port — lets a second unit be re-pointed without a rebuild. */
    private void showConfigDialog() {
        try {
            LinearLayout layout = new LinearLayout(this);
            layout.setOrientation(LinearLayout.VERTICAL);
            int pad = (int) (16 * getResources().getDisplayMetrics().density);
            layout.setPadding(pad, pad / 2, pad, 0);

            EditText etKiosk = addConfigField(layout, "Kiosk ID", ScannerPrefs.getKioskId());
            EditText etUrl = addConfigField(layout, "Server base URL", ScannerPrefs.getServerBaseUrl());
            etUrl.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
            EditText etPort = addConfigField(layout, "Serial port (blank = auto-detect)",
                    ScannerPrefs.getSavedPort());

            new AlertDialog.Builder(this)
                    .setTitle("Scanner configuration")
                    .setView(layout)
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Save + restart scanner", (d, w) ->
                            saveConfigAndRestart(etKiosk, etUrl, etPort))
                    .show();
        } catch (Throwable t) {
            Log.e(TAG, "showConfigDialog failed", t);
        }
    }

    private EditText addConfigField(LinearLayout parent, String label, String value) {
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextSize(12);
        parent.addView(tv);
        EditText et = new EditText(this);
        et.setText(value != null ? value : "");
        et.setSingleLine(true);
        parent.addView(et);
        return et;
    }

    private void saveConfigAndRestart(EditText etKiosk, EditText etUrl, EditText etPort) {
        try {
            String kiosk = etKiosk.getText() != null ? etKiosk.getText().toString().trim() : "";
            String url = etUrl.getText() != null ? etUrl.getText().toString().trim() : "";
            String port = etPort.getText() != null ? etPort.getText().toString().trim() : "";

            if (!TextUtils.isEmpty(kiosk)) {
                ScannerPrefs.setKioskId(kiosk);
            }
            if (!TextUtils.isEmpty(url)) {
                ScannerPrefs.setServerBaseUrl(url);
            }
            ScannerPrefs.savePort(port);   // blank clears the saved port → full auto-detect

            ScannerLog.i("config updated: kiosk=" + ScannerPrefs.getKioskId()
                    + " server=" + ScannerPrefs.getServerBaseUrl()
                    + " port=" + (TextUtils.isEmpty(port) ? "(auto)" : port)
                    + " — restarting scanner service");

            stopService(new Intent(this, RfidScannerService.class));
            ScannerServiceStarter.start(getApplicationContext());
        } catch (Throwable t) {
            Log.e(TAG, "saveConfigAndRestart failed", t);
            ScannerLog.e("config save failed: " + t.getMessage());
        }
    }
}
