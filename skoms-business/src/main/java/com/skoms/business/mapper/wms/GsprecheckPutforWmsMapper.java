package com.skoms.business.mapper.wms;

import com.skoms.business.domain.wms.GsprecheckPutforWms;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * WMS质量复查申请表Mapper
 */
@Mapper
public interface GsprecheckPutforWmsMapper {
    
    /**
     * 根据billno列表查询质量复查申请
     * @param billnos billno列表
     * @return 质量复查申请列表
     */
    List<GsprecheckPutforWms> selectByBillnos(@Param("billnos") List<String> billnos);
    
    /**
     * 根据billno查询质量复查申请（返回列表）
     * @param billno billno
     * @return 质量复查申请列表
     */
    List<GsprecheckPutforWms> selectByBillno(@Param("billno") String billno);
    
    /**
     * 插入或更新质量复查申请
     * @param record 记录
     * @return 影响行数
     */
    int insertOrUpdate(GsprecheckPutforWms record);
}
