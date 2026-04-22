package com.myagent.novelmate.application.dto.combat;

import jakarta.validation.constraints.NotNull;

public record CharacterSkillAssignRequest(
    @NotNull(message = "技能ID不能为空")
    Long skillId,

    Integer proficiencyLevel,

    Boolean isPrimary,

    String learningNotes
) {}