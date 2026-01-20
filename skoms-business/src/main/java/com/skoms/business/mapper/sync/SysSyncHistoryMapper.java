package com.skoms.business.mapper.sync;

import com.skoms.business.domain.sync.SysSyncHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 同步历史Mapper接口
 * 
 * @author skoms
 */
@Mapper
public interface SysSyncHistoryMapper {
    
    /**
     * 根据ID查询历史记录
     * 
     * @param historyId 历史ID
     * @return 历史记录
     */
    SysSyncHistory selectById(@Param("historyId") Long historyId);
    
    /**
     * 根据原任务ID查询历史记录
     * 
     * @param origTaskId 原任务ID
     * @return 历史记录列表
     */
    List<SysSyncHistory> selectByOrigTaskId(@Param("origTaskId") Long origTaskId);
    
    /**
     * 根据业务表名和目标系统查询历史记录
     * 
     * @param bizTable 业务表名
     * @param targetSystem 目标系统
     * @return 历史记录列表
     */
    List<SysSyncHistory> selectByBizTableAndTarget(@Param("bizTable") String bizTable, @Param("targetSystem") String targetSystem);
    
    /**
     * 插入历史记录
     * 
     * @param history 历史记录
     * @return 影响行数
     */
    int insert(SysSyncHistory history);
}
