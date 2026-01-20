package com.skoms.web.controller.tms;

import com.skoms.business.domain.wms.TmsTrafficlonlatWms;
import com.skoms.business.service.ITmsTrafficlonlatService;
import com.skoms.common.annotation.Anonymous;
import com.skoms.common.core.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;
import java.util.List;

/**
 * 运输轨迹Controller
 * 
 * @author skoms
 */
@Anonymous
@Controller
@RequestMapping("/tms/trajectory")
public class TmsTrajectoryController extends BaseController
{
    @Autowired
    private ITmsTrafficlonlatService tmsTrafficlonlatService;

    private String prefix = "tms";

    /**
     * 跳转到轨迹回放页面
     */
    @GetMapping("/{rfbillcode}")
    public String trajectory(@PathVariable("rfbillcode") String rfbillcode, ModelMap mmap)
    {
        mmap.put("rfbillcode", rfbillcode);
        return prefix + "/tranTrajectory";
    }

    /**
     * 获取轨迹数据
     */
    @GetMapping("/getData/{rfbillcode}")
    @ResponseBody
    public List<double[]> getTrajectoryData(@PathVariable("rfbillcode") String rfbillcode)
    {
        List<TmsTrafficlonlatWms> list = tmsTrafficlonlatService.selectByRfbillcode(rfbillcode);
        List<double[]> result = new ArrayList<>();
        
        if (list != null && !list.isEmpty())
        {
            for (TmsTrafficlonlatWms item : list)
            {
                if (item.getLon() != null && item.getLat() != null)
                {
                    try
                    {
                        double lon = Double.parseDouble(item.getLon());
                        double lat = Double.parseDouble(item.getLat());
                        result.add(new double[]{lon, lat});
                    }
                    catch (NumberFormatException e)
                    {
                        // 忽略无法解析的坐标
                    }
                }
            }
        }
        
        return result;
    }
}
