package com.myagent.novelmate.application.dto.user;

import java.time.Instant;

public record BackupResponse(
    String fileName,
    Long fileSize,
    Boolean encrypted,
    Instant createdAt,
    String downloadUrl
) {}