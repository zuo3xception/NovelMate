package com.myagent.novelmate.domain.foreshadowing;

/**
 * 伏笔重要程度
 */
public enum ImportanceLevel {
    LOW("低"),
    MEDIUM("中"),
    HIGH("高"),
    CRITICAL("关键");

    private final String displayName;

    ImportanceLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}