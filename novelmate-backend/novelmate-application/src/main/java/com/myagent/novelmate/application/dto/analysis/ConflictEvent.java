package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

/**
 * 冲突事件
 */
public record ConflictEvent(
    int chapterIndex,
    String chapterTitle,
    String conflictType,  // 人物/环境/内心冲突
    String description,
    int intensity,        // 1-10
    List<String> partiesInvolved
) {}