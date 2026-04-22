package com.myagent.novelmate.application.dto.analysis;

/**
 * 情感分析点
 */
public record EmotionPoint(
    int chapterIndex,
    String chapterTitle,
    double emotionScore,  // -1(负面) 到 1(正面)
    String emotionType,   // joy/sadness/anger/fear/positive/negative/neutral
    double intensity      // 0-1
) {}