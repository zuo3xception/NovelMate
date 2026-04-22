package com.myagent.novelmate.application.dto.market;

import jakarta.validation.constraints.NotBlank;

/**
 * 套路分析请求
 */
public record TropeAnalysisRequest(
    @NotBlank(message = "内容不能为空")
    String content,

    String genre
) {}