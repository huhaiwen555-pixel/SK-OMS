package com.skoms.business.mapper.sync;

import com.skoms.business.domain.sync.SysSyncTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 同步任务Mapper接口
 * 
 * @author skoms
 */
@Mapper
public interface SysSyncTaskMapper {
    
    /**
     * 查询待处理任务（使用 FOR UPDATE SKIP LOCKED 实现并发控制）
     * 
     * @param targetSystem 目标系统
     * @param limit 限制条数
     * @return 待处理任务列表
     */
    List<SysSyncTask> selectPendingTasks(@Param("targetSystem") String targetSystem, @Param("limit") int limit);
    
    /**
     * 按表名查询待处理任务（使用 FOR UPDATE SKIP LOCKED 实现并发控制）
     * 
     * @param targetSystem 目标系统
     * @param bizTable 业务表名
     * @param limit 限制条数
     * @return 待处理任务列表
     */
    List<SysSyncTask> selectPendingTasksByBizTable(@Param("targetSystem") String targetSystem, 
                                                    @Param("bizTable") String bizTable, 
                                                    @Param("limit") int limit);
    
    /**
     * 根据ID查询任务
     * 
     * @param taskId 任务ID
     * @return 任务信息
     */
    SysSyncTask selectById(@Param("taskId") Long taskId);
    
    /**
     * 插入任务
     * 
     * @param task 任务信息
     * @return 影响行数
     */
    int insertTask(SysSyncTask task);
    
    /**
     * 批量插入任务
     * 
     * @param list 任务列表
     * @return 影响行数
     */
    int batchInsertTask(@Param("list") List<SysSyncTask> list);
    
    /**
     * 将任务移入历史表
     * 
     * @param taskId 任务ID
     * @return 影响行数
     */
    int moveToHistory(@Param("taskId") Long taskId);
    
    /**
     * 删除任务
     * 
     * @param taskId 任务ID
     * @return 影响行数
     */
    int deleteTask(@Param("taskId") Long taskId);
    
    /**
     * 更新任务重试次数和错误信息
     * 
     * @param task 任务信息
     * @return 影响行数
     */
    int updateRetryInfo(SysSyncTask task);
    
    /**
     * 根据业务表名和目标系统查询任务列表
     * 
     * @param bizTable 业务表名
     * @param targetSystem 目标系统
     * @return 任务列表
     */
    List<SysSyncTask> selectByBizTableAndTarget(@Param("bizTable") String bizTable, @Param("targetSystem") String targetSystem);
}
