package com.myagent.novelmate.domain.interest;

/**
 * 利益关系稳定性
 */
public enum StabilityLevel {
    UNSTABLE("不稳定"),
    STABLE("稳定"),
    FIXED("固定");

    private final String displayName;

    StabilityLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}