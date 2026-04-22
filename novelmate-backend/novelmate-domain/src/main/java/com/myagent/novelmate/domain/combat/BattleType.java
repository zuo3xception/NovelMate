package com.myagent.novelmate.domain.combat;

/**
 * 战斗类型枚举
 * 定义小说世界观中的战斗类型
 */
public enum BattleType {
    /**
     * 回合制战斗
     * 双方轮流行动，每回合可使用技能或道具
     */
    TURN_BASED("回合制", "双方轮流行动，每回合可使用技能或道具"),

    /**
     * 实时战斗
     * 战斗过程持续进行，需即时反应和决策
     */
    REAL_TIME("实时战斗", "战斗过程持续进行，需即时反应和决策"),

    /**
     * 力量对比
     * 基于数值对比决定胜负，无详细过程
     */
    POWER_COMPARISON("力量对比", "基于数值对比决定胜负，无详细过程"),

    /**
     * 混合模式
     * 结合多种战斗类型的混合战斗模式
     */
    HYBRID("混合模式", "结合多种战斗类型的混合战斗模式")
    ;

    private final String displayName;
    private final String description;

    BattleType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}