package com.eralink.unionuhfreader.ui;


import static org.greenrobot.eventbus.ThreadMode.MAIN;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import android.os.IBinder;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;


import androidx.annotation.Nullable;


import com.alibaba.fastjson.JSON;
import com.brightek.thermallibrary.PrinterManager.WHPrinterManager;
import com.eralink.unionuhfreader.MyApplication;
import com.eralink.unionuhfreader.base.BaseActivity;
import com.eralink.unionuhfreader.base.MyDeviceAdminReceiver;
import com.eralink.unionuhfreader.bean.Auth;
import com.eralink.unionuhfreader.bean.CashierDO;
import com.eralink.unionuhfreader.bean.MessageEvent;
import com.eralink.unionuhfreader.http.Api;
import com.eralink.unionuhfreader.http.JsonCallBack;
import com.eralink.unionuhfreader.http.Result;
import com.eralink.unionuhfreader.mqtt.MqttMsg;
import com.eralink.unionuhfreader.mqtt.MqttService;
import com.eralink.unionuhfreader.service.UpdateAccessibilityService;
import com.eralink.unionuhfreader.util.AccessibilityUtils;
import com.eralink.unionuhfreader.util.ApkUils;
import com.eralink.unionuhfreader.util.Canstant;
import com.eralink.unionuhfreader.util.SharedPreferencesUtil;
import com.eralink.unionuhfreader.util.ToastUtil;

