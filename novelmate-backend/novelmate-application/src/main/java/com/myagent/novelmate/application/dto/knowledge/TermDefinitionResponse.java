package com.myagent.novelmate.application.dto.knowledge;

import com.myagent.novelmate.domain.knowledge.TermDefinition;
import com.myagent.novelmate.common.util.JsonUtils;

import java.time.Instant;
import java.util.List;

/**
 * 术语定义响应DTO
 */
public record TermDefinitionResponse(
    Long id,
    String term,
    String definition,
    String example,
    List<String> relatedTerms,
    String category,
    Instant createdAt,
    Instant updatedAt
) {
    public static TermDefinitionResponse fromEntity(TermDefinition entity) {
        return new TermDefinitionResponse(
            entity.getId(),
            entity.getTerm(),
            entity.getDefinition(),
            entity.getExample(),
            JsonUtils.parseJsonArray(entity.getRelatedTerms()),
            entity.getCategory(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }
}