package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

public record OutlineSuggestionRequest(
    String outlineType,       // 单卷大纲, 全书大纲
    Integer estimatedVolumes, // 预计卷数
    String stylePreference    // 风格偏好
) {}