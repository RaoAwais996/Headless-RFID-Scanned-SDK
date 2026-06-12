package com.eralink.unionuhfreader.bean;

public class Auth {
    private String   accessToken;//"dadfde3bbb4c46259f2199d4c1aa50fd"
    private long   expiresTime;//1743727283317
    private String   refreshToken;//"ef91144ee3d14c148e997483d125d0fd"
    private Integer   userId;// 1
    private Integer tenantId=1;

    public Integer getTenantId() {
        return tenantId;
    }

    public void setTenantId(Integer tenantId) {
        this.tenantId = tenantId;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public long getExpiresTime() {
        return expiresTime;
    }

    public void setExpiresTime(long expiresTime) {
        this.expiresTime = expiresTime;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }
}
