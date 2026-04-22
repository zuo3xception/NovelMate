package com.myagent.novelmate.application.dto.market;

import java.util.List;

/**
 * 市场趋势概览
 */
public record MarketTrendSummary(
    List<String> trendingGenres,
    List<String> decliningGenres,
    List<String> hotKeywords,
    String marketInsights
) {}