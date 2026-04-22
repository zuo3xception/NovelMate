package com.myagent.novelmate.application.dto.ai;

import jakarta.validation.constraints.NotBlank;

public record EnhancementRequest(
    @NotBlank(message = "增强类型不能为空")
    String enhancementType, // knowledge/market/both

    String intensity, // LOW/MEDIUM/HIGH

    Integer targetWordCount
) {
    public EnhancementRequest {
        if (intensity == null) intensity = "MEDIUM";
        if (targetWordCount == null) targetWordCount = 500;
    }

    public EnhancementLevel getLevel() {
        return EnhancementLevel.fromString(intensity);
    }
}