package com.myagent.novelmate.application.dto.market;

import java.util.Map;

/**
 * 作品对比结果
 */
public record WorkComparisonResult(
    Long work1Id,
    Long work2Id,
    Map<String, Object> comparison
) {}