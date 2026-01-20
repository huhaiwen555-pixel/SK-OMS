package com.skoms.business.service.erp;

import com.skoms.business.domain.erp.OmsAuthApiDoc;

/**
 * ERP接口授权配置Service接口
 * 
 * @author skoms
 */
public interface IOmsAuthApiDocService {
    
    /**
     * 根据 AppKey 查询授权配置
     * 
     * @param appkey AppKey
     * @return 授权配置信息
     */
    OmsAuthApiDoc selectOmsAuthApiDocByAppKey(String appkey);
}
