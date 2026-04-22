package com.myagent.novelmate.application.dto.ai;

import java.math.BigDecimal;
import java.util.Map;

public record QualityEvaluationResponse(
    Long id,
    Long chapterId,
    BigDecimal overallScore,
    BigDecimal plotScore,
    BigDecimal characterScore,
    BigDecimal writingScore,
    BigDecimal consistencyScore,
    String plotFeedback,
    String characterFeedback,
    String writingFeedback,
    String consistencyFeedback,
    String suggestions,
    String modelName
) {
    public static QualityEvaluationResponse fromEntity(com.myagent.novelmate.domain.ai.QualityEvaluation eval) {
        return new QualityEvaluationResponse(
            eval.getId(),
            eval.getChapter().getId(),
            eval.getOverallScore(),
            eval.getPlotScore(),
            eval.getCharacterScore(),
            eval.getWritingScore(),
            eval.getConsistencyScore(),
            eval.getPlotFeedback(),
            eval.getCharacterFeedback(),
            eval.getWritingFeedback(),
            eval.getConsistencyFeedback(),
            eval.getSuggestions(),
            eval.getModelName()
        );
    }
}