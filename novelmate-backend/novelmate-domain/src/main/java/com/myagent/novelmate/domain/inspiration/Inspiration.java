package com.myagent.novelmate.domain.inspiration;

import com.myagent.novelmate.domain.novel.Novel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * 灵感实体
 * <p>
 * 用于收集和整理创作灵感，支持多种来源和类型。
 * 灵感可以来源于书籍、影视、音乐、生活等，帮助作者激发创作思路。
 * </p>
 *
 * @author NovelMate
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "inspirations",
       indexes = @Index(name = "idx_inspiration_novel_id", columnList = "novel_id"))
@Comment("灵感表 - 收集创作灵感素材")
@EntityListeners(AuditingEntityListener.class)
public class Inspiration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("灵感ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    @Comment("所属小说ID")
    private Novel novel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Comment("灵感类型：IDEA-想法，QUOTE-引用，SCENE-场景，CHARACTER-角色，SETTING-设定，PLOT-情节，OTHER-其他")
    @Builder.Default
    private InspirationType type = InspirationType.OTHER;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type")
    @Comment("灵感来源：BOOK-书籍，MOVIE-影视，MUSIC-音乐，LIFE-生活，DREAM-梦境，CHAT-聊天，OTHER-其他")
    private InspirationSource source;

    @Column(nullable = false, length = 200)
    @Comment("灵感标题")
    private String title;

    @Column(columnDefinition = "TEXT")
    @Comment("灵感内容详情")
    private String content;

    @Column(columnDefinition = "JSON")
    @Comment("标签集合，JSON格式存储")
    @JdbcTypeCode(SqlTypes.JSON)
    @Builder.Default
    private Map<String, Object> tags = new HashMap<>();

    @Column(columnDefinition = "JSON")
    @Comment("扩展元数据，JSON格式存储")
    @JdbcTypeCode(SqlTypes.JSON)
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    @Column(name = "image_url", length = 500)
    @Comment("相关图片URL")
    private String imageUrl;

    @Column(name = "reference_url", length = 500)
    @Comment("参考链接URL")
    private String referenceUrl;

    @Column(name = "is_archived")
    @Comment("是否已归档：true-已归档，false-未归档")
    @Builder.Default
    private Boolean archived = false;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;
}