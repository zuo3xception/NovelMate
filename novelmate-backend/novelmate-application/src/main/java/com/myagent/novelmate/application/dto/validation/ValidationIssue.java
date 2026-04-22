package com.myagent.novelmate.application.dto.validation;

/**
 * 校验问题项
 */
public record ValidationIssue(
    String issueType,
    String severity,
    String description,
    String location,
    String affectedCharacter,
    String affectedElement,
    String evidence,
    String suggestion
) {
    /**
     * 问题严重程度
     */
    public enum Severity {
        LOW,
        MEDIUM,
        HIGH,
        CRITICAL
    }

    /**
     * 问题类型
     */
    public enum IssueType {
        NAME_INCONSISTENCY,
        PERSONALITY_SHIFT,
        RELATIONSHIP_CHANGE,
        ABILITY_CHANGE,
        AGE_INCONSISTENCY,
        APPEARANCE_CHANGE,
        BACKGROUND_CONFLICT,
        OUTLINE_DEVIATION,
        PLOT_HOLE,
        TIMELINE_ERROR,
        WORLD_RULE_VIOLATION,
        MISSING_ELEMENT,
        UNRESOLVED_REFERENCE
    }
}