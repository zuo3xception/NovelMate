package com.myagent.novelmate.application.dto.response;

import java.time.LocalDate;

/**
 * 每日字数统计（用于日历热力图）
 */
public record DailyWordCount(
    LocalDate date,
    int wordCount
) {
    public static DailyWordCount of(LocalDate date, int wordCount) {
        return new DailyWordCount(date, wordCount);
    }
}