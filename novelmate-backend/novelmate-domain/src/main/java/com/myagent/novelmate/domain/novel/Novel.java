package com.myagent.novelmate.domain.novel;

import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.user.User;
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
 * 小说实体
 */
@Entity
@Table(name = "novels",
       indexes = {
           @Index(name = "idx_novel_user_id", columnList = "user_id"),
           @Index(name = "idx_novel_status", columnList = "status"),
           @Index(name = "idx_novel_user_title", columnList = "user_id, title", unique = true)
       })
@Comment("小说表")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Novel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("小说ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @Comment("作者用户ID")
    private User user;

    @Column(nullable = false, length = 200)
    @Comment("小说标题，同一用户下唯一")
    private String title;

    @Column(length = 50)
    @Comment("小说类型/题材，如玄幻、都市、言情")
    private String genre;

    @Column(columnDefinition = "TEXT")
    @Comment("小说简介/大纲")
    private String synopsis;

    @Column(name = "target_word_count")
    @Comment("目标字数")
    private Integer targetWordCount;

    @Column(name = "current_word_count", nullable = false)
    @Comment("当前字数，所有章节累计")
    @Builder.Default
    private Integer currentWordCount = 0;

    @Enumerated(EnumType.STRING)
    @Comment("小说状态：DRAFT-草稿，ONGOING-连载中，COMPLETED-已完结，PAUSED-已暂停")
    @Builder.Default
    private NovelStatus status = NovelStatus.DRAFT;

    @Column(name = "cover_image", length = 255)
    @Comment("封面图片URL")
    private String coverImage;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;

    @OneToMany(mappedBy = "novel", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Chapter> chapters = new ArrayList<>();
}