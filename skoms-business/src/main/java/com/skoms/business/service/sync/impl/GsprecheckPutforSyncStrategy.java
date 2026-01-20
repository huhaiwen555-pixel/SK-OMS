package com.skoms.business.service.sync.impl;

import com.skoms.business.domain.oms.GsprecheckPutforOms;
import com.skoms.business.domain.wms.GsprecheckPutforWms;
import com.skoms.business.service.sync.ISyncDataService;
import com.skoms.business.service.sync.SyncStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 质量复查申请表同步策略实现
 * 实现 WMS <-> OMS 双向同步
 * 
 * @author skoms
 */
@Component
public class GsprecheckPutforSyncStrategy implements SyncStrategy {
    
    private static final Logger log = LoggerFactory.getLogger(GsprecheckPutforSyncStrategy.class);
    
    private static final String TABLE_NAME = "GSPRECHECK_PUTFOR";
    
    @Autowired
    private ISyncDataService syncDataService;
    
    @Override
    public String getTableName() {
        return TABLE_NAME;
    }
    
    @Override
    public void process(Long bizId, String direction) {
        if ("TO_OMS".equals(direction)) {
            syncToOms(bizId);
        } else if ("TO_WMS".equals(direction)) {
            syncToWms(bizId);
        } else {
            log.warn("未知的同步方向: {}", direction);
        }
    }
    
    /**
     * ================= [场景 1: WMS -> OMS] =================
     * 1. [Slave] 读 WMS 数据（可能返回多条）
     * 2. [Master] 写 OMS 数据 + 写 ERP 任务
     * 
     * @param bizId WMS 业务ID (billno)
     */
    private void syncToOms(Long bizId) {
        String billno = String.valueOf(bizId);
        
        // 1. [Slave] 读 WMS 数据（返回列表）
        List<GsprecheckPutforWms> wmsDataList = syncDataService.selectWmsGsprecheckByBillno(billno);
        if (wmsDataList == null || wmsDataList.isEmpty()) {
            log.warn("WMS数据不存在，跳过同步 [Billno: {}]", billno);
            return;
        }
        
        log.info("WMS->OMS 开始同步 [Billno: {}, 数据条数: {}]", billno, wmsDataList.size());
        
        // 2. 批量转换数据
        List<GsprecheckPutforOms> omsDataList = new java.util.ArrayList<>();
        for (GsprecheckPutforWms wmsData : wmsDataList) {
            GsprecheckPutforOms omsData = convertWmsToOms(wmsData);
            omsDataList.add(omsData);
        }
        
        // 3. [Master] 批量写入 OMS 数据 + 批量创建 ERP 任务（在同一个事务中）
        syncDataService.batchSaveToOmsAndCreateErpTask(omsDataList, bizId);
        
        log.info("WMS->OMS 同步完成 [Billno: {}, 处理条数: {}]", billno, wmsDataList.size());
    }
    
    /**
     * ================= [场景 2: OMS -> WMS] =================
     * 1. [Master] 读 OMS 数据
     * 2. [Slave] 写 WMS 数据
     * 
     * @param bizId OMS 业务ID (billno)
     */
    private void syncToWms(Long bizId) {
        String billno = String.valueOf(bizId);
        
        // 1. [Master] 读 OMS 数据
        GsprecheckPutforOms omsData = syncDataService.selectOmsGsprecheckByBillno(billno);
        if (omsData == null) {
            log.warn("OMS数据不存在，跳过同步 [Billno: {}]", billno);
            return;
        }
        
        // 2. 转换数据
        GsprecheckPutforWms wmsData = convertOmsToWms(omsData);
        
        // 3. [Slave] 写 WMS 数据
        syncDataService.saveToWms(wmsData);
        
        log.info("OMS->WMS 同步完成 [Billno: {}]", billno);
    }
    
    /**
     * 将 WMS 实体转换为 OMS 实体
     */
    private GsprecheckPutforOms convertWmsToOms(GsprecheckPutforWms wms) {
        GsprecheckPutforOms oms = new GsprecheckPutforOms();
        BeanUtils.copyProperties(wms, oms);
        // 设置 WMS 来源字段
        oms.setWmsbillno(wms.getBillno());
        oms.setWmsbillcode(wms.getBillcode());
        return oms;
    }
    
    /**
     * 将 OMS 实体转换为 WMS 实体
     */
    private GsprecheckPutforWms convertOmsToWms(GsprecheckPutforOms oms) {
        GsprecheckPutforWms wms = new GsprecheckPutforWms();
        BeanUtils.copyProperties(oms, wms);
        return wms;
    }
}
