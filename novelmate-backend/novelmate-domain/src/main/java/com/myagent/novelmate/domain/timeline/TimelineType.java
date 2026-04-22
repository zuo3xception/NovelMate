package com.myagent.novelmate.domain.timeline;

/**
 * 时间线类型
 */
public enum TimelineType {
    STORY("故事时间线"),
    CHARACTER("角色时间线");

    private final String displayName;

    TimelineType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}