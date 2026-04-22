package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

/**
 * 相似度对比结果
 */
public record SimilarityComparison(
    Long targetWorkId,
    Long referenceWorkId,
    double overallSimilarity,
    double styleSimilarity,
    double plotSimilarity,
    double themeSimilarity,
    List<String> similarElements,
    List<String> uniqueElements
) {}