package com.skoms.web.controller.app;
import com.skoms.business.domain.oms.GsprecheckPutforOms;
import com.skoms.business.domain.sync.SysSyncTask;
import com.skoms.business.service.sync.ISyncDataService;
import com.skoms.common.annotation.Anonymous;
import com.skoms.common.annotation.ErpAuth;
import com.skoms.common.core.domain.AjaxResult;
import com.skoms.common.utils.ErpContextHolder;
import com.skoms.common.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ERP API 控制器
 * 供 ERP 系统调用的对外接口
 * 
 * 说明: ERP 只跟 Master (OMS) 交互，无需切换数据源
 * 
 * @author skoms
 */
@RestController
@RequestMapping("/api/erp")
public class ErpApiController {
    
    private static final Logger log = LoggerFactory.getLogger(ErpApiController.class);
    
    @Autowired
    private ISyncDataService syncDataService;
    
    /**
     * 1. 轮询接口: 获取 OMS 中待发往 ERP 的数据
     * 
     * ERP 定时调用此接口，获取待同步的数据
     * 
     * @param bizTable 业务表名，为空时获取所有表的数据
     * @param entid 企业ID（可选，鉴权通过后自动从上下文获取）
     * @param limit 获取条数限制，默认100
     * @return 待同步的任务列表及对应的业务数据
     */
    @Anonymous
    @ErpAuth
    @GetMapping("/pull")
    public AjaxResult pullData(
            @RequestParam(value = "bizTable", required = false) String bizTable,
            @RequestParam(value = "entid", required = false) String entid,
            @RequestParam(value = "limit", defaultValue = "100") int limit) {
        
        // 优先使用鉴权上下文中的企业ID
        String currentEntId = ErpContextHolder.getEntId();
        if (StringUtils.isNotEmpty(currentEntId)) {
            entid = currentEntId;
        }

        String tableFilter = StringUtils.isNotEmpty(bizTable) ? bizTable : "所有表";
        String entidFilter = StringUtils.isNotEmpty(entid) ? entid : "所有企业";
        log.info("ERP 轮询接口被调用，获取 TO_ERP 任务，表: {}，企业ID: {}，limit={}", tableFilter, entidFilter, limit);
        
        try {
            // 根据是否有表名过滤决定调用哪个方法
            List<SysSyncTask> tasks;
            if (StringUtils.isNotEmpty(bizTable)) {
                tasks = syncDataService.fetchMasterTasksByBizTable("TO_ERP", bizTable, limit);
            } else {
                tasks = syncDataService.fetchMasterTasks("TO_ERP", limit);
            }
            
            if (tasks == null || tasks.isEmpty()) {
                log.debug("没有待发往 ERP 的任务");
                return AjaxResult.success("没有待处理的数据", new ArrayList<>());
            }
            
            // 组装业务数据返回
            List<ErpPullResponse> responseList = new ArrayList<>();
            for (SysSyncTask task : tasks) {
                ErpPullResponse response = new ErpPullResponse();
                response.setTaskId(task.getTaskId());
                response.setBizTable(task.getBizTable());
                response.setBizId(task.getBizId());
                response.setBizAction(task.getBizAction());
                
                // 根据业务表名获取对应的业务数据
                if ("GSPRECHECK_PUTFOR".equals(task.getBizTable())) {
                    GsprecheckPutforOms data = null;
                    
                    // 如果指定了企业ID，则按企业ID过滤
                    if (StringUtils.isNotEmpty(entid)) {
                        data = syncDataService.selectOmsGsprecheckByBillnoAndEntid(String.valueOf(task.getBizId()), entid);
                    } else {
                        data = syncDataService.selectOmsGsprecheckByBillno(String.valueOf(task.getBizId()));
                    }
                    
                    // 如果按企业ID过滤后没有数据，跳过该任务
                    if (data == null) {
                        log.debug("任务 [TaskID: {}] 的业务数据不符合企业ID过滤条件，跳过", task.getTaskId());
                        continue;
                    }
                    
                    response.setData(data);
                }
                
                responseList.add(response);
            }
            
            log.info("ERP 轮询接口返回 {} 条数据", responseList.size());
            return AjaxResult.success(responseList);
            
        } catch (Exception e) {
            log.error("ERP 轮询接口执行失败: {}", e.getMessage(), e);
            return AjaxResult.error("获取数据失败: " + e.getMessage());
        }
    }
    
