package com.myagent.novelmate.application.dto.analysis;

import java.util.List;
import java.util.Map;

/**
 * 角色分析结果
 */
public record CharacterAnalysis(
    int totalCharacters,
    List<CharacterAnalysisItem> mainCharacters,
    List<Map<String, Object>> characterRelationships
) {}