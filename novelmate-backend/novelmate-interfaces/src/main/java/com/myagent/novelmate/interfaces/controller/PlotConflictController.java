package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.plot.*;
import com.myagent.novelmate.application.service.PlotConflictService;
import com.myagent.novelmate.domain.conflict.ConflictPhase;
import com.myagent.novelmate.domain.conflict.ConflictStatus;
import com.myagent.novelmate.domain.conflict.ParticipantSide;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/novels/{novelId}/conflicts")
@RequiredArgsConstructor
public class PlotConflictController {

    private final PlotConflictService conflictService;

    @GetMapping
    public ResponseEntity<List<PlotConflictResponse>> listConflicts(
            @PathVariable Long novelId,
            @RequestParam(required = false) String status) {
        if (status != null) {
            return ResponseEntity.ok(conflictService.listConflictsByStatus(novelId, ConflictStatus.valueOf(status)));
        }
        return ResponseEntity.ok(conflictService.listConflicts(novelId));
    }

    @GetMapping("/graph")
    public ResponseEntity<Map<String, Object>> getConflictGraph(@PathVariable Long novelId) {
        return ResponseEntity.ok(conflictService.getConflictGraph(novelId));
    }

    @GetMapping("/{conflictId}")
    public ResponseEntity<PlotConflictResponse> getConflict(@PathVariable Long conflictId) {
        return ResponseEntity.ok(conflictService.getConflict(conflictId));
    }

    @PostMapping
    public ResponseEntity<PlotConflictResponse> createConflict(
            @PathVariable Long novelId,
            @Valid @RequestBody PlotConflictCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(conflictService.createConflict(novelId, request));
    }

    @PutMapping("/{conflictId}")
    public ResponseEntity<PlotConflictResponse> updateConflict(
            @PathVariable Long conflictId,
            @Valid @RequestBody PlotConflictUpdateRequest request) {
        return ResponseEntity.ok(conflictService.updateConflict(conflictId, request));
    }

    @DeleteMapping("/{conflictId}")
    public ResponseEntity<Void> deleteConflict(@PathVariable Long conflictId) {
        conflictService.deleteConflict(conflictId);
        return ResponseEntity.noContent().build();
    }

    // 冲突参与方管理
    @GetMapping("/{conflictId}/participants")
    public ResponseEntity<List<ConflictParticipantResponse>> listParticipants(@PathVariable Long conflictId) {
        return ResponseEntity.ok(conflictService.listParticipants(conflictId));
    }

    @PostMapping("/{conflictId}/participants")
    public ResponseEntity<ConflictParticipantResponse> addParticipant(
            @PathVariable Long conflictId,
            @RequestParam Long characterId,
            @RequestParam ParticipantSide side) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(conflictService.addParticipant(conflictId, characterId, side));
    }

    @DeleteMapping("/{conflictId}/participants/{participantId}")
    public ResponseEntity<Void> removeParticipant(@PathVariable Long participantId) {
        conflictService.removeParticipant(participantId);
        return ResponseEntity.noContent().build();
    }

    // 冲突章节关联管理
    @GetMapping("/{conflictId}/chapters")
    public ResponseEntity<List<ConflictChapterResponse>> listLinkedChapters(@PathVariable Long conflictId) {
        return ResponseEntity.ok(conflictService.listLinkedChapters(conflictId));
    }

    @PostMapping("/{conflictId}/chapters")
    public ResponseEntity<ConflictChapterResponse> linkChapter(
            @PathVariable Long conflictId,
            @RequestParam Long chapterId,
            @RequestParam ConflictPhase phase) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(conflictService.linkChapter(conflictId, chapterId, phase));
    }

    @DeleteMapping("/{conflictId}/chapters/{linkId}")
    public ResponseEntity<Void> unlinkChapter(@PathVariable Long linkId) {
        conflictService.unlinkChapter(linkId);
        return ResponseEntity.noContent().build();
    }
}