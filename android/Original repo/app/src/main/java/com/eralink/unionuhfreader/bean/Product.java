package com.eralink.unionuhfreader.bean;

import java.io.Serializable;

public class Product implements Serializable {
    private String productId;
    private int count;
    private double discount;
    private double derate;
    private String epc;

    public String getEpc() {
        return epc;
    }

    public void setEpc(String epc) {
        this.epc = epc;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }

    public double getDerate() {
        return derate;
    }

    public void setDerate(double derate) {
        this.derate = derate;
    }
}
