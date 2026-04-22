package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.knowledge.*;
import com.myagent.novelmate.application.dto.response.PageResponse;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.common.exception.UnauthorizedAccessException;
import com.myagent.novelmate.common.util.JsonUtils;
import com.myagent.novelmate.domain.knowledge.KnowledgeArticle;
import com.myagent.novelmate.domain.knowledge.KnowledgeArticle.KnowledgeType;
import com.myagent.novelmate.domain.knowledge.KnowledgeArticle.KnowledgeLevel;
import com.myagent.novelmate.domain.knowledge.LearningPath;
import com.myagent.novelmate.domain.knowledge.QARecord;
import com.myagent.novelmate.infrastructure.repository.KnowledgeArticleRepository;
import com.myagent.novelmate.infrastructure.repository.LearningPathRepository;
import com.myagent.novelmate.infrastructure.repository.QARecordRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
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
public class KnowledgeService {

    private final KnowledgeArticleRepository articleRepository;
    private final LearningPathRepository learningPathRepository;
    private final QARecordRepository qaRecordRepository;

    // ==================== 知识文章管理 ====================

    public KnowledgeArticleResponse createArticle(KnowledgeArticleCreateRequest request) {
        KnowledgeArticle article = KnowledgeArticle.builder()
            .title(request.title())
            .knowledgeType(request.knowledgeType())
            .content(request.content())
            .summary(request.summary())
            .level(request.level() != null ? request.level() : KnowledgeLevel.INTERMEDIATE)
            .tags(toJsonArray(request.tags()))
            .source(request.source())
            .isPublic(true)
            .viewCount(0)
            .build();

        article = articleRepository.save(article);
        log.info("Knowledge article created: {}", article.getTitle());
        return KnowledgeArticleResponse.fromEntity(article);
    }

    @Cacheable(value = "knowledge-articles", key = "#type + ':' + #level + ':' + #page + ':' + #size")
    @Transactional(readOnly = true)
    public PageResponse<KnowledgeArticleResponse> getArticles(
        KnowledgeType type,
        KnowledgeLevel level,
        int page,
        int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<KnowledgeArticle> pageResult;

        if (type != null) {
            pageResult = articleRepository.findByKnowledgeTypeAndIsPublicTrueOrderByViewCountDesc(type, pageable);
        } else if (level != null) {
            pageResult = articleRepository.findByLevelAndIsPublicTrueOrderByViewCountDesc(level, pageable);
        } else {
            pageResult = articleRepository.findByIsPublicTrueOrderByViewCountDesc(pageable);
        }

        List<KnowledgeArticleResponse> content = pageResult.getContent()
            .stream()
            .map(KnowledgeArticleResponse::fromEntity)
            .toList();

        return PageResponse.of(content, pageResult.getNumber(), pageResult.getSize(), pageResult.getTotalElements());
    }

    @Transactional(readOnly = true)
    public KnowledgeArticleResponse getArticleById(Long articleId) {
        KnowledgeArticle article = articleRepository.findById(articleId)
            .orElseThrow(() -> new ResourceNotFoundException("文章不存在: " + articleId));
        return KnowledgeArticleResponse.fromEntity(article);
    }

    /**
     * 增加文章浏览量
     */
    public void incrementViewCount(Long articleId) {
        articleRepository.findById(articleId).ifPresent(article -> {
            article.setViewCount(article.getViewCount() + 1);
            articleRepository.save(article);
        });
    }

    public KnowledgeArticleResponse updateArticle(Long articleId, KnowledgeArticleUpdateRequest request) {
        KnowledgeArticle article = articleRepository.findById(articleId)
            .orElseThrow(() -> new ResourceNotFoundException("文章不存在: " + articleId));

        if (request.title() != null) article.setTitle(request.title());
        if (request.content() != null) article.setContent(request.content());
        if (request.summary() != null) article.setSummary(request.summary());
        if (request.level() != null) article.setLevel(request.level());
        if (request.tags() != null) article.setTags(toJsonArray(request.tags()));

        article = articleRepository.save(article);
        log.info("Knowledge article updated: {}", article.getTitle());
        return KnowledgeArticleResponse.fromEntity(article);
    }

    public void deleteArticle(Long articleId) {
        KnowledgeArticle article = articleRepository.findById(articleId)
            .orElseThrow(() -> new ResourceNotFoundException("文章不存在: " + articleId));
        articleRepository.delete(article);
        log.info("Knowledge article deleted: {}", article.getTitle());
    }

    // ==================== 学习路径 ====================

    @Cacheable(value = "learning-paths", key = "'all'")
    @Transactional(readOnly = true)
    public List<LearningPathResponse> getLearningPaths() {
        return learningPathRepository.findAllByOrderByCreatedAtAsc()
            .stream()
            .map(LearningPathResponse::fromEntity)
            .toList();
    }

    @Transactional(readOnly = true)
    public LearningPathResponse getLearningPathById(Long pathId) {
        LearningPath path = learningPathRepository.findById(pathId)
            .orElseThrow(() -> new ResourceNotFoundException("学习路径不存在: " + pathId));
        return LearningPathResponse.fromEntity(path);
    }

    // ==================== QA 记录 ====================

    public QARecordResponse createQARecord(Long userId, String question, String answer, List<String> sources) {
        QARecord record = QARecord.builder()
            .userId(userId)
            .question(question)
            .answer(answer)
            .sources(toJsonArray(sources))
            .build();

        record = qaRecordRepository.save(record);
        log.info("QA record created for user: {}", userId);
        return QARecordResponse.fromEntity(record);
    }

    @Transactional(readOnly = true)
    public PageResponse<QARecordResponse> getUserQAHistory(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<QARecord> pageResult = qaRecordRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);

        List<QARecordResponse> content = pageResult.getContent()
            .stream()
            .map(QARecordResponse::fromEntity)
            .toList();

        return PageResponse.of(content, pageResult.getNumber(), pageResult.getSize(), pageResult.getTotalElements());
    }

    public void rateQARecord(Long userId, Long recordId, Integer rating, String feedback) {
        QARecord record = qaRecordRepository.findById(recordId)
            .orElseThrow(() -> new ResourceNotFoundException("QA记录不存在: " + recordId));

        if (!record.getUserId().equals(userId)) {
            throw new UnauthorizedAccessException("无权操作此QA记录");
        }

        record.setRating(rating);
        record.setFeedback(feedback);
        qaRecordRepository.save(record);
        log.info("QA record rated: {} with rating {}", recordId, rating);
    }

    // ==================== 工具方法 ====================

    private String toJsonArray(List<String> list) {
        return JsonUtils.toJsonArray(list);
    }
}