package com.skoms.business.service;

import com.skoms.business.domain.wms.TmsTrafficlonlatWms;
import java.util.List;

/**
 * 运输轨迹Service接口
 * 
 * @author skoms
 */
public interface ITmsTrafficlonlatService 
{
    /**
     * 根据相关单据序号查询运输轨迹列表
     * 
     * @param rfbillcode 相关单据序号
     * @return 运输轨迹集合
     */
    public List<TmsTrafficlonlatWms> selectByRfbillcode(String rfbillcode);
}
