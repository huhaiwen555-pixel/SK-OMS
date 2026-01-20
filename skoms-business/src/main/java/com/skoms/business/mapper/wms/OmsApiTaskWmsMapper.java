package com.skoms.business.mapper.wms;

import com.skoms.business.domain.wms.OmsApiTaskWms;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * WMS任务表Mapper
 */
@Mapper
public interface OmsApiTaskWmsMapper {
    
    /**
     * 根据任务类型查询任务列表
     * @param tasktype 任务类型
     * @return 任务列表
     */
    List<OmsApiTaskWms> selectByTasktype(@Param("tasktype") String tasktype);
    
    /**
     * 根据主键删除任务
     * @param pid 主键
     * @return 影响行数
     */
    int deleteByPrimaryKey(@Param("pid") String pid);
    
    /**
     * 批量删除任务
     * @param pids 主键列表
     * @return 影响行数
     */
    int batchDeleteByPids(@Param("pids") List<String> pids);
}
