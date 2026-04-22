package com.myagent.novelmate.application.dto.ai;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

public record VariationsRequest(
    @Min(value = 2, message = "至少生成 2 个版本")
    @Max(value = 5, message = "最多生成 5 个版本")
    Integer numVariations,

    List<Map<String, Object>> variationParams
) {
    public VariationsRequest {
        if (numVariations == null) numVariations = 3;
    }
}