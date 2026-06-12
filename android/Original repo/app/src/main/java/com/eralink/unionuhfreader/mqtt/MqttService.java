package com.eralink.unionuhfreader.mqtt;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.net.wifi.WifiManager;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.PowerManager;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.alibaba.fastjson.JSON;
import com.eralink.unionuhfreader.MyApplication;
import com.eralink.unionuhfreader.bean.MessageEvent;
import com.eralink.unionuhfreader.util.SharedPreferencesUtil;
import com.jiayuan.casher.R;


import org.eclipse.paho.android.service.MqttAndroidClient;
import org.eclipse.paho.client.mqttv3.IMqttActionListener;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.IMqttToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class MqttService extends Service {
    private NotificationManager notificationManager;
    private static final String TAG = "MqttService";
    private static int NOTIFICATION_ID = 1002;
    private static final String CHANNEL_ID = "MQTT_SERVICE_CHANNEL";
    private static final String CHANNEL_ID_SERVICE = "MQTT_SERVICE_CHANNEL";
    private static final int NOTIFICATION_ID_SERVICE = 1001;
    private MqttAndroidClient mqttClient;
    private MqttConnectOptions mqttOptions;
    // 用于Activity和Service通信的Binder
    private final IBinder mBinder = new LocalBinder();
    // 断线重连标记
    private boolean isReconnecting = false;

    // Binder内部类，供Activity绑定服务
    public class LocalBinder extends Binder {
        public MqttService getService() {
            return MqttService.this;
        }
    }

    private PowerManager.WakeLock wakeLock;

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        // 绑定服务时返回Binder
        return mBinder;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        // 初始化通知管理器
        notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        // 创建消息通知渠道（Android 8.0+必须）
        createMessageNotificationChannel();
        // 初始化MQTT客户端
        //initMqttClient();
        // 启动前台服务（Android 8.0+必须）
        startForegroundService();
        //CPU不休眠
        acquireWakeLock();
        //wifi不断开
        holdWifiLock();
        keepAppActive();
        EventBus.getDefault().register(this);
    }
   @Subscribe
   public  void  msg(MessageEvent event){

   }
    private WifiManager.WifiLock wifiLock;

    // WiFi 保持不断（息屏断网的元凶）
    private void holdWifiLock() {
        WifiManager wm = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        wifiLock = wm.createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "mqtt:wifi");
        if (!wifiLock.isHeld()) {
            wifiLock.acquire();
        }
    }

    private void acquireWakeLock() {
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        // 参数1：唤醒锁类型；参数2：唤醒锁标识（便于调试）
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MQTT:WakeLock");
        // 永久持有（直到主动释放），第三个参数为 true 表示超时后自动释放（不推荐）
        wakeLock.acquire();
    }

    /**
     * 创建MQTT消息通知渠道（Android 8.0+）
     */
    private void createMessageNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // 服务保活的通知渠道（低优先级）
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID_SERVICE,
                    "佳远助手",
                    NotificationManager.IMPORTANCE_HIGH
            );
            notificationManager.createNotificationChannel(serviceChannel);

            // 消息通知渠道（高优先级，会弹出）
            NotificationChannel messageChannel = new NotificationChannel(
                    MqttConstants.CHANNEL_ID_MQTT_MESSAGE,
                    MqttConstants.CHANNEL_NAME_MQTT_MESSAGE,
                    NotificationManager.IMPORTANCE_HIGH // 高优先级，弹窗提示
            );
            // 允许震动、声音、灯光
            messageChannel.enableVibration(true);
            messageChannel.setVibrationPattern(new long[]{0, 500});
            messageChannel.enableLights(true);
            notificationManager.createNotificationChannel(messageChannel);
        }
    }

    /**
     * 初始化MQTT客户端和连接配置
     */
    public void initMqttClient(String clientId) {
        // 创建MQTT客户端
        mqttClient = new MqttAndroidClient(this, MqttConstants.MQTT_BROKER_URL, clientId);

        // 配置连接参数
        mqttOptions = new MqttConnectOptions();
        mqttOptions.setCleanSession(false); // 清空会话
        mqttOptions.setConnectionTimeout(10); // 连接超时（秒）
        mqttOptions.setKeepAliveInterval(20); // 心跳间隔（秒）
        mqttOptions.setAutomaticReconnect(true);
        // 如果需要认证，设置用户名密码
        mqttOptions.setUserName(MqttConstants.username);
        mqttOptions.setPassword(MqttConstants.password.toCharArray());
        try {
            // String message = "{\"terminal_uid\":\"" + clientId + "\"}";
            // mqttOptions.setWill(Hawk.get("usernamekey")+"_app_notify", message.getBytes(), MqttConstants.QOS, false);
        } catch (Exception e) {
            Log.i(TAG, "Exception Occured", e);
        }
        // 设置MQTT回调
        mqttClient.setCallback(new MqttCallback() {

            @Override
            public void connectionLost(Throwable cause) {
                Log.d(TAG, "MQTT连接断开: " + cause.getMessage());
                // 断线重连（避免无限重连，添加标记）
                if (!isReconnecting) {
                    isReconnecting = true;
                    reconnect();
                }
            }

            @Override
            public void messageArrived(String topic, MqttMessage message) throws Exception {
                String msgContent = new String(message.getPayload());
                Log.d(TAG, "收到MQTT消息 - 主题: " + topic + ", 内容: " + msgContent);

                // 通过广播将消息发送给Activity
                /*Intent intent = new Intent(MqttConstants.ACTION_MQTT_MESSAGE);
                intent.putExtra(MqttConstants.EXTRA_TOPIC, topic);
                intent.putExtra(MqttConstants.EXTRA_MESSAGE, msgContent);
                sendBroadcast(intent);*/

                // 2. 弹出通知
                showMqttMessageNotification(topic, msgContent);
            }

            @Override
            public void deliveryComplete(IMqttDeliveryToken token) {
                Log.d(TAG, "消息发布成功");
            }
        });

        connect();
    }

    /**
     * 显示MQTT消息通知
     *
     * @param topic   消息主题
     * @param content 消息内容
     */
    private void showMqttMessageNotification(String topic, String content) {
        // 创建通知点击后的跳转Intent（可跳转到你的主Activity）
     /*   Intent clickIntent = new Intent(this, MainActivity.class);
        clickIntent.setAction(MqttConstants.ACTION_NOTIFICATION_CLICK);
        clickIntent.putExtra(MqttConstants.EXTRA_TOPIC, topic);
        clickIntent.putExtra(MqttConstants.EXTRA_MESSAGE, content);
        clickIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        // 创建PendingIntent（兼容Android 12+）
        int pendingIntentFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            pendingIntentFlags |= PendingIntent.FLAG_MUTABLE; // Android 12+需要添加此标记
        }
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                clickIntent,
                pendingIntentFlags
        );*/
        MqttMsg mqttMsg = null;
        try {
            mqttMsg = JSON.parseObject(content, MqttMsg.class);
            MessageEvent event=new MessageEvent();
            if (mqttMsg.getAction().equals("updateApp")){
                event.setType(4);
                SharedPreferencesUtil.saveData(this,"updateapp","1");
                EventBus.getDefault().post(event);
            }else if (mqttMsg.getAction().equals("order_success")){
                //单号
                event.setData(mqttMsg.getContent());
                //订单
                event.setType(200);
                EventBus.getDefault().post(event);
            }else if (mqttMsg.getAction().equals("closePay")){
                //单号
                event.setData(mqttMsg.getContent());
                //订单
                event.setType(300);
                EventBus.getDefault().post(event);
            }

        } catch (Exception e) {

        }
    }

    /**
     * 启动前台服务（保活）
     */
    private void startForegroundService() {
        // 创建通知渠道（Android 8.0+）
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "佳远助手",
                    NotificationManager.IMPORTANCE_HIGH // 低优先级，不弹出
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }

        // 构建通知
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("佳远助手")
                .setContentText("后台运行中")
                .setOngoing(true)
                .setSmallIcon(R.mipmap.ic_launcher) // 替换为你的图标
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build();

        // 启动前台服务
        startForeground(MqttConstants.NOTIFICATION_ID_MESSAGE, notification);
    }

    /**
     * 连接MQTT服务器
     */
    public void connect() {
        if (mqttClient != null && !mqttClient.isConnected()) {
            try {
                mqttClient.connect(mqttOptions, null, new IMqttActionListener() {
                    @Override
                    public void onSuccess(IMqttToken asyncActionToken) {
                        Log.d(TAG, "MQTT连接成功");
                        isReconnecting = false;
                        // 连接成功后订阅默认主题
                        if ( MyApplication.cashierDO!=null){
                            subscribe("casher/" + MyApplication.cashierDO.getStoreId() + "/#");
                        }
                        subscribe("casher/updateApp/#");
                    }

                    @Override
                    public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
                        exception.printStackTrace();
                        Log.e(TAG, "MQTT连接失败: " + exception.getMessage());
                        // 连接失败后重试
                        reconnect();
                    }
                });
            } catch (MqttException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 断线重连（延迟3秒重试）
     */
    private void reconnect() {
        new Thread(() -> {
            try {
                Thread.sleep(3000); // 延迟3秒重连
                if (!mqttClient.isConnected()) {
                    connect();
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
                isReconnecting = false;
            }
        }).start();
    }

    /**
     * 订阅主题
     *
     * @param topic 要订阅的主题
     */
    public void subscribe(String topic) {
        if (mqttClient != null && mqttClient.isConnected()) {
            try {
                mqttClient.subscribe(topic, MqttConstants.QOS, null, new IMqttActionListener() {
                    @Override
                    public void onSuccess(IMqttToken asyncActionToken) {
                        Log.d(TAG, "订阅主题成功: " + topic);
                    }

                    @Override
                    public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
                        Log.e(TAG, "订阅主题失败: " + exception.getMessage());
                    }
                });
            } catch (MqttException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 发布消息
     *
     * @param topic   发布的主题
     * @param content 消息内容
     */
    public void publish(String topic, String content) {
        if (mqttClient != null && mqttClient.isConnected()) {
            try {
                MqttMessage message = new MqttMessage(content.getBytes());
                message.setQos(MqttConstants.QOS);
                message.setRetained(false);

                mqttClient.publish(topic, message, null, new IMqttActionListener() {
                    @Override
                    public void onSuccess(IMqttToken asyncActionToken) {
                        Log.d(TAG, "发布消息成功: " + content);
                    }

                    @Override
                    public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
                        Log.e(TAG, "发布消息失败: " + exception.getMessage());
                    }
                });
            } catch (MqttException e) {
                e.printStackTrace();
            }
        } else {
            Log.w(TAG, "MQTT未连接，无法发布消息");
        }
    }

    /**
     * 断开MQTT连接
     */
    public void disconnect() {
        if (mqttClient != null && mqttClient.isConnected()) {
            try {
                mqttClient.disconnect(null, new IMqttActionListener() {
                    @Override
                    public void onSuccess(IMqttToken asyncActionToken) {
                        Log.d(TAG, "MQTT断开连接成功");
                    }

                    @Override
                    public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
                        Log.e(TAG, "MQTT断开连接失败");
                    }
                });
            } catch (MqttException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // 启动服务时立即连接MQTT
        connect();
        // START_STICKY：服务被杀死后会尝试重启
        return START_STICKY;
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.i("ykj520", "服务器死掉了");
        // 释放唤醒锁（避免内存泄漏）
        if (wakeLock != null && wakeLock.isHeld()) {
            wakeLock.release();
            wakeLock = null;
        }
        if (wifiLock != null && wifiLock.isHeld()) wifiLock.release();
        // 销毁服务时断开MQTT连接
        disconnect();
        // 停止前台服务
        stopForeground(true);
        Log.d(TAG, "MQTT服务已销毁");
        // 守护服务被杀死，立即重启自己
        Intent restartIntent = new Intent(this, MqttService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(restartIntent);
        } else {
            startService(restartIntent);
        }
        initMqttClient(System.currentTimeMillis() + "_app");
        EventBus.getDefault().unregister(this);
    }

    Handler activeHandler;
    Runnable activeRunnable;

    /**
     * 关键：模拟应用活跃，阻止系统标记为非活跃
     */
    private void keepAppActive() {
        activeHandler = new Handler();
        activeRunnable = new Runnable() {
            @Override
            public void run() {
                // 1. 刷新进程优先级，告诉系统应用还在活跃
                Process.setThreadPriority(Process.THREAD_PRIORITY_FOREGROUND);
                // 2. 模拟轻量级操作，避免被判定为空闲
                SystemClock.sleep(100);
                // 3. 重置WakeLock（防止被系统释放）
                if (wakeLock != null && !wakeLock.isHeld()) {
                    wakeLock.acquire();
                }
                // 4. 每20秒执行一次，持续保持活跃
                activeHandler.postDelayed(this, 20000);
            }
        };
        activeHandler.post(activeRunnable);
    }
}
