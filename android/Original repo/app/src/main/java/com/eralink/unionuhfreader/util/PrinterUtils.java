package com.eralink.unionuhfreader.util;

import android.text.TextUtils;

import com.brightek.thermallibrary.PrinterManager.WHPrinterManager;
import com.brightek.whotherlib.Comm.CommString;
import com.brightek.whotherlib.Comm.SharedPreManager;
import com.eralink.unionuhfreader.bean.BrightekCommandM;
import com.eralink.unionuhfreader.bean.CommandData;
import com.eralink.unionuhfreader.bean.TSPLCommand;
import com.eralink.unionuhfreader.bean.TSPLStruct;
import com.google.zxing.common.StringUtils;

public class PrinterUtils {
    private int xPos, yPos,  xWidth,yHeight;

    /**
     * 打印价签纸
     */
    private void PrintLabel_40x20(){
        TSPLStruct tsplStruct = getCurrentConfig();
        String strTmp;
        CommandData pPData = new CommandData();

        pPData.addData(TSPLCommand.size(40, 20));
        pPData.addData((TSPLCommand.direction(tsplStruct.getPrintDir())));
        pPData.addData((TSPLCommand.reference(0,0)));
        pPData.addData((TSPLCommand.gap(tsplStruct.getGap_m(),tsplStruct.getGap_n())));
        pPData.addData((TSPLCommand.offSet(tsplStruct.getOffSet())));
        pPData.addData((TSPLCommand.speed(tsplStruct.getPrintSpeed())));
        pPData.addData((TSPLCommand.density(tsplStruct.getPrintLevel())));
        pPData.addData((TSPLCommand.cls_ClearBuffer()));
        strTmp = TSPLCommand.text(35 + (280 - 6 * 24 * 2) / 2, 10, "TSS24.BF2", 0, 2, 2, "货架标签标签");
        pPData.addData(strTmp);

        pPData.addData("CODEPAGE 101\r\n");

        strTmp = "取件号912881111111111111";
        xPos = 35 + (280 - 11 * 12) / 2;
        xPos = 10;
        yPos = 10 + 24 * 2 + 48;
        strTmp = TSPLCommand.text(xPos, yPos, "TSS24.BF2", 0, 1, 1, strTmp);
        pPData.addData(strTmp);

        pPData.addData((TSPLCommand.print(tsplStruct.getPrintTimes())));

        WHPrinterManager.getInstance().sendData(pPData.getData());
    }

    private TSPLStruct getCurrentConfig(){
        TSPLStruct tsplStruct=new TSPLStruct();
        String strTmp;
        /*if(rBtn_PrintDir0.isChecked()){

            tsplStruct.setPrintDir(0);
        }

        if(rBtn_PrintDir1.isChecked()){
            tsplStruct.setPrintDir(1);
        }

        tsplStruct.setPrintLevel(spinnerPrintLevel.getSelectedItemPosition()+1);
        tsplStruct.setPrintLevel(spinnerPrintSpeed.getSelectedItemPosition()+1);


        {
            strTmp  = edit_OffSet.getText().toString();
            if(!strTmp.isEmpty()){
                tsplStruct.setOffSet(Integer.parseInt(strTmp));

            }
        }

        {
            strTmp  = edit_PrintTimes.getText().toString();
            if(!strTmp.isEmpty()){
                tsplStruct.setPrintTimes(Integer.parseInt(strTmp));

            }
        }

        {
            strTmp  = edit_Gap_m.getText().toString();
            if(!strTmp.isEmpty()){
                tsplStruct.setGap_m(Integer.parseInt(strTmp));

            }

        }
        {
            strTmp  = edit_Gap_n.getText().toString();
            if(!strTmp.isEmpty()){
                tsplStruct.setGap_n(Integer.parseInt(strTmp));

            }

        }*/

        return  tsplStruct;

    }
    public  final static int qrCode = 0;
    public  final static int pdf417 = 1;
    public static int[] barCodetypes2 = new int[]{65, 66, 67, 68, 69, 70, 71, 72, 73, pdf417, qrCode};//条码类型，最后的两个是自定义的
    public static String[] barCodeStrings2 = new String[]{"UPC-A", "UPC-E", "EAN13", "EAN8", "CODE39",
            "INTERLEAVED 25", "CODE BAR", "CODE93", "CODE128", "PDF417", "QR CODE"};
    public  void PrintBarCode2(String data2 ,int codeType2,String s2,int width,int  height){
        int hri2;
        hri2 = Integer.parseInt(SharedPreManager.getInstance().GetData(CommString.prefHriPositionSelected, "2"));
        if (!TextUtils.isEmpty(s2)){
            sendStringDataBySingle(s2 + "\n\n");
        }
        if (codeType2 == pdf417) {//417

            sendDataBySingle(BrightekCommandM.t1d77(3));//宽度
            sendDataBySingle(BrightekCommandM.t1d28Pdf417(data2));
            sendDataBySingle(BrightekCommandM.t1d77(2));//宽度
        } else if (codeType2 == qrCode) {//QR

            String strQr = data2;
            int qr = 2;
            if (strQr.length() > 0) {

                qr = Integer.parseInt(strQr);

            }
            sendDataBySingle(BrightekCommandM.t1b61(1));
            sendDataBySingle(BrightekCommandM.t1d77(qr));//一维码窄条尺寸的三倍，默认为2
            sendDataBySingle(BrightekCommandM.t1d28Qr(data2));
            sendDataBySingle(BrightekCommandM.t1d77(2));//一维码窄条尺寸的三倍，默认为2
            sendDataBySingle(BrightekCommandM.t1b61(0));
        } else {//一维码
            sendDataBySingle(BrightekCommandM.t1d77(width));
            sendDataBySingle(BrightekCommandM.t1d68(height));
            sendDataBySingle(BrightekCommandM.t1d48(hri2));
            sendDataBySingle(BrightekCommandM.t1d6b(codeType2, data2));

        }
        sendDataBySingle(BrightekCommandM.t1b4a(80));
    }
    public void sendStringDataBySingle(String data) {

        WHPrinterManager.getInstance().sendDataBySingle(data);

    }
    //在单例线程池上发送数据
    public void sendDataBySingle(String data){
        sendStringDataBySingle(data);

    }
    //在单例线程池上发送数据
    public void sendDataBySingle(byte[] data) {

        WHPrinterManager.getInstance().sendDataBySingle(data);
    }
}
