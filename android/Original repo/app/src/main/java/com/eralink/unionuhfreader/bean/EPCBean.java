package com.eralink.unionuhfreader.bean;

public class EPCBean {
    private int index;
    private byte reader_id;
    private String key;
    private String pc = null;
    private String epc = null;
    private String rssi = null;
    private String reserve = null;
    private String tid = null;
    private String user = null;
    private String report_time = null;
    private int ant;
    private int count;

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public void setReaderId(byte reader_id) {
        this.reader_id = reader_id;
    }

    public byte getReaderId() {
        return reader_id;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }

    public String getPC() {
        return pc;
    }

    public void setPC(String pc) {
        this.pc = pc;
    }

    public String getEPC() {
        return epc;
    }

    public void setEPC(String epc) {
        this.epc = epc;
    }

    public String getRssi() {
        return rssi;
    }

    public void setRssi(String rssi) {
        this.rssi = rssi;
    }

    public String getReserve() {
        return reserve;
    }

    public void setReserve(String reserve) {
        this.reserve = reserve;
    }

    public String getTid() {
        return tid;
    }

    public void setTid(String tid) {
        this.tid = tid;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public int getAnt() {
        return ant;
    }

    public void setAnt(int ant) {
        this.ant = ant;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public String getReportTime() {
        return report_time;
    }

    public void setReportTime(String report_time) {
        this.report_time = report_time;
    }
}
