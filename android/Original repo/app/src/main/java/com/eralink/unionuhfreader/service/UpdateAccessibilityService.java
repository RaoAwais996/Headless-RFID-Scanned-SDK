package com.eralink.unionuhfreader.service;

import android.accessibilityservice.AccessibilityService;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import com.jiayuan.casher.R;

import java.util.ArrayList;
import java.util.List;

public class UpdateAccessibilityService extends AccessibilityService {
    // 目标安装包名（替换为你的应用包名）
    private static final String TARGET_PACKAGE = "com.jiayuan.casher";
    private static final String CHANNEL_ID = "update_accessibility_channel";
    private static final int NOTIFICATION_ID = 1001;
    // 标记服务是否活跃
    private boolean isServiceActive = false;
    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;
        Log.d("ykj520","onAccessibilityEvent::"+event.getEventType());
        // 只处理安装器的窗口变化事件
       /* if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;*/

        AccessibilityNodeInfo rootNode = getRootInActiveWindow();
        if (rootNode == null) return;

        // 遍历所有节点，寻找安装相关按钮
        findAndClickInstallButton(rootNode);
    }
    /**
     * 查找并点击安装流程中的关键按钮
     */
    private void findAndClickInstallButton(AccessibilityNodeInfo node) {
        if (node == null) return;

        // 递归遍历所有子节点
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo childNode = node.getChild(i);
            if (childNode == null) continue;

            // 匹配关键文字：安装、继续、允许、确定、完成、打开
            List<String> buttonTexts = new ArrayList<>();
            buttonTexts.add("安装");
            buttonTexts.add("一定要更新");
            buttonTexts.add("继续");
            buttonTexts.add("允许");
            buttonTexts.add("确定");
            buttonTexts.add("完成");
            buttonTexts.add("打开");

            String nodeText = childNode.getText() == null ? "" : childNode.getText().toString();
            Log.d("ykj520","nodeText::"+nodeText);
            if (buttonTexts.contains(nodeText) && childNode.isEnabled() && childNode.isClickable()) {
                // 延迟1秒点击，避开部分手机的倒计时
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    // 模拟点击
                    childNode.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                }, 1000);
                return;
            }

            // 递归查找子节点
            findAndClickInstallButton(childNode);
        }
    }
    @Override
    public void onInterrupt() {
        // 服务被中断时的处理
        isServiceActive = false;
    }
    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        // 服务成功连接（开启）时标记为活跃
        isServiceActive = true;
        // 创建通知渠道（Android 8.0+ 必需）
        createNotificationChannel();
        // 启动前台服务，避免被系统杀死
        startForeground(NOTIFICATION_ID, createNotification());
    }
    /**
     * 创建通知渠道
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "应用更新辅助服务", // 通知名称（用户可见）
                    NotificationManager.IMPORTANCE_LOW // 低优先级，不打扰用户
            );
            channel.setDescription("用于辅助完成应用自动更新安装");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
    /**
     * 创建前台服务通知
     */
    private Notification createNotification() {
        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder = new Notification.Builder(this, CHANNEL_ID);
        } else {
            builder = new Notification.Builder(this);
        }

        return builder
                .setContentTitle("应用更新辅助服务")
                .setContentText("服务已开启，可自动完成更新安装")
                .setSmallIcon(R.mipmap.ic_launcher) // 替换为你的应用图标
                .setOngoing(true) // 不可手动关闭
                .setPriority(Notification.PRIORITY_LOW)
                .build();
    }
    /**
     * 检查无障碍服务是否已开启
     */
    public boolean isServiceEnabled() {
        return isServiceActive;
    }
}
