package com.myagent.novelmate.application.dto.knowledge;

import com.myagent.novelmate.domain.knowledge.UserTemplateCollection;

import java.time.Instant;

/**
 * 用户模板收藏响应DTO
 */
public record UserTemplateCollectionResponse(
    Long id,
    Long userId,
    Long templateId,
    String notes,
    Instant createdAt
) {
    public static UserTemplateCollectionResponse fromEntity(UserTemplateCollection entity) {
        return new UserTemplateCollectionResponse(
            entity.getId(),
            entity.getUserId(),
            entity.getTemplateId(),
            entity.getNotes(),
            entity.getCreatedAt()
        );
    }
}