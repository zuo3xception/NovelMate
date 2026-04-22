package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.system.*;
import com.myagent.novelmate.application.service.CultivationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/novels/{novelId}/system/cultivation")
@RequiredArgsConstructor
public class CultivationController {

    private final CultivationService cultivationService;

    @GetMapping
    public ResponseEntity<List<CultivationSystemResponse>> listCultivationSystems(@PathVariable Long novelId) {
        return ResponseEntity.ok(cultivationService.listCultivationSystems(novelId));
    }

    @GetMapping("/{systemId}")
    public ResponseEntity<CultivationSystemResponse> getCultivationSystem(@PathVariable Long systemId) {
        return ResponseEntity.ok(cultivationService.getCultivationSystem(systemId));
    }

    @PostMapping
    public ResponseEntity<CultivationSystemResponse> createCultivationSystem(
            @PathVariable Long novelId,
            @Valid @RequestBody CultivationSystemCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cultivationService.createCultivationSystem(novelId, request));
    }

    @DeleteMapping("/{systemId}")
    public ResponseEntity<Void> deleteCultivationSystem(@PathVariable Long systemId) {
        cultivationService.deleteCultivationSystem(systemId);
        return ResponseEntity.noContent().build();
    }

    // Realm endpoints
    @GetMapping("/{systemId}/realms")
    public ResponseEntity<List<CultivationRealmResponse>> listRealms(@PathVariable Long systemId) {
        return ResponseEntity.ok(cultivationService.listRealms(systemId));
    }

    @PostMapping("/{systemId}/realms")
    public ResponseEntity<CultivationRealmResponse> createRealm(
            @PathVariable Long systemId,
            @Valid @RequestBody CultivationRealmCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cultivationService.createRealm(systemId, request));
    }

    @DeleteMapping("/realms/{realmId}")
    public ResponseEntity<Void> deleteRealm(@PathVariable Long realmId) {
        cultivationService.deleteRealm(realmId);
        return ResponseEntity.noContent().build();
    }

    // ==================== 功法库 (FR-091) ====================

    @GetMapping("/{systemId}/techniques")
    public ResponseEntity<List<TechniqueResponse>> listTechniques(@PathVariable Long systemId) {
        return ResponseEntity.ok(cultivationService.listTechniques(systemId));
    }

    @GetMapping("/{systemId}/techniques/available")
    public ResponseEntity<List<TechniqueResponse>> listAvailableTechniques(
            @PathVariable Long systemId,
            @RequestParam Integer realmLevel) {
        return ResponseEntity.ok(cultivationService.listAvailableTechniques(systemId, realmLevel));
    }

    @PostMapping("/{systemId}/techniques")
    public ResponseEntity<TechniqueResponse> createTechnique(
            @PathVariable Long systemId,
            @Valid @RequestBody TechniqueCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cultivationService.createTechnique(systemId, request));
    }

    @DeleteMapping("/techniques/{techniqueId}")
    public ResponseEntity<Void> deleteTechnique(@PathVariable Long techniqueId) {
        cultivationService.deleteTechnique(techniqueId);
        return ResponseEntity.noContent().build();
    }

    // ==================== 角色功法分配 (FR-092) ====================

    @GetMapping("/characters/{characterId}/techniques")
    public ResponseEntity<List<CharacterTechniqueResponse>> listCharacterTechniques(@PathVariable Long characterId) {
        return ResponseEntity.ok(cultivationService.listCharacterTechniques(characterId));
    }

    @PostMapping("/characters/{characterId}/techniques")
    public ResponseEntity<CharacterTechniqueResponse> assignTechnique(
            @PathVariable Long characterId,
            @Valid @RequestBody AssignTechniqueRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cultivationService.assignTechnique(characterId, request));
    }

    @PutMapping("/characters/{characterId}/techniques/{techniqueId}/progress")
    public ResponseEntity<CharacterTechniqueResponse> updateTechniqueProgress(
            @PathVariable Long characterId,
            @PathVariable Long techniqueId,
            @RequestParam(required = false) Integer masteryLevel,
            @RequestParam(required = false) Integer masteryProgress) {
        return ResponseEntity.ok(cultivationService.updateTechniqueProgress(characterId, techniqueId, masteryLevel, masteryProgress));
    }

    @DeleteMapping("/characters/{characterId}/techniques/{techniqueId}")
    public ResponseEntity<Void> removeTechnique(
            @PathVariable Long characterId,
            @PathVariable Long techniqueId) {
        cultivationService.removeTechnique(characterId, techniqueId);
        return ResponseEntity.noContent().build();
    }
}