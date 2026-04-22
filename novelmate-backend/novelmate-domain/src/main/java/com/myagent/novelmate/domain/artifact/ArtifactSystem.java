package com.myagent.novelmate.domain.artifact;

import com.myagent.novelmate.domain.novel.Novel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * 法宝体系定义
 * 用于定义小说世界观中的法宝分类和等级体系
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "artifact_systems", indexes = {
    @Index(name = "idx_artifact_sys_novel_id", columnList = "novel_id")
})
@Comment("法宝体系表 - 定义世界观中的法宝分类和等级体系")
public class ArtifactSystem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("体系ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    @Comment("所属小说ID")
    private Novel novel;

    @Column(nullable = false, length = 100)
    @Comment("体系名称")
    private String name;

    @Column(columnDefinition = "TEXT")
    @Comment("等级体系描述（如：凡品、灵品、仙品等）")
    private String gradeSystem;

    @Column(columnDefinition = "TEXT")
    @Comment("体系描述")
    private String description;

    @OneToMany(mappedBy = "artifactSystem", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Artifact> artifacts = new ArrayList<>();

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