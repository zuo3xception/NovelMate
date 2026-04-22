package com.myagent.novelmate.application.dto.user;

import java.util.List;

public record CalendarHeatmapResponse(
    List<DailyActivity> activities,
    int totalDays,
    int totalWords
) {
    public record DailyActivity(
        String date,
        int wordCount,
        int chapterCount,
        int duration
    ) {}
}