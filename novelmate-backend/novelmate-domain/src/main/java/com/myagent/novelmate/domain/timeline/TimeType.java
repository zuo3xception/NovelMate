package com.myagent.novelmate.domain.timeline;

/**
 * 时间类型
 */
public enum TimeType {
    ABSOLUTE("绝对时间"),
    RELATIVE("相对时间");

    private final String displayName;

    TimeType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}