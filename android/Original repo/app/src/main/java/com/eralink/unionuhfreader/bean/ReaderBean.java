package com.eralink.unionuhfreader.bean;

public class ReaderBean {
    private byte reader_id;
    private String ip;
    private String sn;
    private String name;

    public void setReaderId(byte reader_id) {
        this.reader_id = reader_id;
    }

    public byte getReaderId() {
        return reader_id;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getIp() {
        return ip;
    }

    public void setSn(String sn) {
        this.sn = sn;
    }

    public String getSn() {
        return sn;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
