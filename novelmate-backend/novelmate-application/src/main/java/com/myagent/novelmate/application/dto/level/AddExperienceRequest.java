package com.myagent.novelmate.application.dto.level;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AddExperienceRequest(
    @NotNull(message = "经验值不能为空")
    @Min(value = 1, message = "添加的经验值至少为1")
    Long experience,

    String reason
) {}