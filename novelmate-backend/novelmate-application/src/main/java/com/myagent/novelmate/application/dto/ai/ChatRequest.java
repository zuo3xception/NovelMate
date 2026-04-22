package com.myagent.novelmate.application.dto.ai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ChatRequest(
    @NotNull(message = "小说 ID 不能为空")
    Long novelId,

    @NotNull(message = "角色 ID 不能为空")
    Long characterId,

    @NotBlank(message = "消息内容不能为空")
    String message,

    String context
) {}