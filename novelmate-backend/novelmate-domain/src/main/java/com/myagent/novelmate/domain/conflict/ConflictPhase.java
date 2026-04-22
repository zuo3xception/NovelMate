package com.myagent.novelmate.domain.conflict;

/**
 * 冲突阶段
 */
public enum ConflictPhase {
    CAUSE("起因"),
    DEVELOPMENT("发展"),
    CLIMAX("高潮"),
    RESOLUTION("解决");

    private final String displayName;

    ConflictPhase(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}