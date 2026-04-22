package com.myagent.novelmate.application.dto.plot;

import com.myagent.novelmate.domain.timeline.TimeType;
import com.myagent.novelmate.domain.timeline.TimelineEvent;

import java.time.Instant;
import java.time.LocalDateTime;

public record TimelineEventResponse(
    Long id,
    Long timelineId,
    String title,
    String description,
    TimeType timeType,
    LocalDateTime absoluteTime,
    String relativeTimeDescription,
    Long chapterId,
    String chapterTitle,
    Integer sortOrder,
    Instant createdAt
) {
    public static TimelineEventResponse fromEntity(TimelineEvent event) {
        return new TimelineEventResponse(
            event.getId(),
            event.getTimeline().getId(),
            event.getTitle(),
            event.getDescription(),
            event.getTimeType(),
            event.getAbsoluteTime(),
            event.getRelativeTimeDescription(),
            event.getChapter() != null ? event.getChapter().getId() : null,
            event.getChapter() != null ? event.getChapter().getTitle() : null,
            event.getSortOrder(),
            event.getCreatedAt()
        );
    }
}