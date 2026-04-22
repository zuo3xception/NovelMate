package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

/**
 * 情节结构（五幕结构）
 */
public record PlotStructure(
    List<Integer> expositionChapters,
    List<Integer> risingActionChapters,
    List<Integer> climaxChapters,
    List<Integer> fallingActionChapters,
    List<Integer> resolutionChapters
) {}