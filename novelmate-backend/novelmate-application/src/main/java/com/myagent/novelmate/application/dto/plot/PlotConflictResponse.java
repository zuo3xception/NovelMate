package com.myagent.novelmate.application.dto.plot;

import com.myagent.novelmate.domain.conflict.*;

import java.time.Instant;

public record PlotConflictResponse(
    Long id,
    Long novelId,
    String name,
    String conflictType,
    IntensityLevel intensity,
    ScopeLevel scope,
    String cause,
    String development,
    String climax,
    String resolution,
    ConflictStatus status,
    Instant createdAt
) {
    public static PlotConflictResponse fromEntity(PlotConflict conflict) {
        return new PlotConflictResponse(
            conflict.getId(),
            conflict.getNovel().getId(),
            conflict.getName(),
            conflict.getConflictType(),
            conflict.getIntensity(),
            conflict.getScope(),
            conflict.getCause(),
            conflict.getDevelopment(),
            conflict.getClimax(),
            conflict.getResolution(),
            conflict.getStatus(),
            conflict.getCreatedAt()
        );
    }
}