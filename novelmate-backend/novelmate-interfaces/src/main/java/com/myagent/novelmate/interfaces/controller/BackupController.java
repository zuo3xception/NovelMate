package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.user.*;
import com.myagent.novelmate.application.service.BackupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "备份", description = "备份相关接口")
@RestController
@RequestMapping("/api/v1/user/backup")
@RequiredArgsConstructor
public class BackupController {

    private final BackupService backupService;

    @Operation(summary = "创建加密备份")
    @PostMapping("/create")
    public ResponseEntity<BackupResponse> createBackup(
            @RequestParam String password,
            @RequestHeader("X-User-Id") Long userId) {
        try {
            BackupResponse response = backupService.createEncryptedBackup(userId, password);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @Operation(summary = "恢复备份")
    @PostMapping("/restore")
    public ResponseEntity<UserDataExport> restoreBackup(
            @RequestParam MultipartFile file,
            @RequestParam String password,
            @RequestHeader("X-User-Id") Long userId) {
        try {
            UserDataExport data = backupService.restoreBackup(userId, file, password);
            return ResponseEntity.ok(data);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}