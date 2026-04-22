package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.outline.*;
import com.myagent.novelmate.application.service.OutlineService;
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
@RequestMapping("/api/v1/novels/{novelId}/outlines")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class OutlineController {

    private final OutlineService outlineService;

    @GetMapping
    public ResponseEntity<List<OutlineResponse>> listOutlines(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long novelId) {
        return ResponseEntity.ok(outlineService.listOutlines(principal.getId(), novelId));
    }

    @GetMapping("/{outlineId}")
    public ResponseEntity<OutlineResponse> getOutline(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long outlineId) {
        return ResponseEntity.ok(outlineService.getOutline(principal.getId(), outlineId));
    }

    @GetMapping("/{outlineId}/children")
    public ResponseEntity<List<OutlineResponse>> getChildOutlines(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long outlineId) {
        return ResponseEntity.ok(outlineService.getChildOutlines(principal.getId(), outlineId));
    }

    @PostMapping
    public ResponseEntity<OutlineResponse> createOutline(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long novelId,
            @Valid @RequestBody OutlineCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(outlineService.createOutline(principal.getId(), novelId, request));
    }

    @PutMapping("/{outlineId}")
    public ResponseEntity<OutlineResponse> updateOutline(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long outlineId,
            @Valid @RequestBody OutlineUpdateRequest request) {
        return ResponseEntity.ok(outlineService.updateOutline(principal.getId(), outlineId, request));
    }

    @DeleteMapping("/{outlineId}")
    public ResponseEntity<Void> deleteOutline(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long outlineId) {
        outlineService.deleteOutline(principal.getId(), outlineId);
        return ResponseEntity.noContent().build();
    }

    // ==================== 拖拽调整顺序 (FR-053) ====================

    @PutMapping("/{outlineId}/move")
    public ResponseEntity<OutlineResponse> moveOutline(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long outlineId,
            @RequestParam Integer newSortOrder,
            @RequestParam(required = false) Long newParentId) {
        return ResponseEntity.ok(outlineService.moveOutline(principal.getId(), outlineId, newSortOrder, newParentId));
    }

    // ==================== 章节关联 (FR-055) ====================

    @PutMapping("/{outlineId}/link-chapters")
    public ResponseEntity<OutlineResponse> linkChapters(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long outlineId,
            @RequestParam Integer startChapter,
            @RequestParam Integer endChapter) {
        return ResponseEntity.ok(outlineService.linkChapters(principal.getId(), outlineId, startChapter, endChapter));
    }
}