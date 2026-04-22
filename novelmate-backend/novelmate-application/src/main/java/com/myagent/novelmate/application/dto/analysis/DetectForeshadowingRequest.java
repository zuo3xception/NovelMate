package com.myagent.novelmate.application.dto.analysis;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record DetectForeshadowingRequest(
    @Min(1) @Max(20)
    Integer analyzeChapterCount
) {
    public DetectForeshadowingRequest {
        if (analyzeChapterCount == null) {
            analyzeChapterCount = 5;
        }
    }
}