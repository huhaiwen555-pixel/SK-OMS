package com.skoms.business.domain.sync;

import lombok.Data;
import java.util.Date;

/**
 * 同步历史表 SYS_SYNC_HISTORY
 * 
 * @author skoms
 */
@Data
public class SysSyncHistory {
    
    /**
     * 历史ID
     */
    private Long historyId;
    
    /**
     * 原任务ID
     */
    private Long origTaskId;
    
    /**
     * 业务表名
     */
    private String bizTable;
    
    /**
     * 业务数据ID
     */
    private Long bizId;
    
    /**
     * 目标系统
     */
    private String targetSystem;
    
    /**
     * 完成时间
     */
    private Date finishTime;
    
    /**
     * 同步结果: SUCCESS, FAILED
     */
    private String syncResult;
}
