package com.myagent.novelmate.domain.ai;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;

/**
 * 参考作品实体
 * 用于存储仿写参考的作品信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "reference_works", indexes = {
    @Index(name = "idx_rw_user_id", columnList = "user_id"),
    @Index(name = "idx_rw_genre", columnList = "genre")
})
@Comment("参考作品表 - 存储仿写参考的作品信息")
public class ReferenceWork {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("作品ID")
    private Long id;

    @Column(nullable = false)
    @Comment("用户ID")
    private Long userId;

    @Column(nullable = false, length = 200)
    @Comment("作品标题")
    private String title;

    @Column(length = 100)
    @Comment("作者名")
    private String author;

    @Column(length = 50)
    @Comment("题材类型")
    private String genre;

    @Column(columnDefinition = "TEXT")
    @Comment("作品描述")
    private String description;

    @Column(columnDefinition = "JSON")
    @Comment("风格标签列表（JSON格式）")
    private String styleTags;

    @Column(columnDefinition = "TEXT")
    @Comment("样例文本")
    private String sampleText;

    @Column(length = 100)
    @Comment("向量库中的embedding ID")
    private String embeddingId;

    @Builder.Default
    @Column
    @Comment("是否公开：true-公开，false-私有")
    private Boolean isPublic = false;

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