package com.myagent.novelmate.domain.inspiration;

import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.novel.Novel;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import java.time.Instant;

@Entity
@Table(name = "inspiration_links", indexes = {
    @Index(name = "idx_il_inspiration_id", columnList = "inspiration_id"),
    @Index(name = "idx_il_novel_id", columnList = "novel_id")
})
@Comment("灵感关联表")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InspirationLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("关联ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inspiration_id", nullable = false)
    @Comment("灵感")
    private Inspiration inspiration;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id")
    @Comment("关联小说")
    private Novel novel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id")
    @Comment("关联章节")
    private Chapter chapter;

    @Column(name = "link_type", length = 20)
    @Comment("关联类型：MAIN-主要, SECONDARY-次要, POTENTIAL-潜在")
    @Builder.Default
    private String linkType = "MAIN";

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}