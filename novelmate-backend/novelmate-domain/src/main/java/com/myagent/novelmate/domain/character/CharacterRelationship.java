package com.myagent.novelmate.domain.character;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

@Entity
@Table(name = "character_relationships",
       indexes = {
           @Index(name = "idx_rel_character_id", columnList = "character_id"),
           @Index(name = "idx_rel_related_id", columnList = "related_character_id")
       })
@Comment("角色关系表")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CharacterRelationship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("关系ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    @Comment("角色ID")
    private Character character;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "related_character_id", nullable = false)
    @Comment("关联角色ID")
    private Character relatedCharacter;

    @Column(name = "relationship_type", nullable = false, length = 50)
    @Comment("关系类型")
    private String relationshipType;

    @Column(columnDefinition = "TEXT")
    @Comment("关系描述")
    private String description;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;
}