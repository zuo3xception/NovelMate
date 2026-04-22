package com.myagent.novelmate.application.dto.system;

/**
 * 校验问题
 * 表示系统校验中发现的具体问题
 */
public record ValidationIssue(
    Severity severity,
    String issueType,
    String description,
    String location,
    Long relatedCharacterId,
    String relatedCharacterName,
    String suggestion,
    Object expectedValue,
    Object actualValue
) {
    /**
     * 问题严重程度
     */
    public enum Severity {
        CRITICAL,   // 严重问题，必须修正
        WARNING,    // 警告问题，建议修正
        INFO        // 信息提示
    }

    /**
     * 问题类型
     */
    public enum IssueType {
        POWER_INCONSISTENCY,        // 战力不一致
        SKILL_UNAVAILABLE,          // 技能不可用
        ARTIFACT_INAPPROPRIATE,     // 法宝不适配
        REALM_INCONSISTENCY,        // 境界不一致
        BREAKTHROUGH_CONDITION,     // 突破条件不满足
        WORLD_RULE_VIOLATION,       // 天道规则违反
        ATTRIBUTE_OVERFLOW,         // 属性超出范围
        COMBAT_RESULT_INVALID       // 战斗结果不合理
    }

    /**
     * 创建严重问题
     */
    public static ValidationIssue critical(IssueType type, String description,
            Long characterId, String characterName, String suggestion) {
        return new ValidationIssue(
            Severity.CRITICAL,
            type.name(),
            description,
            null,
            characterId,
            characterName,
            suggestion,
            null,
            null
        );
    }

    /**
     * 创建警告问题
     */
    public static ValidationIssue warning(IssueType type, String description,
            Long characterId, String characterName, String suggestion) {
        return new ValidationIssue(
            Severity.WARNING,
            type.name(),
            description,
            null,
            characterId,
            characterName,
            suggestion,
            null,
            null
        );
    }

    /**
     * 创建带期望值和实际值的问题
     */
    public static ValidationIssue withValues(Severity severity, IssueType type,
            String description, Long characterId, String characterName,
            Object expectedValue, Object actualValue, String suggestion) {
        return new ValidationIssue(
            severity,
            type.name(),
            description,
            null,
            characterId,
            characterName,
            suggestion,
            expectedValue,
            actualValue
        );
    }
}