package com.myagent.novelmate.application.dto.market;

import java.util.List;

/**
 * 读者洞察响应
 */
public record ReaderInsightResponse(
    String primaryDemographic,
    String secondaryDemographic,
    List<String> keyPreferences,
    List<String> retentionFactors,
    List<String> monetizationTips
) {}