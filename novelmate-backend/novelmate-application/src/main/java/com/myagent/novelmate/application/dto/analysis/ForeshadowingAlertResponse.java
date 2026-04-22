package com.myagent.novelmate.application.dto.analysis;

public record ForeshadowingAlertResponse(
    Long foreshadowingId,
    String foreshadowingName,
    String alertLevel,           // high, medium, low
    String reason,
    Integer suggestedChapter,
    String revealSuggestion,
    Integer chaptersSincePlanted
) {}