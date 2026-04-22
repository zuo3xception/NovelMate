package com.myagent.novelmate.application.dto.knowledge;

import com.myagent.novelmate.domain.knowledge.WritingTemplate;
import com.myagent.novelmate.common.util.JsonUtils;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * 写作模板响应DTO
 */
public record WritingTemplateResponse(
    Long id,
    String name,
    String category,
    String genre,
    String description,
    Map<String, Object> templateStructure,
    String usageGuide,
    String example,
    List<String> tips,
    String difficulty,
    Integer estimatedTime,
    Integer popularity,
    Boolean isPublic,
    Long createdBy,
    Instant createdAt,
    Instant updatedAt
) {
    public static WritingTemplateResponse fromEntity(WritingTemplate entity) {
        return new WritingTemplateResponse(
            entity.getId(),
            entity.getName(),
            entity.getCategory(),
            entity.getGenre(),
            entity.getDescription(),
            JsonUtils.parseJsonMap(entity.getTemplateStructure()),
            entity.getUsageGuide(),
            entity.getExample(),
            JsonUtils.parseJsonArray(entity.getTips()),
            entity.getDifficulty(),
            entity.getEstimatedTime(),
            entity.getPopularity(),
            entity.getIsPublic(),
            entity.getCreatedBy(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }
}