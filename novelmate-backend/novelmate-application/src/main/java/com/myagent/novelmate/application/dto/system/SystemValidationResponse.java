package com.myagent.novelmate.application.dto.system;

import java.time.Instant;
import java.util.List;

/**
 * 系统校验响应
 * 包含校验结果和发现的问题
 */
public record SystemValidationResponse(
    Long novelId,
    Long chapterId,
    String validationType,
    boolean isValid,
    int totalIssues,
    int criticalIssues,
    int warningIssues,
    List<ValidationIssue> issues,
    String summary,
    Instant validatedAt
) {
    /**
     * 创建成功的校验响应（无问题）
     */
    public static SystemValidationResponse success(Long novelId, Long chapterId, String validationType) {
        return new SystemValidationResponse(
            novelId,
            chapterId,
            validationType,
            true,
            0,
            0,
            0,
            List.of(),
            "校验通过，内容与系统设定一致",
            Instant.now()
        );
    }

    /**
     * 创建带问题的校验响应
     */
    public static SystemValidationResponse withIssues(Long novelId, Long chapterId,
            String validationType, List<ValidationIssue> issues) {
        int critical = (int) issues.stream().filter(i -> i.severity() == ValidationIssue.Severity.CRITICAL).count();
        int warning = (int) issues.stream().filter(i -> i.severity() == ValidationIssue.Severity.WARNING).count();
        boolean valid = critical == 0;

        String summary = valid
            ? "校验发现 %d 个警告问题".formatted(warning)
            : "校验发现 %d 个严重问题和 %d 个警告问题".formatted(critical, warning);

        return new SystemValidationResponse(
            novelId,
            chapterId,
            validationType,
            valid,
            issues.size(),
            critical,
            warning,
            issues,
            summary,
            Instant.now()
        );
    }
}