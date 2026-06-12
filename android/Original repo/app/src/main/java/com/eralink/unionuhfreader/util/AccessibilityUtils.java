package com.eralink.unionuhfreader.util;

import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.widget.Toast;

public class AccessibilityUtils {
    /**
     * 检查无障碍服务是否开启
     */
    public static boolean isAccessibilityServiceEnabled(Context context, Class<?> serviceClass) {
        String serviceName = context.getPackageName() + "/" + serviceClass.getName();
        String enabledServices = Settings.Secure.getString(
                context.getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        );

        return enabledServices != null && enabledServices.contains(serviceName);
    }
    /**
     * 跳转到无障碍服务设置页面
     */
    public static void goToAccessibilitySettings(Context context) {
        //Toast.makeText(context, "需要开启无障碍服务以实现自动安装", Toast.LENGTH_LONG).show();
        Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }
}
