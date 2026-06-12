package com.eralink.unionuhfreader.base;

import android.app.admin.DeviceAdminReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class MyDeviceAdminReceiver  extends DeviceAdminReceiver {
    // 设备管理员被激活时调用
    @Override
    public void onEnabled(Context context, Intent intent) {
        super.onEnabled(context, intent);
        Toast.makeText(context, "设备管理员已激活", Toast.LENGTH_SHORT).show();
    }

    // 设备管理员被取消时调用
    @Override
    public void onDisabled(Context context, Intent intent) {
        super.onDisabled(context, intent);
        Toast.makeText(context, "设备管理员已取消", Toast.LENGTH_SHORT).show();
    }
}
