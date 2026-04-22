package com.myagent.novelmate.application.dto.knowledge;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * 案例研究评论创建请求DTO
 */
public record CaseStudyCommentCreateRequest(
    @Size(max = 2000, message = "评论内容不能超过2000字符")
    String content,

    @Min(value = 1, message = "评分最小为1")
    @Max(value = 5, message = "评分最大为5")
    Integer rating
) {}