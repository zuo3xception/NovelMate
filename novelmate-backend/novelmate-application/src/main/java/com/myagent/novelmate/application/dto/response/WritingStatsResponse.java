package com.myagent.novelmate.application.dto.response;

import java.time.LocalDate;
import java.util.List;

/**
 * 写作统计响应
 */
public record WritingStatsResponse(
    long totalWords,
    long totalNovels,
    double dailyAverage,
    int writingDays,
    List<DailyWordCount> heatmapData
) {
    public static WritingStatsResponse of(
            long totalWords,
            long totalNovels,
            double dailyAverage,
            int writingDays,
            List<DailyWordCount> heatmapData) {
        return new WritingStatsResponse(totalWords, totalNovels, dailyAverage, writingDays, heatmapData);
    }
}