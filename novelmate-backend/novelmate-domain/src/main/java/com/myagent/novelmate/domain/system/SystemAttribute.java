package com.myagent.novelmate.domain.system;

import com.myagent.novelmate.domain.novel.Novel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 系统数值属性定义
 * 用于定义小说世界观中的基础数值属性（如灵力值、战斗力、寿命等）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "system_attributes", indexes = {
    @Index(name = "idx_attr_novel_id", columnList = "novel_id")
})
@Comment("系统数值属性表 - 定义世界观中的基础数值属性")
public class SystemAttribute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("属性ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    @Comment("所属小说ID")
    private Novel novel;

    @Column(nullable = false, length = 100)
    @Comment("属性名称")
    private String name;

    @Column(columnDefinition = "TEXT")
    @Comment("属性描述")
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    @Comment("基础值")
    @Builder.Default
    private BigDecimal baseValue = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    @Comment("最大值上限")
    private BigDecimal maxValue;

    @Column(columnDefinition = "TEXT")
    @Comment("成长公式表达式")
    private String growthFormula;

    @Column(length = 20)
    @Comment("显示单位")
    private String displayUnit;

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