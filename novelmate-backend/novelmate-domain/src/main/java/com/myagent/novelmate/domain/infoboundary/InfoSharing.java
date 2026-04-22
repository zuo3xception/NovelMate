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
 * 信息共享关系实体
 * 用于定义角色之间的信息共享关系
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "info_sharing", indexes = {
    @Index(name = "idx_is_from_character", columnList = "from_character_id"),
    @Index(name = "idx_is_to_character", columnList = "to_character_id"),
    @Index(name = "idx_is_info_boundary", columnList = "info_boundary_id")
})
@Comment("信息共享关系表 - 定义角色之间的信息共享关系")
public class InfoSharing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("共享记录ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_character_id", nullable = false)
    @Comment("分享者角色ID")
    private Character fromCharacter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_character_id", nullable = false)
    @Comment("接收者角色ID")
    private Character toCharacter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "info_boundary_id", nullable = false)
    @Comment("信息边界ID")
    private CharacterInfoBoundary infoBoundary;

    @Column
    @Comment("共享时间（故事时间线）")
    private LocalDateTime sharedAt;

    @Column(length = 100)
    @Comment("共享方式：直接告知/意外发现/推断/传闻等")
    private String method;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}