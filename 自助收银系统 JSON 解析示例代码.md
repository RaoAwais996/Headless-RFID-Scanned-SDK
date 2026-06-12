# 自助收银系统 JSON 解析示例代码

## 一、项目结构

```
json-parser-examples/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── bohang/
│   │   │           └── parser/
│   │   │               ├── ApiParser.java          # API 接口解析
│   │   │               ├── CartParser.java         # 购物车解析
│   │   │               ├── OrderParser.java        # 订单解析
│   │   │               ├── MemberParser.java       # 会员解析
│   │   │               ├── CallbackParser.java     # 回调事件解析
│   │   │               └── models/                 # 数据模型
│   │   │                   ├── Product.java
│   │   │                   ├── CartItem.java
│   │   │                   ├── Order.java
│   │   │                   ├── MemberInfo.java
│   │   │                   └── PaymentResult.java
│   │   └── resources/
│   │       └── examples/
│   │           ├── request-examples.json    # 请求示例
│   │           └── response-examples.json   # 响应示例
│   └── test/
│       └── java/
│           └── com/
│               └── bohang/
│                   └── parser/
│                       └── ParserTest.java   # 单元测试
├── build.gradle
└── README.md
```

---

## 二、数据模型类

### 2.1 Product.java - 商品模型

```java
package com.bohang.parser.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * 商品信息模型
 */
public class Product {
    @SerializedName("productId")
    private String productId;
    
    @SerializedName("productName")
    private String productName;
    
    @SerializedName("salePrice")
    private double salePrice;
    
    @SerializedName("costPrice")
    private double costPrice;
    
    @SerializedName("barCode")
    private String barCode;
    
    @SerializedName("epc")
    private String epc;
    
    @SerializedName("viped")
    private boolean viped;
    
    @SerializedName("count")
    private int count;
    
    @SerializedName("stock")
    private int stock;
    
    @SerializedName("categoryId")
    private String categoryId;
    
    @SerializedName("categoryName")
    private String categoryName;
    
    @SerializedName("status")
    private int status;  // 0-下架, 1-上架
    
    // Getters and Setters
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    
    public double getSalePrice() { return salePrice; }
    public void setSalePrice(double salePrice) { this.salePrice = salePrice; }
    
    public double getCostPrice() { return costPrice; }
    public void setCostPrice(double costPrice) { this.costPrice = costPrice; }
    
    public String getBarCode() { return barCode; }
    public void setBarCode(String barCode) { this.barCode = barCode; }
    
    public String getEpc() { return epc; }
    public void setEpc(String epc) { this.epc = epc; }
    
    public boolean isViped() { return viped; }
    public void setViped(boolean viped) { this.viped = viped; }
    
    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }
    
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    
    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }
    
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    
    @Override
    public String toString() {
        return "Product{" +
                "productId='" + productId + '\'' +
                ", productName='" + productName + '\'' +
                ", salePrice=" + salePrice +
                ", barCode='" + barCode + '\'' +
                ", epc='" + epc + '\'' +
                '}';
    }
}

/**
 * 商品列表响应模型
 */
class ProductListResponse {
    @SerializedName("sucess")
    private boolean success;
    
    @SerializedName("data")
    private ProductListData data;
    
    @SerializedName("msg")
    private String message;
    
    public boolean isSuccess() { return success; }
    public ProductListData getData() { return data; }
    public String getMessage() { return message; }
}

class ProductListData {
    @SerializedName("total")
    private int total;
    
    @SerializedName("list")
    private List<Product> list;
    
    public int getTotal() { return total; }
    public List<Product> getList() { return list; }
}
```

### 2.2 CartItem.java - 购物车商品模型

```java
package com.bohang.parser.models;

import com.google.gson.annotations.SerializedName;

/**
 * 购物车商品模型
 */
public class CartItem {
    @SerializedName("id")
    private String id;
    
    @SerializedName("productId")
    private String productId;
    
    @SerializedName("productName")
    private String productName;
    
    @SerializedName("price")
    private double price;
    
    @SerializedName("quantity")
    private int quantity;
    
    @SerializedName("subtotal")
    private double subtotal;
    
    @SerializedName("epc")
    private String epc;
    
    @SerializedName("barcode")
    private String barcode;
    
    @SerializedName("categoryName")
    private String categoryName;
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { 
        this.quantity = quantity;
        this.subtotal = price * quantity;
    }
    
    public double getSubtotal() { return subtotal; }
    
    public String getEpc() { return epc; }
    public void setEpc(String epc) { this.epc = epc; }
    
    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }
    
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    
    @Override
    public String toString() {
        return String.format("%s x%d = ¥%.2f", productName, quantity, subtotal);
    }
}

/**
 * 购物车数据模型
 */
class CartData {
    @SerializedName("items")
    private java.util.List<CartItem> items;
    
    @SerializedName("totalAmount")
    private double totalAmount;
    
    @SerializedName("discountAmount")
    private double discountAmount;
    
    @SerializedName("payAmount")
    private double payAmount;
    
    @SerializedName("memberMobile")
    private String memberMobile;
    
    @SerializedName("memberName")
    private String memberName;
    
    @SerializedName("memberPoints")
    private int memberPoints;
    
    @SerializedName("cartId")
    private String cartId;
    
    @SerializedName("itemCount")
    private int itemCount;
    
    // Getters and Setters
    public java.util.List<CartItem> getItems() { return items; }
    public void setItems(java.util.List<CartItem> items) { this.items = items; }
    
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    
    public double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(double discountAmount) { this.discountAmount = discountAmount; }
    
    public double getPayAmount() { return payAmount; }
    public void setPayAmount(double payAmount) { this.payAmount = payAmount; }
    
    public String getMemberMobile() { return memberMobile; }
    public void setMemberMobile(String memberMobile) { this.memberMobile = memberMobile; }
    
    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }
    
    public int getMemberPoints() { return memberPoints; }
    public void setMemberPoints(int memberPoints) { this.memberPoints = memberPoints; }
    
    public String getCartId() { return cartId; }
    public void setCartId(String cartId) { this.cartId = cartId; }
    
    public int getItemCount() { return itemCount; }
    public void setItemCount(int itemCount) { this.itemCount = itemCount; }
}
```

### 2.3 Order.java - 订单模型

