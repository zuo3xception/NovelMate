package com.myagent.novelmate.application.dto.market;

import com.myagent.novelmate.domain.market.ReaderProfile;

import java.time.Instant;
import java.util.List;

/**
 * 读者画像响应
 */
public record ReaderProfileResponse(
    Long id,
    String genre,
    String ageGroup,
    String genderRatio,
    List<String> readingPreference,
    String peakReadingTime,
    Integer avgSessionDuration,
    String churnRisk,
    Double engagementScore,
    String preferredChapterLength,
    String paymentWillingness,
    String dataDate,
    Integer sampleSize,
    Double confidenceLevel,
    Instant createdAt,
    Instant updatedAt
) {
    public static ReaderProfileResponse fromEntity(ReaderProfile entity) {
        return new ReaderProfileResponse(
            entity.getId(),
            entity.getGenre(),
            entity.getAgeGroup(),
            entity.getGenderRatio(),
            parseJsonArray(entity.getReadingPreference()),
            entity.getPeakReadingTime(),
            entity.getAvgSessionDuration(),
            entity.getChurnRisk(),
            entity.getEngagementScore(),
            entity.getPreferredChapterLength(),
            entity.getPaymentWillingness(),
            entity.getDataDate(),
            entity.getSampleSize(),
            entity.getConfidenceLevel(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }

    private static List<String> parseJsonArray(String json) {
        if (json == null || json.length() < 2) return List.of();
        String content = json.substring(1, json.length() - 1);
        return List.of(content.split(",\\s*"));
    }
}