package com.myagent.novelmate.application.dto.knowledge;

import com.myagent.novelmate.domain.knowledge.KnowledgeArticle.KnowledgeType;
import com.myagent.novelmate.domain.knowledge.KnowledgeArticle.KnowledgeLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * 创建知识文章请求DTO
 */
public record KnowledgeArticleCreateRequest(
    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题不能超过200字符")
    String title,

    @NotNull(message = "知识类型不能为空")
    KnowledgeType knowledgeType,

    @NotBlank(message = "内容不能为空")
    String content,

    @Size(max = 500, message = "摘要不能超过500字符")
    String summary,

    KnowledgeLevel level,

    List<String> tags,

    @Size(max = 200, message = "来源不能超过200字符")
    String source
) {}