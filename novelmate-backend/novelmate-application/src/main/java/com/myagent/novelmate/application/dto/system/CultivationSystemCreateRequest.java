package com.myagent.novelmate.application.dto.system;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CultivationSystemCreateRequest(
    @NotBlank(message = "修炼体系名称不能为空")
    @Size(max = 100, message = "名称长度不能超过100字符")
    String name,

    String description
) {}