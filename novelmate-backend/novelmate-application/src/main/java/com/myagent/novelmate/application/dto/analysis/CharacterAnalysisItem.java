package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

/**
 * 角色分析项
 */
public record CharacterAnalysisItem(
    String name,
    int mentions,
    int firstChapter,
    int lastChapter,
    List<String> relatedCharacters,
    String description
) {}