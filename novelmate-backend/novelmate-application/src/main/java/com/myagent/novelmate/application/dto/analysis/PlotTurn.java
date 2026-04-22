package com.myagent.novelmate.application.dto.analysis;

/**
 * 情节转折点
 */
public record PlotTurn(
    int chapterIndex,
    String chapterTitle,
    String turnType,      // 转折/高潮/揭示
    String description,
    int impactScore
) {}