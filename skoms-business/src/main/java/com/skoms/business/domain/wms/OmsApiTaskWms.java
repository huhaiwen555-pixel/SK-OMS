package com.skoms.business.domain.wms;

import lombok.Data;

/**
 * WMS任务表 OMSAPITASK
 */
@Data
public class OmsApiTaskWms {
    /**
     * 主键
     */
    private String pid;

    /**
     * 企业ID
     */
    private String entid;

    /**
     * 关键ID
     */
    private String keyid;

    /**
     * 任务表名
     */
    private String tasktable;

    /**
     * 任务渠道
     */
    private String taskchannel;

    /**
     * 任务类型
     */
    private String tasktype;

    /**
     * 优先级
     */
    private Integer rank;

    /**
     * 最后修改时间
     */
    private String lastmodifytime;

    /**
     * 添加时间
     */
    private String addtime;

    /**
     * 是否自定义任务
     */
    private Integer iszdy;
}
