package com.myagent.novelmate.domain.interest;

/**
 * 利益类型
 */
public enum InterestType {
    SURVIVAL("生存"),
    POWER("权力"),
    WEALTH("财富"),
    LOVE("爱情"),
    REVENGE("复仇"),
    JUSTICE("正义"),
    FREEDOM("自由"),
    KNOWLEDGE("知识"),
    RECOGNITION("认可"),
    PROTECTION("保护");

    private final String displayName;

    InterestType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}