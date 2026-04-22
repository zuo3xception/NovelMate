package com.myagent.novelmate.application.dto.plot;

import com.myagent.novelmate.domain.timeline.Timeline;
import com.myagent.novelmate.domain.timeline.TimelineType;

import java.time.Instant;

public record TimelineResponse(
    Long id,
    Long novelId,
    String name,
    TimelineType timelineType,
    Long characterId,
    String characterName,
    String description,
    Instant createdAt
) {
    public static TimelineResponse fromEntity(Timeline timeline) {
        return new TimelineResponse(
            timeline.getId(),
            timeline.getNovel().getId(),
            timeline.getName(),
            timeline.getTimelineType(),
            timeline.getCharacter() != null ? timeline.getCharacter().getId() : null,
            timeline.getCharacter() != null ? timeline.getCharacter().getName() : null,
            timeline.getDescription(),
            timeline.getCreatedAt()
        );
    }
}