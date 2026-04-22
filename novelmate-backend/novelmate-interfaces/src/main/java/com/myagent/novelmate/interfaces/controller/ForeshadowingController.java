package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.plot.*;
import com.myagent.novelmate.application.service.ForeshadowingService;
import com.myagent.novelmate.domain.foreshadowing.ForeshadowingStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/novels/{novelId}/foreshadowings")
@RequiredArgsConstructor
public class ForeshadowingController {

    private final ForeshadowingService foreshadowingService;

    @GetMapping
    public ResponseEntity<List<ForeshadowingResponse>> listForeshadowings(
            @PathVariable Long novelId,
            @RequestParam(required = false) String status) {
        if (status != null) {
            return ResponseEntity.ok(foreshadowingService.listForeshadowingsByStatus(novelId, ForeshadowingStatus.valueOf(status)));
        }
        return ResponseEntity.ok(foreshadowingService.listForeshadowings(novelId));
    }

    @GetMapping("/matrix")
    public ResponseEntity<ForeshadowingMatrixResponse> getForeshadowingMatrix(@PathVariable Long novelId) {
        return ResponseEntity.ok(foreshadowingService.getForeshadowingMatrix(novelId));
    }

    @GetMapping("/unrevealed")
    public ResponseEntity<List<ForeshadowingResponse>> detectUnrevealed(@PathVariable Long novelId) {
        return ResponseEntity.ok(foreshadowingService.detectUnrevealedForeshadowings(novelId));
    }

    @GetMapping("/{foreshadowingId}")
    public ResponseEntity<ForeshadowingResponse> getForeshadowing(@PathVariable Long foreshadowingId) {
        return ResponseEntity.ok(foreshadowingService.getForeshadowing(foreshadowingId));
    }

    @PostMapping
    public ResponseEntity<ForeshadowingResponse> createForeshadowing(
            @PathVariable Long novelId,
            @Valid @RequestBody ForeshadowingCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(foreshadowingService.createForeshadowing(novelId, request));
    }

    @PutMapping("/{foreshadowingId}")
    public ResponseEntity<ForeshadowingResponse> updateForeshadowing(
            @PathVariable Long foreshadowingId,
            @Valid @RequestBody ForeshadowingUpdateRequest request) {
        return ResponseEntity.ok(foreshadowingService.updateForeshadowing(foreshadowingId, request));
    }

    @DeleteMapping("/{foreshadowingId}")
    public ResponseEntity<Void> deleteForeshadowing(@PathVariable Long foreshadowingId) {
        foreshadowingService.deleteForeshadowing(foreshadowingId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{foreshadowingId}/plant")
    public ResponseEntity<ForeshadowingResponse> plantForeshadowing(
            @PathVariable Long foreshadowingId,
            @RequestParam Long chapterId) {
        return ResponseEntity.ok(foreshadowingService.plantForeshadowing(foreshadowingId, chapterId));
    }

    @PostMapping("/{foreshadowingId}/reveal")
    public ResponseEntity<ForeshadowingResponse> revealForeshadowing(
            @PathVariable Long foreshadowingId,
            @RequestParam Long chapterId) {
        return ResponseEntity.ok(foreshadowingService.revealForeshadowing(foreshadowingId, chapterId));
    }
}