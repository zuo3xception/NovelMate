package com.myagent.novelmate.domain.volume;

import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.novel.Novel;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * 卷实体
 * 小说分卷，用于组织章节
 */
@Entity
@Table(name = "volumes",
       indexes = {
           @Index(name = "idx_volume_novel_id", columnList = "novel_id"),
           @Index(name = "idx_novel_volume_number", columnList = "novel_id, volume_number", unique = true)
       })
@Comment("卷表")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Volume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("卷ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    @Comment("所属小说ID")
    private Novel novel;

    @Column(name = "volume_number", nullable = false)
    @Comment("卷序号，同一小说下唯一")
    private Integer volumeNumber;

    @Column(nullable = false, length = 100)
    @Comment("卷名，如 第一卷：风云初起")
    private String title;

    @Column(columnDefinition = "TEXT")
    @Comment("卷简介")
    private String description;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;

    @OneToMany(mappedBy = "volume", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Chapter> chapters = new ArrayList<>();
}