package com.myagent.novelmate.domain.conflict;

/**
 * 冲突状态
 */
public enum ConflictStatus {
    ACTIVE("进行中"),
    RESOLVED("已解决"),
    ABANDONED("已废弃");

    private final String displayName;

    ConflictStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}