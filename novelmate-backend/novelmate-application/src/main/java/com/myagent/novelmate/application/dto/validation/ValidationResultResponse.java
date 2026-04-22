package com.myagent.novelmate.application.dto.validation;

import java.time.Instant;
import java.util.List;

/**
 * 校验结果响应
 */
public record ValidationResultResponse(
    Long novelId,
    Long chapterId,
    String validationType,
    double overallScore,
    boolean passed,
    List<ValidationIssue> issues,
    String summary,
    String modelName,
    Integer tokensUsed,
    Instant createdAt
) {
    /**
     * 校验类型枚举
     */
    public enum ValidationType {
        CHAPTER_OUTLINE,
        CHAPTER_CHARACTER,
        NOVEL_CHARACTER,
        NOVEL_PLOT,
        NOVEL_WORLD,
        NOVEL_TIMELINE
    }
}