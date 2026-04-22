package com.myagent.novelmate.application.dto.plot;

import com.myagent.novelmate.domain.foreshadowing.ForeshadowingStatus;
import com.myagent.novelmate.domain.foreshadowing.ImportanceLevel;

public record ForeshadowingUpdateRequest(
    String name,
    String foreshadowingType,
    String content,
    ForeshadowingStatus status,
    ImportanceLevel importance,
    Long plantedChapterId,
    Long expectedRevealChapterId,
    Long actualRevealChapterId,
    Integer reminderThresholdChapter,
    String notes
) {}