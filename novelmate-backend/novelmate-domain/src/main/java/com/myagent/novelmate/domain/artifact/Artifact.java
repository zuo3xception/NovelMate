package com.myagent.novelmate.domain.artifact;

import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.novel.Novel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;

/**
 * 法宝实体
 * 用于定义小说世界观中的具体法宝
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "artifacts", indexes = {
    @Index(name = "idx_artifact_novel_id", columnList = "novel_id"),
    @Index(name = "idx_artifact_owner", columnList = "owner_character_id")
})
@Comment("法宝表 - 定义世界观中的法宝物品")
public class Artifact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("法宝ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    @Comment("所属小说ID")
    private Novel novel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "artifact_system_id")
    @Comment("法宝体系ID")
    private ArtifactSystem artifactSystem;

    @Column(nullable = false, length = 100)
    @Comment("法宝名称")
    private String name;

    @Column(length = 50)
    @Comment("法宝等级/品阶")
    private String grade;

    @Column(length = 50)
    @Comment("法宝类型")
    private String artifactType;

    @Column(columnDefinition = "TEXT")
    @Comment("法宝效果描述")
    private String effects;

    @Column(columnDefinition = "TEXT")
    @Comment("使用要求/条件")
    private String requirements;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_character_id")
    @Comment("持有者角色ID")
    private Character owner;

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