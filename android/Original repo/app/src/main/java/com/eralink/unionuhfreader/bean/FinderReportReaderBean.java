package com.eralink.unionuhfreader.bean;

public class FinderReportReaderBean {
    private int index;
    private String name;
    private String version;
    private String ip;
    private int port = 20058;
    private String mac;
    private int netMode;

    private int baud = -1;
    private int parity;
    private int databits;
    private int stopbis;
    private int product_code = -1;

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public int getNetMode() {
        return netMode;
    }

    public void setNetMode(int netMode) {
        this.netMode = netMode;
    }

    public int getBaud() {
        return baud;
    }

    public void setBaud(int baud) {
        this.baud = baud;
    }

    public int getParity() {
        return parity;
    }

    public void setParity(int parity) {
        this.parity = parity;
    }

    public int getDatabits() {
        return databits;
    }

    public void setDatabits(int databits) {
        this.databits = databits;
    }

    public int getStopbis() {
        return stopbis;
    }

    public void setStopbis(int stopbis) {
        this.stopbis = stopbis;
    }

    public int getProduct_code() {
        return product_code;
    }

    public void setProduct_code(int product_code) {
        this.product_code = product_code;
    }
}
