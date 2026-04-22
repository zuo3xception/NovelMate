package com.myagent.novelmate.application.dto.market;

/**
 * 检测到的套路
 */
public record DetectedTrope(
    String tropeName,
    int keywordCount,
    double confidence
) {}