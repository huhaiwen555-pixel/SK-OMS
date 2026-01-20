package com.skoms.business.service.sync;
import com.skoms.business.domain.sync.SyncResult;
import com.skoms.business.domain.sync.SysSyncTask;
import com.skoms.common.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * WMS/OMS 同步调度任务
 * 支持双向数据同步，支持按表名过滤
 * 
 * 定时任务配置说明：
 * - 同步所有表: omsWmsSyncTask.syncWmsToOms() / omsWmsSyncTask.syncOmsToWms()
 * - 同步指定表: omsWmsSyncTask.syncWmsToOms('GSPRECHECK_PUTFOR') / omsWmsSyncTask.syncOmsToWms('GSPRECHECK_PUTFOR')
 * 
 * @author skoms
 */
@Component("skomsSyncJob")
public class SkomsSyncJob {
    
    private static final Logger log = LoggerFactory.getLogger(SkomsSyncJob.class);
    
    /** 每次处理的任务数量限制 */
    private static final int TASK_LIMIT = 50;
    
    @Autowired
    private ISyncDataService syncDataService;
    
    @Autowired
    private Map<String, SyncStrategy> strategyMap;
    
    /** 按表名索引的策略处理器映射 */
    private Map<String, SyncStrategy> handlerMap = new HashMap<>();
    
    /**
     * 初始化策略处理器映射
     */
    @PostConstruct
    public void init() {
        strategyMap.values().forEach(s -> handlerMap.put(s.getTableName(), s));
        log.info("同步策略初始化完成，注册策略: {}", handlerMap.keySet());
    }
    
    /**
     * 任务 A: 从 WMS(Slave) 拉取数据到 OMS(Master)
     * 同步所有表
     * 
     * @return 同步结果
     */
    public SyncResult syncWmsToOms() {
        return syncWmsToOms(null);
    }
    
    /**
     * 任务 A: 从 WMS(Slave) 拉取数据到 OMS(Master)
     * 支持指定表名过滤
     * 
     * 流程:
     * 1. [Slave] 从 WMS 抢占任务
     * 2. 执行搬运 (内部自动切源)
     * 3. [Slave] 搬运成功，清理 WMS 任务
     * 
     * @param bizTable 业务表名，传 null 或空字符串表示同步所有表
     * @return 同步结果
     */
    public SyncResult syncWmsToOms(String bizTable) {
        String tableFilter = StringUtils.isNotEmpty(bizTable) ? bizTable : "所有表";
        log.info("开始执行 WMS -> OMS 同步任务，表名过滤: {}", tableFilter);
        
        SyncResult result = new SyncResult("WMS -> OMS", tableFilter);
        
        try {
            // 1. [Slave] 从 WMS 抢占任务（根据是否有表名过滤决定调用哪个方法）
            List<SysSyncTask> tasks;
            if (StringUtils.isNotEmpty(bizTable)) {
                tasks = syncDataService.fetchSlaveTasksByBizTable("TO_OMS", bizTable, TASK_LIMIT);
            } else {
                tasks = syncDataService.fetchSlaveTasks("TO_OMS", TASK_LIMIT);
            }
            
            if (tasks == null || tasks.isEmpty()) {
                log.debug("没有待处理的 WMS -> OMS 任务");
                result.setTotalCount(0);
                return result;
            }
            
            result.setTotalCount(tasks.size());
            log.info("获取到 {} 条 WMS -> OMS 待处理任务", tasks.size());
            
            for (SysSyncTask task : tasks) {
                try {
                    SyncStrategy strategy = handlerMap.get(task.getBizTable());
                    if (strategy != null) {
                        // 2. 执行搬运 (内部自动切源)
                        try {
                            strategy.process(task.getBizId(), "TO_OMS");
                        } catch (Exception e) {
                            // 判断是否为违反唯一约束条件的异常
                            if (isUniqueConstraintViolation(e)) {
                                log.warn("数据已存在，跳过处理 [TaskID: {}, BizTable: {}, BizID: {}]", 
                                        task.getTaskId(), task.getBizTable(), task.getBizId());
                                // 继续执行下面的清理任务
                            } else {
                                throw e; // 如果不是唯一约束违反，则重新抛出异常
                            }
                        }
                        // 3. [Slave] 搬运成功，清理 WMS 任务
                        syncDataService.finishSlaveTask(task.getTaskId());
                        result.addSuccess();
                        log.debug("任务处理成功 [TaskID: {}, BizTable: {}, BizID: {}]", 
                                task.getTaskId(), task.getBizTable(), task.getBizId());
                    } else {
                        log.warn("未找到表 {} 对应的同步策略，跳过任务 [TaskID: {}]", 
                                task.getBizTable(), task.getTaskId());
                        result.addNoStrategyFailure(task.getBizTable(), task.getTaskId());
                    }
                } catch (Exception e) {
                    result.addFailure(task.getTaskId(), task.getBizTable(), task.getBizId(), e.getMessage());
                    log.error("任务处理失败 [TaskID: {}, BizTable: {}, BizID: {}], 错误: {}", 
                            task.getTaskId(), task.getBizTable(), task.getBizId(), e.getMessage(), e);
                }
            }
            
            log.info("WMS -> OMS 同步完成 [表: {}] - 成功: {}, 失败: {}", 
                    tableFilter, result.getSuccessCount(), result.getFailCount());
            
        } catch (Exception e) {
            result.setGlobalError(e.getMessage());
            log.error("WMS -> OMS 同步任务执行失败 [表: {}]: {}", tableFilter, e.getMessage(), e);
        }
        
        return result;
    }
    
