package com.skoms.business.domain.oms;

import lombok.Data;
import java.math.BigDecimal;

/**
 * OMS质量复查申请表 GSPRECHECK_PUTFOR
 */
@Data
public class GsprecheckPutforOms {
    private String billno;
    private String entid;
    private String billcode;
    private String ruleid;
    private String dates;
    private String ontime;
    private String sysdates;
    private String goodsid;
    private String unit;
    private BigDecimal wmsmeas;
    private String angleid;
    private BigDecimal num;
    private String suppliersid;
    private String suppdate;
    private String rechkreason;
    private String acceptid;
    private String applicantid;
    private String yansrq;
    private String rechkresult;
    private String rechkid;
    private String rechkdate;
    private String opinion;
    private String rfbillno;
    private String rfbillcode;
    private Integer rfbillsn;
    private String rfruleid;
    private String rebillno;
    private String rebillcode;
    private Integer rebillsn;
    private String reruleid;
    private String isend;
    private String isdone;
    private String remark;
    private String summaries;
    private String caozy;
    private String orgid;
    private String deptid;
    private String houseid;
    private String roomid;
    private Integer gspresults;
    private Integer billsn;
    private Integer billsort;
    private String djlx;
    private String zhug;
    private String clrq;
    private String zlbid;
    private String isTscl;
    private String isYkwc;
    private String beactive;
    private String batchcode;
    private String producedate;
    private String valdate;
    private String wmsbillno;
    private String wmsbillcode;
    private String ownerid;
}
