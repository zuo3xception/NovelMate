package com.myagent.novelmate.application.dto.analysis;

import java.util.List;
import java.util.Map;

/**
 * 批量相似度对比结果
 */
public record BatchSimilarityResult(
    Long targetWorkId,
    List<SimilarityComparison> comparisons,
    Long mostSimilarWorkId,
    List<Map<String, Object>> similarityRanking
) {}