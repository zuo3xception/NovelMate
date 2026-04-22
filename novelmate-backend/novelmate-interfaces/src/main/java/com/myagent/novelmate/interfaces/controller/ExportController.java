package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.service.ExportService;
import com.myagent.novelmate.infrastructure.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 导出控制器
 */
@Tag(name = "小说导出", description = "导出小说为TXT、EPUB格式")
@RestController
@RequestMapping("/api/v1/novels/{novelId}/export")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class ExportController {

    private final ExportService exportService;

    @Operation(summary = "导出小说为TXT格式",
               description = "将小说导出为纯文本TXT文件")
    @GetMapping("/txt")
    public ResponseEntity<byte[]> exportTxt(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "小说ID") @PathVariable Long novelId) {

        byte[] content = exportService.exportToTxt(principal.getId(), novelId);
        String fileName = exportService.getExportFileName(principal.getId(), novelId, "txt");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.TEXT_PLAIN)
                .body(content);
    }

    @Operation(summary = "导出小说为EPUB格式",
               description = "将小说导出为EPUB电子书格式，可在各种阅读器中打开")
    @GetMapping("/epub")
    public ResponseEntity<byte[]> exportEpub(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "小说ID") @PathVariable Long novelId) {

        byte[] content = exportService.exportToEpub(principal.getId(), novelId);
        String fileName = exportService.getExportFileName(principal.getId(), novelId, "epub");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.parseMediaType("application/epub+zip"))
                .body(content);
    }
}