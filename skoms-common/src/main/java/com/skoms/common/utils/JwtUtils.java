package com.skoms.common.utils;

import java.util.Date;
import java.util.Map;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.apache.commons.codec.binary.Base64;
import com.skoms.common.utils.uuid.IdUtils;

/**
 * JWT工具类
 *
 * @author ruoyi
 */
public class JwtUtils
{
    // 令牌密钥
    private static String secret;

    // 令牌有效期（默认30分钟）
    private static Long expireTime;

    /**
     * 设置密钥
     */
    public static void setSecret(String secretKey)
    {
        secret = secretKey;
    }

    /**
     * 设置过期时间
     */
    public static void setExpireTime(Long time)
    {
        expireTime = time;
    }

    /**
     * 生成JWT令牌
     *
     * @param subject 主题（用户名）
     * @return 令牌
     */
    public static String createJwt(String subject)
    {
        return createJwt(subject, null);
    }

    /**
     * 生成JWT令牌
     *
     * @param subject 主题（用户名）
     * @param claims 自定义声明
     * @return 令牌
     */
    public static String createJwt(String subject, Map<String, Object> claims)
    {
        JwtBuilder builder = Jwts.builder()
                .setId(IdUtils.fastUUID())
                .setSubject(subject)
                .setIssuer("skoms")
                .setIssuedAt(new Date());

        if (claims != null)
        {
            builder.setClaims(claims);
        }

        if (expireTime != null && expireTime > 0)
        {
            long nowMillis = System.currentTimeMillis();
            long expMillis = nowMillis + expireTime * 60 * 1000;
            Date exp = new Date(expMillis);
            builder.setExpiration(exp);
        }

        builder.signWith(SignatureAlgorithm.HS256, generalKey());
        return builder.compact();
    }

    /**
     * 解析JWT令牌
     *
     * @param jwt JWT令牌
     * @return Claims
     */
    public static Claims parseJwt(String jwt)
    {
        try
        {
            return Jwts.parser()
                    .setSigningKey(generalKey())
                    .parseClaimsJws(jwt)
                    .getBody();
        }
        catch (Exception e)
        {
            return null;
        }
    }

    /**
     * 验证JWT令牌
     *
     * @param jwt JWT令牌
     * @return 是否有效
     */
    public static boolean validateJwt(String jwt)
    {
        try
        {
            Claims claims = parseJwt(jwt);
            return claims != null;
        }
        catch (Exception e)
        {
            return false;
        }
    }

    /**
     * 从JWT令牌中获取用户名
     *
     * @param jwt JWT令牌
     * @return 用户名
     */
    public static String getUsernameFromJwt(String jwt)
    {
        try
        {
            Claims claims = parseJwt(jwt);
            return claims != null ? claims.getSubject() : null;
        }
        catch (Exception e)
        {
            return null;
        }
    }

    /**
     * 生成加密密钥
     *
     * @return SecretKey
     */
    private static SecretKey generalKey()
    {
        byte[] encodedKey = Base64.decodeBase64(secret);
        SecretKey key = new SecretKeySpec(encodedKey, 0, encodedKey.length, "AES");
        return key;
    }
}
