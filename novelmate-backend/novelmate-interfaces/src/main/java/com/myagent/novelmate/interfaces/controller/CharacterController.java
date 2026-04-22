package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.character.*;
import com.myagent.novelmate.application.dto.system.CharacterAttributePanelResponse;
import com.myagent.novelmate.application.service.CharacterService;
import com.myagent.novelmate.application.service.SystemValidationService;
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
@RequestMapping("/api/v1/novels/{novelId}/characters")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class CharacterController {

    private final CharacterService characterService;
    private final SystemValidationService validationService;

    @GetMapping
    public ResponseEntity<List<CharacterResponse>> listCharacters(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long novelId) {
        return ResponseEntity.ok(characterService.listCharacters(principal.getId(), novelId));
    }

    @GetMapping("/{characterId}")
    public ResponseEntity<CharacterResponse> getCharacter(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long characterId) {
        return ResponseEntity.ok(characterService.getCharacter(principal.getId(), characterId));
    }

    @PostMapping
    public ResponseEntity<CharacterResponse> createCharacter(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long novelId,
            @Valid @RequestBody CharacterCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(characterService.createCharacter(principal.getId(), novelId, request));
    }

    @PutMapping("/{characterId}")
    public ResponseEntity<CharacterResponse> updateCharacter(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long characterId,
            @Valid @RequestBody CharacterUpdateRequest request) {
        return ResponseEntity.ok(characterService.updateCharacter(principal.getId(), characterId, request));
    }

    @DeleteMapping("/{characterId}")
    public ResponseEntity<Void> deleteCharacter(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long characterId) {
        characterService.deleteCharacter(principal.getId(), characterId);
        return ResponseEntity.noContent().build();
    }

    // Relationship endpoints
    @GetMapping("/{characterId}/relationships")
    public ResponseEntity<List<CharacterRelationshipResponse>> getRelationships(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long characterId) {
        return ResponseEntity.ok(characterService.getRelationships(principal.getId(), characterId));
    }

    @PostMapping("/{characterId}/relationships")
    public ResponseEntity<CharacterRelationshipResponse> addRelationship(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long characterId,
            @Valid @RequestBody CharacterRelationshipRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(characterService.addRelationship(principal.getId(), characterId, request));
    }

    @DeleteMapping("/{characterId}/relationships/{relationshipId}")
    public ResponseEntity<Void> removeRelationship(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long relationshipId) {
        characterService.removeRelationship(principal.getId(), relationshipId);
        return ResponseEntity.noContent().build();
    }

    // ==================== 角色出场记录 (FR-050) ====================

    @GetMapping("/{characterId}/appearances")
    public ResponseEntity<List<CharacterAppearanceResponse>> getCharacterAppearances(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long characterId) {
        return ResponseEntity.ok(characterService.getCharacterAppearances(principal.getId(), characterId));
    }

    @PostMapping("/{characterId}/appearances")
    public ResponseEntity<CharacterAppearanceResponse> recordAppearance(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long characterId,
            @Valid @RequestBody AppearanceCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(characterService.recordAppearance(principal.getId(), characterId, request));
    }

    @DeleteMapping("/{characterId}/appearances/{appearanceId}")
    public ResponseEntity<Void> removeAppearance(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long appearanceId) {
        characterService.removeAppearance(principal.getId(), appearanceId);
        return ResponseEntity.noContent().build();
    }

    // ==================== 角色完整属性面板 (FR-106) ====================

    /**
     * 获取角色完整属性面板
     * 包含基础信息、数值属性、修炼境界、法宝装备等
     */
    @GetMapping("/{characterId}/attribute-panel")
    public ResponseEntity<CharacterAttributePanelResponse> getAttributePanel(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long characterId) {
        return ResponseEntity.ok(validationService.getCharacterAttributePanel(principal.getId(), characterId));
    }
}