package com.skoms.common.annotation;

import java.lang.annotation.*;

/**
 * ERP 接口鉴权注解
 * 
 * @author skoms
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ErpAuth {
    /**
     * 是否只做身份提取不做签名强制校验（调试用）
     */
    boolean required() default true;
}
