package com.eralink.unionuhfreader.bean;

public class CateProduct {
    private String productId;
    /**
     * 商品名称
     */
    private String productName;
    /**
     * 进货价
     */
    private String costPrice;
    /**
     * 售价
     */
    private String salePrice;
    /**
     * 是否参与会员价，0不参与，1参与
     */
    private Integer viped;
    /**
     * 条码
     */
    private String barCode;

    private String epc;
    private  int count;

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(String costPrice) {
        this.costPrice = costPrice;
    }

    public String getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(String salePrice) {
        this.salePrice = salePrice;
    }

    public Integer getViped() {
        return viped;
    }

    public void setViped(Integer viped) {
        this.viped = viped;
    }

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    public String getEpc() {
        return epc;
    }

    public void setEpc(String epc) {
        this.epc = epc;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }
}
