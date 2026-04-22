package com.myagent.novelmate.application.dto.market;

import java.time.Instant;
import java.util.List;

/**
 * 关键词云响应
 */
public record KeywordCloudResponse(
    String genre,
    List<KeywordItem> keywords,
    Instant dataDate
) {}