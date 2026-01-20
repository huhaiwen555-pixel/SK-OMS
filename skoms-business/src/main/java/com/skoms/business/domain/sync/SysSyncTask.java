package com.skoms.business.domain.sync;

import lombok.Data;
import java.util.Date;

/**
 * 通用同步任务表 SYS_SYNC_TASK
 * 
 * @author skoms
 */
@Data
public class SysSyncTask {
    
    /**
     * 任务ID
     */
    private Long taskId;
    
    /**
     * 业务表名
     */
    private String bizTable;
    
    /**
     * 业务数据ID
     */
    private Long bizId;
    
    /**
     * 目标系统: TO_OMS, TO_ERP, TO_WMS
     */
    private String targetSystem;
    
    /**
     * 业务操作: INSERT, UPDATE, DELETE
     */
    private String bizAction;
    
    /**
     * 重试次数
     */
    private Integer retryCount;
    
    /**
     * 错误信息
     */
    private String errorMsg;
    
    /**
     * 创建时间
     */
    private Date createTime;
}
