package com.eralink.unionuhfreader.base;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.util.Log;

public class InstallResultReceiver  extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        int status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
        if (status == PackageInstaller.STATUS_SUCCESS) {
            Log.d("InstallResult", "安装成功");
        } else {
            String message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);
            Log.e("InstallResult", "安装失败：" + message);
        }
        String action = intent.getAction();
        if (action == null) return;
        // 获取安装/更新的应用包名
        Uri data = intent.getData();
        if (data == null) return;
        String packageName = data.getSchemeSpecificPart();

        // 替换为你的 APP 包名
        String targetPackage = "com.jiayuan.casher";

        // 判断是否为目标应用的安装或更新事件
        if (targetPackage.equals(packageName)) {
            // 过滤掉卸载事件
            if (Intent.ACTION_PACKAGE_REMOVED.equals(action)) {
                // 应用被卸载，可做清理操作
                return;
            }

            // 安装/更新完成，启动主 Activity
            startApp(context, targetPackage);
        }
    }

    // 启动 APP
    private void startApp(Context context, String packageName) {
        try {
            // 获取目标应用的启动意图
            PackageManager pm = context.getPackageManager();
            Intent launchIntent = pm.getLaunchIntentForPackage(packageName);
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); // 非 Activity 环境需添加此标志
                context.startActivity(launchIntent);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
