package com.myagent.novelmate.domain.foreshadowing;

/**
 * 伏笔状态
 */
public enum ForeshadowingStatus {
    PENDING("待埋设"),
    PLANTED("已埋设"),
    REVEALED("已揭示"),
    ABANDONED("已废弃");

    private final String displayName;

    ForeshadowingStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}