package com.myagent.novelmate.domain.combat;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

/**
 * 技能类型枚举
 * 定义技能的分类
 */
public enum SkillType {
    /**
     * 攻击技能
     */
    ATTACK("攻击", "造成伤害的技能"),

    /**
     * 防御技能
     */
    DEFENSE("防御", "减少或抵挡伤害的技能"),

    /**
     * 辅助技能
     */
    SUPPORT("辅助", "提供增益效果或辅助功能的技能"),

    /**
     * 控制技能
     */
    CONTROL("控制", "限制对手行动的技能"),

    /**
     * 恢复技能
     */
    HEAL("恢复", "恢复生命值或其他属性的技能"),

    /**
     * 特殊技能
     */
    SPECIAL("特殊", "具有独特效果的技能")
    ;

    private final String displayName;
    private final String description;

    SkillType(String displayName, String description) {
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