```java
package com.bohang.parser.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * 订单模型
 */
public class Order {
    @SerializedName("id")
    private String id;
    
    @SerializedName("orderId")
    private String orderId;
    
    @SerializedName("realTotalAmount")
    private double realTotalAmount;
    
    @SerializedName("totalDiscountAmount")
    private double totalDiscountAmount;
    
    @SerializedName("payStatus")
    private int payStatus;  // 0-待支付, 1-已支付, 2-已取消
    
    @SerializedName("payType")
    private String payType;
    
    @SerializedName("payCode")
    private String payCode;
    
    @SerializedName("createTime")
    private long createTime;
    
    @SerializedName("payTime")
    private long payTime;
    
    @SerializedName("storeId")
    private String storeId;
    
    @SerializedName("clientId")
    private String clientId;
    
    @SerializedName("clientType")
    private String clientType;
    
    @SerializedName("userMobile")
    private String userMobile;
    
    @SerializedName("products")
    private List<OrderProduct> products;
    
    @SerializedName("expireTime")
    private int expireTime;
    
    @SerializedName("qrcode")
    private String qrcode;
    
    // 支付状态常量
    public static final int PAY_STATUS_PENDING = 0;
    public static final int PAY_STATUS_PAID = 1;
    public static final int PAY_STATUS_CANCELLED = 2;
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    
    public double getRealTotalAmount() { return realTotalAmount; }
    public void setRealTotalAmount(double realTotalAmount) { this.realTotalAmount = realTotalAmount; }
    
    public double getTotalDiscountAmount() { return totalDiscountAmount; }
    public void setTotalDiscountAmount(double totalDiscountAmount) { this.totalDiscountAmount = totalDiscountAmount; }
    
    public int getPayStatus() { return payStatus; }
    public void setPayStatus(int payStatus) { this.payStatus = payStatus; }
    
    public String getPayStatusText() {
        switch (payStatus) {
            case PAY_STATUS_PENDING: return "待支付";
            case PAY_STATUS_PAID: return "已支付";
            case PAY_STATUS_CANCELLED: return "已取消";
            default: return "未知";
        }
    }
    
    public String getPayType() { return payType; }
    public void setPayType(String payType) { this.payType = payType; }
    
    public String getPayCode() { return payCode; }
    public void setPayCode(String payCode) { this.payCode = payCode; }
    
    public long getCreateTime() { return createTime; }
    public void setCreateTime(long createTime) { this.createTime = createTime; }
    
    public long getPayTime() { return payTime; }
    public void setPayTime(long payTime) { this.payTime = payTime; }
    
    public String getStoreId() { return storeId; }
    public void setStoreId(String storeId) { this.storeId = storeId; }
    
    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }
    
    public String getUserMobile() { return userMobile; }
    public void setUserMobile(String userMobile) { this.userMobile = userMobile; }
    
    public List<OrderProduct> getProducts() { return products; }
    public void setProducts(List<OrderProduct> products) { this.products = products; }
    
    public int getExpireTime() { return expireTime; }
    public void setExpireTime(int expireTime) { this.expireTime = expireTime; }
    
    public String getQrcode() { return qrcode; }
    public void setQrcode(String qrcode) { this.qrcode = qrcode; }
}

/**
 * 订单商品项
 */
class OrderProduct {
    @SerializedName("productId")
    private String productId;
    
    @SerializedName("productName")
    private String productName;
    
    @SerializedName("count")
    private int count;
    
    @SerializedName("price")
    private double price;
    
    @SerializedName("subtotal")
    private double subtotal;
    
    @SerializedName("derate")
    private double derate;
    
    @SerializedName("discount")
    private double discount;
    
    @SerializedName("epc")
    private String epc;
    
    // Getters and Setters
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    
    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }
    
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    
    public double getSubtotal() { return price * count; }
    
    public double getDerate() { return derate; }
    public void setDerate(double derate) { this.derate = derate; }
    
    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }
    
    public String getEpc() { return epc; }
    public void setEpc(String epc) { this.epc = epc; }
}
```

### 2.4 MemberInfo.java - 会员信息模型

```java
package com.bohang.parser.models;

import com.google.gson.annotations.SerializedName;

/**
 * 会员信息模型
 */
public class MemberInfo {
    @SerializedName("memberId")
    private String memberId;
    
    @SerializedName("memberName")
    private String memberName;
    
    @SerializedName("mobile")
    private String mobile;
    
    @SerializedName("balance")
    private double balance;
    
    @SerializedName("points")
    private int points;
    
    @SerializedName("level")
    private String level;
    
    @SerializedName("discountRate")
    private double discountRate;
    
    @SerializedName("levelCode")
    private String levelCode;
    
    @SerializedName("vipLevel")
    private int vipLevel;
    
    // Getters and Setters
    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }
    
    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }
    
    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
    
    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
    
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    
    public double getDiscountRate() { return discountRate; }
    public void setDiscountRate(double discountRate) { this.discountRate = discountRate; }
    
    public String getLevelCode() { return levelCode; }
    public void setLevelCode(String levelCode) { this.levelCode = levelCode; }
    
    public int getVipLevel() { return vipLevel; }
    public void setVipLevel(int vipLevel) { this.vipLevel = vipLevel; }
    
    /**
     * 计算折后价格
     */
    public double calculateDiscountedPrice(double originalPrice) {
        return originalPrice * discountRate;
    }
    
    @Override
    public String toString() {
        return String.format("%s (%s) - %s会员, 积分:%d", memberName, mobile, level, points);
    }
}

/**
 * 会员登录响应
 */
class MemberLoginResponse {
    @SerializedName("sucess")
    private boolean success;
    
    @SerializedName("data")
    private MemberInfo data;
    
    @SerializedName("msg")
    private String message;
    
    public boolean isSuccess() { return success; }
    public MemberInfo getData() { return data; }
    public String getMessage() { return message; }
}
```

### 2.5 PaymentResult.java - 支付结果模型

