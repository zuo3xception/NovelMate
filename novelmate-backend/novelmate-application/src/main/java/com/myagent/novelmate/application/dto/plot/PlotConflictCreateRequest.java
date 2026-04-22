package com.myagent.novelmate.application.dto.plot;

import com.myagent.novelmate.domain.conflict.IntensityLevel;
import com.myagent.novelmate.domain.conflict.ScopeLevel;
import com.myagent.novelmate.domain.conflict.ConflictStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PlotConflictCreateRequest(
    @NotBlank(message = "冲突名称不能为空")
    @Size(max = 200, message = "冲突名称长度不能超过200字符")
    String name,

    @NotBlank(message = "冲突类型不能为空")
    @Size(max = 50, message = "冲突类型长度不能超过50字符")
    String conflictType,

    IntensityLevel intensity,

    ScopeLevel scope,

    String cause,

    String development,

    String climax,

    String resolution,

    ConflictStatus status
) {}