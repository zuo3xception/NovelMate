package com.myagent.novelmate.domain.interest;

import com.myagent.novelmate.domain.character.Character;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;

/**
 * 角色利益诉求实体
 * 用于定义角色的利益诉求和目标
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "character_interests", indexes = {
    @Index(name = "idx_ci_character_id", columnList = "character_id")
})
@Comment("角色利益诉求表 - 定义角色的利益诉求和目标")
public class CharacterInterest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("诉求ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    @Comment("角色ID")
    private Character character;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    @Comment("诉求类型：MATERIAL-物质，SOCIAL-社会地位，EMOTIONAL-情感，KNOWLEDGE-知识，POWER-权力，SURVIVAL-生存")
    private InterestType interestType;

    @Column(nullable = false, length = 200)
    @Comment("诉求名称")
    private String name;

    @Column(columnDefinition = "TEXT")
    @Comment("诉求描述")
    private String description;

    @Builder.Default
    @Column
    @Comment("优先级（1-10，数值越大优先级越高）")
    private Integer priority = 5;

    @Builder.Default
    @Column
    @Comment("是否已达成")
    private Boolean isAchieved = false;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}