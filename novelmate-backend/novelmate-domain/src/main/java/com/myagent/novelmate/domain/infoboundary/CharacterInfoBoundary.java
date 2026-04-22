package com.myagent.novelmate.domain.infoboundary;

import com.myagent.novelmate.domain.character.Character;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;
import java.time.LocalDateTime;

/**
 * 角色信息边界实体
 * 用于定义角色知道的信息和不知道的信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "character_info_boundaries", indexes = {
    @Index(name = "idx_ib_character_id", columnList = "character_id")
})
@Comment("角色信息边界表 - 定义角色的信息认知范围")
public class CharacterInfoBoundary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("边界ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    @Comment("角色ID")
    private Character character;

    @Column(nullable = false, length = 100)
    @Comment("信息类型：秘密/事件/人物关系/地点/物品等")
    private String infoType;

    @Column(nullable = false, columnDefinition = "TEXT")
    @Comment("信息内容")
    private String infoContent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Comment("信息状态：KNOWS-已知，UNKNOWN-未知，PARTIAL-部分已知，MISINFORMED-误解")
    private InfoStatus infoStatus;

    @Column
    @Comment("获取时间（故事时间线）")
    private LocalDateTime acquiredAt;

    @Column(length = 200)
    @Comment("信息来源")
    private String source;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}