package com.eralink.unionuhfreader.ui;

import static org.greenrobot.eventbus.ThreadMode.MAIN;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.icu.text.BreakIterator;
import android.icu.text.UFormat;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresFeature;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.eralink.uhfreaderlib.EraLinkUHFReaderCmdCode;
import com.eralink.uhfreaderlib.EraLinkUHFReaderInterface;
import com.eralink.uhfreaderlib.EraLinkUHFReaderReportCallback;
import com.eralink.unionuhfreader.MainActivity;
import com.eralink.unionuhfreader.MyApplication;

import com.eralink.unionuhfreader.adapter.EmptyVPAdapter;
import com.eralink.unionuhfreader.adapter.ManualCateRecycleViewAdapter;
import com.eralink.unionuhfreader.adapter.ProductRecycleViewAdapter;
import com.eralink.unionuhfreader.base.BaseActivity;
import com.eralink.unionuhfreader.bean.CateProduct;
import com.eralink.unionuhfreader.bean.EPCBean;
import com.eralink.unionuhfreader.bean.FormOrder;
import com.eralink.unionuhfreader.bean.MessageEvent;
import com.eralink.unionuhfreader.bean.Product;
import com.eralink.unionuhfreader.bean.ProductOrderDo;
import com.eralink.unionuhfreader.bean.ProductVo;
import com.eralink.unionuhfreader.bean.ReaderBean;
import com.eralink.unionuhfreader.bean.RetailProductPageReqVO;
import com.eralink.unionuhfreader.bean.StoreBanner;
import com.eralink.unionuhfreader.dialog.CommonDialog;
import com.eralink.unionuhfreader.http.Api;
import com.eralink.unionuhfreader.http.JsonCallBack;
import com.eralink.unionuhfreader.http.Result;
import com.eralink.unionuhfreader.mqtt.MqttMsg;
import com.eralink.unionuhfreader.netty.NettyListener;
import com.eralink.unionuhfreader.util.ApkUils;
import com.eralink.unionuhfreader.util.AudioPlayManager;
import com.eralink.unionuhfreader.util.CacheNode;
import com.eralink.unionuhfreader.util.CachePool;
import com.eralink.unionuhfreader.util.Canstant;
import com.eralink.unionuhfreader.util.EPCReportDataParseUtil;
import com.eralink.unionuhfreader.util.EralinkApiErrDefinition;
import com.eralink.unionuhfreader.util.ErrString;
import com.eralink.unionuhfreader.util.SharedPreferencesUtil;
import com.eralink.unionuhfreader.util.StringUtils;
import com.eralink.unionuhfreader.util.ToastUtil;
import com.eralink.unionuhfreader.util.Utils;
import com.jiayuan.casher.R;
import com.lxj.xpopup.XPopup;
import com.lxj.xpopup.core.BasePopupView;
import com.lzy.okgo.model.Response;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.math.BigDecimal;
import java.security.Key;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

import io.netty.handler.ipfilter.UniqueIpFilter;

public class ReadActivity extends BaseActivity implements EraLinkUHFReaderReportCallback, ManualCateRecycleViewAdapter.CalCount {
    private EraLinkUHFReaderInterface uhfReaderInterface;
    private ProductRecycleViewAdapter mAdapter;//购物车适配器
    private LinearLayoutManager mLinearLayoutManager;//布局管理器
    private RecyclerView rc_list;
    private TextView tv_count, username, TV_countdowntime, product_count;
    private byte reader_id = 0;
    private List<ProductVo> productDatas = new CopyOnWriteArrayList<>();

