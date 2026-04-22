package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.plot.*;
import com.myagent.novelmate.application.service.InfoBoundaryService;
import com.myagent.novelmate.domain.infoboundary.InfoLeakEvent;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/characters/{characterId}/info-boundary")
@RequiredArgsConstructor
public class InfoBoundaryController {

    private final InfoBoundaryService infoBoundaryService;

    // 信息边界管理
    @GetMapping
    public ResponseEntity<List<InfoBoundaryResponse>> listBoundaries(@PathVariable Long characterId) {
        return ResponseEntity.ok(infoBoundaryService.listBoundaries(characterId));
    }

    @GetMapping("/{boundaryId}")
    public ResponseEntity<InfoBoundaryResponse> getBoundary(@PathVariable Long boundaryId) {
        return ResponseEntity.ok(infoBoundaryService.getBoundary(boundaryId));
    }

    @PostMapping
    public ResponseEntity<InfoBoundaryResponse> createBoundary(
            @PathVariable Long characterId,
            @Valid @RequestBody InfoBoundaryCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(infoBoundaryService.createBoundary(characterId, request));
    }

    @DeleteMapping("/{boundaryId}")
    public ResponseEntity<Void> deleteBoundary(@PathVariable Long boundaryId) {
        infoBoundaryService.deleteBoundary(boundaryId);
        return ResponseEntity.noContent().build();
    }

    // 信息共享管理
    @GetMapping("/sharings/from")
    public ResponseEntity<List<InfoSharingResponse>> listSharingsFrom(@PathVariable Long characterId) {
        return ResponseEntity.ok(infoBoundaryService.listSharingsByFrom(characterId));
    }

    @GetMapping("/sharings/to")
    public ResponseEntity<List<InfoSharingResponse>> listSharingsTo(@PathVariable Long characterId) {
        return ResponseEntity.ok(infoBoundaryService.listSharingsByTo(characterId));
    }

    @PostMapping("/sharings")
    public ResponseEntity<InfoSharingResponse> shareInfo(@Valid @RequestBody InfoSharingCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(infoBoundaryService.shareInfo(request));
    }

    @DeleteMapping("/sharings/{sharingId}")
    public ResponseEntity<Void> deleteSharing(@PathVariable Long sharingId) {
        infoBoundaryService.deleteSharing(sharingId);
        return ResponseEntity.noContent().build();
    }

    // 信息泄露事件管理
    @PostMapping("/{boundaryId}/leaks")
    public ResponseEntity<Void> recordLeak(
            @PathVariable Long boundaryId,
            @RequestParam(required = false) Long chapterId,
            @RequestParam(required = false) Long leakedToCharacterId,
            @RequestParam(required = false) String consequences) {
        infoBoundaryService.recordLeak(boundaryId, chapterId, leakedToCharacterId, consequences);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/{boundaryId}/leaks")
    public ResponseEntity<List<InfoLeakEvent>> listLeaks(@PathVariable Long boundaryId) {
        return ResponseEntity.ok(infoBoundaryService.listLeaksByBoundary(boundaryId));
    }
}