package com.myagent.novelmate.domain.analysis;

/**
 * 导入状态枚举
 */
public enum ImportStatus {
    PENDING("pending"),      // 等待导入
    PROCESSING("processing"), // 处理中
    COMPLETED("completed"),   // 已完成
    FAILED("failed");        // 失败

    private final String value;

    ImportStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}