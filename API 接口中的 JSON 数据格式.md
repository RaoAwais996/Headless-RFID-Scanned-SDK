## 一、API 接口中的 JSON 数据格式

### 1.1 登录请求

**位置：** `Api.java` → `Login()`

**请求格式：**
```json
{
  "username": "收银员账号",
  "password": "密码",
  "clientid": "app",
  "socialCode": "",
  "captchaVerification": "11"
}
```

### 1.2 刷新 Token

**位置：** `Api.java` → `refreshToken()`

**请求格式：**
```json
{}  // 空对象，token 通过 URL 参数传递
```

**URL 参数：** `?refreshToken={refreshToken}`

### 1.3 商品列表查询

**位置：** `Api.java` → `getProduct()`

**请求格式（RetailProductPageReqVO）：**
```json
{
  "pageNo": 1,
  "pageSize": 50,
  "barCode": "6901234567890",      // 可选
  "categoryId": "分类ID",           // 可选
  "status": 1,                      // 1-上架
  "epc": "E20000123456789012345678", // 可选
  "storeId": "门店ID"               // 自动填充
}
```

### 1.4 创建订单

**位置：** `Api.java` → `createOrder()`

**请求格式（FormOrder）：**
```json
{
  "storeId": "门店ID",
  "clientId": "设备序列号",
  "clientType": "APP",
  "userMobile": "会员手机号",        // 可选
  "products": [
    {
      "productId": "商品ID",
      "count": 2,
      "derate": 0,
      "discount": 0,
      "epc": "[\"EPC1\",\"EPC2\"]"    // JSON 字符串数组
    }
  ]
}
```

### 1.5 确认订单/支付

**位置：** `Api.java` → `confirmOrder()`

**请求格式（AppConfirmOrderReqVO）：**
```json
{
  "orderId": "订单ID",
  "payCode": "支付码",
  "payType": "WxBToC"               // 支付类型
}
```

### 1.6 通用响应格式

**位置：** `Api.java` 中使用的 `Result<T>` 类

**成功响应：**
```json
{
  "sucess": true,
  "data": {},      // 具体业务数据
  "msg": null
}
```

**失败响应：**
```json
{
  "sucess": false,
  "data": null,
  "msg": "错误信息"
}
```

---

## 二、RFID 相关数据格式

### 2.1 EPC 标签数据（标签盘点）

**位置：** `MainActivity.java` → `reportForInventory()` / `EPCBean`

**从读写器上报的原始数据格式：**
```
[PC(2字节)] + [EPC数据(可变)] + [CRC(2字节)] + [天线号(1字节)] + [RSSI(2字节)]
```

**解析后的 EPCBean 结构：**
```json
{
  "epc": "E20000123456789012345678",  // EPC 码（24位十六进制）
  "rssi": -52.5,                       // 信号强度（dBm）
  "ant": 0,                            // 天线编号（0 表示天线1）
  "count": 3,                          // 被读取次数
  "pc": "3000",                        // 协议控制位（可选）
  "crc": "1234"                        // CRC 校验值（可选）
}
```

### 2.2 自动读取标签数据（多区域）

**位置：** `MainActivity.java` → `reportForAutoRead()` / `reportForMultiBankAutoRead()`

**自动读取的 EPCBean 扩展结构：**
```json
{
  "epc": "E20000123456789012345678",
  "tid": "E20000123456789012345678TID",  // TID 区数据
  "user": "USER_DATA",                    // User 区数据
  "reserve": "RESERVE_DATA",              // Reserve 区数据
  "rssi": -52.5,
  "ant": 0,
  "count": 1
}
```

### 2.3 设备发现上报

**位置：** `NetReaderFindActivity.java` → `EraLinkReaderReportCallback`

**上报数据格式（纯文本，非 JSON）：**
```
ip=192.168.1.100;mac_address=0004620A2204;version=V3.0.1;name=ELT-G46;net_mode=1
```

**字段说明：**

| 字段 | 说明 |
|------|------|
| `ip` | 设备 IP 地址 |
| `mac_address` | MAC 地址（12位十六进制） |
| `version` | 固件版本 |
| `name` | 设备名称 |
| `net_mode` | 网络模式：0-客户端，1-服务端 |

---

## 三、一卡通/串口设备数据格式

### 3.1 支付请求数据

**位置：** `MyApplication.java` → `sendData()` / `cancelPaydata()`

**发送格式（十六进制字节流）：**

