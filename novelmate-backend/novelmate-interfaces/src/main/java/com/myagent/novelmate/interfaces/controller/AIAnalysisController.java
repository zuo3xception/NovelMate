package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.analysis.*;
import com.myagent.novelmate.application.service.AIAnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "AI分析", description = "AI分析相关接口")
@RestController
@RequestMapping("/api/v1/novels/{novelId}/ai-analysis")
@RequiredArgsConstructor
public class AIAnalysisController {

    private final AIAnalysisService aiAnalysisService;

    // ==================== P0: 伏笔检测 ====================

    @Operation(summary = "AI检测未揭示伏笔")
    @PostMapping("/detect-foreshadowing")
    public ResponseEntity<List<ForeshadowingAlertResponse>> detectForeshadowing(
            @PathVariable Long novelId,
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody DetectForeshadowingRequest request) {
        List<ForeshadowingAlertResponse> alerts = aiAnalysisService.detectUnrevealedForeshadowings(novelId, userId, request);
        return ResponseEntity.ok(alerts);
    }

    // ==================== P0: 信息边界校验 ====================

    @Operation(summary = "AI校验角色行为信息边界")
    @PostMapping("/validate-behavior")
    public ResponseEntity<List<InfoBoundaryViolationResponse>> validateBehavior(
            @PathVariable Long novelId,
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody ValidateBehaviorRequest request) {
        List<InfoBoundaryViolationResponse> violations = aiAnalysisService.validateCharacterBehavior(novelId, userId, request);
        return ResponseEntity.ok(violations);
    }

    // ==================== P1: AI 提取角色信息 ====================

    @Operation(summary = "AI从章节提取角色信息")
    @PostMapping("/characters/extract")
    public ResponseEntity<List<ExtractedCharacterResponse>> extractCharacters(
            @PathVariable Long novelId,
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam Long chapterId) {
        List<ExtractedCharacterResponse> characters = aiAnalysisService.extractCharactersFromChapter(novelId, userId, chapterId);
        return ResponseEntity.ok(characters);
    }

    // ==================== P1: 大纲建议与优化 ====================

    @Operation(summary = "AI生成大纲建议")
    @PostMapping("/outline/suggest")
    public ResponseEntity<OutlineSuggestionResponse> suggestOutline(
            @PathVariable Long novelId,
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody OutlineSuggestionRequest request) {
        OutlineSuggestionResponse suggestion = aiAnalysisService.generateOutlineSuggestion(novelId, userId, request);
        return ResponseEntity.ok(suggestion);
    }

    @Operation(summary = "AI大纲节点建议")
    @PostMapping("/outline/node-suggest")
    public ResponseEntity<OutlineNodeSuggestionResponse> suggestOutlineNode(
            @PathVariable Long novelId,
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody OutlineNodeSuggestionRequest request) {
        OutlineNodeSuggestionResponse suggestion = aiAnalysisService.suggestOutlineNode(novelId, userId, request);
        return ResponseEntity.ok(suggestion);
    }

    // ==================== P1: 战斗场景与突破场景 ====================

    @Operation(summary = "AI生成战斗场景")
    @PostMapping("/battle-scene")
    public ResponseEntity<BattleSceneResponse> generateBattleScene(
            @PathVariable Long novelId,
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody BattleSceneRequest request) {
        BattleSceneResponse response = aiAnalysisService.generateBattleScene(novelId, userId, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "AI生成突破场景")
    @PostMapping("/breakthrough-scene")
    public ResponseEntity<BreakthroughSceneResponse> generateBreakthroughScene(
            @PathVariable Long novelId,
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody BreakthroughSceneRequest request) {
        BreakthroughSceneResponse response = aiAnalysisService.generateBreakthroughScene(novelId, userId, request);
        return ResponseEntity.ok(response);
    }

    // ==================== P1: 冲突检测、揭示建议、利益分析 ====================

    @Operation(summary = "AI检测章节潜在冲突点")
    @PostMapping("/detect-conflict")
    public ResponseEntity<ConflictDetectionResponse> detectConflict(
            @PathVariable Long novelId,
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam Long chapterId) {
        ConflictDetectionResponse response = aiAnalysisService.detectPotentialConflicts(novelId, userId, chapterId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "AI建议伏笔揭示方式")
    @PostMapping("/foreshadowings/{foreshadowingId}/reveal-suggestion")
    public ResponseEntity<ForeshadowingRevealSuggestionResponse> suggestReveal(
            @PathVariable Long novelId,
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long foreshadowingId) {
        ForeshadowingRevealSuggestionResponse response = aiAnalysisService.suggestForeshadowingReveal(novelId, userId, foreshadowingId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "AI分析角色利益诉求")
    @PostMapping("/analyze-interest")
    public ResponseEntity<List<InterestAnalysisResponse>> analyzeInterest(
            @PathVariable Long novelId,
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam Long chapterId) {
        List<InterestAnalysisResponse> response = aiAnalysisService.analyzeCharacterInterestAlignment(novelId, userId, chapterId);
        return ResponseEntity.ok(response);
    }
}