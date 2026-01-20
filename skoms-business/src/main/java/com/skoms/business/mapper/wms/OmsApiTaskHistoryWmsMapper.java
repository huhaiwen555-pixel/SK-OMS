package com.skoms.business.mapper.wms;

import com.skoms.business.domain.wms.OmsApiTaskHistoryWms;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * WMS任务历史表Mapper
 */
@Mapper
public interface OmsApiTaskHistoryWmsMapper {
    
    /**
     * 插入任务历史
     * @param record 任务历史记录
     * @return 影响行数
     */
    int insert(OmsApiTaskHistoryWms record);
    
    /**
     * 批量插入任务历史
     * @param list 任务历史列表
     * @return 影响行数
     */
    int batchInsert(@Param("list") List<OmsApiTaskHistoryWms> list);
}
