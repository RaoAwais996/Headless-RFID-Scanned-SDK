package com.eralink.unionuhfreader.bean;

public class TSPLStruct {

    //打印方向
    private int printDir=0;
    //打印份数
    private int printTimes=1;
    //offset
    private int offSet=17;
    //打印浓度
    private int printLevel=8;
    //打印速度
    private int printSpeed=8;
    private int gap_m=2;
    private int gap_n=2;


    public int getPrintDir() {
        return printDir;
    }

    public void setPrintDir(int printDir) {
        this.printDir = printDir;
    }

    public int getPrintTimes() {
        return printTimes;
    }

    public void setPrintTimes(int printTimes) {
        this.printTimes = printTimes;
    }

    public int getOffSet() {
        return offSet;
    }

    public void setOffSet(int offSet) {
        this.offSet = offSet;
    }

    public int getPrintLevel() {
        return printLevel;
    }

    public void setPrintLevel(int printLevel) {
        this.printLevel = printLevel;
    }

    public int getPrintSpeed() {
        return printSpeed;
    }

    public void setPrintSpeed(int printSpeed) {
        this.printSpeed = printSpeed;
    }

    public int getGap_m() {
        return gap_m;
    }

    public void setGap_m(int gap_m) {
        this.gap_m = gap_m;
    }

    public int getGap_n() {
        return gap_n;
    }

    public void setGap_n(int gap_n) {
        this.gap_n = gap_n;
    }
}
