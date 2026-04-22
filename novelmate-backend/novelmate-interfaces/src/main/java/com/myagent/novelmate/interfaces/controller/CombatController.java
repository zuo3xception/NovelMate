package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.combat.*;
import com.myagent.novelmate.application.service.CombatService;
import com.myagent.novelmate.domain.combat.SkillType;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/v1/novels/{novelId}/combat")
@RequiredArgsConstructor
public class CombatController {

    private final CombatService combatService;

    // ==================== Battle System endpoints ====================

    @GetMapping("/systems")
    public ResponseEntity<List<BattleSystemResponse>> listBattleSystems(@PathVariable Long novelId) {
        return ResponseEntity.ok(combatService.listBattleSystems(novelId));
    }

    @GetMapping("/systems/{systemId}")
    public ResponseEntity<BattleSystemResponse> getBattleSystem(@PathVariable Long systemId) {
        return ResponseEntity.ok(combatService.getBattleSystem(systemId));
    }

    @PostMapping("/systems")
    public ResponseEntity<BattleSystemResponse> createBattleSystem(
            @PathVariable Long novelId,
            @Valid @RequestBody BattleSystemCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(combatService.createBattleSystem(novelId, request));
    }

    @DeleteMapping("/systems/{systemId}")
    public ResponseEntity<Void> deleteBattleSystem(@PathVariable Long systemId) {
        combatService.deleteBattleSystem(systemId);
        return ResponseEntity.noContent().build();
    }

    // ==================== Skill endpoints ====================

    @GetMapping("/skills")
    public ResponseEntity<List<SkillResponse>> listSkills(
            @PathVariable Long novelId,
            @RequestParam(required = false) Long battleSystemId,
            @RequestParam(required = false) SkillType skillType) {

        if (battleSystemId != null) {
            if (skillType != null) {
                return ResponseEntity.ok(combatService.listSkillsByType(battleSystemId, skillType));
            }
            return ResponseEntity.ok(combatService.listSkills(battleSystemId));
        }

        // Return all skills for the novel
        if (skillType != null) {
            return ResponseEntity.ok(combatService.listNovelSkillsByType(novelId, skillType));
        }
        return ResponseEntity.ok(combatService.listNovelSkills(novelId));
    }

    @GetMapping("/skills/{skillId}")
    public ResponseEntity<SkillResponse> getSkill(@PathVariable Long skillId) {
        return ResponseEntity.ok(combatService.getSkill(skillId));
    }

    @PostMapping("/skills")
    public ResponseEntity<SkillResponse> createSkill(
            @RequestParam Long battleSystemId,
            @Valid @RequestBody SkillCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(combatService.createSkill(battleSystemId, request));
    }

    @DeleteMapping("/skills/{skillId}")
    public ResponseEntity<Void> deleteSkill(@PathVariable Long skillId) {
        combatService.deleteSkill(skillId);
        return ResponseEntity.noContent().build();
    }

    // ==================== AI Battle Scene Generation ====================

    @PostMapping("/generate")
    public CompletableFuture<ResponseEntity<BattleSceneGenerateResponse>> generateBattleScene(
            @PathVariable Long novelId,
            @Valid @RequestBody BattleSceneGenerateRequest request) {
        return combatService.generateBattleScene(novelId, request)
                .thenApply(ResponseEntity::ok);
    }
}