```java
package com.bohang.parser.models;

import com.google.gson.annotations.SerializedName;

/**
 * 支付结果模型
 */
public class PaymentResult {
    @SerializedName("orderId")
    private String orderId;
    
    @SerializedName("payAmount")
    private double payAmount;
    
    @SerializedName("payType")
    private String payType;
    
    @SerializedName("transactionId")
    private String transactionId;
    
    @SerializedName("payStatus")
    private String status;  // success, failed, pending
    
    @SerializedName("payTime")
    private long payTime;
    
    @SerializedName("qrCode")
    private String qrCode;  // 支付二维码
    
    @SerializedName("expireTime")
    private int expireTime;  // 过期时间（秒）
    
    @SerializedName("changeAmount")
    private double changeAmount;  // 找零金额（现金支付）
    
    @SerializedName("receiptPrinted")
    private boolean receiptPrinted;
    
    @SerializedName("drawerOpened")
    private boolean drawerOpened;
    
    // 支付类型常量
    public static final String PAY_TYPE_WECHAT = "wx";
    public static final String PAY_TYPE_ALIPAY = "alipay";
    public static final String PAY_TYPE_CASH = "cash";
    public static final String PAY_TYPE_MEMBER_CARD = "memberCard";
    public static final String PAY_TYPE_UNIONPAY = "unionpay";
    public static final String PAY_TYPE_IC_CARD = "iccard";
    
    // 状态常量
    public static final String STATUS_SUCCESS = "success";
    public static final String STATUS_FAILED = "failed";
    public static final String STATUS_PENDING = "pending";
    
    // Getters and Setters
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    
    public double getPayAmount() { return payAmount; }
    public void setPayAmount(double payAmount) { this.payAmount = payAmount; }
    
    public String getPayType() { return payType; }
    public void setPayType(String payType) { this.payType = payType; }
    
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public long getPayTime() { return payTime; }
    public void setPayTime(long payTime) { this.payTime = payTime; }
    
    public String getQrCode() { return qrCode; }
    public void setQrCode(String qrCode) { this.qrCode = qrCode; }
    
    public int getExpireTime() { return expireTime; }
    public void setExpireTime(int expireTime) { this.expireTime = expireTime; }
    
    public double getChangeAmount() { return changeAmount; }
    public void setChangeAmount(double changeAmount) { this.changeAmount = changeAmount; }
    
    public boolean isReceiptPrinted() { return receiptPrinted; }
    public void setReceiptPrinted(boolean receiptPrinted) { this.receiptPrinted = receiptPrinted; }
    
    public boolean isDrawerOpened() { return drawerOpened; }
    public void setDrawerOpened(boolean drawerOpened) { this.drawerOpened = drawerOpened; }
    
    public boolean isSuccess() {
        return STATUS_SUCCESS.equals(status);
    }
    
    @Override
    public String toString() {
        return String.format("Payment: %s - ¥%.2f - %s", orderId, payAmount, status);
    }
}

/**
 * 支付完成请求模型
 */
class PaymentCompleteRequest {
    @SerializedName("orderId")
    private String orderId;
    
    @SerializedName("payAmount")
    private double payAmount;
    
    @SerializedName("payType")
    private String payType;
    
    @SerializedName("transactionId")
    private String transactionId;
    
    @SerializedName("cashAmount")
    private double cashAmount;
    
    // Getters and Setters
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    
    public double getPayAmount() { return payAmount; }
    public void setPayAmount(double payAmount) { this.payAmount = payAmount; }
    
    public String getPayType() { return payType; }
    public void setPayType(String payType) { this.payType = payType; }
    
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    
    public double getCashAmount() { return cashAmount; }
    public void setCashAmount(double cashAmount) { this.cashAmount = cashAmount; }
    
    /**
     * 计算找零金额
     */
    public double getChangeAmount() {
        return cashAmount - payAmount;
    }
}
```

---

## 三、JSON 解析器类

### 3.1 ApiParser.java - API 解析器

```java
package com.bohang.parser;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.bohang.parser.models.*;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

/**
 * API 接口 JSON 解析器
 * 用于解析与后端服务器的通信数据
 */
public class ApiParser {
    private static final Gson gson = new GsonBuilder()
            .setDateFormat("yyyy-MM-dd HH:mm:ss")
            .create();
    
    /**
     * 登录请求 JSON 构建
     */
    public static String buildLoginRequest(String username, String password) {
        JsonObject json = new JsonObject();
        json.addProperty("username", username);
        json.addProperty("password", password);
        json.addProperty("clientid", "app");
        json.addProperty("socialCode", "");
        json.addProperty("captchaVerification", "11");
        return gson.toJson(json);
    }
    
    /**
     * 商品列表请求 JSON 构建
     */
    public static String buildProductListRequest(int pageNo, int pageSize, 
                                                  String barcode, String categoryId, String epc) {
        JsonObject json = new JsonObject();
        json.addProperty("pageNo", pageNo);
        json.addProperty("pageSize", pageSize);
        if (barcode != null && !barcode.isEmpty()) {
            json.addProperty("barCode", barcode);
        }
        if (categoryId != null && !categoryId.isEmpty()) {
            json.addProperty("categoryId", categoryId);
        }
        json.addProperty("status", 1);
        if (epc != null && !epc.isEmpty()) {
            json.addProperty("epc", epc);
        }
        return gson.toJson(json);
    }
    
    /**
     * 创建订单请求 JSON 构建
     */
    public static String buildCreateOrderRequest(String storeId, String clientId, 
                                                  String userMobile, List<OrderProduct> products) {
        JsonObject json = new JsonObject();
        json.addProperty("storeId", storeId);
        json.addProperty("clientId", clientId);
        json.addProperty("clientType", "APP");
        if (userMobile != null && !userMobile.isEmpty()) {
            json.addProperty("userMobile", userMobile);
        }
        
        // 构建 products 数组
        com.google.gson.JsonArray productsArray = new com.google.gson.JsonArray();
        for (OrderProduct product : products) {
            JsonObject productJson = new JsonObject();
            productJson.addProperty("productId", product.getProductId());
            productJson.addProperty("count", product.getCount());
            productJson.addProperty("derate", product.getDerate());
            productJson.addProperty("discount", product.getDiscount());
            
            // epc 字段是 JSON 字符串数组
            if (product.getEpc() != null && !product.getEpc().isEmpty()) {
                com.google.gson.JsonArray epcArray = new com.google.gson.JsonArray();
                epcArray.add(product.getEpc());
                productJson.addProperty("epc", gson.toJson(epcArray));
            } else {
                productJson.addProperty("epc", "[]");
            }
            productsArray.add(productJson);
        }
        json.add("products", productsArray);
        
        return gson.toJson(json);
    }
    
    /**
     * 确认订单/支付请求 JSON 构建
     */
    public static String buildConfirmOrderRequest(String orderId, String payCode, String payType) {
        JsonObject json = new JsonObject();
        json.addProperty("orderId", orderId);
        json.addProperty("payCode", payCode);
        json.addProperty("payType", payType);
        return gson.toJson(json);
    }
    
    /**
     * 会员登录请求 JSON 构建
     */
    public static String buildMemberLoginRequest(String mobile) {
        JsonObject json = new JsonObject();
        json.addProperty("mobile", mobile);
        return gson.toJson(json);
    }
    
    /**
     * 解析通用 API 响应
     */
    public static <T> ApiResponse<T> parseApiResponse(String json, Class<T> dataClass) {
        JsonObject response = gson.fromJson(json, JsonObject.class);
        ApiResponse<T> apiResponse = new ApiResponse<>();
        
        apiResponse.setSuccess(response.has("sucess") && response.get("sucess").getAsBoolean());
        
        if (response.has("msg")) {
            apiResponse.setMessage(response.get("msg").getAsString());
        }
        
        if (apiResponse.isSuccess() && response.has("data") && !response.get("data").isJsonNull()) {
            T data = gson.fromJson(response.get("data"), dataClass);
            apiResponse.setData(data);
        }
        
        if (response.has("timestamp")) {
            apiResponse.setTimestamp(response.get("timestamp").getAsLong());
        }
        
        return apiResponse;
    }
    
    /**
     * 解析商品列表响应
     */
    public static List<Product> parseProductListResponse(String json) {
        JsonObject response = gson.fromJson(json, JsonObject.class);
        if (response.has("data") && response.get("data").isJsonObject()) {
            JsonObject data = response.getAsJsonObject("data");
            if (data.has("list")) {
                Type listType = new TypeToken<List<Product>>(){}.getType();
                return gson.fromJson(data.get("list"), listType);
            }
        }
        return null;
    }
    
    /**
     * 解析订单创建响应
     */
    public static Order parseOrderCreateResponse(String json) {
        JsonObject response = gson.fromJson(json, JsonObject.class);
        if (response.has("data") && response.get("data").isJsonObject()) {
            return gson.fromJson(response.get("data"), Order.class);
        }
        return null;
    }
}

/**
 * 通用 API 响应包装类
 */
class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private long timestamp;
    
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
    
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
```

