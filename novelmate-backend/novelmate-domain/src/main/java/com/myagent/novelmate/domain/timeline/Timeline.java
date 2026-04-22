package com.myagent.novelmate.domain.timeline;

import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.domain.character.Character;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;

/**
 * 时间线实体
 * 用于管理故事或角色的时间线
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "timelines", indexes = {
    @Index(name = "idx_timeline_novel_id", columnList = "novel_id"),
    @Index(name = "idx_timeline_character_id", columnList = "character_id")
})
@Comment("时间线表 - 管理故事或角色的时间线")
public class Timeline {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("时间线ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    @Comment("所属小说ID")
    private Novel novel;

    @Column(nullable = false, length = 200)
    @Comment("时间线名称")
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Comment("时间线类型：MAIN-主线，CHARACTER-角色线，LOCATION-地点线，EVENT-事件线")
    private TimelineType timelineType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id")
    @Comment("关联角色ID（仅角色时间线需要）")
    private Character character;

    @Column(columnDefinition = "TEXT")
    @Comment("时间线描述")
    private String description;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}