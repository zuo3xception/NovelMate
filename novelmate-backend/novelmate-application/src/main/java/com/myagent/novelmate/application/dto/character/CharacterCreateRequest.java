package com.myagent.novelmate.application.dto.character;

import com.myagent.novelmate.domain.character.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CharacterCreateRequest(
    @NotBlank(message = "角色名称不能为空")
    @Size(max = 100, message = "名称长度不能超过100字符")
    String name,

    @Size(max = 50)
    String age,

    Gender gender,

    @Size(max = 200)
    String identity,

    String personality,

    String appearance,

    String background,

    String avatar
) {}