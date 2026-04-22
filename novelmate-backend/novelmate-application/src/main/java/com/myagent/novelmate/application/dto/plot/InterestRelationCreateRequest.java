package com.myagent.novelmate.application.dto.plot;

import com.myagent.novelmate.domain.interest.RelationType;
import com.myagent.novelmate.domain.interest.StrengthLevel;
import com.myagent.novelmate.domain.interest.StabilityLevel;
import jakarta.validation.constraints.NotNull;

public record InterestRelationCreateRequest(
    @NotNull(message = "角色1 ID不能为空")
    Long character1Id,

    @NotNull(message = "角色2 ID不能为空")
    Long character2Id,

    @NotNull(message = "关系类型不能为空")
    RelationType relationType,

    StrengthLevel strength,

    StabilityLevel stability,

    String description,

    Long conflictId
) {}