package com.skoms.business.service.sync;

/**
 * 同步策略接口
 * 用于实现不同业务表的同步逻辑
 * 
 * @author skoms
 */
public interface SyncStrategy {
    
    /**
     * 获取业务表名
     * 
     * @return 业务表名
     */
    String getTableName();
    
    /**
     * 执行数据同步
     * 
     * @param bizId 业务数据ID
     * @param direction 同步方向: TO_OMS, TO_WMS, TO_ERP
     */
    void process(Long bizId, String direction);
}
