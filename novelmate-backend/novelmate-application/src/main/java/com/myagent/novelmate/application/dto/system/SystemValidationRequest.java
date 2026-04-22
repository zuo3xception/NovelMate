package com.myagent.novelmate.application.dto.system;

import java.util.List;

/**
 * 系统校验请求
 * 用于校验章节内容是否与系统设定一致
 */
public record SystemValidationRequest(
    String content,
    List<Long> characterIds,
    String validationType,
    CombatValidationRequest combatRequest,
    CultivationBreakthroughRequest cultivationRequest
) {
    /**
     * 战斗场景校验请求
     */
    public record CombatValidationRequest(
        Long attackerId,
        Long defenderId,
        String attackerSkill,
        String defenderSkill,
        String combatDescription
    ) {}

    /**
     * 修炼突破校验请求
     */
    public record CultivationBreakthroughRequest(
        Long characterId,
        Long targetRealmId,
        String breakthroughDescription
    ) {}
}