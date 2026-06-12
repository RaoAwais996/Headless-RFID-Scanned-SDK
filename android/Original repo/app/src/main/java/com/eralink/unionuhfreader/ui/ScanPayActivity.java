package com.eralink.unionuhfreader.ui;

import static org.greenrobot.eventbus.ThreadMode.MAIN;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.MainThread;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.alibaba.fastjson.JSON;
import com.brightek.thermallibrary.PrinterManager.WHPrinterManager;
import com.brightek.thermallibrary.sdk.BrState;
import com.brightek.thermallibrary.sdk.WHTools;
import com.brightek.whotherlib.Comm.CommString;
import com.brightek.whotherlib.Comm.SharedPreManager;
import com.eralink.unionuhfreader.MyApplication;

import com.eralink.unionuhfreader.base.BaseActivity;
import com.eralink.unionuhfreader.bean.AppConfirmOrderReqVO;
import com.eralink.unionuhfreader.bean.AppMemberUserInfoRespVO;
import com.eralink.unionuhfreader.bean.BrightekCommandM;
import com.eralink.unionuhfreader.bean.CateProduct;
import com.eralink.unionuhfreader.bean.MessageEvent;
import com.eralink.unionuhfreader.bean.PayOrderPayTypeEnum;
import com.eralink.unionuhfreader.bean.ProductOrderDo;
import com.eralink.unionuhfreader.bean.ProductVo;
import com.eralink.unionuhfreader.dialog.CommonDialog;
import com.eralink.unionuhfreader.http.Api;
import com.eralink.unionuhfreader.http.JsonCallBack;
import com.eralink.unionuhfreader.http.Result;
import com.eralink.unionuhfreader.netty.OneCardListen;
import com.eralink.unionuhfreader.util.AudioPlayManager;
import com.eralink.unionuhfreader.util.ByteUtil;
import com.eralink.unionuhfreader.util.PrinterUtils;
import com.eralink.unionuhfreader.util.SharedPreferencesUtil;
import com.eralink.unionuhfreader.util.ToastUtil;
import com.jiayuan.casher.R;
import com.lxj.xpopup.XPopup;
import com.lxj.xpopup.core.BasePopupView;
import com.lzy.okgo.model.Response;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ScanPayActivity extends BaseActivity {
    Button btn_close,btn_pay;
    TextView money,print_status;
    EditText paycode;
    private String[] permissions = new String[]{
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_FINE_LOCATION,
            "android.permission.BLUETOOTH",
            "BLUETOOTH_CONNECT"
    };
    List<String> mPermissionList = new ArrayList<>();
    List<ProductVo> productVos;
    ProductOrderDo productOrderDo;
    private TextView countdownText,youhui;
    private Handler timehandler = new Handler();
    private int countdownTime = 120; // 倒计时60秒
    private long preGETORDERTIME=0;
    private boolean alreadypay=false;
    /**
     * 倒计时
     */
    private Runnable countdownRunnable = new Runnable() {
        @Override
        public void run() {
            if (countdownTime > 0) {
                // 更新UI
                countdownText.setText(getString(R.string.daojishi) + countdownTime + "秒");
                countdownTime--;
                if (alreadypay&&(System.currentTimeMillis()-preGETORDERTIME)>1000*3){
                    //订单已提交支付
                    Log.d("ykj5204","开始请求订单状态");
                    getOrderstatus();
                }
                timehandler.postDelayed(this, 1000); // 每秒调用一次
            } else {
                // 倒计时结束
               // countdownText.setText("倒计时结束");
                playcancelmp3();
                try {
                    Thread.sleep(3000);
                }catch (Exception e){
                    e.printStackTrace();
                }
                finish();
            }
        }
    };
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pay);
        //初始化
        SharedPreManager.getInstance().InitSharePre(this);
        countdownTime= (int) SharedPreferencesUtil.getData(this,MyApplication.exittime,120);
        //先取消上次订单
       // MyApplication.getInstance().cancelPaydata();
        btn_close=findViewById(R.id.btn_close);
        countdownText=findViewById(R.id.countdowntime);
        money=findViewById(R.id.money);
        paycode=findViewById(R.id.paycode);
        btn_pay=findViewById(R.id.btn_pay);
        print_status=findViewById(R.id.print_status);
        youhui=findViewById(R.id.youhui);
        btn_pay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                excCode(paycode.getText().toString(),"WxBToC");
            }
        });
        btn_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //printorder();
                finish();
              //  showrefundDialog();
            }
        });
        String p=getIntent().getBundleExtra("p").getString("products");
        productVos= JSON.parseArray(p,ProductVo.class);
        productOrderDo = (ProductOrderDo) getIntent().getBundleExtra("p").getSerializable("productorder");
        if (productOrderDo!=null){
            money.setText(getString(R.string.paymoney)+productOrderDo.getRealTotalAmount());
            if (productOrderDo.getTotalDiscountAmount()!=null&&productOrderDo.getTotalDiscountAmount().compareTo(BigDecimal.ZERO)>0){
                youhui.setVisibility(View.VISIBLE);
                youhui.setText(getString(R.string.youhui)+productOrderDo.getTotalDiscountAmount());
            }else{
                youhui.setVisibility(View.GONE);
            }
        }
        //初始化handler
        int id= (int) SharedPreferencesUtil.getData(this,"productId", -1);
        if (id!=-1){
            //如果设置了  打印机 则初始化打印机
            WHPrinterManager.getInstance().initManager(this);
            WHPrinterManager.getInstance().addHandler(handler);
            print_status.setText("小票机已打开");
        }else {
            print_status.setText("小票机已关闭");
        }

        initPermission();//申请权限

        MyApplication.getInstance().setOneCardListen(oneCardListen);
        sendData(productOrderDo.getRealTotalAmount());
        playTipScanmp3();//语音播放提醒扫码付款
        // 启动倒计时
        timehandler.post(countdownRunnable);
        EventBus.getDefault().register(this);
        //excCode("1234556","WxBToC");
    }

    public  void  playTipScanmp3(){
        if (productOrderDo!=null){

            if (productOrderDo.getTotalDiscountAmount()!=null&&productOrderDo.getTotalDiscountAmount().compareTo(BigDecimal.ZERO)>0){
                AudioPlayManager.getInstance().playSound(R.raw.youhui);
            }else{
                AudioPlayManager.getInstance().playSound(R.raw.tip_scan_js);
            }
        }

    }
    public  void  playcancelmp3(){
        AudioPlayManager.getInstance().playSound(R.raw.cancel_timeout);
    }
    OneCardListen oneCardListen = new OneCardListen() {
        @Override
        public void payCallBack(String cardNo, long payAmount, String sn) {
            while (cardNo.startsWith("0")) {
                cardNo = cardNo.substring(1, cardNo.length());
            }
            excCode(cardNo,"onecard");
        }
    };
    private void sendData(BigDecimal actmoney) {
        if (!MyApplication.connect_oncard) {
            return;
        }
        int sn = (int) SharedPreferencesUtil.getData(this, "sn", -1);
        if (sn == 65535) {
            sn = 0;
        } else {
            sn = sn + 1;
        }
        //5A 00 01 01 A2 00 04 00 00 00 04 A2
        byte[] data = new byte[10];
        //包序号
        String hexString = Integer.toHexString(sn);
        int datalen = 4 - hexString.length();
        for (int i = 0; i < datalen; i++) {
            hexString = "0" + hexString;
        }
        //byte[] data={0x00, 0x01,0x01, (byte) 0xA2, 0x00, 0x04, 0x00, 0x00, 0x00, 0x04};
        byte[] byteArray = ByteUtil.hexStr2bytes(hexString);
        data[0] = byteArray[0];
        data[1] = byteArray[1];//包序号
        data[2] = (byte) 0x01;//命令类别
        data[3] = (byte) 0xA2;//命令码
        data[4] = (byte) 0x00;
        data[5] = (byte) 0x04;

        //金额数组
        String moneystr = Integer.toHexString(actmoney.multiply(new BigDecimal(100)).intValue());
        int moneylen = 8 - moneystr.length();
        for (int i = 0; i < moneylen; i++) {
            moneystr = "0" + moneystr;
        }
        byte[] moneyArray = ByteUtil.hexStr2bytes(moneystr);
        data[6] = moneyArray[0];
        data[7] = moneyArray[1];
        data[8] = moneyArray[2];
        data[9] = moneyArray[3];
        byte LRC = ByteUtil.calculateLRC(data);

        byte[] sendata = new byte[12];
        sendata[0] = (byte) 0x5A;
        for (int i = 1; i < 11; i++) {
            sendata[i] = data[i - 1];
        }
        sendata[11] = LRC;
        MyApplication.getInstance().sendData(sendata);
        Log.i("ykj520", "发送数据序列号:" + ByteUtil.bytes2HexStr(sendata));
        SharedPreferencesUtil.saveData(this, "sn", sn);
    }
    private ImageView imageViewToolbarUsb;
    private Handler handler = new Handler(Looper.getMainLooper()){
        @Override
        public void handleMessage(@NonNull Message msg) {
            super.handleMessage(msg);

            switch (msg.what){
                case BrState.net_Connected:
                case BrState.bt_Connected:
                case BrState.usb_Connected:
                case BrState.ble_Connected:
                case BrState.com_Connected:{
                    //imageViewToolbarUsb.setImageResource(R.drawable.light_green);
                    break;
                }
                case BrState.ble_DisConnected:
                case BrState.net_DisConnected:
                case BrState.bt_DisConnected:
                case BrState.usb_DisConnected:
                case BrState.com_Disconnected:{
                break;
                }


                default:
                    break;

            }
        }
    };
    private void initPermission(){

        int mRequestCode = 1001;//权限请求码
        if (android.os.Build.VERSION.SDK_INT > 22) {
            mPermissionList.clear();//清空已经允许的没有通过的权限
            for (String permission : permissions) {
                if (ContextCompat.checkSelfPermission(this, permission) !=
                        PackageManager.PERMISSION_GRANTED) {
                    mPermissionList.add(permission);
                }
            }
            //申请权限
            if (mPermissionList.size() > 0) {//有权限没有通过，需要申请
                ActivityCompat.requestPermissions(this, permissions, mRequestCode);
            }

        }
    }



    //@Override
    public boolean dispatchKeyEvent1(KeyEvent event) {
        int action = event.getAction();
        switch (action) {
            case KeyEvent.ACTION_DOWN:
                if (event.getKeyCode() == KeyEvent.KEYCODE_VOLUME_UP) {
                    return super.dispatchKeyEvent(event);
                }
                if (event.getKeyCode() == KeyEvent.KEYCODE_DEL) {
                    return super.dispatchKeyEvent(event);
                }
                if (event.getKeyCode() == KeyEvent.KEYCODE_VOLUME_DOWN) {
                    return super.dispatchKeyEvent(event);
                }
                if (event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
                    return super.dispatchKeyEvent(event);
                }
                if (event.getKeyCode() == KeyEvent.KEYCODE_MENU) {
                    return super.dispatchKeyEvent(event);
                }
                if (event.getKeyCode() == KeyEvent.KEYCODE_HOME) {
                    return super.dispatchKeyEvent(event);
                }
                if (event.getKeyCode() == KeyEvent.KEYCODE_POWER) {
                    return super.dispatchKeyEvent(event);
                }
                int unicodeChar = event.getUnicodeChar();
                sb.append((char) unicodeChar);
                Log.e("MainActivity", "dispatchKeyEvent: " + unicodeChar + " " + event.getKeyCode() + " scancode=" + event.getScanCode());
                len++;
                startScan();
                return true;
            default:
                break;
        }
        return super.dispatchKeyEvent(event);
    }
    private Handler myHandler = new Handler();
    int oldLen = 0;
    int len = 0;
    boolean isScaning = false;
    private StringBuilder sb = new StringBuilder();
    private void startScan() {
        if (isScaning) {
            return;
        }
        isScaning = true;
        timerScanCal();
    }
    private void timerScanCal() {
        oldLen = len;
        myHandler.postDelayed(scan, 100);
    }
    Runnable scan = new Runnable() {
        @Override
        public void run() {
            if (oldLen != len) {
                timerScanCal();
                return;
            }
            isScaning = false;
            if (sb.length() > 0) {
                excCode(sb.toString(),"WxBToC");
                sb.setLength(0);
            }
        }
    };
    CommonDialog cashRefundDialog;
    private void showrefundDialog() {
        if (cashRefundDialog==null){
            cashRefundDialog = new CommonDialog(this, "请输入会员号或者扫描会员码").setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    switch (v.getId()) {
                        case R.id.tv_cancel:

                            break;
                        case R.id.tv_confirm:
                            if (v.getTag()==null){
                                showToast("请输入你的会员手机号");
                            }else{
                                excCode(v.getTag().toString(),"WxBToC");
                            }
                            break;
                    }

                    //SystemUIUtils.setStickFullScreen(MainActivity.this.getWindow().getDecorView());
                    cashRefundDialog.dismiss();
                }
            });
        }
        cashRefundDialog.show();
    }
    boolean confirePaying;
    private void excCode(String code,String type) {
        if (confirePaying){
            return;
        }
        confirePaying=true;
        code=code.trim().replaceAll("\\s+$", "");
        Log.i("ykj520 付款码",code);
        AppConfirmOrderReqVO appConfirmOrderReqVO=new AppConfirmOrderReqVO();
        appConfirmOrderReqVO.setOrderId(productOrderDo.getId());
        appConfirmOrderReqVO.setPayCode(code);
        appConfirmOrderReqVO.setPayType(type);//微信B扫C
        BasePopupView popupView = new XPopup.Builder(this)
                .asLoading("正在付款中....")
                .show();
        preGETORDERTIME=System.currentTimeMillis();
        alreadypay=true;
        Api.confirmOrder(appConfirmOrderReqVO,new JsonCallBack<Result>(){
            @Override
            public void onFinish() {
                super.onFinish();
                popupView.dismiss();
                confirePaying=false;
            }

            @Override
            public void onSuccess(Response<Result> response) {
                Result result=response.body();
                if (result!=null&&result.isSucess()){
                   gotopaysuccess();
                }
            }
        });

    }

    private void paysuccess() {
        AudioPlayManager.getInstance().playSound(R.raw.paysuccess);
        try {
            Thread.sleep(3000);
        }catch (Exception e){
            e.printStackTrace();
        }
        finish();
    }

    public void sendDataBySingle(byte[] data) {
        WHPrinterManager.getInstance().sendDataBySingle(data);
    }
    public void sendStringDataBySingle(String data) {

        WHPrinterManager.getInstance().sendDataBySingle(data);

    }
    private void printorder(){
      int id= (int) SharedPreferencesUtil.getData(this,"productId", -1);
        if (id==-1){
            return;
        }
        //切纸
        sendDataBySingle(BrightekCommandM.t1b40());//初始化
        sendDataBySingle(BrightekCommandM.t1b61(1));//居中
        sendDataBySingle(BrightekCommandM.t1f5535(1));//加重打印
        sendStringDataBySingle(MyApplication.cashierDO.getStoreName()+"\n");
        sendStringDataBySingle("江苏省南京市秦淮区永丰大道36号"+"\n");
        sendStringDataBySingle("营业时间：  24小时"+"\n");
        sendDataBySingle(BrightekCommandM.t1f5535(0));//取消加粗

        sendStringDataBySingle("- - - - - - - - - - - - - - - - - - - - - - - -\n");
        sendDataBySingle(BrightekCommandM.t1b61(0));//左对齐
        sendStringDataBySingle("单据号                    日期\n");
        sendStringDataBySingle(productOrderDo.getId()+"       +"+ WHTools.getDateTime() +"\n");
        sendStringDataBySingle("商品名称             数量            价格\n");
        sendStringDataBySingle("- - - - - - - - - - - - - - - - - - - - - - - -\n");
        for (ProductVo productVo : productVos) {
            sendStringDataBySingle(productVo.getProductName()+"       "+productVo.getCount()+"         "+productVo.getSalePrice()+"X"+productVo.getCount()+"\n");
        }
        sendStringDataBySingle("- - - - - - - - - - - - - - - - - - - - - - - -\n");
        sendStringDataBySingle("小计:"+"- - - - - "+productOrderDo.getRealTotalAmount()+"\n");
        sendStringDataBySingle("合计:"+"- - - - - "+productOrderDo.getRealTotalAmount()+"\n");
        String paytypestr="扫码付";

        sendStringDataBySingle("支付方式:"+"- - - - - "+paytypestr+"\n");
        sendDataBySingle(BrightekCommandM.t1d48(1));//hri
        sendDataBySingle(BrightekCommandM.t1d68(80));//高度
        sendDataBySingle(BrightekCommandM.t1d6b(60, productOrderDo.getId()));

        sendDataBySingle(BrightekCommandM.t1b4a(Integer.parseInt(SharedPreManager.getInstance().GetData(CommString.prefFeedPaper, "80"))));
        sendDataBySingle(BrightekCommandM.t1b4a(Integer.parseInt(SharedPreManager.getInstance().GetData(CommString.prefFeedPaper, "80"))));
        sendDataBySingle(BrightekCommandM.t1b4a(Integer.parseInt(SharedPreManager.getInstance().GetData(CommString.prefFeedPaper, "80"))));
        sendDataBySingle(BrightekCommandM.t1b4a(Integer.parseInt(SharedPreManager.getInstance().GetData(CommString.prefFeedPaper, "80"))));

        sendDataBySingle(BrightekCommandM.t1b4a(Integer.parseInt(SharedPreManager.getInstance().GetData(CommString.prefFeedPaper, "80"))));
        sendDataBySingle(BrightekCommandM.SetCutter_1D56(1));//切纸
    }
    boolean paysuccess=false;
    private void getOrderstatus() {

        Api.getordersByOrderid(productOrderDo.getId(),new JsonCallBack<Result<ProductOrderDo>>(){
            @Override
            public void onError(Response<Result<ProductOrderDo>> response) {
                super.onError(response);
            }

            @Override
            public void onFinish() {
                super.onFinish();
            }

            @Override
            public void onSuccess(Response<Result<ProductOrderDo>> response) {
                Result<ProductOrderDo> result=response.body();
                Log.d("ykj5204","订单状态信息:"+JSON.toJSONString(result));
                if (result.isSucess()){
                    ProductOrderDo orderDo=result.getData();
                    if (orderDo!=null){
                        if (orderDo.getPayStatus()==1){
                            alreadypay=false;
                            if (!paysuccess) {
                                gotopaysuccess();
                            }
                        }else if (productOrderDo.getPayStatus()==0){
                            //待支付
                           alreadypay=true;
                        }
                    } else if (orderDo.getPayStatus()==2) {
                        ToastUtil.showToast("订单已取消");
                        alreadypay=false;
                        finish();
                    }
                }else {
                    alreadypay=true;
                }
            }
        });
    }

    public void gotopaysuccess(){
        //btn_close.setVisibility(View.GONE);
        paysuccess=true;
        //  支付成功
    /*    runOnUiThread(new Runnable() {
            @Override
            public void run() {
                ToastUtil.showToast("支付成功");
            }
        });*/

        MessageEvent messageEvent=new MessageEvent();
        messageEvent.setType(2);
        //messageEvent.setData(orderDo.getPayType());
        EventBus.getDefault().post(messageEvent);
        printorder();
        paysuccess();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            AudioPlayManager.getInstance().stopSound();
            EventBus.getDefault().unregister(this);
            timehandler.removeCallbacks(countdownRunnable);
            timehandler=null;

            handler.removeCallbacksAndMessages(null);
            int id= (int) SharedPreferencesUtil.getData(this,"productId", -1);
            if (id!=-1){
                WHPrinterManager.getInstance().removeHandler(handler);//移除handler
            }
            handler=null;
            MyApplication.getInstance().cancelPaydata();
        }catch (Exception e){
            e.printStackTrace();
        }

    }

    @Subscribe(threadMode = MAIN)
    public  void  recevieMsg(MessageEvent messageEvent){
        //接收到mqtt消息
        if (messageEvent.getType()==200){
            if (messageEvent.getData().toString().equals(productOrderDo.getId())){
                if (!paysuccess)
                {
                    gotopaysuccess();
                }

            }
        } else if (messageEvent.getType()==300) {
            if (messageEvent.getData().toString().equals(MyApplication.getSn())){
                finish();
            }
        }
    }
}
