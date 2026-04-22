package com.myagent.novelmate.domain.user;

/**
 * 写作目标类型枚举
 */
public enum GoalType {

    DAILY("daily"),
    WEEKLY("weekly"),
    MONTHLY("monthly");

    private final String value;

    GoalType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}