import com.jiayuan.casher.R;
import com.lzy.okgo.model.Response;
import com.yanzhenjie.permission.AndPermission;
import com.yanzhenjie.permission.Permission;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class LoginActivity extends BaseActivity {
    Button btnLogin;
    EditText etaccount, etpassword;
    TextView title, tx_sn,tx_storename;
    RadioGroup rg_model;
    RadioButton rdb_manu, rdb_auto;
    int casherModel = 0;//收银模式
    private Button btn_settings;
    String ip="",port="";
    private int  tcpIsopen;
    private TextView tx_accesslibity;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        tcpIsopen=(int ) SharedPreferencesUtil.getData(this, Canstant.TCP_KEY,0);
        if (tcpIsopen==1){
            ip= (String ) SharedPreferencesUtil.getData(this,MyApplication.tcp_ip_key,"");
            port= (String ) SharedPreferencesUtil.getData(this,MyApplication.tcp_port_key,"8888");
            if (!ip.equals("")&&!port.equals("")) {
                MyApplication.getInstance().connectNetty(ip, Integer.valueOf(port));
            }
        }
        tx_accesslibity=findViewById(R.id.tx_accesslibity);
       /*if (MyApplication.getInstance().checkAccessibility()){
           tx_accesslibity.setText("已开启无障碍");
       }else{
           tx_accesslibity.setText("无障碍设置未开启");
       }*/
      startMqttService();

        checkPerssion();
        initview();
        EventBus.getDefault().register(this);
        //TtsManager.getInstance().speak("欢迎光临AI纯视觉无人超市，拿了就走，离店自动结算，祝您购物愉快");

    }
    public UsbManager usbManager;
    /**
     * 初始化打印机
     */
    private void initprinter() {
      String productid= (String) SharedPreferencesUtil.getData(this,"productId", "");
        if (usbManager == null) {
            usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);
        }
      if (productid!=null&&!productid.equals("")){
          HashMap<String, UsbDevice> deviceHashMap = usbManager.getDeviceList();
          for (UsbDevice device : deviceHashMap.values()) {
             String   deviceid=  device.getProductId()+"";
              if (productid.equals(deviceid)){
                  try {
                      if(WHPrinterManager.getInstance().WHOpenPort(getApplicationContext(),device)) {
                          ToastUtil.showLongToast(getString(R.string.connect_print_success));
                      }else{
                          ToastUtil.showLongToast(getString(R.string.print_connect_err));
                      }
                  }catch (Exception e){
                      e.printStackTrace();
                  }
                  break;
              }
          }
      }
    }

    public void  startMqttService(){
        // 启动并绑定MQTT服务
        Intent serviceIntent = new Intent(this, MqttService.class);
        bindService(serviceIntent, serviceConnection, Context.BIND_AUTO_CREATE); // 绑定服务
        // startService(serviceIntent); // 启动服务
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Android 8.0+ 必须用 startForegroundService
            startForegroundService(serviceIntent);
        } else {
            // 低版本用普通 startService
            startService(serviceIntent);
        }

    }
    MqttService mqttService;
    // Service连接回调
    private final android.content.ServiceConnection serviceConnection = new android.content.ServiceConnection() {
        @Override
        public void onServiceConnected(android.content.ComponentName className, IBinder service) {
            MqttService.LocalBinder binder = (MqttService.LocalBinder) service;
            mqttService = binder.getService();
            mqttService.initMqttClient(MyApplication.getSn()+"_casherapp");
            Log.d("ykj520", "MQTT服务已绑定");
        }

        @Override
        public void onServiceDisconnected(android.content.ComponentName arg0) {

        }
    };
    private void checkPerssion() {
        AndPermission.with(this)
                .permission(Permission.Group.STORAGE, Permission.Group.CAMERA, Permission.Group.PHONE)
                // 准备方法，和 okhttp 的拦截器一样，在请求权限之前先运行改方法，已经拥有权限不会触发该方法
                .rationale((context, permissions, executor) -> {
                    // 此处可以选择显示提示弹窗
                    executor.execute();
                })
                // 用户给权限了
                .onGranted(permissions -> ToastUtil.showToast("授权成功"))
                // 用户拒绝权限，包括不再显示权限弹窗也在此列
                .onDenied(permissions -> {
                    // 判断用户是不是不再显示权限弹窗了，若不再显示的话进入权限设置页
                    if (AndPermission.hasAlwaysDeniedPermission(LoginActivity.this, permissions)) {
                        // 打开权限设置页
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                ToastUtil.showToast("请授予应用权限");
                            }
                        });

                        return;
                    }
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            ToastUtil.showToast("用户拒绝权限");
                        }
                    });

                    finish();
                })
                .start();
    }
    private void getdeviceinfo(int i) {
        Api.getCachier(new JsonCallBack<Result<CashierDO>>() {
            @Override
            public void onSuccess(Response<Result<CashierDO>> response) {
                Result<CashierDO> result = response.body();
                if (result.isSucess() && result.getData() != null) {
                    MyApplication.cashierDO = result.getData();
                    if (MyApplication.cashierDO!=null&&mqttService!=null){
                        mqttService.subscribe("casher/" + MyApplication.cashierDO.getStoreId() + "/#");
                    }
                    title.setText(MyApplication.cashierDO.getName());
                    if (tx_storename!=null&&MyApplication.cashierDO!=null&&MyApplication.cashierDO.getStoreName()!=null){
                        tx_storename.setText(MyApplication.cashierDO.getStoreName());
                    }
                    try {
                        casherModel=Integer.valueOf(MyApplication.cashierDO.getCashType());
                        if (casherModel==1){
                            if (rdb_auto!=null)
                            rdb_auto.setChecked(true);
                            if (rdb_manu!=null)
                            rdb_manu.setChecked(false);
                        }else{
                            if (rdb_auto!=null){
                                rdb_auto.setChecked(false);
                            }
                            if (rdb_manu!=null) {
                                rdb_manu.setChecked(true);
                            }
                        }
                    }catch (Exception e){
                        e.printStackTrace();
                    }

                    if (i == 1) {
                        if (casherModel == 1) {
                            //自助收银
                            startActivity(new Intent(LoginActivity.this, WelcomeActivity.class));
                        } else {
                            //人工收银
                            startActivity(new Intent(LoginActivity.this, ManualCasherActivity.class));
                        }
                        finish();
                    }
                } else {
                    title.setText(getString(R.string.cashiername));
                    showToast(result.getMsg());
                }
            }
        });
    }

    private void initview() {
        btnLogin = findViewById(R.id.btn_login);
        etaccount = findViewById(R.id.et_account);
        etpassword = findViewById(R.id.et_password);
        title = findViewById(R.id.title);
        tx_sn = findViewById(R.id.tx_sn);
        tx_sn.setText("序列号：" + MyApplication.getSn());
        rg_model = findViewById(R.id.rg_model);
        rdb_manu = findViewById(R.id.rdb_manu);
        rdb_auto = findViewById(R.id.rdb_auto);
        btn_settings=findViewById(R.id.btn_settings);
        tx_storename=findViewById(R.id.tx_storename);
        String username= (String) SharedPreferencesUtil.getData(LoginActivity.this,"username","");
        String password= (String) SharedPreferencesUtil.getData(LoginActivity.this,"password","");
        etaccount.setText(username);
        etpassword.setText(password);
       // getdeviceinfo(0);
        ApkUils apkUils=new ApkUils(this);
        apkUils.checkAPP();
        btn_settings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(LoginActivity.this,SettingActivity.class));
            }
        });
        rg_model.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                switch (i) {
                    case 1:
                        casherModel = 0;
                        break;
                    case 2:
                        casherModel = 1;
                        break;
                    case R.id.rdb_manu:
                        casherModel = 0;
                        break;
                    case R.id.rdb_auto:
                        casherModel = 1;
                        break;
                }

            }
        });
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (etaccount.getText().toString().equals("")) {
                    showToast(getString(R.string.account_not_null));
                    return;
                }
                if (etpassword.getText().toString().equals("")) {
                    showToast(getString(R.string.password_not_null));
                    return;
                }
                gotologin(etaccount.getText().toString(), etpassword.getText().toString());
            }
        });
        String updateapp= (String) SharedPreferencesUtil.getData(this,"updateapp","");
        if (updateapp!=null&&updateapp.equals("1")){
            SharedPreferencesUtil.saveData(this,"updateapp","0");
            if (etaccount.getText().toString().equals("")) {
                return;
            }
            if (etpassword.getText().toString().equals("")) {
                return;
            }
            gotologin(etaccount.getText().toString(), etpassword.getText().toString());
        }
    }

    private void gotologin(String username, String password) {
        Api.Login(username, password, new JsonCallBack<Result<Auth>>() {
            @Override
            public void onSuccess(Response<Result<Auth>> response) {
                Result<Auth> body = response.body();
                if (body.isSucess()) {
                    SharedPreferencesUtil.saveData(LoginActivity.this,"username",username);
                    SharedPreferencesUtil.saveData(LoginActivity.this,"password",password);
                    MyApplication.auth = body.getData();
                    if (MyApplication.cashierDO == null) {
                        getdeviceinfo(1);
                    } else {
                        MyApplication.getInstance().frpStart();
                        if (casherModel == 1) {
                            //自助收银
                            startActivity(new Intent(LoginActivity.this, WelcomeActivity.class));
                        } else {
                            //人工收银
                            startActivity(new Intent(LoginActivity.this, ManualCasherActivity.class));
                        }
                        finish();
                    }
                } else {
                    showToast(body.getMsg());
                }

            }

            @Override
            public void onError(Response<Result<Auth>> response) {
                showToast("网络故障，请检查网络" + response.getException().getMessage());
            }
        });
    }

    ArrayList<String> data;
    private List<UsbDevice> usbDeviceList = new ArrayList<>();
    private UsbDevice initUsbData(int productid) {
        if (usbManager == null) {
            usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);
        }
        data = new ArrayList<>();
        usbDeviceList.clear();
        HashMap<String, UsbDevice> deviceHashMap = usbManager.getDeviceList();
        UsbDevice usbDevice=null;
        for (UsbDevice device : deviceHashMap.values()) {
           if (device.getProductId()==productid){
               usbDevice=device;
           }
        }
     return usbDevice;
    }
    public String devicesString(UsbDevice device) {
        String string = "";
        if (device != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {

                string = "Name=" + device.getProductName() +"\nVendorId="
                        + device.getVendorId() + ";ProductId=" + device.getProductId();

            }else{
                string = "Name=" + device.getDeviceName() +"\nVendorId="
                        + device.getVendorId() + ";ProductId=" + device.getProductId();
            }

        }
        return string;
    }

    @Override
    protected void onResume() {
        super.onResume();
        getdeviceinfo(0);
       // requestActivateDeviceAdmin();
        int  data=(int ) SharedPreferencesUtil.getData(this, Canstant.TCP_KEY,0);
        String  tcpip= (String ) SharedPreferencesUtil.getData(this,MyApplication.tcp_ip_key,"");
        String  tcpport= (String ) SharedPreferencesUtil.getData(this,MyApplication.tcp_port_key,"8888");
        if ((data!=tcpIsopen||!ip.equals(tcpip)||!port.equals(tcpport))&&data==1){
            MyApplication.getInstance().connectNetty(tcpip,Integer.valueOf(tcpport));
        }
        linkprint();
    }

    /**
     * 连接打印机
     */
    private void linkprint() {
        try {
            int print= (int) SharedPreferencesUtil.getData(this,"productId",-1);
            if (print>=0){
                UsbDevice  usbDevice=initUsbData(print);
                if(usbDevice!=null&&WHPrinterManager.getInstance().WHOpenPort(getApplicationContext(),usbDevice)) {
                    ToastUtil.showLongToast("小票机已连接");
                }else{
                    ToastUtil.showLongToast("小票机连接失败");
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }


    // 获取设备管理员服务
    private DevicePolicyManager getDpm() {
        return (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
    }

    // 获取设备管理员组件（与清单文件中注册的接收器对应）
    private ComponentName getAdminComponent() {
        return new ComponentName(this, MyDeviceAdminReceiver.class);
    }

    // 检查是否已激活设备管理员
    private boolean isDeviceAdminActive() {
        DevicePolicyManager dpm = getDpm();
        return dpm != null && dpm.isAdminActive(getAdminComponent());
    }

    // 跳转到授权界面
    private void requestActivateDeviceAdmin() {
        if (isDeviceAdminActive()) {
            //Toast.makeText(this, "已激活设备管理员", Toast.LENGTH_SHORT).show();
            return;
        }

        // 启动系统授权界面
        Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
        intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, getAdminComponent());
        // 可选：添加授权说明
        intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "需要激活设备管理员以获得高级功能");
        startActivityForResult(intent, 100); // 100 为请求码
    }
    // 处理授权结果
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100) {
            if (resultCode == RESULT_OK) {
                Toast.makeText(this, "设备管理员激活成功", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "设备管理员激活失败", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
    }

    @Subscribe(threadMode = MAIN)
    public void  submsg(MessageEvent mqttMsg){
        if (mqttMsg.getType()==4){
            ApkUils apkUils=new ApkUils(this);
            apkUils.checkAPP(1);
        }
    }

}
