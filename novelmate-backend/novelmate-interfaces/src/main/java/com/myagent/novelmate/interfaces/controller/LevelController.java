package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.level.*;
import com.myagent.novelmate.application.service.LevelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class LevelController {

    private final LevelService levelService;

    // ==================== Level System Endpoints ====================

    /**
     * 获取小说的所有等级体系
     * GET /api/novels/{novelId}/level-systems
     */
    @GetMapping("/api/novels/{novelId}/level-systems")
    public ResponseEntity<List<LevelSystemResponse>> listLevelSystems(@PathVariable Long novelId) {
        return ResponseEntity.ok(levelService.listLevelSystems(novelId));
    }

    /**
     * 获取单个等级体系详情
     * GET /api/novels/{novelId}/level-systems/{systemId}
     */
    @GetMapping("/api/novels/{novelId}/level-systems/{systemId}")
    public ResponseEntity<LevelSystemResponse> getLevelSystem(
            @PathVariable Long novelId,
            @PathVariable Long systemId) {
        return ResponseEntity.ok(levelService.getLevelSystem(systemId));
    }

    /**
     * 创建等级体系
     * POST /api/novels/{novelId}/level-systems
     */
    @PostMapping("/api/novels/{novelId}/level-systems")
    public ResponseEntity<LevelSystemResponse> createLevelSystem(
            @PathVariable Long novelId,
            @Valid @RequestBody LevelSystemCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(levelService.createLevelSystem(novelId, request));
    }

    /**
     * 删除等级体系
     * DELETE /api/novels/{novelId}/level-systems/{systemId}
     */
    @DeleteMapping("/api/novels/{novelId}/level-systems/{systemId}")
    public ResponseEntity<Void> deleteLevelSystem(
            @PathVariable Long novelId,
            @PathVariable Long systemId) {
        levelService.deleteLevelSystem(systemId);
        return ResponseEntity.noContent().build();
    }

    // ==================== Level Definition Endpoints ====================

    /**
     * 获取等级体系中的所有等级定义
     * GET /api/novels/{novelId}/level-systems/{systemId}/levels
     */
    @GetMapping("/api/novels/{novelId}/level-systems/{systemId}/levels")
    public ResponseEntity<List<LevelDefinitionResponse>> listLevelDefinitions(
            @PathVariable Long novelId,
            @PathVariable Long systemId) {
        return ResponseEntity.ok(levelService.listLevelDefinitions(systemId));
    }

    /**
     * 创建等级定义
     * POST /api/novels/{novelId}/level-systems/{systemId}/levels
     */
    @PostMapping("/api/novels/{novelId}/level-systems/{systemId}/levels")
    public ResponseEntity<LevelDefinitionResponse> createLevelDefinition(
            @PathVariable Long novelId,
            @PathVariable Long systemId,
            @Valid @RequestBody LevelDefinitionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(levelService.createLevelDefinition(systemId, request));
    }

    /**
     * 删除等级定义
     * DELETE /api/novels/{novelId}/level-systems/{systemId}/levels/{levelId}
     */
    @DeleteMapping("/api/novels/{novelId}/level-systems/{systemId}/levels/{levelId}")
    public ResponseEntity<Void> deleteLevelDefinition(
            @PathVariable Long novelId,
            @PathVariable Long systemId,
            @PathVariable Long levelId) {
        levelService.deleteLevelDefinition(levelId);
        return ResponseEntity.noContent().build();
    }

    // ==================== Character Level Endpoints ====================

    /**
     * 获取角色的等级状态
     * GET /api/characters/{characterId}/level
     */
    @GetMapping("/api/characters/{characterId}/level")
    public ResponseEntity<CharacterLevelResponse> getCharacterLevel(@PathVariable Long characterId) {
        return ResponseEntity.ok(levelService.getCharacterLevel(characterId));
    }

    /**
     * 设置角色的等级体系
     * POST /api/characters/{characterId}/level
     */
    @PostMapping("/api/characters/{characterId}/level")
    public ResponseEntity<CharacterLevelResponse> setCharacterLevelSystem(
            @PathVariable Long characterId,
            @Valid @RequestBody SetCharacterLevelRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(levelService.setCharacterLevelSystem(characterId, request));
    }

    /**
     * 为角色添加经验值
     * POST /api/characters/{characterId}/level/add-exp
     */
    @PostMapping("/api/characters/{characterId}/level/add-exp")
    public ResponseEntity<CharacterLevelResponse> addExperience(
            @PathVariable Long characterId,
            @Valid @RequestBody AddExperienceRequest request) {
        return ResponseEntity.ok(levelService.addExperience(characterId, request));
    }

    /**
     * 手动升级角色等级
     * POST /api/characters/{characterId}/level/level-up
     */
    @PostMapping("/api/characters/{characterId}/level/level-up")
    public ResponseEntity<CharacterLevelResponse> manualLevelUp(@PathVariable Long characterId) {
        return ResponseEntity.ok(levelService.manualLevelUp(characterId));
    }

    /**
     * 删除角色的等级状态
     * DELETE /api/characters/{characterId}/level
     */
    @DeleteMapping("/api/characters/{characterId}/level")
    public ResponseEntity<Void> deleteCharacterLevel(@PathVariable Long characterId) {
        levelService.deleteCharacterLevel(characterId);
        return ResponseEntity.noContent().build();
    }

    /**
     * 获取等级体系中所有角色的等级状态
     * GET /api/novels/{novelId}/level-systems/{systemId}/characters
     */
    @GetMapping("/api/novels/{novelId}/level-systems/{systemId}/characters")
    public ResponseEntity<List<CharacterLevelResponse>> getCharacterLevelsBySystem(
            @PathVariable Long novelId,
            @PathVariable Long systemId) {
        return ResponseEntity.ok(levelService.getCharacterLevelsBySystem(systemId));
    }
}