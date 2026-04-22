package com.myagent.novelmate.application.dto.knowledge;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * AI问答请求DTO
 */
public record QARequest(
    @NotBlank(message = "问题不能为空")
    @Size(max = 2000, message = "问题长度不能超过2000字符")
    String question,

    @Size(max = 5000, message = "上下文长度不能超过5000字符")
    String context
) {}