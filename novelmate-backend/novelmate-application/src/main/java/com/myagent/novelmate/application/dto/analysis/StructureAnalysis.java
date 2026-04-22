package com.myagent.novelmate.application.dto.analysis;

import java.util.List;
import java.util.Map;

/**
 * 结构分析结果
 */
public record StructureAnalysis(
    int totalChapters,
    int totalWords,
    double avgChapterLength,
    List<Map<String, Object>> chapters
) {}