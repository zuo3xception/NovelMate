package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.request.VolumeCreateRequest;
import com.myagent.novelmate.application.dto.request.VolumeUpdateRequest;
import com.myagent.novelmate.application.dto.response.VolumeResponse;
import com.myagent.novelmate.application.service.VolumeService;
import com.myagent.novelmate.infrastructure.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "卷管理", description = "小说分卷管理相关接口")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class VolumeController {

    private final VolumeService volumeService;

    @Operation(summary = "创建卷")
    @PostMapping("/novels/{novelId}/volumes")
    public ResponseEntity<VolumeResponse> createVolume(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long novelId,
            @Valid @RequestBody VolumeCreateRequest request) {
        VolumeResponse volume = volumeService.createVolume(principal.getId(), novelId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(volume);
    }

    @Operation(summary = "获取卷列表")
    @GetMapping("/novels/{novelId}/volumes")
    public ResponseEntity<List<VolumeResponse>> getVolumes(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long novelId) {
        List<VolumeResponse> volumes = volumeService.getVolumes(principal.getId(), novelId);
        return ResponseEntity.ok(volumes);
    }

    @Operation(summary = "获取卷详情")
    @GetMapping("/volumes/{volumeId}")
    public ResponseEntity<VolumeResponse> getVolume(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long volumeId,
            @RequestParam Long novelId) {
        VolumeResponse volume = volumeService.getVolumeById(principal.getId(), novelId, volumeId);
        return ResponseEntity.ok(volume);
    }

    @Operation(summary = "更新卷")
    @PutMapping("/volumes/{volumeId}")
    public ResponseEntity<VolumeResponse> updateVolume(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long volumeId,
            @RequestParam Long novelId,
            @Valid @RequestBody VolumeUpdateRequest request) {
        VolumeResponse volume = volumeService.updateVolume(principal.getId(), novelId, volumeId, request);
        return ResponseEntity.ok(volume);
    }

    @Operation(summary = "删除卷")
    @DeleteMapping("/volumes/{volumeId}")
    public ResponseEntity<Void> deleteVolume(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long volumeId,
            @RequestParam Long novelId) {
        volumeService.deleteVolume(principal.getId(), novelId, volumeId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "移动章节到卷")
    @PutMapping("/chapters/{chapterId}/volume")
    public ResponseEntity<Void> moveChapterToVolume(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long chapterId,
            @RequestParam Long novelId,
            @RequestParam(required = false) Long volumeId) {
        volumeService.moveChapterToVolume(principal.getId(), novelId, chapterId, volumeId);
        return ResponseEntity.ok().build();
    }
}