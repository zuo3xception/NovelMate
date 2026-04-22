package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

/**
 * 写作风格特征
 */
public record WritingStyleFeatures(
    double avgSentenceLength,
    double paragraphLengthVariance,
    double dialogueRatio,
    double descriptionRatio,
    double adjectiveDensity,
    double verbDensity,
    List<String> rhetoricalDeviceUsage
) {}