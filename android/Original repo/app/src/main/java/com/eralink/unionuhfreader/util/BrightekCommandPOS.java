package com.eralink.unionuhfreader.util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;

public class BrightekCommandPOS {

    //默认字符编码GBK
    private static String strDefaultEncoding ="GBK";

    /***
     * 初始化打印
     * @return byte[]
     */
    public  static  byte[] PrinterInit_1B40(){

        return  new byte[]{0x1b,0x40};
    }


    /***
     * 打印并换行
     * @return byte[]
     */
    public static  byte[] PrintAndFeedLine_0A(){

        return  new byte[]{0x0a};
    }

    /***
     * 打印并走纸
     * @param n 0≤n≤255
     * @return byte[]
     */
    public static  byte[] PrintAndFeedPaper_1B4A(int n){


        if(n>255){
            int iFeedLength=n;
            int iLen = 255;
            int   iBlockLen = 0;
            byte[] bData = {0x1b,0x4a,0x18};
            CommandData commandData = new CommandData();
            while (iFeedLength>0)
            {
                iBlockLen = Math.min(iLen, iFeedLength);
                bData[2] = (byte)iBlockLen;
                commandData.addData(bData);
                iFeedLength -= iBlockLen;
            }

            return  commandData.getData();

        }else{

            return  new byte[]{0x1b,0x4a,(byte)n};

        }




    }

    /***
     * 打印并走纸n行
     * @param n 0≤n≤255
     * @return byte[]
     */

    public static  byte[] PrintAndFeedLine_1B64(int n){

        return  new byte[]{0x1b,0x64,(byte)n};


    }

    /***
     * 选择打印模式
     * @param n 0≤n≤255
     * @return byte[]
     */

    public static  byte[] SelectPrintMode_1B21(int n){

        return  new byte[]{0x1b,0x21,(byte)n};

    }

    /***
     *选择字符字体
     * @param n n = 0, 1, 48, 49
     * @return byte[]
     */


    public static byte[] SetFontType_1B4D(int n){


        return  new byte[]{0x1b,0x4d,(byte)n};
    }


    /***
     * 设置汉字模式
     * @return byte[]
     */
    public static  byte[] SetChineseMode_1C26(){

        return  new byte[]{0x1c,0x26};
    }

    /***
     * 取消汉字模式，设置ASCII模式
     * @return byte[]
     */
    public static  byte[] SetAsciiMode_1C2E(){

        return  new byte[]{0x1c,0x2e};
    }

    /**
     * 1B 74 选择字符代码表 选择代码页
     * @param n
     * @return
     */
    public static byte[] SelectCodePage_1B74(int n) {


        return new byte[]{0x1B, 0x74,(byte)n};
    }

    /***
     * 设置对齐方式
     * @param n n=0,1,2 48,49,50
     * @return byte[]
     */

    public static  byte[] SetTextAlign_1B61(int n){


        return  new byte[]{0x1b,0x61,(byte)n};
    }


    /***
     *  设置默认行间距
     * @return byte[]
     */
    public static  byte[] SetRowSpacing_1B32(){


        return  new byte[]{0x1b,0x32};
    }

    /***
     * 设置行间距
     * @param n 0≤n≤255。n 少于 24 时，行间距为 0。
     * @return byte[]
     */
    public static  byte[] SetRowSpacing_1B33(int n){


        return  new byte[]{0x1b,0x33,(byte)n};
    }

    /***
     * 设置字符右间距
     * @param n 0≤n≤255，默认 n=0。
     * @return byte[]
     */

    public static byte[] SetCharRightSpacing_1B20(int n){


        return  new byte[]{0x1b,0x20,(byte)n};
    }

    /***
     * 设置左边距
     * @param n 0≤nL≤255，0≤nH≤255.默认 nL=0，nH=0
     * @return byte[]
     */
    public static byte[] SetLeftSpacing_1D4C(int n){


        return  new byte[]{0x1D,0x4C,(byte)(n%256),(byte)(n/256)};
    }


    /***
     * 设置打印区域宽度
     * @param n 0 ≤ nL ≤ 255 ；0 ≤ nH ≤ 255
     * @return byte[]
     */
    public static  byte[] SetPrintAreaWidth_1D57(int n){


        return  new byte[]{0x1D,0x57,(byte)(n%256),(byte)(n/256)};
    }


