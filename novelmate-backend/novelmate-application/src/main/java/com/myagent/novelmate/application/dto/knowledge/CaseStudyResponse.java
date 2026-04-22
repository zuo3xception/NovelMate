package com.myagent.novelmate.application.dto.knowledge;

import com.myagent.novelmate.domain.knowledge.CaseStudy;
import com.myagent.novelmate.common.util.JsonUtils;

import java.time.Instant;
import java.util.List;

/**
 * 案例研究响应DTO
 */
public record CaseStudyResponse(
    Long id,
    String workTitle,
    String author,
    String genre,
    String analysisType,
    String overview,
    List<String> highlights,
    String techniqueAnalysis,
    List<String> keyTakeaways,
    Double educationalValue,
    String difficultyLevel,
    Integer estimatedStudyTime,
    Instant createdAt,
    Instant updatedAt
) {
    public static CaseStudyResponse fromEntity(CaseStudy entity) {
        return new CaseStudyResponse(
            entity.getId(),
            entity.getWorkTitle(),
            entity.getAuthor(),
            entity.getGenre(),
            entity.getAnalysisType(),
            entity.getOverview(),
            JsonUtils.parseJsonArray(entity.getHighlights()),
            entity.getTechniqueAnalysis(),
            JsonUtils.parseJsonArray(entity.getKeyTakeaways()),
            entity.getEducationalValue(),
            entity.getDifficultyLevel(),
            entity.getEstimatedStudyTime(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }
}