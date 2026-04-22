package com.myagent.novelmate.application.dto.response;

import java.time.Instant;

public record NovelStatsResponse(
    int totalChapters,
    int totalWords,
    int draftChapters,
    int writtenChapters,
    int revisedChapters,
    Instant lastUpdatedAt
) {}