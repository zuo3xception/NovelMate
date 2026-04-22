package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.request.NovelCreateRequest;
import com.myagent.novelmate.application.dto.request.NovelUpdateRequest;
import com.myagent.novelmate.application.dto.response.NovelResponse;
import com.myagent.novelmate.application.dto.response.NovelStatsResponse;
import com.myagent.novelmate.application.dto.response.PageResponse;
import com.myagent.novelmate.application.service.NovelService;
import com.myagent.novelmate.domain.novel.NovelStatus;
import com.myagent.novelmate.infrastructure.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "小说管理", description = "小说项目管理相关接口")
@RestController
@RequestMapping("/api/v1/novels")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class NovelController {

    private final NovelService novelService;

    @Operation(summary = "创建小说")
    @PostMapping
    public ResponseEntity<NovelResponse> createNovel(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody NovelCreateRequest request) {
        NovelResponse novel = novelService.createNovel(principal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(novel);
    }

    @Operation(summary = "获取小说列表")
    @GetMapping
    public ResponseEntity<?> getNovels(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) NovelStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        // Use pagination for large datasets
        if (page > 0 || size != 20) {
            Pageable pageable = PageRequest.of(page, size, Sort.by("updatedAt").descending());
            PageResponse<NovelResponse> response;
            if (status != null) {
                response = novelService.getNovelsByStatusPaginated(principal.getId(), status, pageable);
            } else {
                response = novelService.getNovelsPaginated(principal.getId(), pageable);
            }
            return ResponseEntity.ok(response);
        }
        // Legacy non-paginated response for backward compatibility
        List<NovelResponse> novels;
        if (status != null) {
            novels = novelService.getNovelsByStatus(principal.getId(), status);
        } else if (search != null && !search.isEmpty()) {
            novels = novelService.searchNovels(principal.getId(), search);
        } else {
            novels = novelService.getNovels(principal.getId());
        }
        return ResponseEntity.ok(novels);
    }

    @Operation(summary = "获取小说详情")
    @GetMapping("/{novelId}")
    public ResponseEntity<NovelResponse> getNovel(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long novelId) {
        NovelResponse novel = novelService.getNovelById(principal.getId(), novelId);
        return ResponseEntity.ok(novel);
    }

    @Operation(summary = "更新小说")
    @PutMapping("/{novelId}")
    public ResponseEntity<NovelResponse> updateNovel(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long novelId,
            @Valid @RequestBody NovelUpdateRequest request) {
        NovelResponse novel = novelService.updateNovel(principal.getId(), novelId, request);
        return ResponseEntity.ok(novel);
    }

    @Operation(summary = "删除小说")
    @DeleteMapping("/{novelId}")
    public ResponseEntity<Void> deleteNovel(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long novelId) {
        novelService.deleteNovel(principal.getId(), novelId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "获取小说统计")
    @GetMapping("/{novelId}/stats")
    public ResponseEntity<NovelStatsResponse> getNovelStats(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long novelId) {
        NovelStatsResponse stats = novelService.getNovelStats(principal.getId(), novelId);
        return ResponseEntity.ok(stats);
    }

    @Operation(summary = "获取用户创作统计")
    @GetMapping("/user-stats")
    public ResponseEntity<UserStatsResponse> getUserStats(
            @AuthenticationPrincipal UserPrincipal principal) {
        long totalNovels = novelService.getUserTotalNovels(principal.getId());
        long totalWords = novelService.getUserTotalWords(principal.getId());
        return ResponseEntity.ok(new UserStatsResponse(totalNovels, totalWords));
    }

    public record UserStatsResponse(long totalNovels, long totalWords) {}
}