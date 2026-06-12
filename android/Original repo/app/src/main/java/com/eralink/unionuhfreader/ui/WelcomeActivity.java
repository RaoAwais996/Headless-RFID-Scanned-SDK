package com.eralink.unionuhfreader.ui;

import static org.greenrobot.eventbus.ThreadMode.MAIN;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.eralink.unionuhfreader.bean.MessageEvent;
import com.eralink.unionuhfreader.util.ApkUils;
import com.jiayuan.casher.R;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;


public class WelcomeActivity extends AppCompatActivity {
    Button btnJs,btn_checkupdate,btn_exit;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);
        btnJs=findViewById(R.id.btn_gotojs);
        btn_checkupdate=findViewById(R.id.btn_checkupdate);
        PackageManager manager =getPackageManager();
        PackageInfo info = null;
        try {
            info = manager.getPackageInfo(getPackageName(), 0);
            String localVersionName = info.versionName; // 版本名
            btn_checkupdate.setText(getString(R.string.checkupdate)+"("+localVersionName+")");
        } catch (PackageManager.NameNotFoundException e) {
         e.printStackTrace();
        }
        btn_exit=findViewById(R.id.btn_exit);
        btn_exit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(WelcomeActivity.this,LoginActivity.class));
                finish();
            }
        });
        btnJs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(WelcomeActivity.this, ReadActivity.class));
               // finish();
            }
        });
        btn_checkupdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ApkUils apkUils=new ApkUils(WelcomeActivity.this);
                apkUils.checkAPP();
            }
        });
        EventBus.getDefault().register(this);
    }
    @Subscribe(threadMode = MAIN)
    public void  submsg(MessageEvent mqttMsg){
        if (mqttMsg.getType()==4){
            ApkUils apkUils=new ApkUils(this);
            apkUils.checkAPP(1);
        }
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
    }
}
