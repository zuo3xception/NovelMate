package com.myagent.novelmate.domain.interest;

import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.conflict.PlotConflict;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;

/**
 * 角色利益关系实体
 * 用于定义角色之间的利益关系
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "character_interest_relations", indexes = {
    @Index(name = "idx_cir_character1", columnList = "character1_id"),
    @Index(name = "idx_cir_character2", columnList = "character2_id"),
    @Index(name = "idx_cir_conflict", columnList = "conflict_id")
})
@Comment("角色利益关系表 - 定义角色之间的利益关系")
public class CharacterInterestRelation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("关系ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character1_id", nullable = false)
    @Comment("角色1ID")
    private Character character1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character2_id", nullable = false)
    @Comment("角色2ID")
    private Character character2;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Comment("关系类型：ALIGNED-利益一致，OPPOSED-利益对立，COMPLEMENTARY-互补，CONFLICTING-冲突")
    private RelationType relationType;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(length = 20)
    @Comment("强度等级：WEAK-弱，MEDIUM-中，STRONG-强")
    private StrengthLevel strength = StrengthLevel.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(length = 20)
    @Comment("稳定性等级：STABLE-稳定，UNSTABLE-不稳定，VOLATILE-易变")
    private StabilityLevel stability = StabilityLevel.STABLE;

    @Column(columnDefinition = "TEXT")
    @Comment("关系描述")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conflict_id")
    @Comment("关联的情节冲突ID")
    private PlotConflict conflict;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}