package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.knowledge.*;
import com.myagent.novelmate.application.dto.response.PageResponse;
import com.myagent.novelmate.application.service.*;
import com.myagent.novelmate.common.exception.UnauthorizedAccessException;
import com.myagent.novelmate.domain.knowledge.KnowledgeArticle.KnowledgeType;
import com.myagent.novelmate.domain.knowledge.KnowledgeArticle.KnowledgeLevel;
import com.myagent.novelmate.infrastructure.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "知识中心", description = "知识中心相关接口：写作技巧库、案例研究、模板库、术语词典、AI问答")
@RestController
@RequestMapping("/api/v1/knowledge")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class KnowledgeHubController {

    private final KnowledgeService knowledgeService;
    private final TermService termService;
    private final CaseStudyService caseStudyService;
    private final TemplateService templateService;
    private final RagService ragService;

    /**
     * 验证管理员权限
     */
    private void validateAdmin(UserPrincipal principal) {
        if (!principal.isAdmin()) {
            throw new UnauthorizedAccessException("需要管理员权限");
        }
    }

    // ==================== 知识文章 API ====================

    @Operation(summary = "获取知识文章列表")
    @GetMapping("/articles")
    public ResponseEntity<PageResponse<KnowledgeArticleResponse>> getArticles(
            @RequestParam(required = false) KnowledgeType type,
            @RequestParam(required = false) KnowledgeLevel level,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        PageResponse<KnowledgeArticleResponse> response = knowledgeService.getArticles(type, level, page, size);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "获取知识文章详情")
    @GetMapping("/articles/{articleId}")
    public ResponseEntity<KnowledgeArticleResponse> getArticle(@PathVariable Long articleId) {
        KnowledgeArticleResponse response = knowledgeService.getArticleById(articleId);
        // 异步增加浏览量（不影响响应速度）
        knowledgeService.incrementViewCount(articleId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "创建知识文章", description = "需要管理员权限")
    @PostMapping("/articles")
    public ResponseEntity<KnowledgeArticleResponse> createArticle(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody KnowledgeArticleCreateRequest request) {
        validateAdmin(principal);
        KnowledgeArticleResponse response = knowledgeService.createArticle(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "更新知识文章", description = "需要管理员权限")
    @PutMapping("/articles/{articleId}")
    public ResponseEntity<KnowledgeArticleResponse> updateArticle(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long articleId,
            @Valid @RequestBody KnowledgeArticleUpdateRequest request) {
        validateAdmin(principal);
        KnowledgeArticleResponse response = knowledgeService.updateArticle(articleId, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "删除知识文章", description = "需要管理员权限")
    @DeleteMapping("/articles/{articleId}")
    public ResponseEntity<Void> deleteArticle(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long articleId) {
        validateAdmin(principal);
        knowledgeService.deleteArticle(articleId);
        return ResponseEntity.noContent().build();
    }

    // ==================== 术语词典 API ====================

    @Operation(summary = "获取术语列表")
    @GetMapping("/terms")
    public ResponseEntity<List<TermDefinitionResponse>> getTerms(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category) {
        List<TermDefinitionResponse> terms;
        if (q != null && !q.isEmpty()) {
            terms = termService.searchTerms(q);
        } else if (category != null && !category.isEmpty()) {
            terms = termService.getTermsByCategory(category);
        } else {
            terms = termService.getAllTerms();
        }
        return ResponseEntity.ok(terms);
    }

    @Operation(summary = "获取术语分类列表")
    @GetMapping("/terms/categories")
    public ResponseEntity<List<String>> getTermCategories() {
        return ResponseEntity.ok(termService.getAllCategories());
    }

    @Operation(summary = "获取单个术语")
    @GetMapping("/terms/{term}")
    public ResponseEntity<TermDefinitionResponse> getTerm(@PathVariable String term) {
        TermDefinitionResponse response = termService.getTerm(term);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "创建术语", description = "需要管理员权限")
    @PostMapping("/terms")
    public ResponseEntity<TermDefinitionResponse> createTerm(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody TermCreateRequest request) {
        validateAdmin(principal);
        TermDefinitionResponse response = termService.createTerm(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ==================== 案例研究 API ====================

    @Operation(summary = "获取案例研究列表")
    @GetMapping("/case-studies")
    public ResponseEntity<PageResponse<CaseStudyResponse>> getCaseStudies(
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String analysisType,
            @RequestParam(required = false) String difficulty,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        PageResponse<CaseStudyResponse> response = caseStudyService.getCaseStudies(genre, analysisType, difficulty, page, size);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "获取案例研究详情")
    @GetMapping("/case-studies/{caseId}")
    public ResponseEntity<CaseStudyResponse> getCaseStudy(@PathVariable Long caseId) {
        CaseStudyResponse response = caseStudyService.getCaseStudyById(caseId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "创建案例研究", description = "需要管理员权限")
    @PostMapping("/case-studies")
    public ResponseEntity<CaseStudyResponse> createCaseStudy(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CaseStudyCreateRequest request) {
        validateAdmin(principal);
        CaseStudyResponse response = caseStudyService.createCaseStudy(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "添加案例评论")
    @PostMapping("/case-studies/{caseId}/comments")
    public ResponseEntity<CaseStudyCommentResponse> addCaseStudyComment(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long caseId,
            @Valid @RequestBody CaseStudyCommentCreateRequest request) {
        CaseStudyCommentResponse response = caseStudyService.addComment(
            caseId, principal.getId(), request.content(), request.rating());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "获取案例评论列表")
    @GetMapping("/case-studies/{caseId}/comments")
    public ResponseEntity<List<CaseStudyCommentResponse>> getCaseStudyComments(@PathVariable Long caseId) {
        List<CaseStudyCommentResponse> response = caseStudyService.getComments(caseId);
        return ResponseEntity.ok(response);
    }

    // ==================== 模板库 API ====================

    @Operation(summary = "获取写作模板列表")
    @GetMapping("/templates")
    public ResponseEntity<PageResponse<WritingTemplateResponse>> getTemplates(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String difficulty,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        PageResponse<WritingTemplateResponse> response = templateService.getTemplates(category, genre, difficulty, page, size);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "获取写作模板详情")
    @GetMapping("/templates/{templateId}")
    public ResponseEntity<WritingTemplateResponse> getTemplate(@PathVariable Long templateId) {
        WritingTemplateResponse response = templateService.getTemplateById(templateId);
        // 异步增加使用热度
        templateService.incrementPopularity(templateId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "创建写作模板", description = "需要管理员权限")
    @PostMapping("/templates")
    public ResponseEntity<WritingTemplateResponse> createTemplate(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody WritingTemplateCreateRequest request) {
        validateAdmin(principal);
        WritingTemplateResponse response = templateService.createTemplate(principal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "搜索写作模板")
    @GetMapping("/templates/search")
    public ResponseEntity<List<WritingTemplateResponse>> searchTemplates(
            @RequestParam String keywords) {
        List<WritingTemplateResponse> response = templateService.searchTemplates(keywords);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "收藏写作模板")
    @PostMapping("/templates/{templateId}/collect")
    public ResponseEntity<UserTemplateCollectionResponse> collectTemplate(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long templateId,
            @RequestBody(required = false) TemplateCollectRequest request) {
        String notes = request != null ? request.notes() : null;
        UserTemplateCollectionResponse response = templateService.addToCollection(principal.getId(), templateId, notes);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "取消收藏写作模板")
    @DeleteMapping("/templates/{templateId}/collect")
    public ResponseEntity<Void> uncollectTemplate(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long templateId) {
        templateService.removeFromCollection(principal.getId(), templateId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "获取用户收藏的模板")
    @GetMapping("/templates/collections")
    public ResponseEntity<List<UserTemplateCollectionResponse>> getUserCollections(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<UserTemplateCollectionResponse> response = templateService.getUserCollections(principal.getId());
        return ResponseEntity.ok(response);
    }

    // ==================== 学习路径 API ====================

    @Operation(summary = "获取学习路径列表")
    @GetMapping("/learning-paths")
    public ResponseEntity<List<LearningPathResponse>> getLearningPaths() {
        List<LearningPathResponse> response = knowledgeService.getLearningPaths();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "获取学习路径详情")
    @GetMapping("/learning-paths/{pathId}")
    public ResponseEntity<LearningPathResponse> getLearningPath(@PathVariable Long pathId) {
        LearningPathResponse response = knowledgeService.getLearningPathById(pathId);
        return ResponseEntity.ok(response);
    }

    // ==================== AI 问答 API ====================

    @Operation(summary = "AI问答")
    @PostMapping("/qa")
    public ResponseEntity<QAResponse> askQuestion(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody QARequest request) {
        QAResponse response = ragService.answerQuestion(request.question(), request.context());

        // 保存QA记录
        knowledgeService.createQARecord(
            principal.getId(),
            request.question(),
            response.answer(),
            response.sources().stream()
                .map(s -> s.get("title") != null ? s.get("title").toString() : "")
                .filter(s -> !s.isEmpty())
                .toList()
        );

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "获取QA历史记录")
    @GetMapping("/qa/history")
    public ResponseEntity<PageResponse<QARecordResponse>> getQAHistory(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        PageResponse<QARecordResponse> response = knowledgeService.getUserQAHistory(principal.getId(), page, size);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "为QA记录评分")
    @PostMapping("/qa/{recordId}/rate")
    public ResponseEntity<Void> rateQARecord(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long recordId,
            @Valid @RequestBody QARatingRequest request) {
        knowledgeService.rateQARecord(principal.getId(), recordId, request.rating(), request.feedback());
        return ResponseEntity.ok().build();
    }
}