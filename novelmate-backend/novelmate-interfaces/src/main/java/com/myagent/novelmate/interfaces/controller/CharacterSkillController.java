package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.combat.CharacterSkillAssignRequest;
import com.myagent.novelmate.application.dto.combat.CharacterSkillResponse;
import com.myagent.novelmate.application.service.CombatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/characters/{characterId}/skills")
@RequiredArgsConstructor
public class CharacterSkillController {

    private final CombatService combatService;

    @GetMapping
    public ResponseEntity<List<CharacterSkillResponse>> listCharacterSkills(@PathVariable Long characterId) {
        return ResponseEntity.ok(combatService.listCharacterSkills(characterId));
    }

    @GetMapping("/primary")
    public ResponseEntity<List<CharacterSkillResponse>> listPrimarySkills(@PathVariable Long characterId) {
        return ResponseEntity.ok(combatService.listCharacterPrimarySkills(characterId));
    }

    @PostMapping
    public ResponseEntity<CharacterSkillResponse> assignSkillToCharacter(
            @PathVariable Long characterId,
            @Valid @RequestBody CharacterSkillAssignRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(combatService.assignSkillToCharacter(characterId, request));
    }

    @DeleteMapping("/{skillId}")
    public ResponseEntity<Void> removeSkillFromCharacter(
            @PathVariable Long characterId,
            @PathVariable Long skillId) {
        combatService.removeSkillFromCharacter(characterId, skillId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{skillId}/proficiency")
    public ResponseEntity<CharacterSkillResponse> updateProficiency(
            @PathVariable Long characterId,
            @PathVariable Long skillId,
            @RequestParam(required = false) Integer level,
            @RequestParam(required = false) Integer progress) {
        return ResponseEntity.ok(combatService.updateProficiency(characterId, skillId, level, progress));
    }

    @PostMapping("/{skillId}/usage")
    public ResponseEntity<CharacterSkillResponse> recordSkillUsage(
            @PathVariable Long characterId,
            @PathVariable Long skillId) {
        return ResponseEntity.ok(combatService.recordSkillUsage(characterId, skillId));
    }
}