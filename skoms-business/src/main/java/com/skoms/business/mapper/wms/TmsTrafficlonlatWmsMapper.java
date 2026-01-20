package com.skoms.business.mapper.wms;

import com.skoms.business.domain.wms.TmsTrafficlonlatWms;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TmsTrafficlonlatWmsMapper {
    int insert(TmsTrafficlonlatWms record);

    int insertSelective(TmsTrafficlonlatWms record);

    int batchInsert(@Param("list") List<TmsTrafficlonlatWms> list);

    //根据 rfbillcode 查询运输轨迹
    List<TmsTrafficlonlatWms> selectByRfbillcode(@Param("rfbillcode") String rfbillcode);
}