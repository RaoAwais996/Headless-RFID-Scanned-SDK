package com.eralink.unionuhfreader.netty;

public interface OneCardListen {
    void payCallBack(String cardNo,long payAmount,String sn);
}
