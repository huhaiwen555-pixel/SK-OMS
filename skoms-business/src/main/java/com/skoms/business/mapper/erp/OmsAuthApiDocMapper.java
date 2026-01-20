package com.skoms.business.mapper.erp;

import com.skoms.business.domain.erp.OmsAuthApiDoc;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * ERP接口授权配置Mapper
 * 
 * @author skoms
 */
@Mapper
public interface OmsAuthApiDocMapper {
    
    /**
     * 根据 AppKey 查询授权配置
     * 
     * @param appkey AppKey
     * @return 授权配置信息
     */
    OmsAuthApiDoc selectOmsAuthApiDocByAppKey(@Param("appkey") String appkey);
}
