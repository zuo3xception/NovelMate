package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.system.CharacterAttributePanelResponse;
import com.myagent.novelmate.application.service.SystemValidationService;
import com.myagent.novelmate.infrastructure.security.UserPrincipal;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 角色属性面板控制器
 * 提供角色完整属性面板的独立API端点 (FR-106)
 */
@RestController
@RequestMapping("/api/v1/characters")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class CharacterAttributePanelController {

    private final SystemValidationService validationService;

    /**
     * 获取角色完整属性面板
     * GET /api/characters/{characterId}/attribute-panel
     *
     * 包含角色的所有属性信息：
     * - 基础信息（姓名、年龄、性别、身份等）
     * - 数值属性（力量、敏捷、智力等）
     * - 修炼境界（当前境界、进度、突破条件等）
     * - 法宝装备（持有法宝、使用要求等）
     * - 能力列表（从境界获取的能力）
     * - 综合战力评估
     */
    @GetMapping("/{characterId}/attribute-panel")
    public ResponseEntity<CharacterAttributePanelResponse> getAttributePanel(
            @PathVariable Long characterId,
            @AuthenticationPrincipal UserPrincipal principal) {

        CharacterAttributePanelResponse response = validationService.getCharacterAttributePanel(
                principal.getId(), characterId);

        return ResponseEntity.ok(response);
    }
}