    /***
     * 字体缩放
     * @param width 0-7
     * @param height 0-7
     * @return byte[]
     */

    public static  byte[] SetFontScale_1D21(int width,int height){

        if(width>7||width<0)
            width =0;
        if(height>7||height<0)
            height=0;
        int a =0;
        a|=(16*width);
        a|=height;

        return new byte[]{0x1d,0x21,(byte)a};



        //  byte[] dataWidth = new byte[]{0x00,0x10,0x20,0x30,0x40,0x50,0x60,0x70};
        //  byte[] dataHeight = new byte[]{0x00,0x01,0x02,0x03,0x04,0x05,0x06,0x07};
        // return  new byte[]{0x1d,0x21,(byte)(dataWidth[width]|dataHeight[height])};
    }


    /***
     * 选择/取消下划线模式
     * @param n 0，48 取消下划线模式 1，49 选择下划线模式(1 点宽) 2，50 选择下划线模式(2 点宽)
     * @return byte[]
     */
    public static byte[] SetUnderLine_1B2D(int n){

        return  new byte[]{0x1b,0x2d,(byte)n};
    }


    /***
     * 取消/设置反白打印
     * @param n 0 1
     * @return byte[]
     */
    public static byte[] SetBlackOrWhiteMode_1B42(int n){


        return  new byte[]{0x1b,0x42,(byte)n};
    }

    /***
     * 【设置/取消颠倒打印
     * @param n 0 1
     * @return byte[]
     */
    public static  byte[] SetUpsideOrDownMode_1B7B(int n){

        return  new byte[]{0x1b,0x7b,(byte)n};
    }

    /***
     * 选择切纸模式并切纸
     * @param m m = 0，48，1，49 66
     * @param n 0≤n≤255
     * @return byte[]
     */

    public static  byte[] SetCutter_1D56(int m,int n){

        if(m==0||m==1){


            return  new byte[]{0x1d,0x56,(byte)m};
        }else if (m==66){

            return  new byte[]{0x1d,0x56,0x42,(byte)n};

        }else{


            return  new byte[]{0x1d,0x56,0x01};
        }


    }

    /***
     * 设置条码宽度
     * @param n 2 3 4
     * @return byte[]
     */

    public static byte[] SetBarcodeWidth_1D77(int n){

        return  new byte[]{0x1d,0x77,(byte)n};

    }
    /***
     * 设置条码高度
     * @param n  0≤n≤255，默认 n=162。
     * @return byte[]
     */

    public static byte[] SetBarcodeHeight_1D68(int n){

        return  new byte[]{0x1d,0x68,(byte)n};

    }

    /***
     * 设置 HRI 字符打印位置
     * @param n 0≤n≤3, 48≤n≤51
     * @return byte[]
     */

    public static byte[] SetBarcodeHriPos_1D48(int n){


        return  new byte[]{0x1d,0x48,(byte)n};
    }

    /***
     * 打印一维码
     * @param strData 一维码数据
     * @param barType 一维码类型
     * @return byte[]
     */
    public static byte[] PrintBarCode_1D6B(String strData,int barType){

        byte[] dataNull =new byte[]{0x0a};
        byte[]  strByte = strData.getBytes();
        int iLen = strByte.length+4;
        int iStrLen = strByte.length;
        byte[] retByte = new byte[iLen];
        int iIndex=0;

        if(strByte.length>0){
            retByte[iIndex++]=0x1d;
            retByte[iIndex++]=0x6b;
            if(barType>'J'||barType<'A'){//类型错误

                retByte[iIndex++]='I';//默认code128
            }else{
                retByte[iIndex++]=(byte)barType;
            }
            retByte[iIndex++] = (byte)(iStrLen&0xff);

            for (byte b:strByte){
                retByte[iIndex++] = b;

            }

            return retByte;


        }else
            return dataNull;


    }

    /**
     * 打印nvlogo
     * @param n logo位置
     * @param m 0≤m≤3 , 48≤m≤51 正常 倍高 倍宽 倍高宽
     * @return byte[]
     */
    public static byte[] PrintNvLogo(int n ,int m){

        return new byte[]{0x1c,0x70,(byte)n,(byte)m};

    }

