package com.myagent.novelmate.application.dto.analysis;

public record ExtractedCharacterResponse(
    String name,
    Integer age,
    String gender,           // MALE, FEMALE, UNKNOWN
    String identity,
    String personality,
    String appearance,
    String background,
    String evidence          // 提取依据（原文片段）
) {}