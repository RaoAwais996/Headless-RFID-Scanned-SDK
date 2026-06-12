package com.eralink.unionuhfreader.util;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.Toast;

import com.eralink.unionuhfreader.MainActivity;
import com.eralink.unionuhfreader.MyApplication;

public class ToastUtil {
    private static Toast sToast;

    /**
     * 显示短时长 Toast
     * @param msg 提示文本
     */
    public static void showShort(String msg) {
        showToast(msg, Toast.LENGTH_SHORT);
    }

    /**
     * 显示长时长 Toast
     * @param msg 提示文本
     */
    public static void showLong(String msg) {
        showToast(msg, Toast.LENGTH_LONG);
    }

    private static void showToast(String msg, int duration) {
        // 必须在主线程执行
        if (Looper.myLooper() != Looper.getMainLooper()) {
            Looper.prepare();
            showToastInternal(msg, duration);
            Looper.loop();
            return;
        }
        showToastInternal(msg, duration);
    }

    private static void showToastInternal(String msg, int duration) {
        // 获取 Application 上下文（避免使用 Activity 上下文）
        Context appContext = MyApplication.getInstance();
        if (sToast != null) {
            sToast.cancel(); // 取消之前的 Toast，避免叠加
        }
        // 核心：使用 Application 上下文创建 Toast
        sToast = Toast.makeText(appContext, msg, duration);
        sToast.setGravity(Gravity.CENTER,0,0);
        if (Looper.myLooper() == Looper.getMainLooper()) {
            sToast.show();
        } else {
            // 切换到主线程
            new android.os.Handler(Looper.getMainLooper()).post(() -> {
                sToast.show();
            });
        }

    }

    public static void showShortToast(String msg) {
        showToastInternal(msg, Toast.LENGTH_SHORT);
    }

    public static void showLongToast(String msg) {
      showLong(msg);
    }

    public static void showToast(String msg) {
        showShortToast(msg); //默认showShortToast
    }

}
