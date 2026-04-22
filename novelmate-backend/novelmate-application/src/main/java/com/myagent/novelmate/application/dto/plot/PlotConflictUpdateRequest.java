package com.myagent.novelmate.application.dto.plot;

import com.myagent.novelmate.domain.conflict.IntensityLevel;
import com.myagent.novelmate.domain.conflict.ScopeLevel;
import com.myagent.novelmate.domain.conflict.ConflictStatus;

public record PlotConflictUpdateRequest(
    String name,
    String conflictType,
    IntensityLevel intensity,
    ScopeLevel scope,
    String cause,
    String development,
    String climax,
    String resolution,
    ConflictStatus status
) {}