| 字段 | 长度 | 说明 |
|------|------|------|
| 帧头 | 1 字节 | `0x5A` |
| 包序号 | 2 字节 | 递增序号 |
| 命令类别 | 1 字节 | `0x01` |
| 命令码 | 1 字节 | `0xA2`（支付）/ `0xA4`（取消） |
| 数据长度 | 2 字节 | 如 `0x00 0x04` |
| 金额 | 4 字节 | 单位：分 |
| LRC 校验 | 1 字节 | 异或校验 |

**支付命令示例（十六进制）：**
```
5A 00 01 01 A2 00 04 00 00 00 04 A2
```
- `5A` - 帧头
- `00 01` - 包序号（1）
- `01` - 命令类别
- `A2` - 支付命令码
- `00 04` - 数据长度（4字节）
- `00 00 00 04` - 金额（4分）
- `A2` - LRC 校验

### 3.2 支付返回数据

**位置：** `MyApplication.java` → `handleronecard`

**返回格式（十六进制字符串）：**
```
5A00890154 0001 00 DD
```

**成功支付返回示例：**
```
5A00890152001A0000000000000000000300000A280000A0A020250115090129D2
```

**解析规则：**

| 位置 | 长度 | 说明 |
|------|------|------|
| 0-2 | 1 字节 | 帧头 `5A` |
| 2-6 | 2 字节 | 包序号 |
| 6-8 | 1 字节 | 命令类别（`01`） |
| 8-10 | 1 字节 | 命令码（`52`=支付成功，`54`=取消成功） |
| 10-14 | 2 字节 | 数据长度 |
| 14-16 | 1 字节 | 返回码（`00`=成功） |
| 16-36 | 10 字节 | 卡号 |
| 36-44 | 4 字节 | 交易金额（单位：分） |
| 44-52 | 4 字节 | 余额 |
| 52-... | 7 字节 | 交易日期 |

---

## 四、本地 API 服务 JSON 格式

### 4.1 通用响应格式

**位置：** 之前的 `Local Cashier Terminal API Documentation`

```json
{
  "success": true,
  "message": "success",
  "data": {},
  "timestamp": 1705123456789
}
```

### 4.2 购物车响应

```json
{
  "success": true,
  "message": "success",
  "data": {
    "items": [
      {
        "productId": "10001",
        "productName": "矿泉水",
        "price": 2.00,
        "quantity": 2,
        "subtotal": 4.00,
        "epc": "E20000123456789012345678",
        "barcode": "6901234567890"
      }
    ],
    "totalAmount": 9.00,
    "discountAmount": 0.00,
    "payAmount": 9.00,
    "memberMobile": "13800138000",
    "memberName": "张三",
    "cartId": "CART202601120001"
  }
}
```

### 4.3 回调事件格式

```json
{
  "event": "payment_success",
  "timestamp": 1705123456789,
  "data": {
    "orderId": "ORD202601120001",
    "payAmount": 9.00,
    "payType": "wx",
    "transactionId": "TXN202601120001"
  }
}
```

---

## 五、配置文件格式

### 5.1 config.ini 格式

**位置：** `assets/config.ini` 和下载的 frpc 配置

这是 **INI 格式**，不是 JSON：

```ini
[common]
server_addr = 127.0.0.1
server_port = 7000

[web]
type = http
local_port = 80
custom_domains = www.example.com
```

### 5.2 频段配置文件

**位置：** `LoadTestConfigTask` 中读取的 `channelNumberToFrequency.cfg`

**格式：** JSON 文件，内容示例：
```json
{
  "China": [918.5, 919.0, 919.5, ...],
  "FCC": [902.75, 903.25, ...],
  "Europe": [865.7, 866.3, ...],
  "Korea": [917.5, 918.0, ...],
  "Japan": [916.8, 917.2, ...]
}
```

---

## 六、总结表格

| 数据类型 | 格式 | 使用位置 |
|----------|------|----------|
| **API 请求/响应** | JSON | `Api.java`（登录、商品、订单） |
| **EPC 标签数据** | 二进制 + 解析为对象 | `MainActivity.java`（RFID 盘点） |
| **设备发现上报** | 键值对字符串（`key=value;`） | `NetReaderFindActivity.java` |
| **一卡通通信** | 十六进制字节流 | `MyApplication.java`（Netty） |
| **本地 API** | JSON | 本地 HTTP 服务（端口 8080） |
| **配置文件** | INI / JSON | `config.ini`、频段配置文件 |

---

如果需要我帮你：
1. **生成完整的 API 文档**（基于这些 JSON 格式）
2. **编写 JSON 解析示例代码**
3. **分析某个特定接口的数据结构**

请告诉我。