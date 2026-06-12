package com.eralink.unionuhfreader;

import android.app.Application;
import android.util.Log;

import com.eralink.unionuhfreader.util.XCrashHandlerUtils;
import com.lzy.okgo.OkGo;
import com.lzy.okgo.cache.CacheEntity;
import com.lzy.okgo.cache.CacheMode;
import com.lzy.okgo.https.HttpsUtils;
import com.lzy.okgo.model.HttpHeaders;
import com.lzy.okgo.model.HttpParams;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;

public class MyApplication extends Application {

    private static final String TAG = "RfidScanner";
    private static MyApplication myApplication;

    @Override
    public void onCreate() {
        super.onCreate();
        myApplication = this;
        try {
            com.eralink.unionuhfreader.service.ScannerPrefs.init(this);
        } catch (Throwable t) {
            Log.e(TAG, "ScannerPrefs init failed — using defaults", t);
        }
        try {
            XCrashHandlerUtils.getInstance().init(this);
        } catch (Throwable t) {
            Log.e(TAG, "XCrashHandler init failed — app continues", t);
        }
        try {
            initOkgo();
        } catch (Throwable t) {
            Log.e(TAG, "OkGo init failed — HTTP POSTs may fail until restart", t);
        }
    }

    public static MyApplication getInstance() {
        return myApplication;
    }

    private void initOkgo() {
        OkHttpClient.Builder builder = new OkHttpClient.Builder();
        builder.readTimeout(OkGo.DEFAULT_MILLISECONDS, TimeUnit.MILLISECONDS);
        builder.writeTimeout(OkGo.DEFAULT_MILLISECONDS, TimeUnit.MILLISECONDS);
        builder.connectTimeout(OkGo.DEFAULT_MILLISECONDS, TimeUnit.MILLISECONDS);
        try {
            HttpsUtils.SSLParams sslParams = HttpsUtils.getSslSocketFactory();
            builder.sslSocketFactory(sslParams.sSLSocketFactory, sslParams.trustManager);
            builder.hostnameVerifier((hostname, session) -> true);
        } catch (Throwable t) {
            Log.w(TAG, "SSL setup failed — using default OkHttp SSL", t);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.put("tenant-id", "1");

        OkGo.getInstance().init(this)
                .setOkHttpClient(builder.build())
                .setCacheMode(CacheMode.NO_CACHE)
                .setCacheTime(CacheEntity.CACHE_NEVER_EXPIRE)
                .setRetryCount(0)
                .addCommonHeaders(headers)
                .addCommonParams(new HttpParams());
    }
}