### 3.2 CartParser.java - 购物车解析器

```java
package com.bohang.parser;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.bohang.parser.models.CartData;
import com.bohang.parser.models.CartItem;

import java.util.ArrayList;
import java.util.List;

/**
 * 购物车 JSON 解析器
 * 用于解析本地 API 服务的购物车数据
 */
public class CartParser {
    private static final Gson gson = new GsonBuilder().create();
    
    /**
     * 解析购物车响应
     */
    public static CartData parseCartResponse(String json) {
        JsonObject response = gson.fromJson(json, JsonObject.class);
        
        if (!response.has("success") || !response.get("success").getAsBoolean()) {
            return null;
        }
        
        if (!response.has("data") || response.get("data").isJsonNull()) {
            return null;
        }
        
        JsonObject data = response.getAsJsonObject("data");
        CartData cartData = new CartData();
        
        // 解析商品列表
        if (data.has("items") && data.get("items").isJsonArray()) {
            JsonArray itemsArray = data.getAsJsonArray("items");
            List<CartItem> items = new ArrayList<>();
            for (int i = 0; i < itemsArray.size(); i++) {
                CartItem item = gson.fromJson(itemsArray.get(i), CartItem.class);
                items.add(item);
            }
            cartData.setItems(items);
        }
        
        // 解析金额信息
        if (data.has("totalAmount")) {
            cartData.setTotalAmount(data.get("totalAmount").getAsDouble());
        }
        if (data.has("discountAmount")) {
            cartData.setDiscountAmount(data.get("discountAmount").getAsDouble());
        }
        if (data.has("payAmount")) {
            cartData.setPayAmount(data.get("payAmount").getAsDouble());
        }
        
        // 解析会员信息
        if (data.has("memberMobile") && !data.get("memberMobile").isJsonNull()) {
            cartData.setMemberMobile(data.get("memberMobile").getAsString());
        }
        if (data.has("memberName") && !data.get("memberName").isJsonNull()) {
            cartData.setMemberName(data.get("memberName").getAsString());
        }
        if (data.has("memberPoints")) {
            cartData.setMemberPoints(data.get("memberPoints").getAsInt());
        }
        
        // 解析其他信息
        if (data.has("cartId")) {
            cartData.setCartId(data.get("cartId").getAsString());
        }
        if (data.has("itemCount")) {
            cartData.setItemCount(data.get("itemCount").getAsInt());
        } else if (cartData.getItems() != null) {
            cartData.setItemCount(cartData.getItems().size());
        }
        
        return cartData;
    }
    
    /**
     * 构建添加商品请求 JSON
     */
    public static String buildAddItemRequest(String barcode, int quantity) {
        JsonObject json = new JsonObject();
        json.addProperty("barcode", barcode);
        json.addProperty("quantity", quantity);
        return gson.toJson(json);
    }
    
    /**
     * 构建添加 RFID 商品请求 JSON
     */
    public static String buildAddItemByEpcRequest(String epc, int quantity) {
        JsonObject json = new JsonObject();
        json.addProperty("epc", epc);
        json.addProperty("quantity", quantity);
        return gson.toJson(json);
    }
    
    /**
     * 构建批量添加商品请求 JSON
     */
    public static String buildBatchAddItemsRequest(List<CartItem> items) {
        JsonObject json = new JsonObject();
        JsonArray itemsArray = new JsonArray();
        for (CartItem item : items) {
            JsonObject itemJson = new JsonObject();
            if (item.getBarcode() != null) {
                itemJson.addProperty("barcode", item.getBarcode());
            }
            if (item.getEpc() != null) {
                itemJson.addProperty("epc", item.getEpc());
            }
            itemJson.addProperty("quantity", item.getQuantity());
            itemsArray.add(itemJson);
        }
        json.add("items", itemsArray);
        return gson.toJson(json);
    }
    
    /**
     * 构建更新商品数量请求 JSON
     */
    public static String buildUpdateQuantityRequest(String productId, int quantity) {
        JsonObject json = new JsonObject();
        json.addProperty("productId", productId);
        json.addProperty("quantity", quantity);
        return gson.toJson(json);
    }
    
    /**
     * 解析购物车响应（简化版）
     */
    public static double parseTotalAmount(String json) {
        CartData cartData = parseCartResponse(json);
        return cartData != null ? cartData.getPayAmount() : 0;
    }
    
    /**
     * 解析购物车商品数量
     */
    public static int parseItemCount(String json) {
        CartData cartData = parseCartResponse(json);
        if (cartData != null && cartData.getItems() != null) {
            return cartData.getItems().size();
        }
        return 0;
    }
    
    /**
     * 检查购物车是否为空
     */
    public static boolean isCartEmpty(String json) {
        return parseItemCount(json) == 0;
    }
}
```

