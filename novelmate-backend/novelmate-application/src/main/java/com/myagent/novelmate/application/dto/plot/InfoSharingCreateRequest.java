package com.myagent.novelmate.application.dto.plot;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record InfoSharingCreateRequest(
    @NotNull(message = "来源角色ID不能为空")
    Long fromCharacterId,

    @NotNull(message = "目标角色ID不能为空")
    Long toCharacterId,

    @NotNull(message = "信息边界ID不能为空")
    Long infoBoundaryId,

    LocalDateTime sharedAt,

    String method
) {}