    /**
     * 任务 B: 从 OMS(Master) 回传数据到 WMS(Slave)
     * 同步所有表
     * 
     * @return 同步结果
     */
    public SyncResult syncOmsToWms() {
        return syncOmsToWms(null);
    }
    
    /**
     * 任务 B: 从 OMS(Master) 回传数据到 WMS(Slave)
     * 支持指定表名过滤
     * 
     * 流程:
     * 1. [Master] 从 OMS 抢占任务
     * 2. 执行搬运 (内部自动切源)
     * 3. [Master] 清理 OMS 任务
     * 
     * @param bizTable 业务表名，传 null 或空字符串表示同步所有表
     * @return 同步结果
     */
    public SyncResult syncOmsToWms(String bizTable) {
        String tableFilter = StringUtils.isNotEmpty(bizTable) ? bizTable : "所有表";
        log.info("开始执行 OMS -> WMS 同步任务，表名过滤: {}", tableFilter);
        
        SyncResult result = new SyncResult("OMS -> WMS", tableFilter);
        
        try {
            // 1. [Master] 从 OMS 抢占任务（根据是否有表名过滤决定调用哪个方法）
            List<SysSyncTask> tasks;
            if (StringUtils.isNotEmpty(bizTable)) {
                tasks = syncDataService.fetchMasterTasksByBizTable("TO_WMS", bizTable, TASK_LIMIT);
            } else {
                tasks = syncDataService.fetchMasterTasks("TO_WMS", TASK_LIMIT);
            }
            
            if (tasks == null || tasks.isEmpty()) {
                log.debug("没有待处理的 OMS -> WMS 任务");
                result.setTotalCount(0);
                return result;
            }
            
            result.setTotalCount(tasks.size());
            log.info("获取到 {} 条 OMS -> WMS 待处理任务", tasks.size());
            
            for (SysSyncTask task : tasks) {
                try {
                    SyncStrategy strategy = handlerMap.get(task.getBizTable());
                    if (strategy != null) {
                        // 2. 执行搬运 (内部自动切源)
                        try {
                            strategy.process(task.getBizId(), "TO_WMS");
                        } catch (Exception e) {
                            // 判断是否为违反唯一约束条件的异常
                            if (isUniqueConstraintViolation(e)) {
                                log.warn("数据已存在，跳过处理 [TaskID: {}, BizTable: {}, BizID: {}]", 
                                        task.getTaskId(), task.getBizTable(), task.getBizId());
                                // 继续执行下面的清理任务
                            } else {
                                throw e; // 如果不是唯一约束违反，则重新抛出异常
                            }
                        }
                        // 3. [Master] 清理 OMS 任务
                        syncDataService.finishMasterTask(task.getTaskId());
                        result.addSuccess();
                        log.debug("任务处理成功 [TaskID: {}, BizTable: {}, BizID: {}]", 
                                task.getTaskId(), task.getBizTable(), task.getBizId());
                    } else {
                        log.warn("未找到表 {} 对应的同步策略，跳过任务 [TaskID: {}]", 
                                task.getBizTable(), task.getTaskId());
                        result.addNoStrategyFailure(task.getBizTable(), task.getTaskId());
                    }
                } catch (Exception e) {
                    result.addFailure(task.getTaskId(), task.getBizTable(), task.getBizId(), e.getMessage());
                    log.error("任务处理失败 [TaskID: {}, BizTable: {}, BizID: {}], 错误: {}", 
                            task.getTaskId(), task.getBizTable(), task.getBizId(), e.getMessage(), e);
                }
            }
            
            log.info("OMS -> WMS 同步完成 [表: {}] - 成功: {}, 失败: {}", 
                    tableFilter, result.getSuccessCount(), result.getFailCount());
            
        } catch (Exception e) {
            result.setGlobalError(e.getMessage());
            log.error("OMS -> WMS 同步任务执行失败 [表: {}]: {}", tableFilter, e.getMessage(), e);
        }
        
        return result;
    }
    
    /**
     * 判断异常是否为唯一约束违反
     * 
     * @param e 异常对象
     * @return 是否为唯一约束违反
     */
    private boolean isUniqueConstraintViolation(Exception e) {
        if (e.getMessage() == null) {
            return false;
        }
        String msg = e.getMessage().toLowerCase();
        // 检查常见的唯一约束违反错误信息
        return msg.contains("unique constraint") ||          // Oracle, MySQL, PostgreSQL
               msg.contains("duplicate key") ||             // SQL Server
               msg.contains("违反唯一约束条件") ||           // 中文Oracle错误
               msg.contains("主键重复") ||                  // 中文错误
               msg.contains("duplicate entry") ||         // MySQL
               msg.contains("pk_") ||                      // 主键约束
               msg.contains("uk_");                        // 唯一约束
    }
}
