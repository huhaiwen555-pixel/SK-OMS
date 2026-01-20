package com.skoms.web.controller.business;

import com.skoms.business.service.IGsprecheckSyncService;
import com.skoms.common.annotation.Anonymous;
import com.skoms.common.core.controller.BaseController;
import com.skoms.common.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 质量复查申请同步Controller
 * 
 * @author skoms
 */
@Anonymous
@RestController
@RequestMapping("/business/gsprecheck")
public class GsprecheckSyncController extends BaseController
{
    @Autowired
    private IGsprecheckSyncService gsprecheckSyncService;

    /**
     * 同步WMS质量复查申请数据到OMS
     * 
     * @return 同步结果
     */
    @PostMapping("/sync")
    public AjaxResult sync()
    {
        try
        {
            String result = gsprecheckSyncService.syncGsprecheckPutfor();
            return AjaxResult.success(result);
        }
        catch (Exception e)
        {
            return AjaxResult.error("同步失败: " + e.getMessage());
        }
    }
}
