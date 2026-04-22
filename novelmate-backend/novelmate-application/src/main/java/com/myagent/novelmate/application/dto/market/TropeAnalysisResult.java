package com.myagent.novelmate.application.dto.market;

import java.util.List;

/**
 * 套路分析结果
 */
public record TropeAnalysisResult(
    List<DetectedTrope> detectedTropes,
    double originalityScore,
    List<String> suggestions
) {}