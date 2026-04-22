package com.myagent.novelmate.domain.cultivation;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * 修炼功法实体 (FR-091)
 */
@Entity
@Table(name = "cultivation_techniques",
       indexes = @Index(name = "idx_technique_system_id", columnList = "system_id"))
@Comment("修炼功法库")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CultivationTechnique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("功法ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "system_id")
    @Comment("所属修炼体系ID")
    private CultivationSystem system;

    @Column(nullable = false, length = 100)
    @Comment("功法名称")
    private String name;

    @Column(length = 50)
    @Comment("功法等级")
    private String grade;  // 天阶、地阶、玄阶、黄阶等

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    @Comment("功法类型")
    private TechniqueType type;  // ATTACK, DEFENSE, SUPPORT, SPECIAL

    @Column(columnDefinition = "TEXT")
    @Comment("功法效果描述")
    private String effect;

    @Column(columnDefinition = "TEXT")
    @Comment("修炼要求")
    private String requirements;  // 境界要求、资源要求等

    @Column(columnDefinition = "TEXT")
    @Comment("修炼方法")
    private String cultivationMethod;

    @Column(name = "min_realm_level")
    @Comment("最低境界等级要求")
    private Integer minRealmLevel;

    @Column(name = "max_realm_level")
    @Comment("最高可修炼境界")
    private Integer maxRealmLevel;

    @Column(length = 255)
    @Comment("资源需求")
    private String resourceRequirements;

    @Column(columnDefinition = "TEXT")
    @Comment("特殊效果")
    private String specialEffects;

    @Builder.Default
    @Column(name = "is_public")
    private Boolean isPublic = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    public enum TechniqueType {
        ATTACK,     // 攻击类
        DEFENSE,    // 防御类
        SUPPORT,    // 辅助类
        MOVEMENT,   // 身法类
        SPECIAL     // 特殊类
    }
}