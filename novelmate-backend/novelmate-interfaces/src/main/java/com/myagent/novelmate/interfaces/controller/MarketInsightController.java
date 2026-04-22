package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.market.*;
import com.myagent.novelmate.application.service.MarketService;
import com.myagent.novelmate.application.service.TropeAnalysisService;
import com.myagent.novelmate.application.service.ReaderAnalysisService;
import com.myagent.novelmate.application.service.WorkComparisonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 市场洞察 API Controller
 */
@Tag(name = "市场洞察", description = "题材趋势、热门作品、关键词云等市场分析接口")
@RestController
@RequestMapping("/api/v1/market")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class MarketInsightController {

    private final MarketService marketService;
    private final TropeAnalysisService tropeAnalysisService;
    private final ReaderAnalysisService readerAnalysisService;
    private final WorkComparisonService workComparisonService;

    // ==================== 基础市场洞察 ====================

    @Operation(summary = "获取市场趋势")
    @GetMapping("/trends")
    public ResponseEntity<List<MarketTrendResponse>> getMarketTrends(
            @RequestParam(value = "genre", required = false) String genre,
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        return ResponseEntity.ok(marketService.getTrends(genre, limit));
    }

    @Operation(summary = "获取热门作品")
    @GetMapping("/hot-works")
    public ResponseEntity<List<HotWorkResponse>> getHotWorks(
            @RequestParam(value = "genre", required = false) String genre,
            @RequestParam(value = "limit", defaultValue = "20") int limit) {
        return ResponseEntity.ok(marketService.getHotWorks(genre, limit));
    }

    @Operation(summary = "获取关键词云")
    @GetMapping("/keywords")
    public ResponseEntity<KeywordCloudResponse> getKeywordCloud(
            @RequestParam(value = "genre", required = false) String genre) {
        return ResponseEntity.ok(marketService.getKeywordCloud(genre));
    }

    @Operation(summary = "获取市场概览")
    @GetMapping("/summary")
    public ResponseEntity<MarketTrendSummary> getMarketSummary() {
        return ResponseEntity.ok(marketService.getMarketSummary());
    }

    @Operation(summary = "填充模拟数据（仅开发环境）")
    @PostMapping("/seed-data")
    public ResponseEntity<Map<String, String>> seedMockData() {
        marketService.seedMockData();
        tropeAnalysisService.seedMockData();
        readerAnalysisService.seedMockData();
        return ResponseEntity.ok(Map.of("message", "All mock data seeded successfully"));
    }

    // ==================== 热门套路 ====================

    @Operation(summary = "获取热门套路")
    @GetMapping("/tropes")
    public ResponseEntity<List<StoryTropeResponse>> getPopularTropes(
            @RequestParam(value = "genre", required = false) String genre,
            @RequestParam(value = "limit", defaultValue = "20") int limit) {
        return ResponseEntity.ok(tropeAnalysisService.getPopularTropes(genre, limit));
    }

    @Operation(summary = "分析内容套路")
    @PostMapping("/tropes/analyze")
    public ResponseEntity<TropeAnalysisResult> analyzeTropes(
            @Valid @RequestBody TropeAnalysisRequest request) {
        return ResponseEntity.ok(tropeAnalysisService.analyzeContentTropes(request.content(), request.genre()));
    }

    // ==================== 读者画像 ====================

    @Operation(summary = "获取读者画像")
    @GetMapping("/readers")
    public ResponseEntity<List<ReaderProfileResponse>> getReaderProfiles(
            @RequestParam(value = "genre", required = false) String genre,
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        return ResponseEntity.ok(readerAnalysisService.getReaderProfiles(genre, limit));
    }

    @Operation(summary = "获取读者洞察")
    @GetMapping("/readers/insights")
    public ResponseEntity<ReaderInsightResponse> getReaderInsights(
            @RequestParam("genre") String genre) {
        return ResponseEntity.ok(readerAnalysisService.getReaderInsights(genre));
    }

    // ==================== 作品对比 ====================

    @Operation(summary = "对比两部作品")
    @PostMapping("/works/compare")
    public ResponseEntity<WorkComparisonResult> compareWorks(
            @RequestParam("work_id_1") Long workId1,
            @RequestParam("work_id_2") Long workId2) {
        return ResponseEntity.ok(workComparisonService.compareWorks(workId1, workId2));
    }

    @Operation(summary = "获取相似作品")
    @GetMapping("/works/{workId}/similar")
    public ResponseEntity<List<Map<String, Object>>> getSimilarWorks(
            @PathVariable Long workId,
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        return ResponseEntity.ok(workComparisonService.getSimilarWorks(workId, limit));
    }
}