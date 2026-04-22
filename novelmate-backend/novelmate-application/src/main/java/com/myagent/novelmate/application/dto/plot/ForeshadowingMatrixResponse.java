package com.myagent.novelmate.application.dto.plot;

import com.myagent.novelmate.domain.foreshadowing.ForeshadowingStatus;
import com.myagent.novelmate.domain.foreshadowing.ImportanceLevel;

import java.util.List;
import java.util.Map;

public record ForeshadowingMatrixResponse(
    Long novelId,
    List<ForeshadowingMatrixItem> items,
    Map<String, Integer> summary
) {
    public record ForeshadowingMatrixItem(
        Long id,
        String name,
        String type,
        ForeshadowingStatus status,
        ImportanceLevel importance,
        String plantedChapter,
        String expectedReveal,
        String actualReveal,
        boolean isOverdue
    ) {}
}