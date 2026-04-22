package com.myagent.novelmate.application.dto.analysis;

import java.util.List;
import java.util.Map;

/**
 * 情节分析结果
 */
public record PlotAnalysisResult(
    int totalConflicts,
    List<ConflictEvent> conflicts,
    int totalTurns,
    List<PlotTurn> plotTurns,
    Map<String, Integer> pacingDistribution,
    PlotStructure plotStructure,
    List<Double> overallTensionCurve
) {}