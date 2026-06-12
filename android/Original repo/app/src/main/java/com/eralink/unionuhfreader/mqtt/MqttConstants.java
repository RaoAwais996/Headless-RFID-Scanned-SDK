package com.eralink.unionuhfreader.mqtt;

import com.eralink.unionuhfreader.MyApplication;

public class MqttConstants {
    // MQTT服务器地址（替换为你的实际地址）
    public static final String MQTT_BROKER_URL = "tcp://1.94.106.79:1883";
    // 客户端ID（建议用设备唯一标识）
    public static final String CLIENT_ID = "casher_" + MyApplication.getSn();
    // 默认订阅主题
    public static final String DEFAULT_SUB_TOPIC = "android/mqtt/test";
    // QoS级别
    public static final int QOS = 1;

    // 广播Action：接收MQTT消息
    public static final String ACTION_MQTT_MESSAGE = "com.example.mqtt.ACTION_MQTT_MESSAGE";
    // 广播Extra：消息主题
    public static final String EXTRA_TOPIC = "topic";
    // 广播Extra：消息内容
    public static final String EXTRA_MESSAGE = "message";

    public static final String username="admin";
    public static final String password="ykj3621992";

    // 通知相关常量
    public static final String CHANNEL_ID_MQTT_MESSAGE = "MQTT_MESSAGE_CHANNEL"; // 消息通知渠道ID
    public static final String CHANNEL_NAME_MQTT_MESSAGE = "MQTT消息通知"; // 消息通知渠道名称
    public static final int NOTIFICATION_ID_MESSAGE = 1001; // 消息通知ID
    // 通知点击跳转的Action（用于Intent）
    public static final String ACTION_NOTIFICATION_CLICK = "com.example.mqtt.ACTION_NOTIFICATION_CLICK";
}
