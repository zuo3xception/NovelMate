package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

public record BattleSceneRequest(
    List<Long> participantIds,  // 参战角色ID
    String sceneType,           // 单挑, 群战, 战争
    String context,             // 战斗背景
    String intensity,           // low, medium, high
    Integer targetWordCount
) {}