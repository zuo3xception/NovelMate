package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.system.*;
import com.myagent.novelmate.application.service.SystemValidationService;
import com.myagent.novelmate.infrastructure.security.UserPrincipal;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 系统校验控制器
 * 实现功能需求 FR-102 到 FR-106 的API接口
 */
@RestController
@RequestMapping("/api/v1/novels/{novelId}/system")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class SystemValidationController {

    private final SystemValidationService validationService;

    // ==================== FR-102: 章节内容校验 ====================

    /**
     * 校验章节内容是否与系统设定一致
     * POST /api/novels/{novelId}/system/validate/chapter/{chapterId}
     */
    @PostMapping("/validate/chapter/{chapterId}")
    public ResponseEntity<SystemValidationResponse> validateChapterContent(
            @PathVariable Long novelId,
            @PathVariable Long chapterId,
            @RequestBody(required = false) SystemValidationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        SystemValidationRequest validationRequest = request != null ? request :
                new SystemValidationRequest(null, null, "CHAPTER_CONTENT", null, null);

        SystemValidationResponse response = validationService.validateChapterContent(
                principal.getId(), novelId, chapterId, validationRequest);

        return ResponseEntity.ok(response);
    }

    // ==================== FR-103: 战斗场景校验 ====================

    /**
     * 校验战斗场景是否符合设定
     * POST /api/novels/{novelId}/system/validate/combat
     */
    @PostMapping("/validate/combat")
    public ResponseEntity<SystemValidationResponse> validateCombat(
            @PathVariable Long novelId,
            @Valid @RequestBody SystemValidationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        SystemValidationResponse response = validationService.validateCombat(
                principal.getId(), novelId, request);

        return ResponseEntity.ok(response);
    }

    // ==================== FR-104: 修炼突破校验 ====================

    /**
     * 校验修炼突破是否符合设定条件
     * POST /api/novels/{novelId}/system/validate/cultivation
     */
    @PostMapping("/validate/cultivation")
    public ResponseEntity<SystemValidationResponse> validateCultivationBreakthrough(
            @PathVariable Long novelId,
            @Valid @RequestBody SystemValidationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        SystemValidationResponse response = validationService.validateCultivationBreakthrough(
                principal.getId(), novelId, request);

        return ResponseEntity.ok(response);
    }

    // ==================== FR-105: AI生成系统设定注入 ====================

    /**
     * 获取系统设定注入提示
     * 用于AI生成时确保内容与设定一致
     * GET /api/novels/{novelId}/system/settings-prompt
     */
    @GetMapping("/settings-prompt")
    public ResponseEntity<String> getSystemSettingsPrompt(
            @PathVariable Long novelId,
            @RequestParam(required = false) Long chapterId,
            @AuthenticationPrincipal UserPrincipal principal) {

        String prompt = validationService.generateSystemSettingsPrompt(
                novelId, chapterId != null ? chapterId : -1L);

        return ResponseEntity.ok(prompt);
    }

    /**
     * 获取系统设定注入提示（指定章节）
     * GET /api/novels/{novelId}/system/settings-prompt/chapter/{chapterId}
     */
    @GetMapping("/settings-prompt/chapter/{chapterId}")
    public ResponseEntity<String> getSystemSettingsPromptForChapter(
            @PathVariable Long novelId,
            @PathVariable Long chapterId,
            @AuthenticationPrincipal UserPrincipal principal) {

        String prompt = validationService.generateSystemSettingsPrompt(novelId, chapterId);

        return ResponseEntity.ok(prompt);
    }
}