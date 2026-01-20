package com.skoms.framework.aspectj;

import com.skoms.business.domain.erp.OmsAuthApiDoc;
import com.skoms.business.service.erp.IOmsAuthApiDocService;
import com.skoms.common.annotation.ErpAuth;
import com.skoms.common.exception.ServiceException;
import com.skoms.common.utils.DateUtils;
import com.skoms.common.utils.ErpContextHolder;
import com.skoms.common.utils.ServletUtils;
import com.skoms.common.utils.StringUtils;
import com.skoms.common.utils.security.Md5Utils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

/**
 * ERP接口鉴权切面
 * 
 * @author skoms
 */
@Aspect
@Component
public class ErpAuthAspect {

    private static final Logger log = LoggerFactory.getLogger(ErpAuthAspect.class);

    @Autowired
    private IOmsAuthApiDocService authService;

    @Before("@annotation(erpAuth)")
    public void doBefore(JoinPoint point, ErpAuth erpAuth) throws Throwable {
        HttpServletRequest request = ServletUtils.getRequest();

        // 1. 获取 Header 信息
        String appKey = request.getHeader("X-App-Key");
        String sign = request.getHeader("X-Sign");
        String timestamp = request.getHeader("X-Timestamp");
        String nonce = request.getHeader("X-Nonce");

        log.debug("ERP 鉴权开始: AppKey={}, Sign={}, Timestamp={}, Nonce={}", appKey, sign, timestamp, nonce);

        if (StringUtils.isEmpty(appKey)) {
            throw new ServiceException("缺少 AppKey (X-App-Key)");
        }

        // 2. 查询数据库 OMSAUTHAPIDOC
        OmsAuthApiDoc authConfig = authService.selectOmsAuthApiDocByAppKey(appKey);
        if (authConfig == null) {
            throw new ServiceException("无效的 AppKey");
        }

        // 3. 校验过期时间
        if (StringUtils.isNotEmpty(authConfig.getOuttime())) {
            try {
                Date outDate = DateUtils.parseDate(authConfig.getOuttime(), "yyyy-MM-dd");
                if (new Date().after(outDate)) {
                    throw new ServiceException("接口授权已过期");
                }
            } catch (Exception e) {
                log.error("解析过期时间失败: {}", authConfig.getOuttime());
            }
        }

        // 4. 校验禁用接口
        String currentUri = request.getRequestURI();
        if (StringUtils.isNotEmpty(authConfig.getDisabledapi())) {
            String[] disabledApis = authConfig.getDisabledapi().split(",");
            for (String api : disabledApis) {
                if (StringUtils.isNotEmpty(api) && currentUri.contains(api.trim())) {
                    throw new ServiceException("该接口已被禁用");
                }
            }
        }

        // 5. 签名校验
        if (erpAuth.required()) {
            if (StringUtils.isEmpty(sign) || StringUtils.isEmpty(timestamp) || StringUtils.isEmpty(nonce)) {
                throw new ServiceException("缺少鉴权必要参数 (X-Sign, X-Timestamp, X-Nonce)");
            }
            
            // 获取请求体 (如果是 POST)
            String body = "";
            if ("POST".equalsIgnoreCase(request.getMethod())) {
                // 注意：由于 RequestBody 只能读取一次，这里如果需要校验 Body 签名，
                // 需要在 Filter 层对 Request 进行包装。
                // 暂时按照文档公式拼接，若 Controller 获取不到 Body 请检查 Filter。
                body = ServletUtils.getRequestBody(request);
            }

            // 拼接字符串: str = "appKey=" + appKey + "&nonce=" + nonce + "&timestamp=" + timestamp + "&body=" + body + "&secret=" + appSecret
            StringBuilder sb = new StringBuilder();
            sb.append("appKey=").append(appKey)
              .append("&nonce=").append(nonce)
              .append("&timestamp=").append(timestamp)
              .append("&body=").append(body)
              .append("&secret=").append(authConfig.getAppsecret());

            String localSign = Md5Utils.hash(sb.toString()).toUpperCase();
            if (!localSign.equals(sign.toUpperCase())) {
                log.error("签名校验失败! 待签串: {}, 预期签名: {}, 实际签名: {}", sb.toString(), localSign, sign);
                throw new ServiceException("签名校验失败");
            }
        }

        // 6. 绑定数据权限上下文
        ErpContextHolder.setEntId(authConfig.getEntid());
        ErpContextHolder.setSfEntId(authConfig.getSfentid());
        
        log.debug("ERP 鉴权通过, 企业ID: {}", authConfig.getEntid());
    }

    @After("@annotation(erpAuth)")
    public void doAfter(JoinPoint point, ErpAuth erpAuth) {
        // 清理 ThreadLocal，防止内存泄漏
        ErpContextHolder.clear();
    }
}
