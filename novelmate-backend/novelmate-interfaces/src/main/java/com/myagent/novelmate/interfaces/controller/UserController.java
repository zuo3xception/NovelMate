package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.request.LLMConfigCreateRequest;
import com.myagent.novelmate.application.dto.request.WritingGoalCreateRequest;
import com.myagent.novelmate.application.dto.response.LLMConfigResponse;
import com.myagent.novelmate.application.dto.response.WritingGoalResponse;
import com.myagent.novelmate.application.service.AuthService;
import com.myagent.novelmate.infrastructure.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "用户配置", description = "写作目标和LLM配置接口")
@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final AuthService authService;

    @Operation(summary = "获取写作目标", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/goals")
    public ResponseEntity<List<WritingGoalResponse>> getWritingGoals(@AuthenticationPrincipal UserPrincipal principal) {
        List<WritingGoalResponse> goals = authService.getWritingGoals(principal.getId());
        return ResponseEntity.ok(goals);
    }

    @Operation(summary = "创建写作目标", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/goals")
    public ResponseEntity<WritingGoalResponse> createWritingGoal(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody WritingGoalCreateRequest request) {
        WritingGoalResponse goal = authService.createWritingGoal(principal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(goal);
    }

    @Operation(summary = "删除写作目标", security = @SecurityRequirement(name = "bearerAuth"))
    @DeleteMapping("/goals/{goalId}")
    public ResponseEntity<Void> deleteWritingGoal(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long goalId) {
        authService.deleteWritingGoal(principal.getId(), goalId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "获取LLM配置列表", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/llm-configs")
    public ResponseEntity<List<LLMConfigResponse>> getLLMConfigs(@AuthenticationPrincipal UserPrincipal principal) {
        List<LLMConfigResponse> configs = authService.getLLMConfigs(principal.getId());
        return ResponseEntity.ok(configs);
    }

    @Operation(summary = "创建LLM配置", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/llm-configs")
    public ResponseEntity<LLMConfigResponse> createLLMConfig(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody LLMConfigCreateRequest request) {
        LLMConfigResponse config = authService.createLLMConfig(principal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(config);
    }

    @Operation(summary = "删除LLM配置", security = @SecurityRequirement(name = "bearerAuth"))
    @DeleteMapping("/llm-configs/{configId}")
    public ResponseEntity<Void> deleteLLMConfig(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long configId) {
        authService.deleteLLMConfig(principal.getId(), configId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "设置默认LLM配置", security = @SecurityRequirement(name = "bearerAuth"))
    @PutMapping("/llm-configs/{configId}/default")
    public ResponseEntity<LLMConfigResponse> setDefaultLLMConfig(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long configId) {
        LLMConfigResponse config = authService.setDefaultLLMConfig(principal.getId(), configId);
        return ResponseEntity.ok(config);
    }
}