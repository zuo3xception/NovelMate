package com.myagent.novelmate.application.dto.system;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ArtifactCreateRequest(
    Long artifactSystemId,

    @NotBlank(message = "法宝名称不能为空")
    @Size(max = 100, message = "法宝名称长度不能超过100字符")
    String name,

    String grade,

    String artifactType,

    String effects,

    String requirements
) {}