package com.myagent.novelmate.domain.character;

import com.myagent.novelmate.domain.novel.Novel;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "characters",
       indexes = @Index(name = "idx_character_novel_id", columnList = "novel_id"))
@Comment("角色表")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Character {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("角色ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    @Comment("所属小说ID")
    private Novel novel;

    @Column(nullable = false, length = 100)
    @Comment("角色名称")
    private String name;

    @Column(length = 50)
    @Comment("年龄")
    private String age;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Gender gender = Gender.UNKNOWN;

    @Column(length = 200)
    @Comment("身份")
    private String identity;

    @Column(columnDefinition = "TEXT")
    @Comment("性格描述")
    private String personality;

    @Column(columnDefinition = "TEXT")
    @Comment("外貌描述")
    private String appearance;

    @Column(columnDefinition = "TEXT")
    @Comment("背景故事")
    private String background;

    @Column(length = 255)
    @Comment("头像URL")
    private String avatar;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;

    @OneToMany(mappedBy = "character", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<CharacterRelationship> relationships = new ArrayList<>();

    @OneToMany(mappedBy = "character", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<CharacterAppearance> appearances = new ArrayList<>();
}