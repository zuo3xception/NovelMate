package com.myagent.novelmate.domain.novel;

/**
 * 小说状态枚举
 */
public enum NovelStatus {

    DRAFT("draft"),
    ONGOING("ongoing"),
    COMPLETED("completed"),
    PAUSED("paused");

    private final String value;

    NovelStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}