package com.myagent.novelmate.domain.interest;

/**
 * 利益关系类型
 */
public enum RelationType {
    COOPERATION("合作"),
    OPPOSITION("对立"),
    UTILIZATION("利用"),
    COMPETITION("竞争"),
    ALLIANCE("同盟");

    private final String displayName;

    RelationType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}