    /***
     * 打开钱箱
     * @param m m = 0, 1, 48, 49
     * @param t1 0 ≤ t1 ≤ 255
     * @param t2 0 ≤ t2 ≤ 255
     * @return byte[]
     */
    public static byte[] OpenCashDrawer_1B70(int m,int t1,int t2){

        return  new byte[]{0x1b,0x70,(byte)m,(byte)t1,(byte)t2};


    }

    /***
     * 实时产生钱箱开启脉冲
     * @param m m = 0, 1
     * @param t 1 ≤ t≤ 8
     * @return byte[]
     */
    public static byte[] OpenCashDrawer_1B7001(int m,int t){

        return  new byte[]{0x1b,0x70,0x01,(byte)m,(byte)t};


    }

    /**
     * 查询实时状态，详情查看编程手册
     * @param n 1≤n≤4
     * @return byte[]
     */
    public static byte[] QueryState_1004(int n){


        return new byte[]{0x10, 0x04,(byte)n};
    }


    public static byte[] PrintHorTable_1B44(int[] pos,String ...strings){


        return  PrintHorTable_1B44(strDefaultEncoding,pos,strings);

    }
    /***
     * 横向制表
     * @param pos 列数
     * @param strings 数据
     * @return byte[]
     */
    public static byte[] PrintHorTable_1B44(String encoding,int[] pos,String ...strings){
        byte[] dataNull =new byte[]{0x0a};
        if(pos!=null){


            int posLen = pos.length;
            int strLen = strings.length;

            if(posLen>0){//至少一个位置
                if(strLen==posLen){//确保长度相等
                    //判断位置与字符数组相等
                    if(pos[0]==0)//确保首位是从1开始的
                        pos[0]=1;

                    List<byte[]> listStrSData = new ArrayList<>();
                    //计算数据长度
                    int iDataLen =0;
                    byte[] strData=new byte[]{0x2d};

                    for(String str:strings){
                        try {
                            strData = str.getBytes(encoding);
                        } catch (UnsupportedEncodingException e) {
                            e.printStackTrace();
                        }
                        iDataLen+=strData.length;
                        listStrSData.add(strData);
                    }
                    CommandData commandData = new CommandData();
                    int iUseLen = 0;
                    commandData.addData(0x1b);
                    commandData.addData(0x44);
                    for (int p:pos){

                        commandData.addData(p);
                    }
                    commandData.addData(0x00);

                    int datalen =0;
                    int i=0;
                    for (byte[] bData:listStrSData){

                        commandData.addData(0x09);
                        datalen = bData.length;
                        for (byte b:bData){
                            commandData.addData(b);
                        }

                        //判断一下两个长度,如果字符长度超出下一个位置，另起一行打印
                        if(i<posLen-1){
                            int charLen = pos[i+1]-pos[i];
                            if(charLen<=datalen){

                                //重新一行
                                commandData.addData(0x0a);
                                commandData.addData(0x1b);
                                commandData.addData(0x44);

                                for(int i2=i+1;i2<posLen;i2++){
                                    commandData.addData(pos[i2]);

                                }
                                commandData.addData(0x00);

                            }
                        }
                        i++;

                    }
                    commandData.addData(0x0a);
                    return  commandData.getData();


                }







            }



        }else{


            return dataNull;
        }

        return  dataNull;
    }


    /**
     * 播放指定的内置语言(某些机器支持)
     * @param n 0 ≤ n ≤ 15
     * @param m 0 ≤ m ≤ 222
     * @return byte[]
     */
    public  static  byte[] PlayVoice_1F12(int n,int m){

        return  new byte[]{0x1F,0x12,(byte)n,(byte)m};

    }

    /**
     * 人民币金额语音播放
     * 此指令最大支持的人民币金额到百万级，小数点后最多支持 2 位，也就是最大支
     * 持到 9999999.99 元的金额发音。
     * @param str
     * @return
     */
    public static byte[] PlayVoiceRMB_1F13(String str){

        byte[] dataNull  = new byte[]{0x0a};

        byte[] dataStr = str.getBytes();
        int dataLen = dataStr.length;
        if(dataLen>0){
            byte[] dataRet = new byte[dataLen+3];
            int i=0;
            dataRet[i++] = 0x1f;
            dataRet[i++]=0x13;
            dataRet[i++]=(byte)dataLen;

            for (byte b:dataStr){

                dataRet[i++]=b;
            }


            return dataRet;

        }



        return dataNull;
    }




