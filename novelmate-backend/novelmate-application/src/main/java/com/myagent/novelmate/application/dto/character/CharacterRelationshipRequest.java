package com.myagent.novelmate.application.dto.character;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CharacterRelationshipRequest(
    @NotNull(message = "关联角色ID不能为空")
    Long relatedCharacterId,

    @NotBlank(message = "关系类型不能为空")
    String relationshipType,

    String description
) {}