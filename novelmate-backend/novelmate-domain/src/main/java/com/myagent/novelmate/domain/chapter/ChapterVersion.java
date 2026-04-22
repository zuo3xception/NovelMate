package com.myagent.novelmate.domain.chapter;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * 章节版本实体
 */
@Entity
@Table(name = "chapter_versions",
       indexes = @Index(name = "idx_version_chapter_id", columnList = "chapter_id"))
@Comment("章节版本表")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChapterVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("版本ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id", nullable = false)
    @Comment("所属章节ID")
    private Chapter chapter;

    @Column(name = "version_number", nullable = false)
    @Comment("版本号")
    private Integer versionNumber;

    @Column(nullable = false, length = 200)
    @Comment("版本标题")
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    @Comment("版本内容快照")
    private String contentSnapshot;

    @Column(name = "word_count")
    @Comment("版本字数")
    private Integer wordCount;

    @Column(length = 500)
    @Comment("版本备注")
    private String note;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;
}