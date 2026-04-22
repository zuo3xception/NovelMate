package com.myagent.novelmate.application.dto.knowledge;

import com.myagent.novelmate.domain.knowledge.CaseStudyComment;

import java.time.Instant;

/**
 * 案例研究评论响应DTO
 */
public record CaseStudyCommentResponse(
    Long id,
    Long caseStudyId,
    Long userId,
    String content,
    Integer rating,
    Instant createdAt
) {
    public static CaseStudyCommentResponse fromEntity(CaseStudyComment entity) {
        return new CaseStudyCommentResponse(
            entity.getId(),
            entity.getCaseStudyId(),
            entity.getUserId(),
            entity.getContent(),
            entity.getRating(),
            entity.getCreatedAt()
        );
    }
}