package com.myagent.novelmate.application.dto.inspiration;

import com.myagent.novelmate.domain.inspiration.Inspiration;
import com.myagent.novelmate.domain.inspiration.InspirationSource;
import com.myagent.novelmate.domain.inspiration.InspirationType;

import java.time.Instant;
import java.util.Map;

public record InspirationResponse(
    Long id,
    Long novelId,
    InspirationType type,
    InspirationSource source,
    String title,
    String content,
    Map<String, Object> tags,
    Map<String, Object> metadata,
    String imageUrl,
    String referenceUrl,
    Boolean archived,
    Instant createdAt,
    Instant updatedAt
) {
    public static InspirationResponse fromEntity(Inspiration inspiration) {
        return new InspirationResponse(
            inspiration.getId(),
            inspiration.getNovel().getId(),
            inspiration.getType(),
            inspiration.getSource(),
            inspiration.getTitle(),
            inspiration.getContent(),
            inspiration.getTags(),
            inspiration.getMetadata(),
            inspiration.getImageUrl(),
            inspiration.getReferenceUrl(),
            inspiration.getArchived(),
            inspiration.getCreatedAt(),
            inspiration.getUpdatedAt()
        );
    }
}