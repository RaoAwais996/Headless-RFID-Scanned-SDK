package com.eralink.unionuhfreader.util;

import android.media.MediaPlayer;
import android.util.Log;

import com.eralink.unionuhfreader.MyApplication;

public class AudioPlayManager {
    private static final String TAG = "AudioPlayManager";
    // 单例对象
    private static AudioPlayManager instance;
    private MediaPlayer mediaPlayer;

    // 私有构造（单例）
    private AudioPlayManager() {}

    /**
     * 获取全局单例
     */
    public static synchronized AudioPlayManager getInstance() {
        if (instance == null) {
            instance = new AudioPlayManager();
        }
        return instance;
    }

    /**
     * 播放 raw 文件夹下的提示音
     * @param rawResId R.raw.xxx 音频资源ID
     */
    public void playSound(int rawResId) {
        try {
            // 先停止并释放上一个音频
            stopSound();

            // 创建MediaPlayer
            mediaPlayer = MediaPlayer.create(MyApplication.getInstance(), rawResId);
            mediaPlayer.setVolume(1.0f, 1.0f); // 音量最大
            mediaPlayer.setLooping(false); // 不循环

            // 播放完成自动释放
            mediaPlayer.setOnCompletionListener(mp -> {
                stopSound();
                Log.d(TAG, "播放完成，已释放");
            });

            // 播放出错处理
            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                stopSound();
                return true;
            });

            mediaPlayer.start();
            Log.d(TAG, "开始播放提示音");

        } catch (Exception e) {
            e.printStackTrace();
            stopSound();
        }
    }

    /**
     * 停止并释放音频
     */
    public void stopSound() {
        try {
            if (mediaPlayer != null) {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
                mediaPlayer = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 退出APP/销毁时调用
     */
    public void release() {
        stopSound();
        instance = null;
    }
}