### 3.3 OrderParser.java - 订单解析器

```java
package com.bohang.parser;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.bohang.parser.models.Order;
import com.bohang.parser.models.OrderProduct;
import com.bohang.parser.models.PaymentResult;

import java.util.ArrayList;
import java.util.List;

/**
 * 订单 JSON 解析器
 */
public class OrderParser {
    private static final Gson gson = new GsonBuilder().create();
    
    /**
     * 解析订单创建响应
     */
    public static Order parseOrderCreateResponse(String json) {
        JsonObject response = gson.fromJson(json, JsonObject.class);
        
        if (!response.has("sucess") || !response.get("sucess").getAsBoolean()) {
            return null;
        }
        
        if (!response.has("data") || response.get("data").isJsonNull()) {
            return null;
        }
        
        JsonObject data = response.getAsJsonObject("data");
        Order order = new Order();
        
        if (data.has("id")) {
            order.setId(data.get("id").getAsString());
        }
        if (data.has("realTotalAmount")) {
            order.setRealTotalAmount(data.get("realTotalAmount").getAsDouble());
        }
        if (data.has("totalDiscountAmount")) {
            order.setTotalDiscountAmount(data.get("totalDiscountAmount").getAsDouble());
        }
        if (data.has("payStatus")) {
            order.setPayStatus(data.get("payStatus").getAsInt());
        }
        
        return order;
    }
    
    /**
     * 解析订单详情响应
     */
    public static Order parseOrderDetailResponse(String json) {
        JsonObject response = gson.fromJson(json, JsonObject.class);
        
        if (!response.has("success") || !response.get("success").getAsBoolean()) {
            return null;
        }
        
        if (!response.has("data") || response.get("data").isJsonNull()) {
            return null;
        }
        
        JsonObject data = response.getAsJsonObject("data");
        Order order = new Order();
        
        order.setOrderId(getJsonString(data, "orderId"));
        order.setRealTotalAmount(getJsonDouble(data, "payAmount"));
        order.setPayType(getJsonString(data, "payType"));
        order.setPayStatus(parseStatusToInt(getJsonString(data, "status")));
        order.setTransactionId(getJsonString(data, "transactionId"));
        order.setPayTime(getJsonLong(data, "payTime"));
        order.setCreateTime(getJsonLong(data, "createTime"));
        
        // 解析商品列表
        if (data.has("items") && data.get("items").isJsonArray()) {
            JsonArray itemsArray = data.getAsJsonArray("items");
            List<OrderProduct> products = new ArrayList<>();
            for (int i = 0; i < itemsArray.size(); i++) {
                JsonObject itemObj = itemsArray.get(i).getAsJsonObject();
                OrderProduct product = new OrderProduct();
                product.setProductId(getJsonString(itemObj, "productId"));
                product.setProductName(getJsonString(itemObj, "productName"));
                product.setPrice(getJsonDouble(itemObj, "price"));
                product.setCount(getJsonInt(itemObj, "quantity"));
                products.add(product);
            }
            order.setProducts(products);
        }
        
        return order;
    }
    
    /**
     * 解析支付状态响应
     */
    public static PaymentResult parsePaymentStatusResponse(String json) {
        JsonObject response = gson.fromJson(json, JsonObject.class);
        
        if (!response.has("success") || !response.get("success").getAsBoolean()) {
            return null;
        }
        
        if (!response.has("data") || response.get("data").isJsonNull()) {
            return null;
        }
        
        JsonObject data = response.getAsJsonObject("data");
        PaymentResult result = new PaymentResult();
        
        result.setOrderId(getJsonString(data, "orderId"));
        result.setPayAmount(getJsonDouble(data, "payAmount"));
        result.setPayType(getJsonString(data, "payType"));
        result.setTransactionId(getJsonString(data, "transactionId"));
        result.setPayTime(getJsonLong(data, "payTime"));
        
        String status = getJsonString(data, "status");
        result.setStatus(status);
        
        return result;
    }
    
    /**
     * 解析支付完成响应
     */
    public static PaymentResult parsePaymentCompleteResponse(String json) {
        JsonObject response = gson.fromJson(json, JsonObject.class);
        
        if (!response.has("success") || !response.get("success").getAsBoolean()) {
            return null;
        }
        
        if (!response.has("data") || response.get("data").isJsonNull()) {
            return null;
        }
        
        JsonObject data = response.getAsJsonObject("data");
        PaymentResult result = new PaymentResult();
        
        result.setReceiptPrinted(getJsonBoolean(data, "receiptPrinted"));
        result.setDrawerOpened(getJsonBoolean(data, "drawerOpened"));
        result.setChangeAmount(getJsonDouble(data, "changeAmount"));
        
        return result;
    }
    
    /**
     * 解析订单列表响应
     */
    public static List<Order> parseOrderListResponse(String json) {
        JsonObject response = gson.fromJson(json, JsonObject.class);
        List<Order> orders = new ArrayList<>();
        
        if (!response.has("success") || !response.get("success").getAsBoolean()) {
            return orders;
        }
        
        if (!response.has("data") || response.get("data").isJsonNull()) {
            return orders;
        }
        
        JsonObject data = response.getAsJsonObject("data");
        if (data.has("list") && data.get("list").isJsonArray()) {
            JsonArray listArray = data.getAsJsonArray("list");
            for (int i = 0; i < listArray.size(); i++) {
                JsonObject orderObj = listArray.get(i).getAsJsonObject();
                Order order = new Order();
                order.setOrderId(getJsonString(orderObj, "orderId"));
                order.setRealTotalAmount(getJsonDouble(orderObj, "realTotalAmount"));
                order.setPayStatus(getJsonInt(orderObj, "payStatus"));
                order.setCreateTime(getJsonLong(orderObj, "createTime"));
                orders.add(order);
            }
        }
        
        return orders;
    }
    
    /**
     * 构建结算请求 JSON
     */
    public static String buildCheckoutRequest(String payType, String memberMobile) {
        JsonObject json = new JsonObject();
        json.addProperty("payType", payType);
        if (memberMobile != null && !memberMobile.isEmpty()) {
            json.addProperty("memberMobile", memberMobile);
        }
        return gson.toJson(json);
    }
    
    /**
     * 构建取消订单请求 JSON
     */
    public static String buildCancelOrderRequest(String orderId, String reason) {
        JsonObject json = new JsonObject();
        json.addProperty("orderId", orderId);
        if (reason != null && !reason.isEmpty()) {
            json.addProperty("reason", reason);
        }
        return gson.toJson(json);
    }
    
    // 辅助方法
    private static String getJsonString(JsonObject obj, String key) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsString();
        }
        return "";
    }
    
    private static double getJsonDouble(JsonObject obj, String key) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsDouble();
        }
        return 0;
    }
    
    private static int getJsonInt(JsonObject obj, String key) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsInt();
        }
        return 0;
    }
    
    private static long getJsonLong(JsonObject obj, String key) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsLong();
        }
        return 0;
    }
    
    private static boolean getJsonBoolean(JsonObject obj, String key) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsBoolean();
        }
        return false;
    }
    
    private static int parseStatusToInt(String status) {
        if (status == null) return Order.PAY_STATUS_PENDING;
        switch (status) {
            case "paid": return Order.PAY_STATUS_PAID;
            case "cancelled": return Order.PAY_STATUS_CANCELLED;
            default: return Order.PAY_STATUS_PENDING;
        }
    }
}
```

