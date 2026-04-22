package com.myagent.novelmate.domain.system;

import com.myagent.novelmate.domain.character.Character;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 角色数值实例
 * 记录角色在各系统属性上的具体数值
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "character_stats", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"character_id", "attribute_id"}, name = "uk_character_attribute")
})
@Comment("角色数值表 - 记录角色在各系统属性上的具体数值")
public class CharacterStat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("数值ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    @Comment("角色ID")
    private Character character;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attribute_id", nullable = false)
    @Comment("系统属性ID")
    private SystemAttribute attribute;

    @Column(nullable = false, precision = 10, scale = 2)
    @Comment("当前数值")
    @Builder.Default
    private BigDecimal currentValue = BigDecimal.ZERO;

    @Column(name = "computed_at")
    @Comment("计算时间")
    private Instant computedAt;

    @PrePersist
    protected void onCreate() {
        computedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        computedAt = Instant.now();
    }
}