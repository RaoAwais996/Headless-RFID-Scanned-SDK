package com.eralink.unionuhfreader.bean;

import java.io.Serializable;

public class CashierDO implements Serializable {
    /**
     * 主键
     */
    private Integer id;
    /**
     * 收银机名称
     */
    private String name;
    /**
     * 收银机SN
     */
    private String sn;
    /**
     * 门店名称
     */
    private String storeName;
    /**
     * 门店ID
     */
    private Integer storeId;
    /**
     * 门店收银方式
     */
    private String cashType;
    /**
     * 当前设备状态
     */
    private Integer status;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSn() {
        return sn;
    }

    public void setSn(String sn) {
        this.sn = sn;
    }

    public String getStoreName() {
        return storeName;
    }

    public void setStoreName(String storeName) {
        this.storeName = storeName;
    }

    public Integer getStoreId() {
        return storeId;
    }

    public void setStoreId(Integer storeId) {
        this.storeId = storeId;
    }

    public String getCashType() {
        return cashType;
    }

    public void setCashType(String cashType) {
        this.cashType = cashType;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
