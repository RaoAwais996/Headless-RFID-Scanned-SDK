package com.eralink.unionuhfreader.bean;

public enum PayOrderPayTypeEnum  {
    wx_score("wx_score", "微信支付分"),
    alipay_score("alipay_score", "支付宝支付分"),
    wx_js("wx_js", "微信JS支付"),
    alipay_js("alipay_js", "支付宝JS支付"),
    alipayCToB("alipayCToB", "支付宝C扫B"),
    alipayBToC("alipayBToC", "支付宝B扫C"),
    WxCToB("WxCToB", "微信C扫B"),
    WxBToC("WxBToC", "微信B扫C"),


    CashPayment("cashPayment", "现金支付"),
    MemberCardPay("memberCardPay", "会员卡支付"),
    IcCardPay("icCardPay", "刷IC卡支付"),
    UnionPay("UnionPay", "银联支付"),
    ;

    private  String status;
    private  String name;

    PayOrderPayTypeEnum(String code, String n){
        status=code;
        name=n;
    }


    public String getCode(){
        return status;
    }
    public String getName(){
        return name;
    }
}
