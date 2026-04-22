package com.myagent.novelmate.domain.worldrule;

import com.myagent.novelmate.domain.novel.Novel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;

/**
 * 天道规则实体
 * 用于定义小说世界观中的天道规则、法则、禁忌等
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "world_rules", indexes = {
    @Index(name = "idx_worldrule_novel_id", columnList = "novel_id")
})
@Comment("天道规则表 - 定义世界观中的天道规则、法则、禁忌")
public class WorldRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("规则ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    @Comment("所属小说ID")
    private Novel novel;

    @Column(nullable = false, length = 100)
    @Comment("规则名称")
    private String ruleName;

    @Column(length = 50)
    @Comment("规则类型：LAW-法则，TABOO-禁忌，PRINCIPLE-原理，LIMITATION-限制")
    private String ruleType;

    @Column(columnDefinition = "TEXT")
    @Comment("规则描述")
    private String description;

    @Column(columnDefinition = "TEXT")
    @Comment("约束条件")
    private String constraints;

    @Column(columnDefinition = "TEXT")
    @Comment("违反后果")
    private String violationConsequences;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}