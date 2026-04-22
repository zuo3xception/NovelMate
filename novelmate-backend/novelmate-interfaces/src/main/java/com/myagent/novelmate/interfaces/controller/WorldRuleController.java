package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.system.*;
import com.myagent.novelmate.application.service.WorldRuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/novels/{novelId}/system/world-rules")
@RequiredArgsConstructor
public class WorldRuleController {

    private final WorldRuleService worldRuleService;

    @GetMapping
    public ResponseEntity<List<WorldRuleResponse>> listWorldRules(@PathVariable Long novelId) {
        return ResponseEntity.ok(worldRuleService.listWorldRules(novelId));
    }

    @GetMapping("/type/{ruleType}")
    public ResponseEntity<List<WorldRuleResponse>> listWorldRulesByType(
            @PathVariable Long novelId,
            @PathVariable String ruleType) {
        return ResponseEntity.ok(worldRuleService.listWorldRulesByType(novelId, ruleType));
    }

    @GetMapping("/{ruleId}")
    public ResponseEntity<WorldRuleResponse> getWorldRule(@PathVariable Long ruleId) {
        return ResponseEntity.ok(worldRuleService.getWorldRule(ruleId));
    }

    @PostMapping
    public ResponseEntity<WorldRuleResponse> createWorldRule(
            @PathVariable Long novelId,
            @Valid @RequestBody WorldRuleCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(worldRuleService.createWorldRule(novelId, request));
    }

    @PutMapping("/{ruleId}")
    public ResponseEntity<WorldRuleResponse> updateWorldRule(
            @PathVariable Long ruleId,
            @Valid @RequestBody WorldRuleUpdateRequest request) {
        return ResponseEntity.ok(worldRuleService.updateWorldRule(ruleId, request));
    }

    @DeleteMapping("/{ruleId}")
    public ResponseEntity<Void> deleteWorldRule(@PathVariable Long ruleId) {
        worldRuleService.deleteWorldRule(ruleId);
        return ResponseEntity.noContent().build();
    }
}