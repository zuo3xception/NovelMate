package com.myagent.novelmate.domain.interest;

/**
 * 利益关系强度
 */
public enum StrengthLevel {
    WEAK("弱"),
    MEDIUM("中"),
    STRONG("强");

    private final String displayName;

    StrengthLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}