package com.myagent.novelmate.domain.cultivation;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;

/**
 * 修炼境界定义
 * 用于定义修炼体系中的各个境界（如炼气、筑基、金丹等）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "cultivation_realms", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"cultivation_system_id", "realm_order"}, name = "uk_system_order")
})
@Comment("修炼境界表 - 定义修炼体系中的各个境界")
public class CultivationRealm {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    @Comment("境界ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cultivation_system_id", nullable = false)
    @Comment("所属修炼体系ID")
    private CultivationSystem cultivationSystem;

    @Column(name = "realm_name", nullable = false, length = 100)
    @Comment("境界名称")
    private String realmName;

    @Column(name = "realm_order", nullable = false)
    @Comment("境界顺序（从低到高）")
    private Integer realmOrder;

    @Column(columnDefinition = "TEXT")
    @Comment("境界描述")
    private String description;

    @Column(columnDefinition = "TEXT")
    @Comment("晋升条件/要求")
    private String requirements;

    @Column(columnDefinition = "TEXT")
    @Comment("该境界可获得的能力")
    private String abilities;

    @Column
    @Comment("寿命加成（年）")
    @Builder.Default
    private Integer lifespanBonus = 0;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}