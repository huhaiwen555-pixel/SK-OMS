package com.skoms.business.domain.erp;

import com.skoms.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * ERP接口授权配置对象 OMSAUTHAPIDOC
 * 
 * @author skoms
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OmsAuthApiDoc extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 核算员三方企业ID */
    private String sfentid;

    /** 请求的标识 Key */
    private String appkey;

    /** 请求的密钥 Secret */
    private String appsecret;

    /** 内部企业ID (用于内部业务表数据过滤) */
    private String entid;

    /** 禁用的接口路径，多个用逗号隔开 */
    private String disabledapi;

    /** 访问过期日期 (格式: yyyy-MM-dd) */
    private String outtime;

    /** 业务回调地址 */
    private String callbackurl;

    /** 机构ID */
    private String orgid;
}
