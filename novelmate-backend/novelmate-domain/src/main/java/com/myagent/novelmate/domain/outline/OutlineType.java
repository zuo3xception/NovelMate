package com.myagent.novelmate.domain.outline;

public enum OutlineType {
    VOLUME("volume"),
    CHAPTER_GROUP("chapter_group");

    private final String value;

    OutlineType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}