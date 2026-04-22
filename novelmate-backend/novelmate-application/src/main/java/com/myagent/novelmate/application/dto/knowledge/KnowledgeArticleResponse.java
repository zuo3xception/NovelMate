package com.myagent.novelmate.application.dto.knowledge;

import com.myagent.novelmate.domain.knowledge.KnowledgeArticle;
import com.myagent.novelmate.domain.knowledge.KnowledgeArticle.KnowledgeType;
import com.myagent.novelmate.domain.knowledge.KnowledgeArticle.KnowledgeLevel;
import com.myagent.novelmate.common.util.JsonUtils;

import java.time.Instant;
import java.util.List;

/**
 * 知识文章响应DTO
 */
public record KnowledgeArticleResponse(
    Long id,
    String title,
    KnowledgeType knowledgeType,
    String content,
    String summary,
    KnowledgeLevel level,
    List<String> tags,
    String source,
    List<String> references,
    Integer viewCount,
    Boolean isPublic,
    Instant createdAt,
    Instant updatedAt
) {
    public static KnowledgeArticleResponse fromEntity(KnowledgeArticle entity) {
        return new KnowledgeArticleResponse(
            entity.getId(),
            entity.getTitle(),
            entity.getKnowledgeType(),
            entity.getContent(),
            entity.getSummary(),
            entity.getLevel(),
            JsonUtils.parseJsonArray(entity.getTags()),
            entity.getSource(),
            JsonUtils.parseJsonArray(entity.getReferences()),
            entity.getViewCount(),
            entity.getIsPublic(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }
}