    private Button btn_cancel_js, btn_reback, btn_going, btn_next;
    private  Map<String,String> oreadyin = new HashMap<>();
    private Handler handler = new Handler();
    private List<StoreBanner> storeBanners;
    private List<String> banners=new ArrayList<>();
    private ViewPager empty_viewpager;
    private EmptyVPAdapter emptyVPAdapter;
    //rfid读卡周期
    private  static  int ReadRfidTime=500;
    //判断标签是否存在间隔时间
    private static  int CHECK_RFID=1000;
    //上次读取到标签时间
    private long preReadRfidTime=0;
    private long preGetBanner=0;
    /**
     * 商品上次被扫描到的时间
     */
    private List<ProductVo> epcScanTime=new CopyOnWriteArrayList<>();
    private  Handler testhandle=new Handler();
    private int kk=0;
    private boolean ischecking;
    Runnable  testrunnable=new Runnable() {
        @Override
        public void run() {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (ischecking){
                            return;
                        }
                        ischecking=true;
                        kk++;
                        List<ProductVo> removekey=new ArrayList<>();
                        int   checkCount=epcScanTime.size();
                        for (int  k=0;k<checkCount;k++) {
                            ProductVo productVoEntry=epcScanTime.get(k);
                            long ch=System.currentTimeMillis()-productVoEntry.getScantime();
                            Log.i("ykj5203_"+kk,"检查未扫描到的商品"+productVoEntry.getEpc()+" 时间差："+ch+"毫秒");
                            if (ch>3000){
                                //超过3秒没扫描到 就将该商品剔除
                                int index=-1;
                                for (int i=0;i<productDatas.size();i++) {
                                    if (productDatas.get(i).getProductId().equals(productVoEntry.getProductId())){
                                        if (productDatas.get(i).getCount()==1){
                                            //该商品只有一个
                                            index=i;
                                            removekey.add(productVoEntry);
                                            Log.i("ykj5203_"+kk,"仅剩一个商品 清空");
                                            break;
                                        }else if (productDatas.get(i).getCount()>1){
                                            //数量减一
                                            productDatas.get(i).setCount(productDatas.get(i).getCount()-1);
                                            if (productAndEPC.get(productDatas.get(i).getProductId())!=null&&productAndEPC.get(productDatas.get(i).getProductId()).size()>0){
                                                productAndEPC.get(productDatas.get(i).getProductId()).remove(productVoEntry.getEpc());
                                            }
                                            removekey.add(productVoEntry);
                                            //移除当前EPC
                                            oreadyin.remove(productVoEntry.getEpc());
                                            Log.i("ykj5203_"+kk,"数量减一"+productVoEntry.getEpc()+" 当前数量："+productDatas.get(i).getCount());
                                            mAdapter.notifyDataSetChanged();
                                        }
                                    }
                                }
                                if(index>-1){
                                    oreadyin.remove(productVoEntry.getEpc());
                                    if (productAndEPC.get(productDatas.get(index).getProductId())!=null&&productAndEPC.get(productDatas.get(index).getProductId()).size()>0){
                                        productAndEPC.get(productDatas.get(index).getProductId()).remove(productVoEntry.getEpc());
                                    }
                                    productDatas.remove(index);
                                    mAdapter.notifyDataSetChanged();
                                    if (productDatas.size()==0){
                                        canceljs(true);
                                    }
                                }
                                calPrice();
                            }
                        }
                        if (removekey.size()>0){
                            //移除当前需要移除的
                            epcScanTime.removeAll(removekey);
                            for (ProductVo productVo : epcScanTime) {
                                Log.i("ykj5203_"+kk,"剩余标签"+productVo.getEpc());
                            }
                        }
                        ischecking=false;
                    }
                });
                testhandle.postDelayed(testrunnable,CHECK_RFID);
        }
    };

    private int countdownTime = 120; // 倒计时60秒
    private Runnable countdownRunnable = new Runnable() {
        @Override
        public void run() {
            Log.d("ykj520","倒计时");
            if (countdownTime > 0) {
                // 更新UI
                TV_countdowntime.setVisibility(View.VISIBLE);
                TV_countdowntime.setText(countdownTime + "");
                countdownTime--;
                handler.postDelayed(this, 1000); // 每秒调用一次
            } else {
                // 倒计时结束
                if (productDatas.size() > 0) {
                    //如果购物车存在商品 则清空商品
                    canceljs(true);
                    //停止显示 倒计时
                    TV_countdowntime.setVisibility(View.INVISIBLE);
                    if (cashRefundDialog != null && cashRefundDialog.isShowing()) {
                        cashRefundDialog.dismiss();
                    }
                }
                //是否开启了RFID 如果开启则退出当前界面
                /*if (checkOpenRfid()){
                    finish();
                }*/
            }
        }
    };

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_read);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        countdownTime= (int) SharedPreferencesUtil.getData(this,MyApplication.exittime,120);
        mAutoPlayHandler=new AutoPlayHandler(this);
        rc_list = findViewById(R.id.rc_list);
        tv_count = findViewById(R.id.tv_count);
        username = findViewById(R.id.username);
        TV_countdowntime = findViewById(R.id.countdowntime);
        product_count = findViewById(R.id.product_count);
        empty_viewpager=findViewById(R.id.empty_viewpager);
        emptyVPAdapter=new EmptyVPAdapter(this,banners);
        empty_viewpager.setAdapter(emptyVPAdapter);
        EventBus.getDefault().register(this);
        empty_viewpager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {

            }

            @Override
            public void onPageScrollStateChanged(int state) {
                switch (state) {
                    case ViewPager.SCROLL_STATE_DRAGGING:
                        // 手动拖动中：暂停自动播放
                        isAutoPlay = false;
                        mAutoPlayHandler.removeMessages(MSG_AUTO_PLAY);
                        break;
                    case ViewPager.SCROLL_STATE_IDLE:
                        // 滑动停止：恢复自动播放
                        if (!isAutoPlay){
                            isAutoPlay = true;
                            mAutoPlayHandler.sendEmptyMessageDelayed(MSG_AUTO_PLAY, AUTO_PLAY_INTERVAL);
                        }
                        break;
                    case ViewPager.SCROLL_STATE_SETTLING:
                        // 页面自动滚动中：不处理
                        break;
                }
            }
        });

        // 2. 触摸监听：防止手动滑动时自动播放干扰
        empty_viewpager.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    // 按下：暂停自动播放
                    isAutoPlay = false;
                    mAutoPlayHandler.removeMessages(MSG_AUTO_PLAY);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    // 抬起/取消：恢复自动播放
                    isAutoPlay = true;
                    mAutoPlayHandler.sendEmptyMessageDelayed(MSG_AUTO_PLAY, AUTO_PLAY_INTERVAL);
                    break;
            }
            return false; // 不消费触摸事件，让ViewPager正常滑动
        });
        mAutoPlayHandler.sendEmptyMessageDelayed(MSG_AUTO_PLAY, AUTO_PLAY_INTERVAL);
        if (MyApplication.memberUserInfoRespVO != null) {
            username.setText("会员：" + MyApplication.memberUserInfoRespVO.getMobile());
        }

        MyApplication.getInstance().setnettyListening(new NettyListener() {
            @Override
            public void onMessageResponse(Object msg) {
                String epc = msg.toString();
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        addEpc(epc);
                    }
                });
            }

            @Override
            public void onServiceStatusConnectChanged(int statusCode) {

            }
        });
        mAdapter = new ProductRecycleViewAdapter(this, productDatas);
        mAdapter.setCalCount(this);
        mLinearLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        rc_list.setLayoutManager(mLinearLayoutManager);
        rc_list.setAdapter(mAdapter);
        btn_cancel_js = findViewById(R.id.btn_cancel_js);
        connectReaderAction();
       // if (checkOpenRfid()){
            testhandle.postDelayed(testrunnable,1);
      //  }

        btn_cancel_js.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                canceljs(true);
            }
        });
        btn_reback = findViewById(R.id.btn_reback);
        btn_reback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
               // excCode("6928822300358");
            }
        });
        btn_going = findViewById(R.id.btn_going);
        if (checkOpenRfid()) {
            btn_going.setVisibility(View.VISIBLE);
        }else{
            btn_going.setVisibility(View.GONE);
        }
        btn_going.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                inventoryOnceAction();
            }
        });
        btn_next = findViewById(R.id.btn_next);
        btn_next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (productDatas.size() == 0) {
                    ToastUtil.showLongToast(getString(R.string.productnotempty));
                    return;
                }
                //showrefundDialog();
                gotocreateorder();
            }
        });
        inventoryOnceAction();
        //timehandle.postDelayed(runnable, 1000 * 3);
        //  addEpc("123");
        //addEpc("3000CD265BB81259E9000005");
        //测试面包
        excCode("1000000000002");
        //excCode("6991000001004");
        getbanner();

    }

    Handler timehandle = new Handler();
    Runnable runnable = new Runnable() {
        @Override
        public void run() {
            inventoryOnceAction();
            timehandle.postDelayed(runnable, ReadRfidTime);
        }
    };
    CommonDialog cashRefundDialog;

    private void showrefundDialog() {
        if (cashRefundDialog == null) {
            cashRefundDialog = new CommonDialog(this, "请确认商品件数", "当前" + productDatas.size() + "件，商品一经售出，不在退回").setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    switch (v.getId()) {
                        case R.id.tv_cancel:

                            break;
                        case R.id.tv_confirm:
                            gotocreateorder();

                            break;
                    }

                    //SystemUIUtils.setStickFullScreen(MainActivity.this.getWindow().getDecorView());
                    cashRefundDialog.dismiss();
                }
            });
        } else {
            String tip = "当前" + productDatas.size() + "件，商品一经售出，不在退回";
            cashRefundDialog.setDescreption(tip);
        }

        cashRefundDialog.show();
    }

    private void gotocreateorder() {
        if (checkOpenRfid()){
            if (uhfReaderInterface != null) {
                uhfReaderInterface.stopInventory(reader_id);
            }
        }
        FormOrder formOrder = new FormOrder();
        if (MyApplication.memberUserInfoRespVO != null) {
            formOrder.setUserMobile(MyApplication.memberUserInfoRespVO.getMobile());
        }
        formOrder.setClientId(MyApplication.getSn());
        formOrder.setClientType("APP");
        formOrder.setStoreId(MyApplication.cashierDO.getStoreId());
        List<Product> products = new ArrayList<>();
        for (ProductVo productData : productDatas) {
            Product product = new Product();
            product.setProductId(productData.getProductId());
            product.setCount(productData.getCount());
            product.setDerate(0);
            product.setDiscount(0);
            if (productAndEPC.containsKey(productData.getProductId())) {
                //含有EPC则增加
                product.setEpc(JSON.toJSONString(productAndEPC.get(productData.getProductId())));
            }
            products.add(product);
        }
        formOrder.setProducts(products);
        MyApplication.getInstance().cancelPaydata();
        Api.createOrder(formOrder, new JsonCallBack<Result<ProductOrderDo>>() {
            @Override
            public void onSuccess(Response<Result<ProductOrderDo>> response) {
                Result<ProductOrderDo> productOrderDoResult = response.body();
                if (productOrderDoResult != null && productOrderDoResult.isSucess()) {
                    Bundle bundle = new Bundle();
                    bundle.putString("products", JSON.toJSONString(productDatas));
                    bundle.putSerializable("productorder", productOrderDoResult.getData());
                    Intent intent = new Intent(ReadActivity.this, ScanPayActivity.class);
                    intent.putExtra("p", bundle);
                    startActivity(intent);

                    canceljs(false);
                    if (checkOpenRfid()){
                        finish();
                    }
                    //  finish();
                } else {
                    showToast(productOrderDoResult.getMsg());
                }
            }
        });
    }

    private void canceljs(boolean playmp3) {
        productDatas.clear();//清空列表数据集
        epcBeanMap.clear();
        oreadyin.clear();
        tv_count.setText(getString(R.string.totalmoney));
        product_count.setText(getString(R.string.totalcount));
        mAdapter.notifyDataSetChanged();
        productAndEPC.clear();
        if (playmp3) {
            playclearpaymp3();
        }
        handler.removeCallbacks(countdownRunnable);
        epcScanTime.clear();
        TV_countdowntime.setVisibility(View.INVISIBLE);
        switchEmptyView();
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        if (uhfReaderInterface != null) {
            uhfReaderInterface.stopInventory(reader_id);
            uhfReaderInterface.close();
            uhfReaderInterface = null;
        }
        super.onDestroy();
        AudioPlayManager.getInstance().release();
        try {
            testhandle.removeCallbacks(testrunnable);
            timehandle.removeCallbacks(runnable);
            handler.removeCallbacks(countdownRunnable);
        }catch (Exception e){
            e.printStackTrace();
        }
        oreadyin.clear();
        epcBeanMap.clear();
        if (mAutoPlayHandler != null) {
            mAutoPlayHandler.removeCallbacksAndMessages(null);
        }
        EventBus.getDefault().unregister(this);
    }
    @Subscribe(threadMode = MAIN)
    public void  submsg(MessageEvent mqttMsg){
        if (mqttMsg.getType()==4){
            ApkUils apkUils=new ApkUils(this);
            apkUils.checkAPP(1);
        }
    }
    private void connectReaderAction() {
        if (!checkOpenRfid()) {
            return;
        }

        if (uhfReaderInterface != null) {
            return;
        }
        String SER_PORT = (String) SharedPreferencesUtil.getData(this, MyApplication.SERport, "/dev/ttyS1");
        String connectStr = String.format(Locale.getDefault(), "CommType=COM;ComPath=%s;Address=1;Baud=%d;Databits=8;Stopbits=1;Parity=0", SER_PORT, 115200);
        uhfReaderInterface = new EraLinkUHFReaderInterface();
        final int result = uhfReaderInterface.connect(connectStr, this);
        if (EralinkApiErrDefinition.ErrNoError != result) {
            uhfReaderInterface = null;
            Toast.makeText(this, getResources().getString(ErrString.getErrId(result)), Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, "RFID success", Toast.LENGTH_SHORT).show();
        uhfReaderInterface.inventory(reader_id);
       // setControlStatusOnReaderConnectStatus(true);
    }

    private boolean checkOpenRfid() {
        int i = (int) SharedPreferencesUtil.getData(this, Canstant.RFID_SWITCH_KEY, 0);
        if (i == 0) {
            return false;
        }
        return true;
    }
    private void inventoryOnceAction() {
        if (!checkOpenRfid()) {
            return;
        }
        if (uhfReaderInterface != null) {

                Log.d("ykj520","开始读取rfid");
                final int result = uhfReaderInterface.inventory(reader_id);
            //Toast.makeText(this, getResources().getString(ErrString.getErrId(result)), Toast.LENGTH_SHORT).show();
        } else {
            // Log.i(ReadActivity.class.getSimpleName(), "读卡器未连接");
            // Toast.makeText(this, getResources().getString(R.string.connect_reader), Toast.LENGTH_SHORT).show();
            connectReaderAction();
        }
    }

    @Override
    public void report(byte reader_id, int report_cmd_code, byte[] report_data, int report_data_len) {
        String message = String.format("[%s] reader_id: %s, report_cmd_code: %s, report_data: %s, report_data_len: %s.\n",
                Utils.getCurrentTime(), reader_id, report_cmd_code, StringUtils.bytesToHexString(report_data, 0, report_data_len), report_data_len);
        Log.d("ykj520", message);

        if (report_cmd_code == EraLinkUHFReaderCmdCode.CmdInventoryOnce || report_cmd_code == EraLinkUHFReaderCmdCode.CmdStartInventory) {
            //对盘点一次，report_cmd_code=37；对连续盘点，report_cmd_code=42
            reportForInventory(reader_id, report_data, report_data_len);
        } else if (report_cmd_code == EraLinkUHFReaderCmdCode.CmdStartMultiBankAutoRead) {
            //2.2.11.	多区域自动读卡上报
            reportForMultiBankAutoRead(reader_id, report_data, report_data_len);
        } else if (report_cmd_code == EraLinkUHFReaderCmdCode.CmdStartAutoRead) {
            //2.2.8.	自动读卡上报
            reportForAutoRead(reader_id, report_data, report_data_len);
        } else if (report_cmd_code == EraLinkUHFReaderCmdCode.CmdDeviceInfoReport) {
            //2.2.5.	读写器连接上报 在读写器作为Tcp Client时，会上报设备IP、序列号信息和设备名称，这时，report_cmd_code=103，
            reportReaderConnect(reader_id, report_data, report_data_len);
        } else if (report_cmd_code == EraLinkUHFReaderCmdCode.CmdReaderCommunicationBreak) {
            //如果读写器断开，则report_cmd_code=255，report_data_len=0
            reportReaderDisconnect(reader_id);
        } else {
            reportForOthers(reader_id, message);
        }
    }

    private final AtomicInteger tagReportTotalNumber = new AtomicInteger(0);
    private final AtomicInteger statisticsIntervalTagNumber = new AtomicInteger(0);
    private static final int cmd_update_epc = 0x01;
    private static final int cmd_update_inventory_statistic = 0x02;
    private static final int cmd_report_io_failed = 0x03;
    private static final int cmd_auto_read_update = 0x04;
    private static final int cmd_update_auto_read_statistic = 0x05;
    private static final int cmd_multi_bank_auto_read_update = 0x06;
    private static final int cmd_reader_connect = 0x07;
    private static final int cmd_reader_disconnect = 0x08;
    private static final int cmd_others_report = 0xFF;
    private final Handler epcReportHandler = new EPCReportHandler(this);
    private int reader_work_role = -1; // 0, server; 1, client
    private final Hashtable<String, EPCBean> epcBeanMap = new Hashtable<>();

    private void reportForInventory(byte reader_id, final byte[] report_data, int report_data_len) {
        if (9 > report_data_len) {
            return;
        }

        tagReportTotalNumber.incrementAndGet();
        statisticsIntervalTagNumber.incrementAndGet();

        CacheNode cacheNode = CachePool.getInstance().obtain(1 + report_data_len);
        cacheNode.getBuffer()[0] = reader_id;
        System.arraycopy(report_data, 0, cacheNode.getBuffer(), 1, report_data_len);
        cacheNode.setBufferSize(1 + report_data_len);
        long cha=(System.currentTimeMillis()-preReadRfidTime);
        Log.d("ykj520","距上次读取到标签时间间隔:"+cha+"毫秒");
        preReadRfidTime=System.currentTimeMillis();
        Message message = new Message();
        message.what = cmd_update_epc;
        message.obj = cacheNode;
        epcReportHandler.sendMessage(message);
    }

    private void reportForAutoRead(byte reader_id, final byte[] report_data, int report_data_len) {
        if (1 >= report_data_len) {
            return;
        }
        CacheNode cacheNode = CachePool.getInstance().obtain(1 + report_data_len);
        cacheNode.getBuffer()[0] = reader_id;
        System.arraycopy(report_data, 0, cacheNode.getBuffer(), 1, report_data_len);
        cacheNode.setBufferSize(1 + report_data_len);

        Message message = new Message();
        message.what = cmd_auto_read_update;
        message.obj = cacheNode;
        epcReportHandler.sendMessage(message);
    }

    private void reportForMultiBankAutoRead(byte reader_id, final byte[] report_data, int report_data_len) {
        if (1 >= report_data_len) {
            return;
        }

        CacheNode cacheNode = CachePool.getInstance().obtain(1 + report_data_len);
        cacheNode.getBuffer()[0] = reader_id;
        System.arraycopy(report_data, 0, cacheNode.getBuffer(), 1, report_data_len);
        cacheNode.setBufferSize(1 + report_data_len);

        Message message = new Message();
        message.what = cmd_multi_bank_auto_read_update;
        message.obj = cacheNode;
        epcReportHandler.sendMessage(message);
    }

    private void reportReaderConnect(byte reader_id, final byte[] report_data, int report_data_len) {
        if (reader_work_role == 0) {
            return;
        }
        final String device_info = new String(report_data, 0, report_data_len);
        final String[] fields = device_info.split(",");
        ReaderBean readerBean = new ReaderBean();
        readerBean.setReaderId(reader_id);
        if (fields.length == 2) {
            readerBean.setSn(fields[0]);
            readerBean.setName(fields[1]);
        } else { // fields.length == 3
            readerBean.setIp(fields[0]);
            readerBean.setSn(fields[1]);
            readerBean.setName(fields[2]);
        }

        Message message = new Message();
        message.what = cmd_reader_connect;
        message.obj = readerBean;
        epcReportHandler.sendMessage(message);
    }

    private void reportReaderDisconnect(byte reader_id) {
        Message message = new Message();
        message.what = cmd_reader_disconnect;
        message.obj = reader_id;
        epcReportHandler.sendMessage(message);
    }

    private void reportForOthers(byte reader_id, String report) {
        Message message = new Message();
        message.what = cmd_others_report;
        message.obj = report;
        epcReportHandler.sendMessage(message);
    }

    /*操作购物车*/
    @Override
    public void addOrDivClick(int postion, int changecount) {
        if (changecount == 0) {
            productDatas.remove(postion);
            if (productDatas.size() == 0) {
                countdownTime = 0;
                TV_countdowntime.setVisibility(View.INVISIBLE);
            }
        } else {
            productDatas.get(postion).setCount(productDatas.get(postion).getCount() + changecount);
        }
        //显示
        mAdapter.notifyDataSetChanged();
        calPrice();
    }

    private static class EPCReportHandler extends Handler {
        private final WeakReference<ReadActivity> mainActivityWeakReference;

        public EPCReportHandler(ReadActivity mainActivity) {
            mainActivityWeakReference = new WeakReference<>(mainActivity);
        }

        public void handleMessage(Message msg) {
            switch (msg.what) {
                case cmd_report_io_failed:
                    //processIOFailed((Integer) msg.obj);
                    break;
                case cmd_update_epc:
                    updateInventory(msg);
                    break;
                case cmd_update_inventory_statistic:
                    //updateStatistics();
                    break;
                case cmd_multi_bank_auto_read_update:
                    //updateMultiBankAutoRead(msg);
                    break;
                case cmd_auto_read_update:
                    //updateAutoRead(msg);
                    break;
                case cmd_update_auto_read_statistic:
                    //updateAutoReadStatistics();
                    break;
                case cmd_reader_connect:
                    processReaderConnect(msg);
                    break;
                case cmd_reader_disconnect:
                    //processReaderDisconnect(msg);
                    break;
                case cmd_others_report:
                    //othersReport(msg);
                default:
                    break;
            }
        }

        private void updateInventory(Message msg) {
            ReadActivity readActivity = mainActivityWeakReference.get();
            if (readActivity == null) {
                return;
            }
            CacheNode cacheNode = (CacheNode) msg.obj;
            final EPCBean epcBean = new EPCBean();
            EPCReportDataParseUtil.parseInventoryEPCReport(cacheNode, epcBean);
            CachePool.getInstance().release(cacheNode);
            Log.i("ykj520","读取到标签EPC:"+epcBean.getEPC());
            epcBean.setCount(1);
            readActivity.addEpc(epcBean.getEPC());
          /*  EPCBean oldEpcBean = readActivity.epcBeanMap.get(epcBean.getKey());
            if (oldEpcBean != null) {
                oldEpcBean.setRssi(epcBean.getRssi());
                oldEpcBean.setAnt(epcBean.getAnt());
                oldEpcBean.setCount(oldEpcBean.getCount() + 1);
            } else {

                readActivity.epcBeanMap.put(epcBean.getKey(), epcBean);
            }*/
        }

        private void processReaderConnect(Message msg) {
            ReadActivity readActivity = mainActivityWeakReference.get();
            if (readActivity == null) {
                return;
            }
            ReaderBean readerBean = (ReaderBean) msg.obj;
            readActivity.reader_id = readerBean.getReaderId();
        }
    }
    public Map<String,List> productAndEPC=new HashMap<>();

    /**
     * 根据EPC查询商品
     * @param epc
     */
    private synchronized void addEpc(String epc) {

        if (oreadyin.size()>0&&oreadyin.get(epc)!=null){
            Log.d("ykj5201","读取到EPC:"+ epc+" 已存在商品中");
            for (ProductVo productVo : epcScanTime) {
                if (productVo.getEpc().equals(epc)){
                    productVo.setScantime(System.currentTimeMillis());
                }
            }
           return;
        }
        Log.d("ykj5201","读取到EPC:"+ epc+"查询对应商品");
        RetailProductPageReqVO vo = new RetailProductPageReqVO();
        oreadyin.put(epc,System.currentTimeMillis()+"");
        vo.setEpc(epc);
        Api.getproductByEpc(epc, new JsonCallBack<Result<String>>() {
            @Override
            public void onSuccess(Response<Result<String>> response) {
                Result<String> result = response.body();
                Log.d("ykj5201","查询EPC对应商品数据:"+JSON.toJSONString(result));
                if (result.isSucess()&&result.getData() != null) {
                    JSONObject jsonObject = JSON.parseObject(result.getData());
                    ProductVo productVos = JSON.parseObject(jsonObject.toJSONString(), ProductVo.class);
                    //设置被扫描到的时间
                    productVos.setScantime(System.currentTimeMillis());
                    //设置扫描时间
                    productVos.setEpc(epc);
                    //缓存扫描时间

                    epcScanTime.add(productVos);
                    boolean isin = false;
                    for (int i = 0; i < productDatas.size(); i++) {
                        ProductVo cateProduct = productDatas.get(i);
                        if (cateProduct.getProductId().equals(productVos.getProductId())) {
                            isin = true;
                            oreadyin.put(epc,System.currentTimeMillis()+"");
                            productDatas.get(i).setCount(productDatas.get(i).getCount() + 1);
                            break;
                        }
                    }
                    if (!isin) {
                        productVos.setCount(1);
                        oreadyin.put(epc,System.currentTimeMillis()+"");
                        productDatas.add(productVos);
                    }
                    if (productAndEPC.containsKey(productVos.getProductId())){
                        if (!productAndEPC.get(productVos.getProductId()).contains(epc)){
                            productAndEPC.get(productVos.getProductId()).add(epc);
                        }
                    }else{
                        List<String> d=new ArrayList<>();
                        d.add(epc);
                        productAndEPC.put(productVos.getProductId(),d);
                    }
                    mAdapter.notifyDataSetChanged();
                    countdownTime = (int) SharedPreferencesUtil.getData(ReadActivity.this,MyApplication.exittime,120);
                    if (productDatas.size() == 1 && productDatas.get(0).getCount() == 1) {
                        //如果刚扫第一个 开始播报语音提醒
                        playscantopaymp3();
                        handler.postDelayed(countdownRunnable, 1000); // 每秒调用一次
                    }
                    calPrice();
                }else{
                    ToastUtil.showLongToast(result.getMsg()==null?"商品异常，请联系管理员":result.getMsg());
                    oreadyin.remove(epc);
                }
            }
        });


        /*Api.getProduct(vo, new JsonCallBack<Result<String>>() {
            @Override
            public void onSuccess(Response<Result<String>> response) {
                Result<String> result = response.body();
                System.out.println(result.getData());
                if (result.getData() != null) {
                    JSONObject jsonObject = JSON.parseObject(result.getData());
                    int total = jsonObject.getIntValue("total");
                    if (total > 0) {
                        List<ProductVo> productVos = JSON.parseArray(jsonObject.getString("list"), ProductVo.class);
                        for (ProductVo productVo : productVos) {
                            boolean already=false;
                            for (ProductVo productData : productDatas) {
                                if (productData.getProductId().equals(productVo.getProductId())){
                                    already=true;
                                    break;
                                }
                            }
                            if (!already){
                                productVo.setCount(1);
                                productDatas.add(productVo);
                            }
                        }
                        mAdapter.notifyDataSetChanged();
                        calPrice();
                    }
                }
            }
        });*/
    }

    private void calPrice() {
        BigDecimal total = BigDecimal.ZERO;
        int count = 0;
        for (ProductVo productData : productDatas) {
            BigDecimal price = new BigDecimal(productData.getSalePrice()).multiply(new BigDecimal(productData.getCount()));
            total = total.add(price);
            count = count + productData.getCount();
        }
        tv_count.setText(getString(R.string.totalmoney)+ total.toString());
        product_count.setText(getString(R.string.totalcount) + count + "");
        switchEmptyView();
    }

    /*扫码枪*/
    private Handler myHandler = new Handler();
    int oldLen = 0;
    int len = 0;
    boolean isScaning = false;
    private StringBuilder sb = new StringBuilder();

    private void startScan() {
        Log.d(">>扫码>>>", ">>>>>");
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
                excCode(sb.toString());
                sb.setLength(0);
            } else {
                Log.d(">>扫码>>>", ">>sb>>>");
            }
        }
    };
    /*
     *根据条码查询商品
     */
    private void excCode(String code) {

        code = code.replaceAll("[^0-9a-zA-Z]", "");
        if(!isPureDigits(code)){
            playcheckstr();
            return;
        }
        Log.e(ReadActivity.class.getSimpleName(), "扫码===" + code);
        if (code.length() >= 24) {
            List<String> parts = StringUtils.splitByLength(code, 24);
            for (String part : parts) {
                addEpc(part);
            }
        } else {
            getproductAndAddCate(code);
        }
    }

    /**
     * 判断字符串是否为纯数字
     * @param str
     * @return
     */
    public static boolean isPureDigits(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        for (char c : str.toCharArray()) {
            if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }
    private void getproductAndAddCate(String code) {
        RetailProductPageReqVO vo = new RetailProductPageReqVO();
        vo.setBarCode(code);
        vo.setStatus(1);
        BasePopupView popupView = new XPopup.Builder(this)
                .asLoading(getString(R.string.searchproduct))
                .show();
        Api.getProduct(vo, new JsonCallBack<Result<String>>() {
            @Override
            public void onSuccess(Response<Result<String>> response) {
                popupView.dismiss();
                Result<String> result = response.body();
                System.out.println(result.getData());
                if (result.getData() != null) {
                    JSONObject jsonObject = JSON.parseObject(result.getData());
                    int total = jsonObject.getIntValue("total");
                    if (total > 0) {
                        List<ProductVo> productVos = JSON.parseArray(jsonObject.getString("list"), ProductVo.class);
                        for (ProductVo productVo : productVos) {
                            boolean already = false;
                            for (ProductVo productData : productDatas) {
                                if (productData.getProductId().equals(productVo.getProductId())) {
                                    already = true;
                                    productData.setCount(productData.getCount() + 1);
                                    break;
                                }
                            }
                            if (!already) {
                                productVo.setCount(1);
                                productDatas.add(productVo);
                            }
                            //如果多个相同条码商品 只选择第一个
                            break;
                        }
                        mAdapter.notifyDataSetChanged();
                        countdownTime = (int) SharedPreferencesUtil.getData(ReadActivity.this,MyApplication.exittime,120);
                        if (productDatas.size() == 1 && productDatas.get(0).getCount() == 1) {
                            //如果刚扫第一个 开始播报语音提醒
                            playscantopaymp3();
                            handler.postDelayed(countdownRunnable, 1000); // 每秒调用一次
                        }
                        calPrice();
                    } else {
                        showToast(getString(R.string.noproduct));
                    }
                }
            }

            @Override
            public void onError(Response<Result<String>> response) {
                super.onError(response);
                popupView.dismiss();
            }
        });
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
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



    public void playscantopaymp3() {
        AudioPlayManager.getInstance().playSound(R.raw.scanpaytip);

    }

    public void playclearpaymp3() {
        AudioPlayManager.getInstance().playSound(R.raw.clearcate);
    }

    /**
     * 播放扫码错误提醒
     */
    public void playcheckstr() {
        AudioPlayManager.getInstance().playSound(R.raw.checkscanstr);
    }
  private void getbanner(){
        if (System.currentTimeMillis()-preGetBanner<1000*60*10){
            return;
        }
        Api.getbanner(new JsonCallBack<Result<List<StoreBanner>>>(){
            @Override
            public void onFinish() {
                super.onFinish();
            }

            @Override
            public void onSuccess(Response<Result<List<StoreBanner>>> response) {
                if (response.isSuccessful()){
                    storeBanners=response.body().getData();
                    if (storeBanners!=null&&storeBanners.size()>0){
                        banners.clear();
                        for (StoreBanner storeBanner : storeBanners) {
                            banners.addAll(JSON.parseArray(storeBanner.getFileUrls(),String.class));
                        }
                        emptyVPAdapter.notifyDataSetChanged();
                        switchEmptyView();
                    }
                }
                preGetBanner=System.currentTimeMillis();
            }
        });
  }
    @Override
    protected void onResume() {
        super.onResume();
        if (uhfReaderInterface!=null){
            inventoryOnceAction();
        }
    }

    public  void switchEmptyView() {
        if (productDatas.size() == 0) {
            rc_list.setVisibility(View.GONE);
            empty_viewpager.setVisibility(View.VISIBLE);
        } else {
            rc_list.setVisibility(View.VISIBLE);
            empty_viewpager.setVisibility(View.GONE);
        }
    }

    // 自动播放相关配置
    private static final int MSG_AUTO_PLAY = 100; // 自动播放消息标识
    private static final long AUTO_PLAY_INTERVAL = 5000; // 自动播放间隔（3秒）
    private AutoPlayHandler mAutoPlayHandler; // 弱引用Handler，避免内存泄漏
    private boolean isAutoPlay = true; // 是否开启自动播放
    static class AutoPlayHandler extends Handler {
        private WeakReference<ReadActivity> mActivityRef;

        public AutoPlayHandler(ReadActivity activity) {
            mActivityRef = new WeakReference<>(activity);
        }

        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            ReadActivity activity = mActivityRef.get();
            if (activity == null || !activity.isAutoPlay) {
                return;
            }
            if (activity.banners.size()==0){
                activity.getbanner();
                return;
            }
            if (msg.what == MSG_AUTO_PLAY) {
                // 切换到下一页
                int currentPos = activity.empty_viewpager.getCurrentItem();
                Log.i("ykj520",currentPos+"");
                if ((currentPos+1)==activity.banners.size()){
                    activity.empty_viewpager.setCurrentItem(0, true); // true：带动画
                    //一轮循环完  开始重新请求数据进行更新
                    activity.getbanner();
                }else{
                    activity.empty_viewpager.setCurrentItem(currentPos + 1, true); // true：带动画
                }
                // 继续发送延时消息，实现循环播放
                sendEmptyMessageDelayed(MSG_AUTO_PLAY, AUTO_PLAY_INTERVAL);
            }
        }
    }

}
