package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

/**
 * 情感分析结果
 */
public record EmotionAnalysis(
    List<EmotionPoint> emotionCurve,
    double avgEmotion,
    int peakPositiveChapter,
    int peakNegativeChapter,
    String dominantEmotion
) {}