package com.myagent.novelmate.application.dto.analysis;

import com.myagent.novelmate.domain.analysis.ImportStatus;
import com.myagent.novelmate.domain.analysis.ImportedNovel;

/**
 * 导入进度响应
 */
public record ImportProgressResponse(
    Long id,
    ImportStatus status,
    int progressPercent,
    String currentStep,
    String errorMessage
) {
    public static ImportProgressResponse fromEntity(ImportedNovel entity, int progress, String currentStep) {
        return new ImportProgressResponse(
            entity.getId(),
            entity.getStatus(),
            progress,
            entity.getStatus() == ImportStatus.PROCESSING ? currentStep : null,
            entity.getErrorMessage()
        );
    }
}