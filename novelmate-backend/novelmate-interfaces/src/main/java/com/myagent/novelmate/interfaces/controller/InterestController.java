package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.plot.*;
import com.myagent.novelmate.application.service.InterestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class InterestController {

    private final InterestService interestService;

    // 利益诉求管理 - 基于角色
    @GetMapping("/api/characters/{characterId}/interests")
    public ResponseEntity<List<InterestResponse>> listInterests(@PathVariable Long characterId) {
        return ResponseEntity.ok(interestService.listInterests(characterId));
    }

    @PostMapping("/api/characters/{characterId}/interests")
    public ResponseEntity<InterestResponse> createInterest(
            @PathVariable Long characterId,
            @Valid @RequestBody InterestCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(interestService.createInterest(characterId, request));
    }

    @PutMapping("/api/interests/{interestId}/achieved")
    public ResponseEntity<InterestResponse> updateInterestAchieved(
            @PathVariable Long interestId,
            @RequestParam Boolean isAchieved) {
        return ResponseEntity.ok(interestService.updateInterestAchieved(interestId, isAchieved));
    }

    @DeleteMapping("/api/interests/{interestId}")
    public ResponseEntity<Void> deleteInterest(@PathVariable Long interestId) {
        interestService.deleteInterest(interestId);
        return ResponseEntity.noContent().build();
    }

    // 利益关系管理
    @GetMapping("/api/characters/{characterId}/interest-relations")
    public ResponseEntity<List<InterestRelationResponse>> listRelationsByCharacter(@PathVariable Long characterId) {
        return ResponseEntity.ok(interestService.listRelationsByCharacter(characterId));
    }

    @GetMapping("/api/conflicts/{conflictId}/interest-relations")
    public ResponseEntity<List<InterestRelationResponse>> listRelationsByConflict(@PathVariable Long conflictId) {
        return ResponseEntity.ok(interestService.listRelationsByConflict(conflictId));
    }

    @PostMapping("/api/interest-relations")
    public ResponseEntity<InterestRelationResponse> createRelation(
            @Valid @RequestBody InterestRelationCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(interestService.createRelation(request));
    }

    @DeleteMapping("/api/interest-relations/{relationId}")
    public ResponseEntity<Void> deleteRelation(@PathVariable Long relationId) {
        interestService.deleteRelation(relationId);
        return ResponseEntity.noContent().build();
    }

    // 利益关系图谱
    @GetMapping("/api/novels/{novelId}/interests/graph")
    public ResponseEntity<Map<String, Object>> getInterestGraph(@PathVariable Long novelId) {
        return ResponseEntity.ok(interestService.getInterestGraph(novelId));
    }
}