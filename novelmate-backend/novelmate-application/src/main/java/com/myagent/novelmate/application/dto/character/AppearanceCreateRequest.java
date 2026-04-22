package com.myagent.novelmate.application.dto.character;

public record AppearanceCreateRequest(
    Long chapterId,
    String appearanceType,    // MAIN, SUPPORTING, MENTIONED
    String plotSummary,
    Integer appearanceCount,
    String keyActions
) {}