package com.myagent.novelmate.domain.chapter;

/**
 * 章节状态枚举
 */
public enum ChapterStatus {

    DRAFT("draft"),
    WRITTEN("written"),
    REVISED("revised");

    private final String value;

    ChapterStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}