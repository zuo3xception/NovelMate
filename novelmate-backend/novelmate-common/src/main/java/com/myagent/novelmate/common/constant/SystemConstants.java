package com.myagent.novelmate.common.constant;

/**
 * 系统常量定义
 */
public final class SystemConstants {

    public static final String API_VERSION = "v1";
    public static final String API_PREFIX = "/api/" + API_VERSION;

    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String TIME_FORMAT = "HH:mm:ss";
    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    private SystemConstants() {
        // 防止实例化
    }
}