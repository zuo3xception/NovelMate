package com.myagent.novelmate.application.dto.ai;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record ExpandRequest(
    @NotBlank(message = "段落内容不能为空")
    String paragraphText,

    String expansionDirection, // dialogue/description/psychology

    @Min(value = 50, message = "目标字数至少为 50")
    @Max(value = 2000, message = "目标字数最多为 2000")
    Integer targetWordCount
) {
    public ExpandRequest {
        if (targetWordCount == null) targetWordCount = 500;
    }
}