package com.myagent.novelmate.application.dto.system;

import com.myagent.novelmate.domain.worldrule.WorldRule;

import java.time.Instant;

public record WorldRuleResponse(
    Long id,
    Long novelId,
    String ruleName,
    String ruleType,
    String description,
    String constraints,
    String violationConsequences,
    Instant createdAt,
    Instant updatedAt
) {
    public static WorldRuleResponse fromEntity(WorldRule rule) {
        return new WorldRuleResponse(
            rule.getId(),
            rule.getNovel().getId(),
            rule.getRuleName(),
            rule.getRuleType(),
            rule.getDescription(),
            rule.getConstraints(),
            rule.getViolationConsequences(),
            rule.getCreatedAt(),
            rule.getUpdatedAt()
        );
    }
}