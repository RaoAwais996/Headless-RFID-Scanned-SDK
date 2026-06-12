package com.eralink.unionuhfreader.ui;

import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;

import androidx.annotation.Nullable;

import com.alibaba.fastjson.JSON;
import com.brightek.thermallibrary.PrinterManager.WHPrinterManager;
import com.eralink.unionuhfreader.MyApplication;

import com.eralink.unionuhfreader.base.BaseActivity;
import com.eralink.unionuhfreader.util.Canstant;
import com.eralink.unionuhfreader.util.SharedPreferencesUtil;
import com.eralink.unionuhfreader.util.ToastUtil;
import com.jiayuan.casher.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class SettingActivity extends BaseActivity {
    private RadioGroup rdg_rfid,rdg_onecard,rdg_tcp;
    private RadioButton rdb_open,rdb_close,onecard_open,onecard_close,tcp_open,tcp_close;
    private Button btn_sure,btn_close,btn_closeprint;
    private EditText onecard_ip,onecard_port,ed_service_url,ed_serport,tcp_ip,tcp_port,exittime;
    /*sub设备*/
    private Spinner sp_usb;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting);
        rdg_rfid=findViewById(R.id.rdg_rfid);
        rdb_open=findViewById(R.id.rdb_open);
        rdb_close=findViewById(R.id.rdb_close);
        ed_service_url=findViewById(R.id.ed_service_url);
        ed_serport=findViewById(R.id.ed_serport);
        sp_usb=findViewById(R.id.sp_usb);
        rdg_tcp=findViewById(R.id.rdg_tcp);
        tcp_ip=findViewById(R.id.tcp_ip);
        tcp_port=findViewById(R.id.tcp_port);
        tcp_open=findViewById(R.id.tcp_open);
        tcp_close=findViewById(R.id.tcp_close);
        exittime=findViewById(R.id.exittime);
        btn_closeprint=findViewById(R.id.btn_closeprint);
        sp_usb.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                Log.i("ykj520",i+"----"+l);
                if (i==0){
                    return;
                }
                if(WHPrinterManager.getInstance().WHOpenPort(getApplicationContext(),usbDeviceList.get(i-1))) {
                    ToastUtil.showLongToast(getString(R.string.connect_print_success));
                    SharedPreferencesUtil.saveData(SettingActivity.this,"productId", usbDeviceList.get(i-1).getProductId());
                    btn_closeprint.setVisibility(View.VISIBLE);
                }else{
                    ToastUtil.showLongToast(getString(R.string.print_connect_err));
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        btn_closeprint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SharedPreferencesUtil.saveData(SettingActivity.this,"productId", -1);
                sp_usb.setSelection(0);
                btn_closeprint.setVisibility(View.GONE);
            }
        });
        //服务器地址
        String service_url= (String) SharedPreferencesUtil.getData(this,MyApplication.service_url,"https://saasapi.hxinsoft.com/yibai");
        ed_service_url.setText(service_url);
        //rfid读卡器串口地址
        String SER_PORT= (String) SharedPreferencesUtil.getData(this,MyApplication.SERport,"/dev/ttyS1");
        ed_serport.setText(SER_PORT);

        int exittimes= (int) SharedPreferencesUtil.getData(this,MyApplication.exittime,120);
        exittime.setText(exittimes+"");
        rdg_rfid.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                if (i==R.id.rdb_open){
                    SharedPreferencesUtil.saveData(SettingActivity.this, Canstant.RFID_SWITCH_KEY,1);
                }else if (i==R.id.rdb_close){
                    SharedPreferencesUtil.saveData(SettingActivity.this, Canstant.RFID_SWITCH_KEY,0);
                }
            }
        });
        /*打开TCP设置*/
        int  tcp= (int ) SharedPreferencesUtil.getData(SettingActivity.this, Canstant.TCP_KEY,0);
        if (tcp==1){
            tcp_open.setChecked(true);
            tcp_close.setChecked(false);
            String  tcpip= (String ) SharedPreferencesUtil.getData(SettingActivity.this,MyApplication.tcp_ip_key,"");
            String  tcpport= (String ) SharedPreferencesUtil.getData(SettingActivity.this,MyApplication.tcp_port_key,"");
            tcp_ip.setText(tcpip);
            tcp_port.setText(tcpport);
        }else{
            tcp_open.setChecked(false);
            tcp_close.setChecked(true);
        }
        rdg_tcp.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                if (i==R.id.tcp_open){
                    SharedPreferencesUtil.saveData(SettingActivity.this, Canstant.TCP_KEY,1);
                }else if (i==R.id.tcp_close){
                    SharedPreferencesUtil.saveData(SettingActivity.this, Canstant.TCP_KEY,0);
                }
            }
        });
        /*一卡通*/
        rdg_onecard=findViewById(R.id.rdg_onecard);
        onecard_open=findViewById(R.id.onecard_open);
        onecard_close=findViewById(R.id.onecard_close);
        boolean b= (boolean) SharedPreferencesUtil.getData(SettingActivity.this, MyApplication.key_onecard,false);
        if (b){
            onecard_open.setChecked(true);
            onecard_close.setChecked(false);
        }else{
            onecard_open.setChecked(false);
            onecard_close.setChecked(true);
        }
        rdg_onecard.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                if (i==R.id.onecard_open){
                    SharedPreferencesUtil.saveData(SettingActivity.this, MyApplication.key_onecard,true);
                    MyApplication.connect_oncard=true;
                }else if (i==R.id.onecard_close){
                    SharedPreferencesUtil.saveData(SettingActivity.this, MyApplication.key_onecard,false);
                    MyApplication.connect_oncard=false;
                }
            }
        });
        btn_sure=findViewById(R.id.btn_sure);
        btn_close=findViewById(R.id.btn_close);


        onecard_ip=findViewById(R.id.onecard_ip);
        onecard_port=findViewById(R.id.onecard_port);
        String cacherip= (String) SharedPreferencesUtil.getData(SettingActivity.this, MyApplication.key_onecard_ip,"");
        onecard_ip.setText(cacherip);
        String cacherport= (String) SharedPreferencesUtil.getData(SettingActivity.this, MyApplication.key_onecard_port,"");
        onecard_port.setText(cacherport.trim());
        btn_sure.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String ip=onecard_ip.getText().toString();
                String port=onecard_port.getText().toString();
                String serviceurl=ed_service_url.getText().toString();
                String sport=ed_serport.getText().toString();
                SharedPreferencesUtil.saveData(SettingActivity.this, MyApplication.key_onecard_ip,ip);
                SharedPreferencesUtil.saveData(SettingActivity.this,MyApplication.key_onecard_port,port);
                SharedPreferencesUtil.saveData(SettingActivity.this,MyApplication.service_url,serviceurl);
                SharedPreferencesUtil.saveData(SettingActivity.this,MyApplication.SERport,sport);
               int  tcpopen= (int) SharedPreferencesUtil.getData(SettingActivity.this, Canstant.TCP_KEY,0);
               if (tcpopen==1){
                   if (tcp_ip.getText()!=null){
                       SharedPreferencesUtil.saveData(SettingActivity.this,MyApplication.tcp_ip_key,tcp_ip.getText().toString());
                   }
                   if (tcp_port.getText()!=null){
                       SharedPreferencesUtil.saveData(SettingActivity.this,MyApplication.tcp_port_key,tcp_port.getText().toString());
                   }
               }
               if (exittime.getText()!=null){
                   String et=exittime.getText().toString();
                   int  time=Integer.valueOf(et);
                   if (time>0){
                       SharedPreferencesUtil.saveData(SettingActivity.this,MyApplication.exittime,time);
                   }
               }

                MyApplication.getInstance().NettyConnect();
                finish();
            }
        });
        btn_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        int selectindex= (int) SharedPreferencesUtil.getData(this,Canstant.RFID_SWITCH_KEY,0);
        if (selectindex==0){
            rdb_open.setChecked(false);
            rdb_close.setChecked(true);
        }else{
            rdb_open.setChecked(true);
            rdb_close.setChecked(false);
        }
        initUsbData();
    }
    /*小票机*/
    private ArrayAdapter<String> arrayAdapter;
    ArrayList<String> data;
    private List<UsbDevice> usbDeviceList = new ArrayList<>();
    // USB
    public UsbManager usbManager;
    private void initUsbData() {
        if (usbManager == null) {
            usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);
        }
        data = new ArrayList<>();
        usbDeviceList.clear();
        HashMap<String, UsbDevice> deviceHashMap = usbManager.getDeviceList();
        data.add("请选择");
        int print= (int) SharedPreferencesUtil.getData(this,"productId",-1);
        int  index=0;
        int  selection=-1;
        for (UsbDevice device : deviceHashMap.values()) {
            data.add(devicesString(device));
            if (print>=0){
                if (print==device.getProductId()){
                    selection=index;
                }
            }
            usbDeviceList.add(device);
            index++;
        }
        arrayAdapter = new ArrayAdapter<>(this, R.layout.usblist_item, R.id.text1, data);
        sp_usb.setAdapter(arrayAdapter);
        if (selection>=0){
            sp_usb.setSelection(selection+1);
        }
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
}