### 3.4 CallbackParser.java - 回调事件解析器

```java
package com.bohang.parser;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.bohang.parser.models.CartItem;
import com.bohang.parser.models.PaymentResult;

import java.util.HashMap;
import java.util.Map;

/**
 * 回调事件 JSON 解析器
 * 用于解析 APP 主动推送的回调事件
 */
public class CallbackParser {
    private static final Gson gson = new GsonBuilder().create();
    
    /**
     * 回调事件类型常量
     */
    public static final String EVENT_PAYMENT_SUCCESS = "payment_success";
    public static final String EVENT_PAYMENT_FAILED = "payment_failed";
    public static final String EVENT_PAYMENT_TIMEOUT = "timeout";
    public static final String EVENT_ITEM_SCANNED = "item_scanned";
    public static final String EVENT_ITEM_REMOVED = "item_removed";
    public static final String EVENT_CART_CHANGED = "cart_changed";
    public static final String EVENT_CART_CLEARED = "cart_cleared";
    public static final String EVENT_ORDER_CREATED = "order_created";
    public static final String EVENT_ORDER_CANCELLED = "order_cancelled";
    public static final String EVENT_PRINTER_STATUS = "printer_status";
    public static final String EVENT_DRAWER_STATUS = "drawer_status";
    public static final String EVENT_RFID_STATUS = "rfid_status";
    public static final String EVENT_DEVICE_ERROR = "device_error";
    
    /**
     * 解析回调事件
     */
    public static CallbackEvent parseCallbackEvent(String json) {
        JsonObject event = gson.fromJson(json, JsonObject.class);
        
        CallbackEvent callbackEvent = new CallbackEvent();
        callbackEvent.setEvent(getJsonString(event, "event"));
        callbackEvent.setTimestamp(getJsonLong(event, "timestamp"));
        
        if (event.has("data") && !event.get("data").isJsonNull()) {
            callbackEvent.setData(event.get("data"));
        }
        
        return callbackEvent;
    }
    
    /**
     * 解析支付成功事件
     */
    public static PaymentResult parsePaymentSuccessEvent(JsonObject data) {
        PaymentResult result = new PaymentResult();
        result.setOrderId(getJsonString(data, "orderId"));
        result.setPayAmount(getJsonDouble(data, "payAmount"));
        result.setPayType(getJsonString(data, "payType"));
        result.setTransactionId(getJsonString(data, "transactionId"));
        result.setPayTime(getJsonLong(data, "payTime"));
        result.setStatus(PaymentResult.STATUS_SUCCESS);
        return result;
    }
    
    /**
     * 解析商品扫描事件
     */
    public static ItemScannedEvent parseItemScannedEvent(JsonObject data) {
        ItemScannedEvent event = new ItemScannedEvent();
        event.setProductId(getJsonString(data, "productId"));
        event.setProductName(getJsonString(data, "productName"));
        event.setPrice(getJsonDouble(data, "price"));
        event.setQuantity(getJsonInt(data, "quantity"));
        event.setEpc(getJsonString(data, "epc"));
        event.setBarcode(getJsonString(data, "barcode"));
        event.setMethod(getJsonString(data, "method"));
        return event;
    }
    
    /**
     * 解析购物车变化事件
     */
    public static CartChangedEvent parseCartChangedEvent(JsonObject data) {
        CartChangedEvent event = new CartChangedEvent();
        event.setItemCount(getJsonInt(data, "itemCount"));
        event.setTotalAmount(getJsonDouble(data, "totalAmount"));
        event.setPayAmount(getJsonDouble(data, "payAmount"));
        return event;
    }
    
    /**
     * 解析打印机状态事件
     */
    public static PrinterStatusEvent parsePrinterStatusEvent(JsonObject data) {
        PrinterStatusEvent event = new PrinterStatusEvent();
        event.setStatus(getJsonString(data, "status"));
        event.setMessage(getJsonString(data, "message"));
        return event;
    }
    
    /**
     * 解析设备错误事件
     */
    public static DeviceErrorEvent parseDeviceErrorEvent(JsonObject data) {
        DeviceErrorEvent event = new DeviceErrorEvent();
        event.setDevice(getJsonString(data, "device"));
        event.setErrorCode(getJsonString(data, "errorCode"));
        event.setErrorMessage(getJsonString(data, "errorMessage"));
        return event;
    }
    
    /**
     * 构建回调注册请求
     */
    public static String buildCallbackRegisterRequest(String callbackUrl, String[] events) {
        JsonObject json = new JsonObject();
        json.addProperty("callbackUrl", callbackUrl);
        
        if (events != null && events.length > 0) {
            com.google.gson.JsonArray eventsArray = new com.google.gson.JsonArray();
            for (String event : events) {
                eventsArray.add(event);
            }
            json.add("events", eventsArray);
        }
        
        return gson.toJson(json);
    }
    
    // 辅助方法
    private static String getJsonString(JsonObject obj, String key) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsString();
        }
        return "";
    }
    
    private static double getJsonDouble(JsonObject obj, String key) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsDouble();
        }
        return 0;
    }
    
    private static int getJsonInt(JsonObject obj, String key) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsInt();
        }
        return 0;
    }
    
    private static long getJsonLong(JsonObject obj, String key) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsLong();
        }
        return 0;
    }
}

/**
 * 回调事件模型
 */
class CallbackEvent {
    private String event;
    private long timestamp;
    private JsonObject data;
    
    public String getEvent() { return event; }
    public void setEvent(String event) { this.event = event; }
    
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    
    public JsonObject getData() { return data; }
    public void setData(JsonObject data) { this.data = data; }
    
    public boolean isPaymentSuccess() {
        return CallbackParser.EVENT_PAYMENT_SUCCESS.equals(event);
    }
    
    public boolean isItemScanned() {
        return CallbackParser.EVENT_ITEM_SCANNED.equals(event);
    }
    
    public boolean isCartChanged() {
        return CallbackParser.EVENT_CART_CHANGED.equals(event);
    }
    
    public boolean isDeviceError() {
        return CallbackParser.EVENT_DEVICE_ERROR.equals(event);
    }
}

/**
 * 商品扫描事件模型
 */
class ItemScannedEvent {
    private String productId;
    private String productName;
    private double price;
    private int quantity;
    private String epc;
    private String barcode;
    private String method;  // rfid, barcode, manual
    
    // Getters and Setters
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    public String getEpc() { return epc; }
    public void setEpc(String epc) { this.epc = epc; }
    
    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }
    
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    
    public boolean isRfidScan() {
        return "rfid".equals(method);
    }
    
    @Override
    public String toString() {
        return String.format("%s x%d = ¥%.2f (%s)", productName, quantity, price * quantity, method);
    }
}

/**
 * 购物车变化事件模型
 */
class CartChangedEvent {
    private int itemCount;
    private double totalAmount;
    private double payAmount;
    
    public int getItemCount() { return itemCount; }
    public void setItemCount(int itemCount) { this.itemCount = itemCount; }
    
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    
    public double getPayAmount() { return payAmount; }
    public void setPayAmount(double payAmount) { this.payAmount = payAmount; }
}

/**
 * 打印机状态事件模型
 */
class PrinterStatusEvent {
    private String status;
    private String message;
    
    public static final String STATUS_CONNECTED = "connected";
    public static final String STATUS_DISCONNECTED = "disconnected";
    public static final String STATUS_PAPER_OUT = "paper_out";
    public static final String STATUS_ERROR = "error";
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public boolean isPaperOut() {
        return STATUS_PAPER_OUT.equals(status);
    }
    
    public boolean isDisconnected() {
        return STATUS_DISCONNECTED.equals(status);
    }
}

/**
 * 设备错误事件模型
 */
class DeviceErrorEvent {
    private String device;
    private String errorCode;
    private String errorMessage;
    
    public String getDevice() { return device; }
    public void setDevice(String device) { this.device = device; }
    
    public String getErrorCode() { return errorCode; }
    public void setErrorCode(String errorCode) { this.errorCode = errorCode; }
    
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}
```

