package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.response.DailyWordCount;
import com.myagent.novelmate.application.dto.response.WritingStatsResponse;
import com.myagent.novelmate.application.service.WritingStatsService;
import com.myagent.novelmate.infrastructure.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 写作统计控制器
 */
@Tag(name = "写作统计", description = "用户写作统计和日历热力图相关接口")
@RestController
@RequestMapping("/api/v1/user/writing-stats")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class WritingStatsController {

    private final WritingStatsService writingStatsService;

    @Operation(summary = "获取写作统计概览",
               description = "获取用户的总字数、小说数量、日均字数、写作天数等统计信息")
    @GetMapping
    public ResponseEntity<WritingStatsResponse> getWritingStats(
            @AuthenticationPrincipal UserPrincipal principal) {
        WritingStatsResponse stats = writingStatsService.getWritingStats(principal.getId());
        return ResponseEntity.ok(stats);
    }

    @Operation(summary = "获取日历热力图数据",
               description = "获取用户每日写作字数，用于生成日历热力图")
    @GetMapping("/heatmap")
    public ResponseEntity<List<DailyWordCount>> getHeatmapData(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "开始日期，默认为一年前")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "结束日期，默认为今天")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        // 默认查询过去一年的数据
        if (startDate == null) {
            startDate = LocalDate.now().minusYears(1);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }

        List<DailyWordCount> heatmapData = writingStatsService.getHeatmapDataForRange(
                principal.getId(), startDate, endDate);
        return ResponseEntity.ok(heatmapData);
    }
}