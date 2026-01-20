package com.skoms.business.domain.wms;

import java.math.BigDecimal;
import lombok.Data;

/**
 * 运输单轨迹
 */
@Data
public class TmsTrafficlonlatWms {
    /**
    * 企业ID
    */
    private String entid;

    /**
    * 机构ID
    */
    private String orgid;

    /**
    * 编号
    */
    private String billno;

    /**
    * 车辆编号
    */
    private String carid;

    /**
    * 车牌号
    */
    private String carno;

    /**
    * 相关单据ID
    */
    private String rfbillno;

    /**
    * 相关单据序号
    */
    private String rfbillcode;

    /**
    * 对应单据ID
    */
    private String rebillno;

    /**
    * 对应单据编号
    */
    private String rebillcode;

    /**
    * 车头方向（0-360°）
    */
    private String direction;

    /**
    * 速度
    */
    private BigDecimal speed;

    /**
    * 经度(WGS-84坐标系)
    */
    private String lon;

    /**
    * 纬度(WGS-84坐标系)
    */
    private String lat;

    /**
    * 省份
    */
    private String province;

    /**
    * 城市
    */
    private String city;

    /**
    * 区
    */
    private String county;

    /**
    * 详细地址
    */
    private String address;

    /**
    * 当前油量
    */
    private String oil;

    /**
    * 里程
    */
    private String odometer;

    /**
    * 备注说明
    */
    private String remark;

    /**
    * 创建时间
    */
    private String createtime;

    /**
    * 设备标识
    */
    private String imei;
}