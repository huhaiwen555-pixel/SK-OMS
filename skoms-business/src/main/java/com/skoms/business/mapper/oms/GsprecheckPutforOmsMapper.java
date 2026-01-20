package com.skoms.business.mapper.oms;

import com.skoms.business.domain.oms.GsprecheckPutforOms;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * OMS质量复查申请表Mapper
 */
@Mapper
public interface GsprecheckPutforOmsMapper {
    
    /**
     * 插入质量复查申请
     * @param record 质量复查申请记录
     * @return 影响行数
     */
    int insert(GsprecheckPutforOms record);
    
    /**
     * 批量插入质量复查申请
     * @param list 质量复查申请列表
     * @return 影响行数
     */
    int batchInsert(@Param("list") List<GsprecheckPutforOms> list);
    
    /**
     * 根据billno查询质量复查申请
     * @param billno billno
     * @return 质量复查申请
     */
    GsprecheckPutforOms selectByBillno(@Param("billno") String billno);
    
    /**
     * 插入或更新质量复查申请
     * @param record 记录
     * @return 影响行数
     */
    int insertOrUpdate(GsprecheckPutforOms record);
    
    /**
     * 根据billno和企业ID查询质量复查申请
     * @param billno billno
     * @param entid 企业ID
     * @return 质量复查申请
     */
    GsprecheckPutforOms selectByBillnoAndEntid(@Param("billno") String billno, @Param("entid") String entid);
}
