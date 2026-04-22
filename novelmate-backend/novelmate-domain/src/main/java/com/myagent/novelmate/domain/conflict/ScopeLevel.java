package com.myagent.novelmate.domain.conflict;

/**
 * 冲突影响范围
 */
public enum ScopeLevel {
    LOCAL("局部"),
    GLOBAL("全局");

    private final String displayName;

    ScopeLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}