package com.eralink.unionuhfreader.bean;

import java.io.Serializable;

public class StoreBanner implements Serializable {
    private Integer id;
    /**
     * 门店ID
     */
    private Integer storeId;
    /**
     * 门店名称
     */
    private String storeName;
    /**
     * 资源列表
     */
    private String fileUrls;
    /**
     * 当前状态，0正常，1停用
     *
     * 枚举 {@link TODO store_banner_status 对应的类}
     */
    private Boolean status;
    /**
     * 广告类型
     *
     * 枚举 {@link TODO store_banner_type 对应的类}
     */
    private Integer type;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getStoreId() {
        return storeId;
    }

    public void setStoreId(Integer storeId) {
        this.storeId = storeId;
    }

    public String getStoreName() {
        return storeName;
    }

    public void setStoreName(String storeName) {
        this.storeName = storeName;
    }

    public String getFileUrls() {
        return fileUrls;
    }

    public void setFileUrls(String fileUrls) {
        this.fileUrls = fileUrls;
    }

    public Boolean getStatus() {
        return status;
    }

    public void setStatus(Boolean status) {
        this.status = status;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }
}
