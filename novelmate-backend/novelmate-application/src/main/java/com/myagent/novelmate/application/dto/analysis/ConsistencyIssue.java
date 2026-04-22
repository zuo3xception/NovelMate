package com.myagent.novelmate.application.dto.analysis;

/**
 * 一致性问题项
 */
public record ConsistencyIssue(
    String issueType,
    String severity,    // low/medium/high
    String description,
    String location,    // 章节位置
    String suggestion
) {}