package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

/**
 * 一致性分析结果
 */
public record ConsistencyAnalysis(
    List<ConsistencyIssue> issues,
    double overallScore,  // 0-100
    boolean passed
) {}