package com.skoms.business.service;

/**
 * 质量复查申请同步Service接口
 * 
 * @author skoms
 */
public interface IGsprecheckSyncService 
{
    /**
     * 同步WMS质量复查申请数据到OMS
     * 
     * @return 同步结果信息
     */
    String syncGsprecheckPutfor();
}
