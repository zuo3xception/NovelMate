package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

public record OutlineSuggestionResponse(
    List<VolumeSuggestion> volumes,
    String mainArc,
    String suggestions
) {
    public record VolumeSuggestion(
        String title,
        String summary,
        List<ChapterSuggestion> chapters
    ) {}

    public record ChapterSuggestion(
        Integer number,
        String title,
        String summary,
        String keyPlot
    ) {}
}