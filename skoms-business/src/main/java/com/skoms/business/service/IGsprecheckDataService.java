package com.skoms.business.service;

import com.skoms.business.domain.oms.GsprecheckPutforOms;
import com.skoms.business.domain.wms.GsprecheckPutforWms;
import com.skoms.business.domain.wms.OmsApiTaskWms;
import com.skoms.business.domain.wms.OmsApiTaskHistoryWms;

import java.util.List;

/**
 * 质量复查数据访问服务接口
 * 用于处理跨数据源的数据访问操作
 * 
 * @author skoms
 */
public interface IGsprecheckDataService {
    
    /**
     * 根据任务类型查询任务列表(从WMS数据源)
     * 
     * @param tasktype 任务类型
     * @return 任务列表
     */
    List<OmsApiTaskWms> selectTasksByTasktype(String tasktype);
    
    /**
     * 根据billno列表查询质量复查申请(从WMS数据源)
     * 
     * @param billnos billno列表
     * @return 质量复查申请列表
     */
    List<GsprecheckPutforWms> selectGsprecheckByBillnos(List<String> billnos);
    
    /**
     * 插入质量复查申请到OMS(到OMS数据源)
     * 
     * @param list 质量复查申请列表
     * @return 插入记录数
     */
    int insertGsprecheckToOms(List<GsprecheckPutforOms> list);
    
    /**
     * 插入任务历史(到WMS数据源)
     * 
     * @param list 任务历史列表
     * @return 插入记录数
     */
    int insertTaskHistory(List<OmsApiTaskHistoryWms> list);
    
    /**
     * 批量删除任务(从WMS数据源)
     * 
     * @param pids 任务PID列表
     * @return 删除记录数
     */
    int deleteTasksByPids(List<String> pids);
}
