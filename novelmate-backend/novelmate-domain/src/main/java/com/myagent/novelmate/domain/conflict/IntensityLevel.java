package com.myagent.novelmate.domain.conflict;

/**
 * 冲突强度等级
 */
public enum IntensityLevel {
    LOW("低"),
    MEDIUM("中"),
    HIGH("高");

    private final String displayName;

    IntensityLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}