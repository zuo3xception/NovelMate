package com.myagent.novelmate.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LLMConfigCreateRequest(
    @NotNull(message = "提供商不能为空")
    String provider,

    @NotBlank(message = "模型名称不能为空")
    @Size(max = 50, message = "模型名称长度不能超过50")
    String modelName,

    @Size(max = 255, message = "API密钥长度不能超过255")
    String apiKey,

    @Size(max = 255, message = "API地址长度不能超过255")
    String apiBase,

    Boolean isDefault,

    String configJson
) {}