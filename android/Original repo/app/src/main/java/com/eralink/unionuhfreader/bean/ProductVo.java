package com.eralink.unionuhfreader.bean;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

public class ProductVo implements Serializable {
    private Integer id;

    private int  count;

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    /**
     * 商品ID
     */
    private String productId;
    /**
     * 商品名称
     */
    private String productName;
    /**
     * 商品图片
     */
    private String imgUrl;
    /**
     * 分类名称
     */
    private String categoryName;
    /**
     * 分类ID
     */
    private Integer categoryId;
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
     * 门店ID
     */
    private Integer storeId;
    /**
     * 当前库存
     */
    private Integer inventory;
    /**
     * 安全库存
     */
    private Integer safeInv;
    /**
     * 已售数量
     */
    private Integer saleCount;
    /**
     * 条码
     */
    private String barCode;

    private String epc;
    /**
     * 安全日期
     */
    private String expDate;
    /**
     * 标签
     */
    private String labelTxt;
    /**
     * 当前状态，0已下架，1已上架
     */
    private Integer status;

    private Date createTime;
    /**
     * 最后更新时间
     */
    private BigDecimal discount;

    private BigDecimal salesPriceyouhui;
    private Date updateTime;
    /**
     * 创建者，目前使用 SysUser 的 id 编号
     *
     * 使用 String 类型的原因是，未来可能会存在非数值的情况，留好拓展性。
     */

    private String creator;
    /**
     * 更新者，目前使用 SysUser 的 id 编号
     *
     * 使用 String 类型的原因是，未来可能会存在非数值的情况，留好拓展性。
     */

    private String updater;
    private long scantime;

    public long getScantime() {
        return scantime;
    }

    public void setScantime(long scantime) {
        this.scantime = scantime;
    }

    /**
     * 是否删除
     */

    private Boolean deleted;
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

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

    public String getImgUrl() {
        return imgUrl;
    }

    public void setImgUrl(String imgUrl) {
        this.imgUrl = imgUrl;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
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

    public Integer getStoreId() {
        return storeId;
    }

    public void setStoreId(Integer storeId) {
        this.storeId = storeId;
    }

    public Integer getInventory() {
        return inventory;
    }

    public void setInventory(Integer inventory) {
        this.inventory = inventory;
    }

    public Integer getSafeInv() {
        return safeInv;
    }

    public void setSafeInv(Integer safeInv) {
        this.safeInv = safeInv;
    }

    public Integer getSaleCount() {
        return saleCount;
    }

    public void setSaleCount(Integer saleCount) {
        this.saleCount = saleCount;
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

    public String getExpDate() {
        return expDate;
    }

    public void setExpDate(String expDate) {
        this.expDate = expDate;
    }

    public String getLabelTxt() {
        return labelTxt;
    }

    public void setLabelTxt(String labelTxt) {
        this.labelTxt = labelTxt;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public String getCreator() {
        return creator;
    }

    public void setCreator(String creator) {
        this.creator = creator;
    }

    public String getUpdater() {
        return updater;
    }

    public void setUpdater(String updater) {
        this.updater = updater;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }

    public BigDecimal getSalesPriceyouhui() {
        return salesPriceyouhui;
    }

    public void setSalesPriceyouhui(BigDecimal salesPriceyouhui) {
        this.salesPriceyouhui = salesPriceyouhui;
    }
}
