package com.skoms.quartz.task;

import com.skoms.business.domain.sync.SyncResult;
import com.skoms.business.service.sync.SkomsSyncJob;
import com.skoms.common.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * OMS-WMS 数据同步定时任务
 * 
 * 定时任务配置示例：
 * 1. 同步所有表:
 *    - WMS->OMS: omsWmsSyncTask.syncWmsToOms()
 *    - OMS->WMS: omsWmsSyncTask.syncOmsToWms()
 * 
 * 2. 同步指定表:
 *    - WMS->OMS: omsWmsSyncTask.syncWmsToOms('GSPRECHECK_PUTFOR')
 *    - OMS->WMS: omsWmsSyncTask.syncOmsToWms('GSPRECHECK_PUTFOR')
 * 
 * 3. 同步指定表(带启用控制):
 *    - WMS->OMS: omsWmsSyncTask.syncWmsToOmsWithControl('GSPRECHECK_PUTFOR', true)
 *    - OMS->WMS: omsWmsSyncTask.syncOmsToWmsWithControl('GSPRECHECK_PUTFOR', true)
 * 
 * 调度日志输出格式：
 *   WMS -> OMS 同步完成 [表: xxx] - 总数: n, 成功: n, 失败: n
 *   异常详情:
 *     1. [TaskID:xx, 表:xx, BizID:xx] 错误信息
 * 
 * @author skoms
 */
@Component("omsWmsSyncTask")
public class OmsWmsSyncTask {
    
    private static final Logger log = LoggerFactory.getLogger(OmsWmsSyncTask.class);
    
    @Autowired
    private SkomsSyncJob skomsSyncJob;
    
    // ==================== WMS -> OMS 同步 ====================
    
    /**
     * 执行 WMS -> OMS 数据同步（同步所有表）
     * 调用示例：omsWmsSyncTask.syncWmsToOms()
     * 
     * @return 执行结果
     */
    public String syncWmsToOms() {
        return syncWmsToOms(null);
    }
    
    /**
     * 执行 WMS -> OMS 数据同步（指定表名）
     * 调用示例：omsWmsSyncTask.syncWmsToOms('GSPRECHECK_PUTFOR')
     * 
     * @param bizTable 业务表名，为空时同步所有表
     * @return 执行结果
     */
    public String syncWmsToOms(String bizTable) {
        return syncWmsToOmsWithControl(bizTable, true);
    }
    
    /**
     * 执行 WMS -> OMS 数据同步（指定表名，带启用控制）
     * 调用示例：omsWmsSyncTask.syncWmsToOmsWithControl('GSPRECHECK_PUTFOR', true)
     * 
     * @param bizTable 业务表名，为空时同步所有表
     * @param enabled 是否启用，false 时跳过执行
     * @return 执行结果（含成功数、失败数、异常详情）
     */
    public String syncWmsToOmsWithControl(String bizTable, Boolean enabled) {
        String tableDesc = StringUtils.isNotEmpty(bizTable) ? bizTable : "所有表";
        
        // 检查是否启用
        if (enabled == null || !enabled) {
            log.info("WMS -> OMS 同步任务未启用，跳过执行 [表: {}]", tableDesc);
            return "任务未启用，跳过执行";
        }
        
        log.info("开始执行 WMS -> OMS 同步定时任务 [表: {}]", tableDesc);
        try {
            SyncResult result = skomsSyncJob.syncWmsToOms(bizTable);
            String summary = result.toSummary();
            log.info(summary);
            return summary;
        } catch (Exception e) {
            String errorMsg = String.format("WMS -> OMS 同步任务执行失败 [表: %s]: %s", tableDesc, e.getMessage());
            log.error(errorMsg, e);
            throw new RuntimeException(errorMsg, e);
        }
    }
    
    // ==================== OMS -> WMS 同步 ====================
    
    /**
     * 执行 OMS -> WMS 数据同步（同步所有表）
     * 调用示例：omsWmsSyncTask.syncOmsToWms()
     * 
     * @return 执行结果
     */
    public String syncOmsToWms() {
        return syncOmsToWms(null);
    }
    
    /**
     * 执行 OMS -> WMS 数据同步（指定表名）
     * 调用示例：omsWmsSyncTask.syncOmsToWms('GSPRECHECK_PUTFOR')
     * 
     * @param bizTable 业务表名，为空时同步所有表
     * @return 执行结果
     */
    public String syncOmsToWms(String bizTable) {
        return syncOmsToWmsWithControl(bizTable, true);
    }
    
    /**
     * 执行 OMS -> WMS 数据同步（指定表名，带启用控制）
     * 调用示例：omsWmsSyncTask.syncOmsToWmsWithControl('GSPRECHECK_PUTFOR', true)
     * 
     * @param bizTable 业务表名，为空时同步所有表
     * @param enabled 是否启用，false 时跳过执行
     * @return 执行结果（含成功数、失败数、异常详情）
     */
    public String syncOmsToWmsWithControl(String bizTable, Boolean enabled) {
        String tableDesc = StringUtils.isNotEmpty(bizTable) ? bizTable : "所有表";
        
        // 检查是否启用
        if (enabled == null || !enabled) {
            log.info("OMS -> WMS 同步任务未启用，跳过执行 [表: {}]", tableDesc);
            return "任务未启用，跳过执行";
        }
        
        log.info("开始执行 OMS -> WMS 同步定时任务 [表: {}]", tableDesc);
        try {
            SyncResult result = skomsSyncJob.syncOmsToWms(bizTable);
            String summary = result.toSummary();
            log.info(summary);
            return summary;
        } catch (Exception e) {
            String errorMsg = String.format("OMS -> WMS 同步任务执行失败 [表: %s]: %s", tableDesc, e.getMessage());
            log.error(errorMsg, e);
            throw new RuntimeException(errorMsg, e);
        }
    }
}
