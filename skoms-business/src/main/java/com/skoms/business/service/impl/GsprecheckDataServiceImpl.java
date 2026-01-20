package com.skoms.business.service.impl;

import com.skoms.business.domain.oms.GsprecheckPutforOms;
import com.skoms.business.domain.wms.GsprecheckPutforWms;
import com.skoms.business.domain.wms.OmsApiTaskWms;
import com.skoms.business.domain.wms.OmsApiTaskHistoryWms;
import com.skoms.business.mapper.oms.GsprecheckPutforOmsMapper;
import com.skoms.business.mapper.wms.GsprecheckPutforWmsMapper;
import com.skoms.business.mapper.wms.OmsApiTaskHistoryWmsMapper;
import com.skoms.business.mapper.wms.OmsApiTaskWmsMapper;
import com.skoms.business.service.IGsprecheckDataService;
import com.skoms.common.annotation.DataSource;
import com.skoms.common.enums.DataSourceType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 质量复查数据访问服务实现
 * 专门处理跨数据源的数据访问操作
 * 
 * @author skoms
 */
@Service
public class GsprecheckDataServiceImpl implements IGsprecheckDataService {
    
    @Autowired
    private OmsApiTaskWmsMapper omsApiTaskWmsMapper;
    
    @Autowired
    private OmsApiTaskHistoryWmsMapper omsApiTaskHistoryWmsMapper;
    
    @Autowired
    private GsprecheckPutforWmsMapper gsprecheckPutforWmsMapper;
    
    @Autowired
    private GsprecheckPutforOmsMapper gsprecheckPutforOmsMapper;
    
    /**
     * 根据任务类型查询任务列表(从WMS数据源)
     */
    @Override
    @DataSource(value = DataSourceType.SLAVE)
    public List<OmsApiTaskWms> selectTasksByTasktype(String tasktype) {
        return omsApiTaskWmsMapper.selectByTasktype(tasktype);
    }
    
    /**
     * 根据billno列表查询质量复查申请(从WMS数据源)
     */
    @Override
    @DataSource(value = DataSourceType.SLAVE)
    public List<GsprecheckPutforWms> selectGsprecheckByBillnos(List<String> billnos) {
        return gsprecheckPutforWmsMapper.selectByBillnos(billnos);
    }
    
    /**
     * 插入质量复查申请到OMS(到OMS数据源)
     */
    @Override
    @DataSource(value = DataSourceType.MASTER)
    public int insertGsprecheckToOms(List<GsprecheckPutforOms> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        return gsprecheckPutforOmsMapper.batchInsert(list);
    }
    
    /**
     * 插入任务历史(到WMS数据源)
     */
    @Override
    @DataSource(value = DataSourceType.SLAVE)
    public int insertTaskHistory(List<OmsApiTaskHistoryWms> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        return omsApiTaskHistoryWmsMapper.batchInsert(list);
    }
    
    /**
     * 批量删除任务(从WMS数据源)
     */
    @Override
    @DataSource(value = DataSourceType.SLAVE)
    public int deleteTasksByPids(List<String> pids) {
        if (pids == null || pids.isEmpty()) {
            return 0;
        }
        return omsApiTaskWmsMapper.batchDeleteByPids(pids);
    }
}
