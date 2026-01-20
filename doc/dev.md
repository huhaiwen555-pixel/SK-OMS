# SK-OMS ERP 接口对接及身份鉴权开发文档

## 1. 概述 (Overview)

### 1.1 背景

ERP 系统（外部三方）需要调用 OMS 系统的 `ErpApiController` 接口进行业务数据交互。为了保证安全性及数据的多租户隔离，需要建立一套基于 `APPKEY` 和 `APPSECRET` 的签名认证机制。

### 1.2 核心需求

1. **身份识别**：通过请求头中的 `APPKEY` 识别来源 ERP。
2. **安全鉴权**：利用 `APPSECRET` 对请求进行签名验证，防止篡改。
3. **权限控制**：
* 检查接口是否在 `DISABLEDAPI`（禁用列表）中。
* 检查 `OUTTIME`（过期时间）是否已过期。


4. **数据隔离**：鉴权通过后，获取对应的 `SFENTID`（三方ID）和 `ENTID`（企业ID），并将其注入当前请求上下文，用于后续业务逻辑过滤数据。

## 2. 数据库设计 (Database Design)

基于提供的 SQL，建议在数据库中执行以下建表语句（已添加字段注释）：

```sql
-- ERP 接口授权配置表
create table OMSAUTHAPIDOC
(
    SFENTID     CHAR(19) not null       -- 主键：核算员三方企业ID (用于外部关联)
        constraint OMSAUTHAPIDOC_PK
            primary key,
    APPKEY      VARCHAR2(50) not null,  -- 请求标识 Key (唯一索引)
    APPSECRET   VARCHAR2(50) not null,  -- 签名密钥 Secret
    ENTID       CHAR(19) not null,      -- 内部企业ID (用于内部业务表数据过滤)
    DISABLEDAPI CLOB,                   -- 禁用的接口路径，多个用逗号隔开 (e.g. "/erp/syncStock,/erp/getOrder")
    OUTTIME     VARCHAR2(10),           -- 访问过期日期 (格式: yyyy-MM-dd)
    CALLBACKURL VARCHAR2(200),          -- 业务回调地址
    ORGID       VARCHAR2(20),           -- 机构ID
    ADDTIME     DATE default sysdate    -- 添加时间
);

-- 建议为 APPKEY 建立唯一索引，提高查询效率
CREATE UNIQUE INDEX IDX_OMSAUTH_APPKEY ON OMSAUTHAPIDOC(APPKEY);

```

## 3. 接口规范与签名算法 (API Specification)

为了确保安全，所有请求 `ErpApiController` 的客户端必须遵守以下规范。

### 3.1 请求头 (Headers)

客户端请求必须包含以下 Header：

| Header 字段 | 说明 | 示例 |
| --- | --- | --- |
| `X-App-Key` | 分配的 APPKEY | `erp_client_001` |
| `X-Timestamp` | 当前时间戳 (毫秒) | `1715678901234` |
| `X-Nonce` | 随机字符串 (防重放) | `a1b2c3d4` |
| `X-Sign` | 签名结果 | `(32位 MD5 字符串)` |

### 3.2 签名生成算法 (Client Side)

1. **参数准备**：
* `appKey`
* `appSecret` (不传输，仅参与计算)
* `timestamp`
* `nonce`
* `body` (POST 请求的 JSON 字符串，如果是 GET 请求则为空字符串)


2. **拼接字符串**：
   `str = "appKey=" + appKey + "&nonce=" + nonce + "&timestamp=" + timestamp + "&body=" + body + "&secret=" + appSecret`
3. **生成签名**：
   `sign = MD5(str).toUpperCase()`

## 4. 后端详细设计 (Backend Implementation)

建议在 `skoms-business` 模块中实现核心业务，在 `skoms-framework` 或 `skoms-common` 中实现鉴权切面。

### 4.1 实体类定义 (Java Entity)

文件位置建议：`skoms-business/src/main/java/com/skoms/business/domain/erp/OmsAuthApiDoc.java`

```java
package com.skoms.business.domain.erp;

import com.skoms.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import java.util.Date;

/**
 * ERP接口授权配置对象 OMSAUTHAPIDOC
 */
public class OmsAuthApiDoc extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 核算员三方企业ID */
    private String sfentid;

    /** 请求的标识 */
    private String appkey;

    /** 请求的密钥 */
    private String appsecret;

    /** 企业ID (内部业务关联) */
    private String entid;

    /** 禁用的接口 */
    private String disabledapi;

    /** 访问过期日期 (yyyy-MM-dd) */
    private String outtime;
    
    // ... Getter 和 Setter 方法 ...
}

```

### 4.2 数据上下文持有者 (Context Holder)

为了在 `ErpApiController` 中方便地获取当前企业的 ID，需要一个 ThreadLocal 工具类。

文件位置建议：`skoms-common/src/main/java/com/skoms/common/utils/erp/ErpContextHolder.java`

