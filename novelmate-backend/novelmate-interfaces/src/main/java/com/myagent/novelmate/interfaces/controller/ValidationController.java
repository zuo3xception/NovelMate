package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.validation.*;
import com.myagent.novelmate.application.service.ValidationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "校验与对比", description = "校验与对比分析相关接口 (FR-065 ~ FR-072)")
@RestController
@RequestMapping("/api/v1/novels/{novelId}/validate")
@RequiredArgsConstructor
public class ValidationController {

    private final ValidationService validationService;

    // ==================== FR-065: 章节大纲校验 ====================

    @Operation(summary = "校验章节是否匹配大纲", description = "检查章节内容是否符合对应大纲的情节发展方向")
    @PostMapping("/chapter/{chapterId}/outline")
    public ResponseEntity<ValidationResultResponse> validateChapterOutline(
            @Parameter(description = "小说ID") @PathVariable Long novelId,
            @Parameter(description = "章节ID") @PathVariable Long chapterId) {
        ValidationResultResponse response = validationService.validateChapterOutline(novelId, chapterId);
        return ResponseEntity.ok(response);
    }

    // ==================== FR-066: 章节角色一致性校验 ====================

    @Operation(summary = "校验章节角色一致性", description = "检查章节中角色名称、性格、关系、能力等是否与设定一致")
    @PostMapping("/chapter/{chapterId}/character")
    public ResponseEntity<ValidationResultResponse> validateChapterCharacter(
            @Parameter(description = "小说ID") @PathVariable Long novelId,
            @Parameter(description = "章节ID") @PathVariable Long chapterId) {
        ValidationResultResponse response = validationService.validateChapterCharacterConsistency(novelId, chapterId);
        return ResponseEntity.ok(response);
    }

    // ==================== FR-067: 全书一致性校验 ====================

    @Operation(summary = "校验全书角色一致性", description = "检查全书范围内角色性格、发展、关系变化的合理性")
    @PostMapping("/novel/character")
    public ResponseEntity<ValidationResultResponse> validateNovelCharacter(
            @Parameter(description = "小说ID") @PathVariable Long novelId) {
        ValidationResultResponse response = validationService.validateNovelConsistency(novelId, "character");
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "校验全书情节一致性", description = "检查全书主线情节连贯性、伏笔揭示、转折合理性")
    @PostMapping("/novel/plot")
    public ResponseEntity<ValidationResultResponse> validateNovelPlot(
            @Parameter(description = "小说ID") @PathVariable Long novelId) {
        ValidationResultResponse response = validationService.validateNovelConsistency(novelId, "plot");
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "校验全书世界观一致性", description = "检查全书世界观设定统一性、规则遵守情况")
    @PostMapping("/novel/world")
    public ResponseEntity<ValidationResultResponse> validateNovelWorld(
            @Parameter(description = "小说ID") @PathVariable Long novelId) {
        ValidationResultResponse response = validationService.validateNovelConsistency(novelId, "world");
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "校验全书时间线一致性", description = "检查全书时间推进、角色年龄变化、事件顺序的合理性")
    @PostMapping("/novel/timeline")
    public ResponseEntity<ValidationResultResponse> validateNovelTimeline(
            @Parameter(description = "小说ID") @PathVariable Long novelId) {
        ValidationResultResponse response = validationService.validateNovelConsistency(novelId, "timeline");
        return ResponseEntity.ok(response);
    }

    // ==================== FR-068: 章节综合校验 ====================

    @Operation(summary = "章节综合校验", description = "对单个章节进行大纲匹配、角色一致性、世界观、时间线、情节连贯性等多维度校验")
    @PostMapping("/chapter/{chapterId}")
    public ResponseEntity<ChapterValidationResponse> validateChapter(
            @Parameter(description = "小说ID") @PathVariable Long novelId,
            @Parameter(description = "章节ID") @PathVariable Long chapterId,
            @Valid @RequestBody ChapterValidationRequest request) {
        // 确保请求中的chapterId与路径参数一致
        ChapterValidationRequest correctedRequest = new ChapterValidationRequest(
                chapterId,
                request.validationTypes(),
                request.checkOutline(),
                request.checkCharacter(),
                request.checkWorld(),
                request.checkTimeline(),
                request.checkPlot(),
                request.customPrompt()
        );
        ChapterValidationResponse response = validationService.validateChapter(novelId, correctedRequest);
        return ResponseEntity.ok(response);
    }

    // ==================== FR-069: 与知识库案例对比 ====================

    @Operation(summary = "与知识库案例对比", description = "将小说与知识库中的经典案例进行多维度对比分析")
    @PostMapping("/compare/cases")
    public ResponseEntity<ComparisonResponse> compareWithKnowledgeCases(
            @Parameter(description = "小说ID") @PathVariable Long novelId,
            @Valid @RequestBody ComparisonRequest request) {
        ComparisonResponse response = validationService.compareWithKnowledgeCases(novelId, request);
        return ResponseEntity.ok(response);
    }

    // ==================== FR-070: 与热门作品对比 ====================

    @Operation(summary = "与热门作品对比", description = "将小说与当前热门作品进行多维度对比分析")
    @PostMapping("/compare/trending")
    public ResponseEntity<ComparisonResponse> compareWithTrendingWorks(
            @Parameter(description = "小说ID") @PathVariable Long novelId,
            @Valid @RequestBody ComparisonRequest request) {
        ComparisonResponse response = validationService.compareWithTrendingWorks(novelId, request);
        return ResponseEntity.ok(response);
    }
}