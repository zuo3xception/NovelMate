package com.myagent.novelmate.application.dto.validation;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 对比请求
 */
public record ComparisonRequest(
    @NotNull
    String comparisonType,

    List<Long> caseIds,

    List<String> trendingWorkIds,

    List<String> dimensions,

    Integer maxChaptersToAnalyze
) {
    /**
     * 对比类型
     */
    public enum ComparisonType {
        KNOWLEDGE_CASE,
        TRENDING_WORK,
        BOTH
    }

    /**
     * 分析维度
     */
    public enum Dimension {
        PLOT,
        CHARACTER,
        STYLE,
        STRUCTURE,
        EMOTION,
        WORLD_BUILDING
    }
}