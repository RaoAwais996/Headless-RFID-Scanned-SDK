package com.eralink.unionuhfreader.util;

import java.io.UnsupportedEncodingException;
import java.util.Vector;

public class CommandData {

    private Vector<Byte> byteVector;

    public CommandData(){

        byteVector = new Vector<>();

    }
    public void clearData(){

        if(byteVector!=null){

            byteVector.clear();

        }

    }
    public byte[] getData(){
        if(byteVector!=null){

            int len =  byteVector.size();
            byte[] reData = new byte[len];
            int i=0;
            for (byte b:byteVector){
                if(i<len) {
                    reData[i++] = b;
                }
            }


            return reData;
        }else{//组合为空返回0x0a


            return new byte[]{0x0a};
        }


    }
    public void addData(int data){

        if(byteVector!=null) {

            byteVector.add((byte)data);

        }
    }
    public void addData(byte data){

        if(byteVector!=null) {

            byteVector.add(data);

        }
    }

    /**
     * 添加数据到数组
     * @param data byte数组
     */
    public void addData(byte[] data){

        if(data!=null){

            if(byteVector!=null) {
                for (byte b : data) {

                    byteVector.add(b);

                }
            }
        }

    }

    /**
     * 添加数据到数组
     * @param string 字符串数据
     * @param Encoding //编码
     */

    public void addData(String string,String Encoding){

        if(string.isEmpty()){

            return;
        }
        try {
            byte[]data = string.getBytes(Encoding);
            addData(data);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

    }

    /**
     *添加字符串到数组，默认为GBK编码
     * @param string 字符转byte
     */
    public void addData(String string){

        addData(string,"GBK");

    }
}
