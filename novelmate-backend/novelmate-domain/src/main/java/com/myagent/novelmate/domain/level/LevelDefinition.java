package com.myagent.novelmate.domain.level;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * 等级定义
 * 用于定义等级体系中各个等级的具体属性和要求
 * FR-085: 设置各级升级条件（经验、资源）
 * FR-086: 定义升级后属性成长规则
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "level_definitions", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"level_system_id", "level_order"}, name = "uk_level_system_order")
})
@Comment("等级定义表 - 定义等级体系中的各个等级")
public class LevelDefinition {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    @Comment("等级定义ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "level_system_id", nullable = false)
    @Comment("所属等级体系ID")
    private LevelSystem levelSystem;

    @Column(name = "level_name", nullable = false, length = 100)
    @Comment("等级名称")
    private String levelName;

    @Column(name = "level_order", nullable = false)
    @Comment("等级顺序（从低到高）")
    private Integer levelOrder;

    @Column(columnDefinition = "TEXT")
    @Comment("等级描述")
    private String description;

    @Column(nullable = false)
    @Comment("升级所需经验值")
    @Builder.Default
    private Long requiredExperience = 0L;

    @Column(columnDefinition = "TEXT")
    @Comment("升级所需资源（JSON格式）")
    private String requiredResources;

    @Column(columnDefinition = "TEXT")
    @Comment("升级条件描述")
    private String upgradeConditions;

    @Column(columnDefinition = "TEXT")
    @Comment("升级后解锁的能力")
    private String unlockedAbilities;

    @Column(columnDefinition = "TEXT")
    @Comment("属性成长规则（JSON格式，如：{\"strength\": 10, \"agility\": 5}）")
    private String attributeGrowthRules;

    @Column
    @Comment("称号")
    private String title;

    @Column
    @Comment("等级图标URL")
    private String iconUrl;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    /**
     * 获取属性成长规则Map
     * FR-086: 定义升级后属性成长规则
     */
    public Map<String, Integer> getAttributeGrowthMap() {
        if (attributeGrowthRules == null || attributeGrowthRules.isEmpty()) {
            return new HashMap<>();
        }
        // 简单的JSON解析（实际应用中可使用Jackson等库）
        Map<String, Integer> result = new HashMap<>();
        String content = attributeGrowthRules.replace("{", "").replace("}", "").replace("\"", "");
        String[] pairs = content.split(",");
        for (String pair : pairs) {
            String[] keyValue = pair.trim().split(":");
            if (keyValue.length == 2) {
                try {
                    result.put(keyValue[0].trim(), Integer.parseInt(keyValue[1].trim()));
                } catch (NumberFormatException ignored) {
                    // 忽略解析错误
                }
            }
        }
        return result;
    }
}