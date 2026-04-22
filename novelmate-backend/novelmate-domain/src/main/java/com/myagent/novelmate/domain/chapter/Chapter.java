package com.myagent.novelmate.domain.chapter;

import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.domain.volume.Volume;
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
 * 章节实体
 */
@Entity
@Table(name = "chapters",
       indexes = {
           @Index(name = "idx_chapter_novel_id", columnList = "novel_id"),
           @Index(name = "idx_chapter_novel_number", columnList = "novel_id, chapter_number", unique = true)
       })
@Comment("章节表")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Chapter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("章节ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    @Comment("所属小说ID")
    private Novel novel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "volume_id")
    @Comment("所属卷ID，可为空表示未分卷")
    private Volume volume;

    @Column(name = "chapter_number", nullable = false)
    @Comment("章节编号，同一小说下唯一")
    private Integer chapterNumber;

    @Column(nullable = false, length = 200)
    @Comment("章节标题")
    private String title;

    @Column(columnDefinition = "TEXT")
    @Comment("章节内容")
    private String content;

    @Column(name = "word_count", nullable = false)
    @Comment("章节字数")
    @Builder.Default
    private Integer wordCount = 0;

    @Enumerated(EnumType.STRING)
    @Comment("章节状态：DRAFT-草稿，WRITTEN-已写完，REVISED-已修订")
    @Builder.Default
    private ChapterStatus status = ChapterStatus.DRAFT;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;

    @OneToMany(mappedBy = "chapter", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<ChapterVersion> versions = new ArrayList<>();

    public void updateWordCount() {
        if (content != null) {
            // 去除HTML标签后再计算字数
            String plainText = content.replaceAll("<[^>]*>", "").replaceAll("\\s+", "");
            this.wordCount = plainText.length();
        } else {
            this.wordCount = 0;
        }
    }
}