package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.request.ChapterCreateRequest;
import com.myagent.novelmate.application.dto.request.ChapterUpdateRequest;
import com.myagent.novelmate.application.dto.response.ChapterResponse;
import com.myagent.novelmate.application.dto.response.ChapterVersionResponse;
import com.myagent.novelmate.application.dto.response.DiffResponse;
import com.myagent.novelmate.application.service.AutoSaveService;
import com.myagent.novelmate.application.service.ChapterService;
import com.myagent.novelmate.domain.chapter.ChapterStatus;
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

import java.time.Instant;
import java.util.List;

@Tag(name = "章节管理", description = "章节编辑和版本管理相关接口")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class ChapterController {

    private final ChapterService chapterService;
    private final AutoSaveService autoSaveService;

    @Operation(summary = "创建章节")
    @PostMapping("/novels/{novelId}/chapters")
    public ResponseEntity<ChapterResponse> createChapter(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long novelId,
            @Valid @RequestBody ChapterCreateRequest request) {
        ChapterResponse chapter = chapterService.createChapter(principal.getId(), novelId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(chapter);
    }

    @Operation(summary = "获取章节列表")
    @GetMapping("/novels/{novelId}/chapters")
    public ResponseEntity<List<ChapterResponse>> getChapters(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long novelId) {
        List<ChapterResponse> chapters = chapterService.getChapters(principal.getId(), novelId);
        return ResponseEntity.ok(chapters);
    }

    @Operation(summary = "获取章节详情")
    @GetMapping("/chapters/{chapterId}")
    public ResponseEntity<ChapterResponse> getChapter(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long chapterId,
            @RequestParam(required = false) Long novelId) {
        if (novelId == null) {
            return ResponseEntity.badRequest().build();
        }
        ChapterResponse chapter = chapterService.getChapterById(principal.getId(), novelId, chapterId);
        return ResponseEntity.ok(chapter);
    }

    @Operation(summary = "更新章节")
    @PutMapping("/chapters/{chapterId}")
    public ResponseEntity<ChapterResponse> updateChapter(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long chapterId,
            @RequestParam Long novelId,
            @Valid @RequestBody ChapterUpdateRequest request) {
        ChapterResponse chapter = chapterService.updateChapter(principal.getId(), novelId, chapterId, request);
        return ResponseEntity.ok(chapter);
    }

    @Operation(summary = "删除章节")
    @DeleteMapping("/chapters/{chapterId}")
    public ResponseEntity<Void> deleteChapter(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long chapterId,
            @RequestParam Long novelId) {
        chapterService.deleteChapter(principal.getId(), novelId, chapterId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "移动章节顺序")
    @PutMapping("/chapters/{chapterId}/move")
    public ResponseEntity<ChapterResponse> moveChapter(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long chapterId,
            @RequestParam Long novelId,
            @RequestParam int newPosition) {
        ChapterResponse chapter = chapterService.moveChapter(principal.getId(), novelId, chapterId, newPosition);
        return ResponseEntity.ok(chapter);
    }

    @Operation(summary = "更新章节状态")
    @PutMapping("/chapters/{chapterId}/status")
    public ResponseEntity<ChapterResponse> updateChapterStatus(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long chapterId,
            @RequestParam Long novelId,
            @RequestParam ChapterStatus status) {
        ChapterResponse chapter = chapterService.updateStatus(principal.getId(), novelId, chapterId, status);
        return ResponseEntity.ok(chapter);
    }

    @Operation(summary = "获取版本历史")
    @GetMapping("/chapters/{chapterId}/versions")
    public ResponseEntity<List<ChapterVersionResponse>> getVersionHistory(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long chapterId,
            @RequestParam Long novelId) {
        List<ChapterVersionResponse> versions = chapterService.getVersionHistory(principal.getId(), novelId, chapterId);
        return ResponseEntity.ok(versions);
    }

    @Operation(summary = "获取特定版本")
    @GetMapping("/chapters/{chapterId}/versions/{versionId}")
    public ResponseEntity<ChapterVersionResponse> getVersion(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long chapterId,
            @PathVariable Long versionId,
            @RequestParam Long novelId) {
        ChapterVersionResponse version = chapterService.getVersion(principal.getId(), novelId, chapterId, versionId);
        return ResponseEntity.ok(version);
    }

    @Operation(summary = "回滚到指定版本")
    @PostMapping("/chapters/{chapterId}/versions/{versionId}/rollback")
    public ResponseEntity<ChapterResponse> rollbackToVersion(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long chapterId,
            @PathVariable Long versionId,
            @RequestParam Long novelId) {
        ChapterResponse chapter = chapterService.rollbackToVersion(principal.getId(), novelId, chapterId, versionId);
        return ResponseEntity.ok(chapter);
    }

    @Operation(summary = "对比两个版本")
    @GetMapping("/chapters/{chapterId}/versions/diff")
    public ResponseEntity<DiffResponse> compareVersions(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long chapterId,
            @RequestParam Long novelId,
            @RequestParam Long versionId1,
            @RequestParam Long versionId2) {
        DiffResponse diff = chapterService.compareVersions(principal.getId(), novelId, chapterId, versionId1, versionId2);
        return ResponseEntity.ok(diff);
    }

    @Operation(summary = "注册待保存内容")
    @PostMapping("/chapters/{chapterId}/autosave/register")
    public ResponseEntity<Void> registerAutoSave(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long chapterId,
            @RequestBody String content) {
        autoSaveService.registerPendingContent(chapterId, content, principal.getId());
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "获取待保存状态")
    @GetMapping("/chapters/{chapterId}/autosave/status")
    public ResponseEntity<AutoSaveStatusResponse> getAutoSaveStatus(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long chapterId) {
        AutoSaveService.PendingContent pending = autoSaveService.getPendingContent(chapterId);
        if (pending == null) {
            return ResponseEntity.ok(new AutoSaveStatusResponse(false, null, null));
        }
        return ResponseEntity.ok(new AutoSaveStatusResponse(true, pending.content().length(), pending.timestamp()));
    }

    @Operation(summary = "清除待保存内容")
    @DeleteMapping("/chapters/{chapterId}/autosave")
    public ResponseEntity<Void> clearAutoSave(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long chapterId) {
        autoSaveService.clearPendingContent(chapterId);
        return ResponseEntity.noContent().build();
    }

    public record AutoSaveStatusResponse(boolean hasPending, Integer contentLength, Instant timestamp) {}
}