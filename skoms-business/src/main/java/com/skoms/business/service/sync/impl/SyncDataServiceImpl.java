package com.skoms.business.service.sync.impl;

import com.skoms.business.domain.oms.GsprecheckPutforOms;
import com.skoms.business.domain.sync.SysSyncTask;
import com.skoms.business.domain.wms.GsprecheckPutforWms;
import com.skoms.business.mapper.oms.GsprecheckPutforOmsMapper;
import com.skoms.business.mapper.sync.SysSyncTaskMapper;
import com.skoms.business.mapper.wms.GsprecheckPutforWmsMapper;
import com.skoms.business.service.sync.ISyncDataService;
import com.skoms.common.annotation.DataSource;
import com.skoms.common.enums.DataSourceType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * 同步数据服务实现
 * 处理跨数据源的同步任务数据访问
 * 
 * @author skoms
 */
@Service
public class SyncDataServiceImpl implements ISyncDataService {
    
    private static final Logger log = LoggerFactory.getLogger(SyncDataServiceImpl.class);
    
    @Autowired
    private SysSyncTaskMapper sysSyncTaskMapper;
    
    @Autowired
    private GsprecheckPutforWmsMapper gsprecheckPutforWmsMapper;
    
    @Autowired
    private GsprecheckPutforOmsMapper gsprecheckPutforOmsMapper;
    
    // ==================== WMS 数据源操作 (Slave) ====================
    
    @Override
    @DataSource(DataSourceType.SLAVE)
    public List<SysSyncTask> fetchSlaveTasks(String targetSystem, int limit) {
        return sysSyncTaskMapper.selectPendingTasks(targetSystem, limit);
    }
    
    @Override
    @DataSource(DataSourceType.SLAVE)
    public List<SysSyncTask> fetchSlaveTasksByBizTable(String targetSystem, String bizTable, int limit) {
        return sysSyncTaskMapper.selectPendingTasksByBizTable(targetSystem, bizTable, limit);
    }
    
    @Override
    @DataSource(DataSourceType.SLAVE)
    @Transactional
    public void finishSlaveTask(Long taskId) {
        sysSyncTaskMapper.moveToHistory(taskId);
        sysSyncTaskMapper.deleteTask(taskId);
        log.debug("WMS任务归档完成 [TaskID: {}]", taskId);
    }
    
    @Override
    @DataSource(DataSourceType.SLAVE)
    public List<GsprecheckPutforWms> selectWmsGsprecheckByBillno(String billno) {
        return gsprecheckPutforWmsMapper.selectByBillno(billno);
    }
    
    @Override
    @DataSource(DataSourceType.SLAVE)
    @Transactional
    public void saveToWms(GsprecheckPutforWms data) {
        gsprecheckPutforWmsMapper.insertOrUpdate(data);
        log.debug("数据写入WMS成功 [Billno: {}]", data.getBillno());
    }
    
    // ==================== OMS 数据源操作 (Master) ====================
    
    @Override
    @DataSource(DataSourceType.MASTER)
    public List<SysSyncTask> fetchMasterTasks(String targetSystem, int limit) {
        return sysSyncTaskMapper.selectPendingTasks(targetSystem, limit);
    }
    
    @Override
    @DataSource(DataSourceType.MASTER)
    public List<SysSyncTask> fetchMasterTasksByBizTable(String targetSystem, String bizTable, int limit) {
        return sysSyncTaskMapper.selectPendingTasksByBizTable(targetSystem, bizTable, limit);
    }
    
    @Override
    @DataSource(DataSourceType.MASTER)
    @Transactional
    public void finishMasterTask(Long taskId) {
        sysSyncTaskMapper.moveToHistory(taskId);
        sysSyncTaskMapper.deleteTask(taskId);
        log.debug("OMS任务归档完成 [TaskID: {}]", taskId);
    }
    
    @Override
    @DataSource(DataSourceType.MASTER)
    public GsprecheckPutforOms selectOmsGsprecheckByBillno(String billno) {
        return gsprecheckPutforOmsMapper.selectByBillno(billno);
    }
    
    @Override
    @DataSource(DataSourceType.MASTER)
    public GsprecheckPutforOms selectOmsGsprecheckByBillnoAndEntid(String billno, String entid) {
        return gsprecheckPutforOmsMapper.selectByBillnoAndEntid(billno, entid);
    }
    
    @Override
    @DataSource(DataSourceType.MASTER)
    @Transactional
    public void saveToOmsAndCreateErpTask(GsprecheckPutforOms data, Long bizId) {
        // A. 写入 OMS 业务表
        gsprecheckPutforOmsMapper.insert(data);
        log.debug("数据写入OMS成功 [Billno: {}]", data.getBillno());
        
        // B. 插入 OMS 任务表 (供 ERP 轮询)
        SysSyncTask task = new SysSyncTask();
        task.setBizTable("GSPRECHECK_PUTFOR");
        task.setBizId(bizId);
        task.setTargetSystem("TO_ERP");
        task.setBizAction("INSERT");
        sysSyncTaskMapper.insertTask(task);
        log.debug("ERP任务创建成功 [BizID: {}]", bizId);
    }
    
    @Override
    @DataSource(DataSourceType.MASTER)
    @Transactional
    public void batchSaveToOmsAndCreateErpTask(List<GsprecheckPutforOms> dataList, Long bizId) {
        if (dataList == null || dataList.isEmpty()) {
            log.warn("数据列表为空，跳过批量保存");
            return;
        }
        
        // A. 批量写入 OMS 业务表
        int insertCount = gsprecheckPutforOmsMapper.batchInsert(dataList);
        log.info("批量写入OMS成功 [BizID: {}, 条数: {}]", bizId, insertCount);
        
        // B. 创建一个 ERP 任务（一个 billno 只创建一个任务）
        SysSyncTask task = new SysSyncTask();
        task.setBizTable("GSPRECHECK_PUTFOR");
        task.setBizId(bizId);
        task.setTargetSystem("TO_ERP");
        task.setBizAction("INSERT");
        sysSyncTaskMapper.insertTask(task);
        log.info("ERP任务创建成功 [BizID: {}]", bizId);
    }
    
    @Override
    @DataSource(DataSourceType.MASTER)
    @Transactional
    public void saveToOms(GsprecheckPutforOms data) {
        gsprecheckPutforOmsMapper.insertOrUpdate(data);
        log.debug("数据写入OMS成功 [Billno: {}]", data.getBillno());
    }
    
    @Override
    @DataSource(DataSourceType.MASTER)
    @Transactional
    public void insertMasterTask(SysSyncTask task) {
        sysSyncTaskMapper.insertTask(task);
        log.debug("OMS任务创建成功 [BizTable: {}, BizID: {}, Target: {}]", 
                task.getBizTable(), task.getBizId(), task.getTargetSystem());
    }
}
