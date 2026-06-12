package com.eralink.unionuhfreader.bean;

import java.io.Serializable;

public class AppConfirmOrderReqVO implements Serializable {
    //@Schema(description = "订单ID", example = "29014")
    private String orderId;
    //@NotEmpty(message = "终端类型不能为空")
    private String clientType;
    /**
     * 支付渠道
     */
    //@NotEmpty(message = "支付渠道应用ID不能为空")
    private String appId;
   // @NotEmpty(message = "支付渠道编码不能为空")
    private String payChannelCode;
    /***
     * 付款码
     */
  //  @NotEmpty(message = "支付渠道不能为空")
    private String payCode;
    private String payType;

    public String getPayType() {
        return payType;
    }

    public void setPayType(String payType) {
        this.payType = payType;
    }

    /***
     * 储值卡卡号
     */
    private String cardId;
    /***
     * 会员手机号
     */
    private String memberId;
    /***
     * 支付密码 余额支付需要
     */
    private String payPassword;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getClientType() {
        return clientType;
    }

    public void setClientType(String clientType) {
        this.clientType = clientType;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getPayChannelCode() {
        return payChannelCode;
    }

    public void setPayChannelCode(String payChannelCode) {
        this.payChannelCode = payChannelCode;
    }

    public String getPayCode() {
        return payCode;
    }

    public void setPayCode(String payCode) {
        this.payCode = payCode;
    }

    public String getCardId() {
        return cardId;
    }

    public void setCardId(String cardId) {
        this.cardId = cardId;
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public String getPayPassword() {
        return payPassword;
    }

    public void setPayPassword(String payPassword) {
        this.payPassword = payPassword;
    }
}
