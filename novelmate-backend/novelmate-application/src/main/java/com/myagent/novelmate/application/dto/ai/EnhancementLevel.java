package com.myagent.novelmate.application.dto.ai;

import lombok.Getter;

@Getter
public enum EnhancementLevel {
    LOW(0.3, 1, 1, "低强度 - 适度参考，保持原创性为主"),
    MEDIUM(0.6, 3, 2, "中等强度 - 平衡融合，兼顾参考与原创"),
    HIGH(0.9, 5, 3, "高强度 - 深度融入，使生成内容与参考高度结合");

    private final double fusionRate;
    private final int knowledgeRefCount;
    private final int marketRefCount;
    private final String description;

    EnhancementLevel(double fusionRate, int knowledgeRefCount, int marketRefCount, String description) {
        this.fusionRate = fusionRate;
        this.knowledgeRefCount = knowledgeRefCount;
        this.marketRefCount = marketRefCount;
        this.description = description;
    }

    public static EnhancementLevel fromString(String value) {
        if (value == null) return MEDIUM;
        try {
            return valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return MEDIUM;
        }
    }
}