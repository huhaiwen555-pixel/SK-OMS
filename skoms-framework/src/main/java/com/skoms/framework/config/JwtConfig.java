package com.skoms.framework.config;

import javax.annotation.PostConstruct;
import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import com.skoms.common.utils.JwtUtils;

/**
 * JWT配置
 *
 * @author ruoyi
 */
@Configuration
public class JwtConfig
{
    /**
     * 令牌密钥
     */
    @Value("${jwt.secret}")
    private String secret;

    /**
     * 令牌有效期（默认30分钟）
     */
    @Value("${jwt.expireTime}")
    private Long expireTime;

    /**
     * 初始化JWT配置
     */
    @PostConstruct
    public void init()
    {
        // 将密钥进行Base64编码
        String encodedSecret = Base64.encodeBase64String(secret.getBytes());
        JwtUtils.setSecret(encodedSecret);
        JwtUtils.setExpireTime(expireTime);
    }
}
