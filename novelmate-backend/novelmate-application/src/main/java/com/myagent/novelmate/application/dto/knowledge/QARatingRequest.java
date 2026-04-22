package com.myagent.novelmate.application.dto.knowledge;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * QA评分请求DTO
 */
public record QARatingRequest(
    @Min(value = 1, message = "评分最小为1")
    @Max(value = 5, message = "评分最大为5")
    Integer rating,

    @Size(max = 1000, message = "反馈不能超过1000字符")
    String feedback
) {}