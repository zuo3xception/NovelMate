package com.myagent.novelmate.application.dto.level;

import jakarta.validation.constraints.NotNull;

public record SetCharacterLevelRequest(
    @NotNull(message = "等级体系ID不能为空")
    Long levelSystemId,

    Long initialLevelId
) {}