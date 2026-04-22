package com.myagent.novelmate.application.dto.knowledge;

import com.myagent.novelmate.domain.knowledge.KnowledgeArticle.KnowledgeLevel;

import java.util.List;

/**
 * 更新知识文章请求DTO
 */
public record KnowledgeArticleUpdateRequest(
    String title,
    String content,
    String summary,
    KnowledgeLevel level,
    List<String> tags
) {}