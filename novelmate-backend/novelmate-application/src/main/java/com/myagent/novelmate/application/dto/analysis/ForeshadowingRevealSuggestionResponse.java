package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

public record ForeshadowingRevealSuggestionResponse(
    Long foreshadowingId,
    String foreshadowingName,
    String currentStatus,
    List<RevealOption> revealOptions,
    String bestTiming,
    String detailedSuggestion
) {
    public record RevealOption(
        String method,
        String description,
        Integer suggestedChapter,
        String pros
    ) {}
}