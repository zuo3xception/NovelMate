package com.myagent.novelmate.domain.conflict;

/**
 * 冲突参与方立场
 */
public enum ParticipantSide {
    PROTAGONIST("主角方"),
    ANTAGONIST("反对方"),
    NEUTRAL("中立");

    private final String displayName;

    ParticipantSide(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}