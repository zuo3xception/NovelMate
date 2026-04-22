package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.analysis.*;
import com.myagent.novelmate.domain.analysis.FileFormat;
import com.myagent.novelmate.domain.analysis.ImportStatus;
import com.myagent.novelmate.domain.analysis.ImportedNovel;
import com.myagent.novelmate.application.service.ImportService;
import com.myagent.novelmate.application.service.TextAnalysisService;
import com.myagent.novelmate.application.service.PlotAnalysisService;
import com.myagent.novelmate.application.service.StyleAnalysisService;
import com.myagent.novelmate.application.service.SimilarityService;
import com.myagent.novelmate.infrastructure.repository.ImportedNovelRepository;
import com.myagent.novelmate.infrastructure.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 内容分析 API Controller
 */
@Tag(name = "内容分析", description = "小说导入和分析相关接口")
@RestController
@RequestMapping("/api/v1/analysis")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class ContentAnalysisController {

    private final ImportService importService;
    private final TextAnalysisService textAnalysisService;
    private final PlotAnalysisService plotAnalysisService;
    private final StyleAnalysisService styleAnalysisService;
    private final SimilarityService similarityService;
    private final ImportedNovelRepository importedNovelRepository;

    // ==================== 小说导入 ====================

    @Operation(summary = "导入小说文件")
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportNovelResponse> importNovel(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam("novel_title") String novelTitle,
            @RequestParam("file_format") FileFormat fileFormat,
            @RequestParam("file") MultipartFile file) throws IOException {

        ImportNovelRequest request = new ImportNovelRequest(novelTitle, fileFormat);
        ImportedNovel result = importService.importNovel(principal.getId(), file, request);
        return ResponseEntity.ok(ImportNovelResponse.fromEntity(result));
    }

    @Operation(summary = "获取导入进度")
    @GetMapping("/import/{importId}/progress")
    public ResponseEntity<ImportProgressResponse> getImportProgress(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long importId) {

        ImportedNovel imported = importedNovelRepository.findById(importId)
            .orElseThrow(() -> new IllegalArgumentException("Import record not found"));

        // 验证所有权
        if (!imported.getUserId().equals(principal.getId())) {
            return ResponseEntity.status(403).build();
        }

        int progress = switch (imported.getStatus()) {
            case PENDING -> 0;
            case PROCESSING -> 50;
            case COMPLETED -> 100;
            case FAILED -> 0;
        };

        return ResponseEntity.ok(ImportProgressResponse.fromEntity(
            imported,
            progress,
            imported.getStatus() == ImportStatus.PROCESSING ? "正在解析文件..." : null
        ));
    }

    @Operation(summary = "获取导入记录列表")
    @GetMapping("/imports")
    public ResponseEntity<List<ImportNovelResponse>> listImports(
            @AuthenticationPrincipal UserPrincipal principal) {

        List<ImportedNovel> imports = importService.listImports(principal.getId());
        List<ImportNovelResponse> responses = imports.stream()
            .map(ImportNovelResponse::fromEntity)
            .toList();
        return ResponseEntity.ok(responses);
    }

    @Operation(summary = "删除导入记录")
    @DeleteMapping("/import/{importId}")
    public ResponseEntity<Void> deleteImport(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long importId) {

        ImportedNovel imported = importedNovelRepository.findById(importId)
            .orElseThrow(() -> new IllegalArgumentException("Import record not found"));

        if (!imported.getUserId().equals(principal.getId())) {
            return ResponseEntity.status(403).build();
        }

        importService.deleteImport(importId);
        return ResponseEntity.noContent().build();
    }

    // ==================== 结构分析 ====================

    @Operation(summary = "获取结构分析")
    @GetMapping("/{importId}/structure")
    public ResponseEntity<StructureAnalysis> getStructureAnalysis(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long importId) {

        ImportedNovel imported = importedNovelRepository.findById(importId)
            .orElseThrow(() -> new IllegalArgumentException("Import record not found"));

        if (!imported.getUserId().equals(principal.getId())) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(textAnalysisService.analyzeStructure(importId));
    }

    // ==================== 角色分析 ====================

    @Operation(summary = "获取角色分析")
    @GetMapping("/{importId}/characters")
    public ResponseEntity<CharacterAnalysis> getCharacterAnalysis(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long importId) {

        ImportedNovel imported = importedNovelRepository.findById(importId)
            .orElseThrow(() -> new IllegalArgumentException("Import record not found"));

        if (!imported.getUserId().equals(principal.getId())) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(textAnalysisService.analyzeCharacters(importId));
    }

    // ==================== 情感分析 ====================

    @Operation(summary = "获取情感曲线分析")
    @GetMapping("/{importId}/emotions")
    public ResponseEntity<EmotionAnalysis> getEmotionAnalysis(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long importId) {

        ImportedNovel imported = importedNovelRepository.findById(importId)
            .orElseThrow(() -> new IllegalArgumentException("Import record not found"));

        if (!imported.getUserId().equals(principal.getId())) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(textAnalysisService.analyzeEmotions(importId));
    }

    // ==================== 一致性检查 ====================

    @Operation(summary = "获取一致性检查结果")
    @GetMapping("/{importId}/consistency")
    public ResponseEntity<ConsistencyAnalysis> getConsistencyCheck(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long importId) {

        ImportedNovel imported = importedNovelRepository.findById(importId)
            .orElseThrow(() -> new IllegalArgumentException("Import record not found"));

        if (!imported.getUserId().equals(principal.getId())) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(textAnalysisService.checkConsistency(importId));
    }

    // ==================== 情节分析 (补充功能) ====================

    @Operation(summary = "获取情节分析")
    @GetMapping("/{importId}/plot")
    public ResponseEntity<PlotAnalysisResult> getPlotAnalysis(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long importId) {

        ImportedNovel imported = importedNovelRepository.findById(importId)
            .orElseThrow(() -> new IllegalArgumentException("Import record not found"));

        if (!imported.getUserId().equals(principal.getId())) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(plotAnalysisService.analyzePlot(importId));
    }

    // ==================== 风格分析 (补充功能) ====================

    @Operation(summary = "获取风格分析")
    @GetMapping("/{importId}/style")
    public ResponseEntity<StyleAnalysisResult> getStyleAnalysis(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long importId) {

        ImportedNovel imported = importedNovelRepository.findById(importId)
            .orElseThrow(() -> new IllegalArgumentException("Import record not found"));

        if (!imported.getUserId().equals(principal.getId())) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(styleAnalysisService.analyzeStyle(importId));
    }

    // ==================== 相似度对比 (补充功能) ====================

    @Operation(summary = "对比两部作品相似度")
    @PostMapping("/compare")
    public ResponseEntity<SimilarityComparison> compareWorks(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam("target_import_id") Long targetImportId,
            @RequestParam("reference_import_id") Long referenceImportId) {

        ImportedNovel target = importedNovelRepository.findById(targetImportId)
            .orElseThrow(() -> new IllegalArgumentException("Target import not found"));
        ImportedNovel reference = importedNovelRepository.findById(referenceImportId)
            .orElseThrow(() -> new IllegalArgumentException("Reference import not found"));

        if (!target.getUserId().equals(principal.getId()) ||
            !reference.getUserId().equals(principal.getId())) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(similarityService.compareWorks(targetImportId, referenceImportId));
    }

    @Operation(summary = "批量对比作品相似度")
    @PostMapping("/compare/batch")
    public ResponseEntity<BatchSimilarityResult> batchCompare(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam("target_import_id") Long targetImportId,
            @RequestParam("reference_import_ids") List<Long> referenceImportIds) {

        ImportedNovel target = importedNovelRepository.findById(targetImportId)
            .orElseThrow(() -> new IllegalArgumentException("Target import not found"));

        if (!target.getUserId().equals(principal.getId())) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(similarityService.batchCompare(targetImportId, referenceImportIds));
    }
}