    public static byte[] PrintQrCode_1F1C(String strData,int a,int b){


        return  PrintQrCode_1F1C(strDefaultEncoding,strData,a,b);
    }
    /****
     * 打印二维码1
     * @param strData 二维码数据
     * @param a 1 ≤ a ≤ 8
     * @param b 0 ≤ b ≤ 3
     * @return byte[]
     */
    public static byte[] PrintQrCode_1F1C(String strEncoding,String strData,int a,int b){


        byte[] dataNull =new byte[]{0x0a};

        byte[] dataStr=null;
        byte[] dataRet=null;
        int iIndex=0;
        try {
            dataStr = strData.getBytes(strEncoding);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();

        }

        if(dataStr==null){
            return  dataNull;

        }else{
            int iDataLen = dataStr.length;
            dataRet = new byte[iDataLen+7];
            dataRet[iIndex++] = 0x1f;
            dataRet[iIndex++] = 0x1c;
            dataRet[iIndex++] = (byte)a;
            dataRet[iIndex++] = (byte)b;
            dataRet[iIndex++] = (byte)(iDataLen%256);
            dataRet[iIndex++] = (byte)(iDataLen/256);

            for (byte b1 : dataStr) {
                dataRet[iIndex++] = b1;
            }
            dataRet[iIndex]=0x0a;



        }

        return  dataRet;
    }

    /**
     * 打印二维码2
     * @param strData 二维码数据
     * @param v 0 ≤ v ≤ 40
     * @param k 0 ≤ k ≤ 3
     * @param y 1 ≤ y ≤ 8
     * @return byte[]
     */
    public static  byte[]  PrintQrCode_1B5A(String strData,int v ,int k,int y){


        return PrintQrCode_1B5A(strDefaultEncoding,strData,v,k,y);
    }
    public static  byte[] PrintQrCode_1B5A(String strEncoding,String strData,int v ,int k,int y){

        byte[] dataNull =new byte[]{0x0a};

        byte[] dataStr=null;
        byte[] dataRet=null;
        int iIndex=0;
        try {
            dataStr = strData.getBytes(strEncoding);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();

        }

        if(dataStr==null){
            return  dataNull;

        }else{
            int iDataLen = dataStr.length;
            dataRet = new byte[iDataLen+8];
            dataRet[iIndex++] = 0x1b;
            dataRet[iIndex++] = 0x5a;
            dataRet[iIndex++] = (byte)v;
            dataRet[iIndex++] = (byte)k;
            dataRet[iIndex++] = (byte)y;
            dataRet[iIndex++] = (byte)(iDataLen%256);
            dataRet[iIndex++] = (byte)(iDataLen/256);

            for (byte b : dataStr) {
                dataRet[iIndex++] = b;
            }
            dataRet[iIndex]=0x0a;



        }

        return  dataRet;
    }

    /***
     * 字体缩放
     * @param width 0-7
     * @param height 0-7
     * @return byte[]
     */
//
//    public static  byte[] setFontScale_1D21(int width,int height){
//
//        if(width>7||width<0)
//            width =0;
//        if(height>7||height<0)
//            height=0;
//
//        byte[] dataWidth = new byte[]{0x00,0x10,0x20,0x30,0x40,0x50,0x60,0x70};
//        byte[] dataHeight = new byte[]{0x00,0x01,0x02,0x03,0x04,0x05,0x06,0x07};
//
//
//        return  new byte[]{0x1d,0x021,(byte)(dataWidth[width]|dataHeight[height])};
//    }


    /**
     * 设置字体加粗
     * @param n 0不加粗。1加粗
     * @return byte[]
     */
    public static  byte[] SetFontBold_1B45(int n){

        return  new byte[]{0x1b,0x45,(byte)n};
    }


