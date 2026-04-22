package com.myagent.novelmate.application.dto.analysis;

public record BreakthroughSceneRequest(
    Long characterId,
    String fromRealm,           // 当前境界
    String toRealm,             // 目标境界
    String breakthroughType,    // 顿悟, 冲关, 渡劫
    String context,
    Integer targetWordCount
) {}