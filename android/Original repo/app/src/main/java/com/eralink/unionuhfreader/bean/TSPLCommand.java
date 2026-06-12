package com.eralink.unionuhfreader.bean;

import java.util.List;
import java.util.Locale;

public class TSPLCommand {



    public static String printSelfPage(){


        return "SELFTEST\r\n";
    }
    public  static String gotoNexLabel(){


        return "FORMFEED\r\n";
    }

    public static  String feedPaper(int length){


        return  String.format(Locale.ENGLISH,"FEED %d\r\n", length);

    }
    public static  String backFeedPaper(int length){


        return  String.format(Locale.ENGLISH,"BACKFEED %d\r\n", length);

    }

    public static String size(double width, double height){


        return  String.format(Locale.ENGLISH,"SIZE %.0f mm,%.0f mm\r\n", width,height);
    }
    public static String gap(double m,double n){

        return  String.format(Locale.ENGLISH,"GAP %.0f mm,%.0f mm\r\n", m,n);
    }

    public static String offSet(double m){

        return  String.format(Locale.ENGLISH,"OFFSET %.0f mm\r\n", m);

    }

    public static String speed(int n){

        return  String.format(Locale.ENGLISH,"SPEED %d\r\n", n);
    }

    public static String density(int n){

        return  String.format(Locale.ENGLISH,"DENSITY %d\r\n", n);
    }

    public static String direction(int n){


        return  String.format(Locale.ENGLISH,"DIRECTION %d\r\n", n);
    }

    public static String reference(int x,int y){

        return  String.format(Locale.ENGLISH,"REFERENCE %d,%d\r\n", x,y);
    }
    public static String codePage(int n){


        return  String.format(Locale.ENGLISH,"CODEPAGE %d\r\n", n);
    }

    public static String cls_ClearBuffer(){


        return  "CLS\r\n";
    }

    public static String feed(int n){


        return  String.format(Locale.ENGLISH,"FEED %d\r\n", n);
    }

    public static String backFeed(int n){


        return  String.format(Locale.ENGLISH,"BACKFEED %d\r\n", n);
    }
    public static String formFeed(){


        return  "FORMFEED\r\n";
    }

    public static String print(int m,int n){

        return  String.format(Locale.ENGLISH,"PRINT %d,%d\r\n", m,n);

    }
    public static String print(int m){

        return  print(m,1);

    }

    public static  String sound(int level,int interval){

        return  String.format(Locale.ENGLISH,"SOUND %d,%d\r\n", level,interval);

    }

    public static String bar(int x,int y,int width,int height){

        return  String.format(Locale.ENGLISH,"BAR %d,%d,%d,%d\r\n", x,y,width,height);
    }

    public static String barcode(int X, int Y, String codetype, int height, int humanreadable, int rotation, int narrow, int wide, String  data){

        return    String.format(Locale.getDefault(),"BARCODE %d,%d,\"%s\",%d,%d,%d,%d,%d,\"%s\"\r\n",
                X, Y,
                codetype, height,
                humanreadable, rotation,
                narrow, wide,
                data);
    }

    public static String box(int x_start, int y_start, int  x_end, int y_end, int lineThickness){

        return   String.format(Locale.ENGLISH,"BOX %d,%d,%d,%d,%d\r\n", x_start, y_start, x_end, y_end, lineThickness);

    }
    public static String erase(int x_start, int y_start, int  x_width, int y_height) {//清除影像缓冲区中指定大小的区域


        return   String.format(Locale.ENGLISH,"ERASE %d,%d,%d,%d\r\n", x_start, y_start, x_width, y_height);
    }

    public static  String reverse(int x_start, int y_start, int  x_width, int y_height) {//Reverse


        return   String.format(Locale.ENGLISH,"REVERSE %d,%d,%d,%d\r\n", x_start, y_start, x_width, y_height);
    }

    public static  String text(int X, int Y,int xmultiplication, int ymultiplication, String data) {


        return  text( X, Y, "TSS24.BF2", 0, xmultiplication, ymultiplication, data);

    }
    public static  String text(int X, int Y,int rotation,  String data) {


        return  text( X, Y, "TSS24.BF2", rotation, 1, 1, data);

    }
    public static  String text(int X, int Y, String data) {


        return  text( X, Y, "TSS24.BF2", 0, 1, 1, data);

    }
    public static  String text(int X, int Y, String font, int rotation, int xmultiplication, int ymultiplication, String data) {


        return   String.format(Locale.getDefault(),"TEXT %d,%d,\"%s\",%d,%d,%d,\"%s\"\r\n", X, Y, font, rotation, xmultiplication, ymultiplication, data);

    }
    public static  String text(int X, int Y, String font, int rotation, int xmultiplication, int ymultiplication, List<String> data, int fontHeight) {

        StringBuilder stringBuilder = new StringBuilder();
        int iDataLen = data.size();
        for (int iL=0;iL<iDataLen;iL++){

            stringBuilder.append( String.format(Locale.getDefault(),"TEXT %d,%d,\"%s\",%d,%d,%d,\"%s\"\r\n",
                    X, Y+fontHeight*iL, font, rotation, xmultiplication, ymultiplication, data.get(iL)));


        }


        return stringBuilder.toString();

    }

    public static String qrCode(int X, int Y, String ECCLevel, int cellwidth, String mode, int rotation, int model, int mask, String data) {


        return   String.format(Locale.getDefault(),"QRCODE %d,%d,%s,%d,%s,%d,%d,%d,\"%s\"\r\n", X, Y, ECCLevel, cellwidth, mode, rotation, model, mask, data);
    }
}
