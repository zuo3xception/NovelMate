package com.myagent.novelmate.domain.world;

import com.myagent.novelmate.domain.novel.Novel;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

@Entity
@Table(name = "world_elements",
       indexes = {
           @Index(name = "idx_world_novel_id", columnList = "novel_id"),
           @Index(name = "idx_world_type", columnList = "type")
       })
@Comment("世界观元素表")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorldElement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("元素ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    @Comment("所属小说ID")
    private Novel novel;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private WorldElementType type = WorldElementType.OTHER;

    @Column(nullable = false, length = 200)
    @Comment("元素名称")
    private String name;

    @Column(columnDefinition = "TEXT")
    @Comment("元素描述")
    private String description;

    @Column(columnDefinition = "JSON")
    @Comment("元数据JSON")
    private String metadata;

    @Column(length = 255)
    @Comment("图片URL")
    private String imageUrl;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;
}