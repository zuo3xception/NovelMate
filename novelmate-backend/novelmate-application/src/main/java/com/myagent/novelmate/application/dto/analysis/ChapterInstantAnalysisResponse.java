package com.myagent.novelmate.application.dto.analysis;

import com.myagent.novelmate.domain.analysis.ChapterInstantAnalysis;
import java.math.BigDecimal;
import java.time.Instant;

public record ChapterInstantAnalysisResponse(
    Long chapterId,
    BigDecimal plotPaceScore,
    BigDecimal emotionalIntensityScore,
    String paceAnalysis,
    String emotionalCurve,
    String suggestions,
    String modelName,
    Instant analyzedAt
) {
    public static ChapterInstantAnalysisResponse fromEntity(ChapterInstantAnalysis a) {
        return new ChapterInstantAnalysisResponse(
                a.getChapter().getId(),
                a.getPlotPaceScore(),
                a.getEmotionalIntensityScore(),
                a.getPaceAnalysis(),
                a.getEmotionalCurve(),
                a.getSuggestions(),
                a.getModelName(),
                a.getAnalyzedAt()
        );
    }
}