    /**
     * QR 码打印一(某些机型支持)
     *
     * @param a    a 的值是指设置 QR 码图形模块的类型到[a 点 × a 点]。
     * @param b    b 的值是指设置 QR 码的错误校正水平误差。
     * @param data 打印数据
     * @return
     */
    public static byte[] PrintQr_1F1C(int a, int b, String data){

        return  PrintQr_1F1C(a,b,data,strDefaultEncoding);
    }
    public static byte[] PrintQr_1F1C(int a, int b, String data,String steEncoding) {

        byte[] dataStr = null;
        try {
            dataStr = data.getBytes(steEncoding);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        if (null == dataStr) {


            dataStr = new byte[]{0x31, 0x32, 0x33};

        }

        int reLength = dataStr.length + 6;

        byte[] reData = new byte[reLength];

        int iRe = 0;
        reData[iRe++] = 0x1F;
        reData[iRe++] = 0x1C;
        reData[iRe++] = (byte) a;
        reData[iRe++] = (byte) b;
        reData[iRe++] = (byte) (dataStr.length % 256);
        reData[iRe++] = (byte) (dataStr.length / 256);

        for (byte y : dataStr
        ) {
            reData[iRe++] = y;
        }

        return reData;

    }

    /**
     * 打印二维码 ，新版本M(某些机型支持)
     *
     * @param v    v 是指定 QR 码的版本号，如不符合规则，会自动适配。v 的值为 0 则表示由系统根 据 QR 码数据自动分配。
     * @param k    k 的值是指设置 QR 码的错误校正水平误差
     * @param y    、y 的值是指设置 QR 码图形模块的类型到[y 点 × y 点]。,二维码大小
     * @param data 打印数据
     * @return
     */
    public static byte[] PrintQr_1B5A(int v, int k, int y, String data){

        return  PrintQr_1B5A(v,k,y,data,strDefaultEncoding);
    }
    public static byte[] PrintQr_1B5A(int v, int k, int y, String data,String strEncodig) {


        byte[] dataStr = null;
        try {
            dataStr = data.getBytes(strEncodig);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        if (null == dataStr) {


            dataStr = new byte[]{0x31, 0x32, 0x33};

        }

        int reLength = dataStr.length + 7;

        byte[] reData = new byte[reLength];

        int iRe = 0;
        reData[iRe++] = 0x1B;
        reData[iRe++] = 0x5A;
        reData[iRe++] = (byte) v;
        reData[iRe++] = (byte) k;
        reData[iRe++] = (byte) y;
        reData[iRe++] = (byte) (dataStr.length % 256);
        reData[iRe++] = (byte) (dataStr.length / 256);

        for (byte b : dataStr
        ) {
            reData[iRe++] = b;
        }


        return reData;
    }


    /**
     * 设置打开双二维码支持，或者左边二维码，右边文字的功能支持。(某些机型支持)
     * 此只有新版 M 系列打印机支持。
     */

    public static byte[] OpenDoubleQr_1F9A9A() {
        return new byte[]{0x1f, (byte) 0x9a, (byte) 0x9a};
    }


    /***
     *设置双二维码或者二维码与文字之间的间隙(某些机型支持)
     * 此命令只有新版 M 系列打印机支持。
     * @param n  n 的值为（0<=n<=64）。
     * @return
     */
    public static byte[] SetDoubleQrGap_1F9B(int n) {
        return new byte[]{0x1f, (byte) 0x9b, (byte) n};
    }

    /**
     * 【设置双二维码等特殊打印之间的位置关系(某些机型支持)
     * 1、设置双二维码小的这个针对大的这个，或者文字针对二维码的打印位置功能。
     * 2、n 的值有 3 个。0x30：上面对齐方式； 0x31：中间对齐方式； 0x32：底部对齐方式。
     * 3、此命令只有新版 M 系列打印机支持。
     *
     * @param n
     * @return
     */
    public static byte[] SetDoubleQrPos_1F9C(byte n) {


        return new byte[]{0x1f, (byte) 0x9c, n};


    }


    /**
     * 特殊功能的打印二维码指令(某些机型支持)
     *
     * @param a1、a1 表示版本号,等于零可以自动选择
     * @param a2    a2 为放大倍数，1~8 倍
     * @param a3    a3 为纠错级别 1~4 倍。
     * @param data  二维码数据。
     * @return
     */
    public static byte[] PrintDoubleQr_1F9F(int a1, int a2, int a3, String data){


        return PrintDoubleQr_1F9F( a1,  a2,  a3,  data,strDefaultEncoding);
    }
    public static byte[] PrintDoubleQr_1F9F(int a1, int a2, int a3, String data,String strEncoding) {

        byte[] dataStr = null;
        try {
            dataStr = data.getBytes(strEncoding);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        if (null == dataStr) {
            //防止输入空内容
            dataStr = new byte[]{0x31, 0x32, 0x0a};
        }
        int dataLength = dataStr.length + 6;

        byte[] reData = new byte[dataLength];
        int iRe = 0;
        reData[iRe++] = 0x1f;
        reData[iRe++] = (byte) 0x9f;
        reData[iRe++] = (byte) a1;
        reData[iRe++] = (byte) a2;
        reData[iRe++] = (byte) a3;
        reData[iRe++] = (byte) dataStr.length;//数据长度

        for (byte b : dataStr) {
            reData[iRe++] = b;
        }
        return reData;
    }

    /**
     * 特殊功能的打印二维码右边文字指令(某些机型支持)
     *
     * @param data ,打印的字符（可打印字符，POS 命令字符等）。
     * @return
     */
    public static byte[] SetDoubleQrRightString_1F9D(String data){

        return SetDoubleQrRightString_1F9D(data,strDefaultEncoding);
    }
    public static byte[] SetDoubleQrRightString_1F9D(String data,String strEncoding) {

        byte[] dataStr = null;
        try {
            dataStr = data.getBytes(strEncoding);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        if (null == dataStr) {
            //防止输入空内容
            dataStr = new byte[]{0x31, 0x32, 0x0a};
        }

        int dataLength = dataStr.length + 3;
        byte[] reData = new byte[dataLength];
        int iRe = 0;
        reData[iRe++] = 0x1f;
        reData[iRe++] = (byte) 0x9d;
        reData[iRe++] = (byte) dataStr.length;


        for (byte b : dataStr) {
            reData[iRe++] = b;
        }


        return reData;

    }


    /**
     * 特殊功能的打印二维码右边文字指令(某些机型支持)
     * (实例文字放大居中等)
     *
     * @return
     */

    public static byte[] TestDoubleQr_1F9D() {

        String data = "ABDC\n";

        byte[] dataStr1 = null; //左边文字
        byte[] dataStr2 = null;//居中文字
        byte[] dataStr3 = null;//右边文字
        //赋值

        try {
            dataStr1 = data.getBytes(strDefaultEncoding);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        data = "ABDC\n";
        try {
            dataStr2 = data.getBytes(strDefaultEncoding);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        data = "ABDC\n";
        try {
            dataStr3 = data.getBytes(strDefaultEncoding);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        byte[] dataStrLeftComm = {0x1b, 0x61, 0x30};//居左指令
        byte[] dataStrCenterComm = {0x1b, 0x61, 0x31};//居中指令
        byte[] dataStrRightComm = {0x1b, 0x61, 0x32};//居右指令

        byte[] dataStrScaleWidthComm = {0x1b, 0x21, 0x10};
        // byte[] dataStrScaleHeightComm = {0x1b,0x21,0x10};
        // byte[] dataStrScaleWidthHeightComm = {0x1d,0x21,0x20};

        if(dataStr1==null||dataStr2==null||dataStr3==null)
            return new byte[]{0x0A};



        byte[] reData = new byte[3 + 3 + dataStr1.length + dataStr2.length + dataStr3.length];
        int iRe = 0;
        for (byte b : dataStrScaleWidthComm) {
            reData[iRe++] = b;
        }
        reData[iRe++] = 0x1f;
        reData[iRe++] = (byte) 0x9d;
        reData[iRe++] = (byte) (reData.length - 6);


        for (byte b : dataStr1) {
            reData[iRe++] = b;
        }


        for (byte b : dataStr2) {
            reData[iRe++] = b;
        }


        for (byte b : dataStr3) {
            reData[iRe++] = b;
        }

        return reData;

    }
}
