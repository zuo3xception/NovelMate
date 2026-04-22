package com.myagent.novelmate.domain.infoboundary;

/**
 * 信息状态
 */
public enum InfoStatus {
    KNOWN("已知"),
    UNKNOWN("未知"),
    SECRET("秘密");

    private final String displayName;

    InfoStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}