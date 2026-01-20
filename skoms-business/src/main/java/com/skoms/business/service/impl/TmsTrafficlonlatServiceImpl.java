package com.skoms.business.service.impl;

import com.skoms.common.annotation.DataSource;
import com.skoms.common.enums.DataSourceType;
import com.skoms.business.domain.wms.TmsTrafficlonlatWms;
import com.skoms.business.mapper.wms.TmsTrafficlonlatWmsMapper;
import com.skoms.business.service.ITmsTrafficlonlatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 运输轨迹Service业务层处理
 * 
 * @author skoms
 */
@Service
public class TmsTrafficlonlatServiceImpl implements ITmsTrafficlonlatService 
{
    @Autowired
    private TmsTrafficlonlatWmsMapper tmsTrafficlonlatWmsMapper;

    /**
     * 根据相关单据序号查询运输轨迹列表
     * 
     * @param rfbillcode 相关单据序号
     * @return 运输轨迹集合
     */
    @Override
    @DataSource(value = DataSourceType.SLAVE)
    public List<TmsTrafficlonlatWms> selectByRfbillcode(String rfbillcode)
    {
        return tmsTrafficlonlatWmsMapper.selectByRfbillcode(rfbillcode);
    }
}
