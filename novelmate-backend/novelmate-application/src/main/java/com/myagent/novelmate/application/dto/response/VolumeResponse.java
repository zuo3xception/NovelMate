package com.myagent.novelmate.application.dto.response;

import com.myagent.novelmate.domain.volume.Volume;

import java.time.Instant;

public record VolumeResponse(
    Long id,
    Long novelId,
    Integer volumeNumber,
    String title,
    String description,
    Integer chapterCount,
    Integer wordCount,
    Instant createdAt,
    Instant updatedAt
) {
    public static VolumeResponse fromEntity(Volume volume) {
        return new VolumeResponse(
            volume.getId(),
            volume.getNovel() != null ? volume.getNovel().getId() : null,
            volume.getVolumeNumber(),
            volume.getTitle(),
            volume.getDescription(),
            volume.getChapters() != null ? volume.getChapters().size() : 0,
            0, // wordCount 需要单独计算
            volume.getCreatedAt(),
            volume.getUpdatedAt()
        );
    }
}