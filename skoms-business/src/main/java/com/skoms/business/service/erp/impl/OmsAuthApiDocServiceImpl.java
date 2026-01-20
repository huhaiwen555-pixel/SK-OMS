package com.skoms.business.service.erp.impl;

import com.skoms.business.domain.erp.OmsAuthApiDoc;
import com.skoms.business.mapper.erp.OmsAuthApiDocMapper;
import com.skoms.business.service.erp.IOmsAuthApiDocService;
import com.skoms.common.annotation.DataSource;
import com.skoms.common.enums.DataSourceType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * ERP接口授权配置Service业务层处理
 * 
 * @author skoms
 */
@Service
public class OmsAuthApiDocServiceImpl implements IOmsAuthApiDocService {

    @Autowired
    private OmsAuthApiDocMapper omsAuthApiDocMapper;

    @Override
    @DataSource(DataSourceType.MASTER)
    public OmsAuthApiDoc selectOmsAuthApiDocByAppKey(String appkey) {
        return omsAuthApiDocMapper.selectOmsAuthApiDocByAppKey(appkey);
    }
}
