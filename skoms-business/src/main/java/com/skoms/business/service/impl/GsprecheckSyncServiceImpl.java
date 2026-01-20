package com.skoms.business.service.impl;
import com.skoms.business.domain.oms.GsprecheckPutforOms;
import com.skoms.business.domain.wms.GsprecheckPutforWms;
import com.skoms.business.domain.wms.OmsApiTaskWms;
import com.skoms.business.domain.wms.OmsApiTaskHistoryWms;
import com.skoms.business.service.IGsprecheckDataService;
import com.skoms.business.service.IGsprecheckSyncService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 质量复查申请同步Service业务层处理
 * 
 * @author skoms
 */
@Service
public class GsprecheckSyncServiceImpl implements IGsprecheckSyncService 
{
    private static final Logger log = LoggerFactory.getLogger(GsprecheckSyncServiceImpl.class);
    
    @Autowired
    private IGsprecheckDataService gsprecheckDataService;

    /**
     * 同步WMS质量复查申请数据到OMS
     * 采用单个任务处理模式，确保一个任务失败不影响其他任务
     * 
     * @return 同步结果信息
     */
    @Override
    public String syncGsprecheckPutfor()
    {
        int successCount = 0;
        int failCount = 0;
        int skipCount = 0;
        
        try {
            // 1. [WMS]根据任务类型TASKTYPE查询任务表里面是否有可执行的任务
            List<OmsApiTaskWms> taskList = gsprecheckDataService.selectTasksByTasktype("GSPRECHECKPUTFOR");
            
            if (taskList == null || taskList.isEmpty()) {
                log.info("没有找到待执行的质量复查申请任务");
                return "没有待执行的任务";
            }
            
            log.info("找到{}条待执行的质量复查申请任务，开始逐个处理", taskList.size());
            
            // 2. 循环处理每个任务，确保单个任务失败不影响其他任务
            for (OmsApiTaskWms task : taskList) {
                try {
                    // 处理单个任务
                    processSingleTask(task);
                    successCount++;
                    log.info("任务处理成功 [PID: {}, KeyID: {}]", task.getPid(), task.getKeyid());
                    
                } catch (Exception e) {
                    failCount++;
                    // 捕获异常，打印日志，确保不影响List中下一个任务的执行
                    log.error("任务处理失败 [PID: {}, KeyID: {}], 错误信息: {}", 
                            task.getPid(), task.getKeyid(), e.getMessage(), e);
                }
            }
            
            String result = String.format("同步完成 - 总任务数: %d, 成功: %d, 失败: %d, 跳过: %d", 
                    taskList.size(), successCount, failCount, skipCount);
            log.info(result);
            return result;
            
        } catch (Exception e) {
            log.error("获取任务列表失败", e);
            return "同步失败: " + e.getMessage();
        }
    }
    
    /**
     * 处理单个任务的完整流程
     * 遵循最终一致性原则：读取WMS -> 写入OMS -> 归档WMS
     * 
     * @param task 待处理的任务
     */
    private void processSingleTask(OmsApiTaskWms task) {
        // 2. [WMS] 查询业务数据
        List<GsprecheckPutforWms> wmsList = gsprecheckDataService.selectGsprecheckByBillnos(
                Collections.singletonList(task.getKeyid()));
        
        // 特殊情况处理：有任务但没数据（脏数据任务）
        if (wmsList == null || wmsList.isEmpty()) {
            log.warn("发现空任务，直接归档 [PID: {}, KeyID: {}]", task.getPid(), task.getKeyid());
            // 直接归档并删除任务，防止死循环
            archiveTask(task);
            return;
        }
        
        log.debug("任务查询到{}条业务数据 [KeyID: {}]", wmsList.size(), task.getKeyid());
        
        // 3. [OMS] 写入数据（关键点：需处理主键冲突）
        try {
            List<GsprecheckPutforOms> omsList = convertWmsToOms(wmsList);
            int insertCount = gsprecheckDataService.insertGsprecheckToOms(omsList);
            log.debug("成功插入{}条数据到OMS [KeyID: {}]", insertCount, task.getKeyid());
            
        } catch (DuplicateKeyException e) {
            // 主键冲突：说明数据已存在于OMS，视为成功，继续执行归档
            log.info("数据已存在于OMS，视为成功，继续执行归档 [KeyID: {}]", task.getKeyid());
            
        } catch (DataIntegrityViolationException e) {
            // 数据完整性异常：字段过长、非空约束等
            log.error("数据完整性异常，不归档任务，等待人工介入 [KeyID: {}], 错误信息: {}", 
                    task.getKeyid(), e.getMessage());
            // 抛出异常，不归档任务，保留在WMS中等待修复
            throw e;
            
        } catch (Exception e) {
            // 其他异常（如网络断开、数据库宕机）
            log.error("OMS写入异常，保留任务等待下次重试 [KeyID: {}], 错误信息: {}", 
                    task.getKeyid(), e.getMessage());
            // 抛出异常以中断流程，保留WMS任务等待下次重试
            throw e;
        }
        
        // 4. [WMS] 归档并删除任务（只有步骤3成功或判定重复时才执行）
        archiveTask(task);
    }
    
    /**
     * 归档任务：将任务移入历史表并从任务表删除
     * 
     * @param task 待归档的任务
     */
    private void archiveTask(OmsApiTaskWms task) {
        try {
            // 插入历史表
            OmsApiTaskHistoryWms history = new OmsApiTaskHistoryWms();
            BeanUtils.copyProperties(task, history);
            gsprecheckDataService.insertTaskHistory(Collections.singletonList(history));
            
            // 删除任务
            gsprecheckDataService.deleteTasksByPids(Collections.singletonList(task.getPid()));
            
            log.debug("任务归档成功 [PID: {}]", task.getPid());
            
        } catch (Exception e) {
            log.error("任务归档失败 [PID: {}], 错误信息: {}", task.getPid(), e.getMessage(), e);
            throw new RuntimeException("任务归档失败", e);
        }
    }
    

    /**
     * 将WMS实体转换为OMS实体
     */
    private List<GsprecheckPutforOms> convertWmsToOms(List<GsprecheckPutforWms> wmsList) {
        List<GsprecheckPutforOms> omsList = new ArrayList<>();
        for (GsprecheckPutforWms wms : wmsList) {
            GsprecheckPutforOms oms = new GsprecheckPutforOms();
            BeanUtils.copyProperties(wms, oms);
            // 设置WMS来源字段
            oms.setWmsbillno(wms.getBillno());
            oms.setWmsbillcode(wms.getBillcode());
            omsList.add(oms);
        }
        return omsList;
    }
    
    /**
     * 将任务实体转换为任务历史实体
     */
    private List<OmsApiTaskHistoryWms> convertTaskToHistory(List<OmsApiTaskWms> taskList) {
        List<OmsApiTaskHistoryWms> historyList = new ArrayList<>();
        for (OmsApiTaskWms task : taskList) {
            OmsApiTaskHistoryWms history = new OmsApiTaskHistoryWms();
            BeanUtils.copyProperties(task, history);
            historyList.add(history);
        }
        return historyList;
    }
}
