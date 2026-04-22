package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.knowledge.*;
import com.myagent.novelmate.application.dto.response.PageResponse;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.common.util.JsonUtils;
import com.myagent.novelmate.domain.knowledge.CaseStudy;
import com.myagent.novelmate.domain.knowledge.CaseStudyComment;
import com.myagent.novelmate.infrastructure.repository.CaseStudyRepository;
import com.myagent.novelmate.infrastructure.repository.CaseStudyCommentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CaseStudyService {

    private final CaseStudyRepository caseStudyRepository;
    private final CaseStudyCommentRepository commentRepository;

    public CaseStudyResponse createCaseStudy(CaseStudyCreateRequest request) {
        CaseStudy caseStudy = CaseStudy.builder()
            .workTitle(request.workTitle())
            .author(request.author())
            .genre(request.genre())
            .analysisType(request.analysisType())
            .overview(request.overview())
            .highlights(JsonUtils.toJsonArray(request.highlights()))
            .techniqueAnalysis(request.techniqueAnalysis())
            .keyTakeaways(JsonUtils.toJsonArray(request.keyTakeaways()))
            .educationalValue(request.educationalValue() != null ? request.educationalValue() : 50.0)
            .difficultyLevel(request.difficultyLevel() != null ? request.difficultyLevel() : "intermediate")
            .estimatedStudyTime(request.estimatedStudyTime())
            .popularityScore(0.0)
            .build();

        caseStudy = caseStudyRepository.save(caseStudy);
        log.info("Case study created: {}", caseStudy.getWorkTitle());
        return CaseStudyResponse.fromEntity(caseStudy);
    }

    @Transactional(readOnly = true)
    public PageResponse<CaseStudyResponse> getCaseStudies(
        String genre,
        String analysisType,
        String difficultyLevel,
        int page,
        int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<CaseStudy> pageResult;

        if (genre != null) {
            pageResult = caseStudyRepository.findByGenreOrderByEducationalValueDesc(genre, pageable);
        } else if (analysisType != null) {
            pageResult = caseStudyRepository.findByAnalysisTypeOrderByEducationalValueDesc(analysisType, pageable);
        } else if (difficultyLevel != null) {
            pageResult = caseStudyRepository.findByDifficultyLevelOrderByEducationalValueDesc(difficultyLevel, pageable);
        } else {
            pageResult = caseStudyRepository.findAllByOrderByEducationalValueDesc(pageable);
        }

        List<CaseStudyResponse> content = pageResult.getContent()
            .stream()
            .map(CaseStudyResponse::fromEntity)
            .toList();

        return PageResponse.of(content, pageResult.getNumber(), pageResult.getSize(), pageResult.getTotalElements());
    }

    @Transactional(readOnly = true)
    public CaseStudyResponse getCaseStudyById(Long caseId) {
        CaseStudy caseStudy = caseStudyRepository.findById(caseId)
            .orElseThrow(() -> new ResourceNotFoundException("案例研究不存在: " + caseId));
        return CaseStudyResponse.fromEntity(caseStudy);
    }

    public CaseStudyCommentResponse addComment(Long caseId, Long userId, String content, Integer rating) {
        CaseStudy caseStudy = caseStudyRepository.findById(caseId)
            .orElseThrow(() -> new ResourceNotFoundException("案例研究不存在: " + caseId));

        CaseStudyComment comment = CaseStudyComment.builder()
            .caseStudyId(caseId)
            .userId(userId)
            .content(content)
            .rating(rating)
            .build();

        comment = commentRepository.save(comment);
        log.info("Comment added to case study {} by user {}", caseId, userId);
        return CaseStudyCommentResponse.fromEntity(comment);
    }

    @Transactional(readOnly = true)
    public List<CaseStudyCommentResponse> getComments(Long caseId) {
        return commentRepository.findByCaseStudyIdOrderByCreatedAtDesc(caseId)
            .stream()
            .map(CaseStudyCommentResponse::fromEntity)
            .toList();
    }
}