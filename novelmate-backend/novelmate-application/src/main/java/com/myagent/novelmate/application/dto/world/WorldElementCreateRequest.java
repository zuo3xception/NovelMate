package com.myagent.novelmate.application.dto.world;

import com.myagent.novelmate.domain.world.WorldElementType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WorldElementCreateRequest(
    WorldElementType type,

    @NotBlank(message = "名称不能为空")
    @Size(max = 200, message = "名称长度不能超过200字符")
    String name,

    String description,

    String metadata,

    String imageUrl
) {}