```java
package com.skoms.common.utils.erp;

/**
 * ERP上下文，用于在线程间传递当前请求的企业信息
 */
public class ErpContextHolder {
    private static final ThreadLocal<String> ENT_ID_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> SF_ENT_ID_HOLDER = new ThreadLocal<>();

    public static void setEntId(String entId) {
        ENT_ID_HOLDER.set(entId);
    }

    public static String getEntId() {
        return ENT_ID_HOLDER.get();
    }

    public static void setSfEntId(String sfEntId) {
        SF_ENT_ID_HOLDER.set(sfEntId);
    }

    public static String getSfEntId() {
        return SF_ENT_ID_HOLDER.get();
    }

    public static void clear() {
        ENT_ID_HOLDER.remove();
        SF_ENT_ID_HOLDER.remove();
    }
}

```

### 4.3 鉴权切面 (AOP Aspect)

创建一个自定义注解 `@ErpAuth` 和对应的切面逻辑，处理查表、验签、注入上下文。

**1. 自定义注解**
`skoms-common/src/main/java/com/skoms/common/annotation/ErpAuth.java`

```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ErpAuth {
    // 是否只做身份提取不做签名强制校验（调试用）
    boolean required() default true;
}

```

**2. 切面逻辑 (核心)**
`skoms-framework/src/main/java/com/skoms/framework/aspectj/ErpAuthAspect.java`

```java
@Aspect
@Component
public class ErpAuthAspect {

    @Autowired
    private IOmsAuthApiDocService authService; // 需要创建对应的Service和Mapper

    @Before("@annotation(erpAuth)")
    public void doBefore(JoinPoint point, ErpAuth erpAuth) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes.getRequest();

        // 1. 获取 Header 信息
        String appKey = request.getHeader("X-App-Key");
        String sign = request.getHeader("X-Sign");
        String timestamp = request.getHeader("X-Timestamp");
        
        if (StringUtils.isEmpty(appKey)) {
            throw new ServiceException("缺少 AppKey");
        }

        // 2. 查询数据库 OMSAUTHAPIDOC
        OmsAuthApiDoc authConfig = authService.selectOmsAuthApiDocByAppKey(appKey);
        
        if (authConfig == null) {
            throw new ServiceException("无效的 AppKey");
        }

        // 3. 校验过期时间
        if (StringUtils.isNotEmpty(authConfig.getOuttime())) {
            Date outDate = DateUtils.parseDate(authConfig.getOuttime());
            if (new Date().after(outDate)) {
                throw new ServiceException("接口授权已过期");
            }
        }

        // 4. 校验禁用接口
        String currentUri = request.getRequestURI();
        if (StringUtils.isNotEmpty(authConfig.getDisabledapi())) {
            String[] disabledApis = authConfig.getDisabledapi().split(",");
            for (String api : disabledApis) {
                if (currentUri.contains(api.trim())) {
                    throw new ServiceException("该接口已被禁用");
                }
            }
        }

        // 5. 签名校验 (略，参考 3.2 算法，后端计算一次MD5与前端传入的X-Sign比对)
        // verifySignature(request, authConfig.getAppsecret(), sign, timestamp, ...);

        // 6. *** 关键步骤：绑定数据权限 ***
        // 将 ENTID 放入上下文，供 Controller 或 Service 直接使用
        ErpContextHolder.setEntId(authConfig.getEntid());
        ErpContextHolder.setSfEntId(authConfig.getSfentid());
    }

    @After(" @annotation(erpAuth)")
    public void doAfter(JoinPoint point, ErpAuth erpAuth) {
        // 清理 ThreadLocal，防止内存泄漏
        ErpContextHolder.clear();
    }
}

```

### 4.4 Controller 实现示例

在 `ErpApiController` 中使用注解。

`skoms-admin/src/main/java/com/skoms/web/controller/app/ErpApiController.java`

```java
@RestController
@RequestMapping("/app/erp")
public class ErpApiController extends BaseController {

    @Autowired
    private IOrderService orderService; // 假设的业务Service

    /**
     * 同步库存接口
     */
    @PostMapping("/syncStock")
    @ErpAuth // 加上此注解，自动执行鉴权和上下文绑定
    public AjaxResult syncStock(@RequestBody StockData data) {
        // 1. 直接获取当前鉴权后的企业ID
        String currentEntId = ErpContextHolder.getEntId();
        
        // 2. 业务逻辑处理，利用 entId 过滤或插入数据
        data.setEntId(currentEntId);
        orderService.processStock(data);
        
        return AjaxResult.success("同步成功");
    }
    
    /**
     * 获取订单列表
     */
    @GetMapping("/getOrders")
    @ErpAuth
    public AjaxResult getOrders() {
        String currentEntId = ErpContextHolder.getEntId();
        // 查询数据库时带上 entId 条件
        return AjaxResult.success(orderService.selectOrderListByEntId(currentEntId));
    }
}

```