package com.myagent.novelmate.application.dto.system;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ArtifactSystemCreateRequest(
    @NotBlank(message = "法宝体系名称不能为空")
    @Size(max = 100, message = "名称长度不能超过100字符")
    String name,

    String gradeSystem,

    String description
) {}