package com.skoms.business.service.sync;

import com.skoms.business.domain.oms.GsprecheckPutforOms;
import com.skoms.business.domain.sync.SysSyncTask;
import com.skoms.business.domain.wms.GsprecheckPutforWms;
import java.util.List;

/**
 * 同步数据服务接口
 * 处理跨数据源的同步任务数据访问
 * 
 * @author skoms
 */
public interface ISyncDataService {
    
    // ==================== WMS 数据源操作 (Slave) ====================
    
    /**
     * 从 WMS 查询待处理任务
     * 
     * @param targetSystem 目标系统
     * @param limit 限制条数
     * @return 任务列表
     */
    List<SysSyncTask> fetchSlaveTasks(String targetSystem, int limit);
    
    /**
     * 从 WMS 按表名查询待处理任务
     * 
     * @param targetSystem 目标系统
     * @param bizTable 业务表名
     * @param limit 限制条数
     * @return 任务列表
     */
    List<SysSyncTask> fetchSlaveTasksByBizTable(String targetSystem, String bizTable, int limit);
    
    /**
     * 完成 WMS 任务（归档并删除）
     * 
     * @param taskId 任务ID
     */
    void finishSlaveTask(Long taskId);
    
    /**
     * 从 WMS 根据 billno 查询质量复查申请（返回列表）
     * 
     * @param billno billno
     * @return 质量复查申请列表
     */
    List<GsprecheckPutforWms> selectWmsGsprecheckByBillno(String billno);
    
    /**
     * 保存数据到 WMS
     * 
     * @param data 数据
     */
    void saveToWms(GsprecheckPutforWms data);
    
    // ==================== OMS 数据源操作 (Master) ====================
    
    /**
     * 从 OMS 查询待处理任务
     * 
     * @param targetSystem 目标系统
     * @param limit 限制条数
     * @return 任务列表
     */
    List<SysSyncTask> fetchMasterTasks(String targetSystem, int limit);
    
    /**
     * 从 OMS 按表名查询待处理任务
     * 
     * @param targetSystem 目标系统
     * @param bizTable 业务表名
     * @param limit 限制条数
     * @return 任务列表
     */
    List<SysSyncTask> fetchMasterTasksByBizTable(String targetSystem, String bizTable, int limit);
    
    /**
     * 完成 OMS 任务（归档并删除）
     * 
     * @param taskId 任务ID
     */
    void finishMasterTask(Long taskId);
    
    /**
     * 从 OMS 根据 billno 查询质量复查申请
     * 
     * @param billno billno
     * @return 质量复查申请
     */
    GsprecheckPutforOms selectOmsGsprecheckByBillno(String billno);
    
    /**
     * 从 OMS 根据 billno 和企业ID 查询质量复查申请
     * 
     * @param billno billno
     * @param entid 企业ID
     * @return 质量复查申请
     */
    GsprecheckPutforOms selectOmsGsprecheckByBillnoAndEntid(String billno, String entid);
    
    /**
     * 保存数据到 OMS 并创建 ERP 任务
     * 
     * @param data 数据
     * @param bizId 业务ID (用于创建 ERP 任务)
     */
    void saveToOmsAndCreateErpTask(GsprecheckPutforOms data, Long bizId);
    
    /**
     * 批量保存数据到 OMS 并创建 ERP 任务
     * 
     * @param dataList 数据列表
     * @param bizId 业务ID (用于创建 ERP 任务)
     */
    void batchSaveToOmsAndCreateErpTask(List<GsprecheckPutforOms> dataList, Long bizId);
    
    /**
     * 保存数据到 OMS
     * 
     * @param data 数据
     */
    void saveToOms(GsprecheckPutforOms data);
    
    /**
     * 插入任务到 OMS 任务表
     * 
     * @param task 任务
     */
    void insertMasterTask(SysSyncTask task);
}
