package com.skoms.business.domain.sync;

import java.util.ArrayList;
import java.util.List;

/**
 * 同步任务执行结果
 * 封装成功数、失败数、异常信息等执行结果
 * 
 * @author skoms
 */
public class SyncResult {
    
    /** 成功处理的记录数 */
    private int successCount;
    
    /** 失败处理的记录数 */
    private int failCount;
    
    /** 异常信息列表 */
    private List<String> errorMessages;
    
    /** 任务总数 */
    private int totalCount;
    
    /** 表名过滤条件 */
    private String tableFilter;
    
    /** 同步方向描述 */
    private String direction;
    
    public SyncResult() {
        this.errorMessages = new ArrayList<>();
    }
    
    public SyncResult(String direction, String tableFilter) {
        this.direction = direction;
        this.tableFilter = tableFilter;
        this.errorMessages = new ArrayList<>();
    }
    
    /**
     * 增加成功计数
     */
    public void addSuccess() {
        this.successCount++;
    }
    
    /**
     * 增加失败计数并记录异常信息
     * 
     * @param taskId 任务ID
     * @param bizTable 业务表名
     * @param bizId 业务ID
     * @param errorMsg 错误信息
     */
    public void addFailure(Long taskId, String bizTable, Object bizId, String errorMsg) {
        this.failCount++;
        String detail = String.format("[TaskID:%d, 表:%s, BizID:%s] %s", 
                taskId, bizTable, String.valueOf(bizId), errorMsg);
        this.errorMessages.add(detail);
    }
    
    /**
     * 增加失败计数（无策略的情况）
     * 
     * @param bizTable 业务表名
     * @param taskId 任务ID
     */
    public void addNoStrategyFailure(String bizTable, Long taskId) {
        this.failCount++;
        String detail = String.format("[TaskID:%d] 未找到表 %s 对应的同步策略", taskId, bizTable);
        this.errorMessages.add(detail);
    }
    
    /**
     * 记录全局异常
     * 
     * @param errorMsg 错误信息
     */
    public void setGlobalError(String errorMsg) {
        this.errorMessages.add("[全局异常] " + errorMsg);
    }
    
    /**
     * 判断是否有失败记录
     * 
     * @return 是否有失败
     */
    public boolean hasFailures() {
        return this.failCount > 0;
    }
    
    /**
     * 判断是否全部成功
     * 
     * @return 是否全部成功
     */
    public boolean isAllSuccess() {
        return this.failCount == 0 && this.successCount > 0;
    }
    
    /**
     * 判断是否无任务
     * 
     * @return 是否无任务
     */
    public boolean isEmpty() {
        return this.totalCount == 0;
    }
    
    /**
     * 生成摘要信息（用于调度日志）
     * 
     * @return 摘要字符串
     */
    public String toSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%s 同步完成 [表: %s]", direction, tableFilter));
        sb.append(String.format(" - 总数: %d, 成功: %d, 失败: %d", totalCount, successCount, failCount));
        
        if (!errorMessages.isEmpty()) {
            sb.append("\n异常详情:");
            // 最多显示10条异常信息，避免日志过长
            int showCount = Math.min(errorMessages.size(), 10);
            for (int i = 0; i < showCount; i++) {
                sb.append("\n  ").append(i + 1).append(". ").append(errorMessages.get(i));
            }
            if (errorMessages.size() > 10) {
                sb.append("\n  ... 还有 ").append(errorMessages.size() - 10).append(" 条异常未显示");
            }
        }
        
        return sb.toString();
    }
    
    @Override
    public String toString() {
        return toSummary();
    }
    
    // ==================== Getter & Setter ====================
    
    public int getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }

    public int getFailCount() {
        return failCount;
    }

    public void setFailCount(int failCount) {
        this.failCount = failCount;
    }

    public List<String> getErrorMessages() {
        return errorMessages;
    }

    public void setErrorMessages(List<String> errorMessages) {
        this.errorMessages = errorMessages;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public String getTableFilter() {
        return tableFilter;
    }

    public void setTableFilter(String tableFilter) {
        this.tableFilter = tableFilter;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }
}