---

## 四、使用示例

### 4.1 完整使用示例代码

```java
package com.bohang.parser.example;

import com.bohang.parser.*;
import com.bohang.parser.models.*;

import java.util.ArrayList;
import java.util.List;

/**
 * JSON 解析器使用示例
 */
public class ParserExample {
    
    public static void main(String[] args) {
        
        // ========== 1. 构建登录请求 ==========
        String loginJson = ApiParser.buildLoginRequest("cashier001", "password123");
        System.out.println("登录请求: " + loginJson);
        
        // ========== 2. 构建商品列表请求 ==========
        String productListJson = ApiParser.buildProductListRequest(1, 20, "6901234567890", null, null);
        System.out.println("商品列表请求: " + productListJson);
        
        // ========== 3. 构建创建订单请求 ==========
        List<OrderProduct> products = new ArrayList<>();
        OrderProduct product = new OrderProduct();
        product.setProductId("10001");
        product.setCount(2);
        product.setDerate(0);
        product.setDiscount(0);
        products.add(product);
        
        String createOrderJson = ApiParser.buildCreateOrderRequest("STORE_001", "DEVICE_SN_001", "13800138000", products);
        System.out.println("创建订单请求: " + createOrderJson);
        
        // ========== 4. 解析商品列表响应 ==========
        String productResponseJson = "{\"sucess\":true,\"data\":{\"total\":1,\"list\":[{\"productId\":\"10001\",\"productName\":\"矿泉水\",\"salePrice\":2.00,\"barCode\":\"6901234567890\",\"epc\":\"E20000123456789012345678\",\"status\":1}]}}";
        List<Product> productList = ApiParser.parseProductListResponse(productResponseJson);
        if (productList != null) {
            for (Product p : productList) {
                System.out.println("商品: " + p.getProductName() + " - ¥" + p.getSalePrice());
            }
        }
        
        // ========== 5. 解析购物车响应 ==========
        String cartResponseJson = "{\"success\":true,\"data\":{\"items\":[{\"productId\":\"10001\",\"productName\":\"矿泉水\",\"price\":2.00,\"quantity\":2,\"subtotal\":4.00,\"epc\":\"E20000123456789012345678\"}],\"totalAmount\":4.00,\"payAmount\":4.00,\"itemCount\":1,\"cartId\":\"CART001\"}}";
        CartData cartData = CartParser.parseCartResponse(cartResponseJson);
        if (cartData != null) {
            System.out.println("购物车总金额: ¥" + cartData.getPayAmount());
            System.out.println("商品数量: " + cartData.getItemCount());
        }
        
        // ========== 6. 解析订单创建响应 ==========
        String orderResponseJson = "{\"sucess\":true,\"data\":{\"id\":\"ORD001\",\"realTotalAmount\":4.00,\"payStatus\":0}}";
        Order order = ApiParser.parseOrderCreateResponse(orderResponseJson);
        if (order != null) {
            System.out.println("订单号: " + order.getId());
            System.out.println("订单状态: " + order.getPayStatusText());
        }
        
        // ========== 7. 构建添加商品请求 ==========
        String addItemJson = CartParser.buildAddItemRequest("6901234567890", 1);
        System.out.println("添加商品请求: " + addItemJson);
        
        // ========== 8. 构建结算请求 ==========
        String checkoutJson = OrderParser.buildCheckoutRequest("wx", null);
        System.out.println("结算请求: " + checkoutJson);
        
        // ========== 9. 构建回调注册请求 ==========
        String[] events = {"payment_success", "item_scanned", "cart_changed"};
        String callbackJson = CallbackParser.buildCallbackRegisterRequest("http://localhost:8081/callback", events);
        System.out.println("回调注册请求: " + callbackJson);
        
        // ========== 10. 解析回调事件 ==========
        String callbackEventJson = "{\"event\":\"payment_success\",\"timestamp\":1705123456789,\"data\":{\"orderId\":\"ORD001\",\"payAmount\":4.00,\"payType\":\"wx\",\"transactionId\":\"TXN001\"}}";
        CallbackEvent callbackEvent = CallbackParser.parseCallbackEvent(callbackEventJson);
        if (callbackEvent != null) {
            System.out.println("收到事件: " + callbackEvent.getEvent());
            if (callbackEvent.isPaymentSuccess()) {
                PaymentResult paymentResult = CallbackParser.parsePaymentSuccessEvent(callbackEvent.getData());
                System.out.println("支付成功: 订单 " + paymentResult.getOrderId() + " 金额 ¥" + paymentResult.getPayAmount());
            }
        }
        
        // ========== 11. 解析支付状态响应 ==========
        String paymentStatusJson = "{\"success\":true,\"data\":{\"orderId\":\"ORD001\",\"payAmount\":4.00,\"payType\":\"wx\",\"status\":\"paid\",\"transactionId\":\"TXN001\",\"payTime\":1705123456789}}";
        PaymentResult paymentResult = OrderParser.parsePaymentStatusResponse(paymentStatusJson);
        if (paymentResult != null && paymentResult.isSuccess()) {
            System.out.println("支付状态: " + paymentResult.getStatus());
        }
        
        // ========== 12. 解析会员信息响应 ==========
        String memberResponseJson = "{\"sucess\":true,\"data\":{\"memberId\":\"M001\",\"memberName\":\"张三\",\"mobile\":\"13800138000\",\"balance\":100.00,\"points\":1200,\"level\":\"黄金会员\",\"discountRate\":0.95}}";
        ApiResponse<MemberInfo> memberResponse = ApiParser.parseApiResponse(memberResponseJson, MemberInfo.class);
        if (memberResponse.isSuccess() && memberResponse.getData() != null) {
            MemberInfo member = memberResponse.getData();
            System.out.println("会员: " + member.getMemberName());
            System.out.println("折扣率: " + member.getDiscountRate());
            System.out.println("折后价: ¥" + member.calculateDiscountedPrice(100));
        }
    }
}
```

