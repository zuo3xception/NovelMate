package com.myagent.novelmate.application.dto.system;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CultivationRealmCreateRequest(
    @NotNull(message = "修炼体系ID不能为空")
    Long cultivationSystemId,

    @NotBlank(message = "境界名称不能为空")
    @Size(max = 100, message = "境界名称长度不能超过100字符")
    String realmName,

    @NotNull(message = "境界顺序不能为空")
    Integer realmOrder,

    String description,

    String requirements,

    String abilities,

    Integer lifespanBonus
) {}