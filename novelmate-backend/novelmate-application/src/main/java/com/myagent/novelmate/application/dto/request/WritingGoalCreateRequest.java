package com.myagent.novelmate.application.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record WritingGoalCreateRequest(
    @NotNull(message = "目标类型不能为空")
    String goalType,

    @NotNull(message = "字数目标不能为空")
    @Min(value = 1, message = "字数目标必须大于0")
    Integer wordCount,

    String startDate,
    String endDate
) {}