    /**
     * 2. 确认接口: ERP 收到数据后 ACK
     * 
     * ERP 处理完数据后调用此接口确认，OMS 将任务归档
     * 
     * @param taskIds 任务ID列表
     * @return 确认结果
     */
    @Anonymous
    @ErpAuth
    @PostMapping("/ack")
    public AjaxResult ack(@RequestBody List<Long> taskIds) {
        log.info("ERP ACK 接口被调用，确认任务: {}", taskIds);
        
        if (taskIds == null || taskIds.isEmpty()) {
            return AjaxResult.error("任务ID列表不能为空");
        }
        
        try {
            int successCount = 0;
            int failCount = 0;
            
            for (Long taskId : taskIds) {
                try {
                    syncDataService.finishMasterTask(taskId);
                    successCount++;
                    log.debug("任务确认成功 [TaskID: {}]", taskId);
                } catch (Exception e) {
                    failCount++;
                    log.error("任务确认失败 [TaskID: {}]: {}", taskId, e.getMessage());
                }
            }
            
            String message = String.format("确认完成 - 成功: %d, 失败: %d", successCount, failCount);
            log.info(message);
            
            if (failCount > 0) {
                return AjaxResult.warn(message);
            }
            return AjaxResult.success(message);
            
        } catch (Exception e) {
            log.error("ERP ACK 接口执行失败: {}", e.getMessage(), e);
            return AjaxResult.error("确认失败: " + e.getMessage());
        }
    }
    
    /**
     * 3. 推送接口: ERP 下发单据给 OMS -> 最终到 WMS
     * 
     * ERP 调用此接口下发单据，OMS 保存后创建 TO_WMS 任务
     * 
     * @param order 单据数据
     * @return 推送结果
     */
    @Anonymous
    @ErpAuth
    @PostMapping("/push")
    public AjaxResult pushOrder(@RequestBody GsprecheckPutforOms order) {
        log.info("ERP 推送接口被调用，单据号: {}", order.getBillno());
        
        // 自动注入当前鉴权企业的 ID
        String currentEntId = ErpContextHolder.getEntId();
        if (StringUtils.isNotEmpty(currentEntId)) {
            order.setEntid(currentEntId);
        }
        
        if (order.getBillno() == null || order.getBillno().isEmpty()) {
            return AjaxResult.error("单据号不能为空");
        }
        
        try {
            // A. 保存到 OMS 业务表
            syncDataService.saveToOms(order);
            
            // B. 插入 OMS 任务表，目标指向 WMS
            SysSyncTask task = new SysSyncTask();
            task.setBizTable("GSPRECHECK_PUTFOR");
            // 将 billno 转换为 Long，如果是字符串类型则使用 hashCode
            try {
                task.setBizId(Long.parseLong(order.getBillno()));
            } catch (NumberFormatException e) {
                task.setBizId((long) order.getBillno().hashCode());
            }
            task.setTargetSystem("TO_WMS"); // 关键：产生回传任务
            task.setBizAction("INSERT");
            syncDataService.insertMasterTask(task);
            
            log.info("ERP 推送成功，单据号: {}", order.getBillno());
            return AjaxResult.success("推送成功");
            
        } catch (Exception e) {
            log.error("ERP 推送接口执行失败: {}", e.getMessage(), e);
            return AjaxResult.error("推送失败: " + e.getMessage());
        }
    }
    
    /**
     * ERP 轮询响应对象
     */
    public static class ErpPullResponse {
        private Long taskId;
        private String bizTable;
        private Long bizId;
        private String bizAction;
        private Object data;
        
        public Long getTaskId() {
            return taskId;
        }
        
        public void setTaskId(Long taskId) {
            this.taskId = taskId;
        }
        
        public String getBizTable() {
            return bizTable;
        }
        
        public void setBizTable(String bizTable) {
            this.bizTable = bizTable;
        }
        
        public Long getBizId() {
            return bizId;
        }
        
        public void setBizId(Long bizId) {
            this.bizId = bizId;
        }
        
        public String getBizAction() {
            return bizAction;
        }
        
        public void setBizAction(String bizAction) {
            this.bizAction = bizAction;
        }
        
        public Object getData() {
            return data;
        }
        
        public void setData(Object data) {
            this.data = data;
        }
    }
}
