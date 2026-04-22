package com.myagent.novelmate.application.dto.knowledge;

import com.myagent.novelmate.domain.knowledge.QARecord;

import java.time.Instant;

/**
 * QA记录响应DTO
 */
public record QARecordResponse(
    Long id,
    String question,
    String answer,
    Integer rating,
    Instant createdAt
) {
    public static QARecordResponse fromEntity(QARecord entity) {
        return new QARecordResponse(
            entity.getId(),
            entity.getQuestion(),
            entity.getAnswer(),
            entity.getRating(),
            entity.getCreatedAt()
        );
    }
}