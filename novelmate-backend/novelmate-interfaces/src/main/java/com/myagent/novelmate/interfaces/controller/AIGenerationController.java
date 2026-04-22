package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.ai.*;
import com.myagent.novelmate.application.service.AIGenerationService;
import com.myagent.novelmate.infrastructure.security.UserPrincipal;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class AIGenerationController {

    private final AIGenerationService aiService;

    // ==================== AI 续写 ====================

    @PostMapping("/novels/{novelId}/chapters/{chapterId}/continue")
    public ResponseEntity<GenerationResponse> continueWriting(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long novelId,
            @PathVariable Long chapterId,
            @Valid @RequestBody ContinueWritingRequest request) {

        GenerationResponse response = aiService.continueWriting(novelId, chapterId, request, principal.getId())
                .join();  // 同步等待结果
        return ResponseEntity.ok(response);
    }

    // ==================== AI 扩写 ====================

    @PostMapping("/chapters/{chapterId}/expand")
    public ResponseEntity<GenerationResponse> expandParagraph(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long chapterId,
            @Valid @RequestBody ExpandRequest request) {

        GenerationResponse response = aiService.expandParagraph(chapterId, request, principal.getId())
                .join();
        return ResponseEntity.ok(response);
    }

    // ==================== 智能增强 ====================

    @PostMapping("/chapters/{chapterId}/enhance")
    public ResponseEntity<GenerationResponse> enhanceGeneration(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long chapterId,
            @Valid @RequestBody EnhancementRequest request) {

        GenerationResponse response = aiService.enhanceGeneration(chapterId, request, principal.getId())
                .join();
        return ResponseEntity.ok(response);
    }

    // ==================== 仿写 ====================

    @PostMapping("/chapters/{chapterId}/imitate")
    public ResponseEntity<GenerationResponse> imitateStyle(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long chapterId,
            @Valid @RequestBody ImitateRequest request) {

        GenerationResponse response = aiService.imitateStyle(chapterId, request, principal.getId())
                .join();
        return ResponseEntity.ok(response);
    }

    // ==================== 多版本生成 ====================

    @PostMapping("/chapters/{chapterId}/variations")
    public ResponseEntity<List<GenerationResponse>> generateVariations(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long chapterId,
            @Valid @RequestBody VariationsRequest request) {

        List<GenerationResponse> response = aiService.generateVariations(chapterId, request, principal.getId())
                .join();
        return ResponseEntity.ok(response);
    }

    // ==================== 角色对话 ====================

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chatWithCharacter(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ChatRequest request) {

        ChatResponse response = aiService.chatWithCharacter(request.novelId(), request.characterId(),
                        request, principal.getId())
                .join();
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/novels/{novelId}/chat-history")
    public ResponseEntity<Void> clearChatHistory(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long novelId,
            @RequestParam(required = false) Long characterId) {

        // 清空对话历史
        if (characterId != null) {
            aiService.deleteReferenceWork(characterId); // TODO: 添加清空对话历史方法
        }
        return ResponseEntity.noContent().build();
    }

    // ==================== 质量评估 ====================

    @PostMapping("/chapters/{chapterId}/evaluate")
    public ResponseEntity<QualityEvaluationResponse> evaluateQuality(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long chapterId) {
        return ResponseEntity.ok(aiService.evaluateQuality(chapterId, principal.getId()));
    }

    // ==================== 参考作品管理 ====================

    @GetMapping("/reference-works")
    public ResponseEntity<List<ReferenceWorkResponse>> listReferenceWorks(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(aiService.listReferenceWorks(principal.getId()));
    }

    @PostMapping("/reference-works")
    public ResponseEntity<ReferenceWorkResponse> createReferenceWork(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ReferenceWorkCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(aiService.createReferenceWork(principal.getId(), request));
    }

    @DeleteMapping("/reference-works/{workId}")
    public ResponseEntity<Void> deleteReferenceWork(@PathVariable Long workId) {
        aiService.deleteReferenceWork(workId);
        return ResponseEntity.noContent().build();
    }
}