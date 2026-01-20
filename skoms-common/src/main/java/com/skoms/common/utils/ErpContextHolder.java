package com.skoms.common.utils;

/**
 * ERP上下文工具类
 * 用于在线程间传递当前请求的企业信息
 * 
 * @author skoms
 */
public class ErpContextHolder {
    
    /**
     * 存储企业ID（内部业务关联ID）
     */
    private static final ThreadLocal<String> ENT_ID_HOLDER = new ThreadLocal<>();
    
    /**
     * 存储三方企业ID（外部系统关联ID）
     */
    private static final ThreadLocal<String> SF_ENT_ID_HOLDER = new ThreadLocal<>();

    /**
     * 设置企业ID
     * @param entId 企业ID
     */
    public static void setEntId(String entId) {
        ENT_ID_HOLDER.set(entId);
    }

    /**
     * 获取企业ID
     * @return 企业ID
     */
    public static String getEntId() {
        return ENT_ID_HOLDER.get();
    }

    /**
     * 设置三方企业ID
     * @param sfEntId 三方企业ID
     */
    public static void setSfEntId(String sfEntId) {
        SF_ENT_ID_HOLDER.set(sfEntId);
    }

    /**
     * 获取三方企业ID
     * @return 三方企业ID
     */
    public static String getSfEntId() {
        return SF_ENT_ID_HOLDER.get();
    }

    /**
     * 清理当前线程的上下文信息
     * 防止内存泄漏
     */
    public static void clear() {
        ENT_ID_HOLDER.remove();
        SF_ENT_ID_HOLDER.remove();
    }
}
