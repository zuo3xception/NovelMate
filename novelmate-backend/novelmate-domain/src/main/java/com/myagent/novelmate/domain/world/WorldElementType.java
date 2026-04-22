package com.myagent.novelmate.domain.world;

public enum WorldElementType {
    LOCATION("location"),
    FACTION("faction"),
    ITEM("item"),
    CONCEPT("concept"),
    RULE("rule"),
    CULTURE("culture"),
    HISTORY("history"),
    OTHER("other");

    private final String value;

    WorldElementType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}