---

## 五、Gradle 依赖

### build.gradle

```gradle
plugins {
    id 'java'
    id 'application'
}

group = 'com.bohang'
version = '1.0.0'

repositories {
    mavenCentral()
}

dependencies {
    // Gson for JSON parsing
    implementation 'com.google.code.gson:gson:2.10.1'
    
    // Optional: Lombok for reducing boilerplate code
    compileOnly 'org.projectlombok:lombok:1.18.30'
    annotationProcessor 'org.projectlombok:lombok:1.18.30'
    
    // Testing
    testImplementation 'junit:junit:4.13.2'
}

application {
    mainClass = 'com.bohang.parser.example.ParserExample'
}

tasks.named('test') {
    useJUnitPlatform()
}
```

---

## 六、单元测试

### ParserTest.java

```java
package com.bohang.parser;

import com.bohang.parser.models.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParserTest {
    
    @Test
    public void testParseCartResponse() {
        String json = "{\"success\":true,\"data\":{\"items\":[{\"productId\":\"10001\",\"productName\":\"矿泉水\",\"price\":2.00,\"quantity\":2,\"subtotal\":4.00}],\"totalAmount\":4.00,\"payAmount\":4.00,\"itemCount\":1}}";
        
        CartData cartData = CartParser.parseCartResponse(json);
        
        assertNotNull(cartData);
        assertEquals(4.00, cartData.getPayAmount(), 0.01);
        assertEquals(1, cartData.getItemCount());
        assertNotNull(cartData.getItems());
        assertEquals(1, cartData.getItems().size());
        assertEquals("矿泉水", cartData.getItems().get(0).getProductName());
    }
    
    @Test
    public void testBuildAddItemRequest() {
        String json = CartParser.buildAddItemRequest("6901234567890", 2);
        
        assertTrue(json.contains("6901234567890"));
        assertTrue(json.contains("2"));
    }
    
    @Test
    public void testParsePaymentStatusResponse() {
        String json = "{\"success\":true,\"data\":{\"orderId\":\"ORD001\",\"payAmount\":4.00,\"status\":\"paid\"}}";
        
        PaymentResult result = OrderParser.parsePaymentStatusResponse(json);
        
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals("ORD001", result.getOrderId());
        assertEquals(4.00, result.getPayAmount(), 0.01);
    }
    
    @Test
    public void testParseCallbackEvent() {
        String json = "{\"event\":\"payment_success\",\"timestamp\":1705123456789,\"data\":{\"orderId\":\"ORD001\",\"payAmount\":4.00}}";
        
        CallbackEvent event = CallbackParser.parseCallbackEvent(json);
        
        assertNotNull(event);
        assertEquals("payment_success", event.getEvent());
        assertTrue(event.isPaymentSuccess());
    }
    
    @Test
    public void testBuildLoginRequest() {
        String json = ApiParser.buildLoginRequest("testuser", "testpass");
        
        assertTrue(json.contains("testuser"));
        assertTrue(json.contains("testpass"));
        assertTrue(json.contains("app"));
    }
}
```

---

以上代码提供了完整的 JSON 解析功能，包括：

1. **6 个数据模型类**：Product、CartItem、Order、MemberInfo、PaymentResult、回调事件模型
2. **4 个解析器类**：ApiParser、CartParser、OrderParser、CallbackParser
3. **完整的构建和解析方法**
4. **使用示例和单元测试**
