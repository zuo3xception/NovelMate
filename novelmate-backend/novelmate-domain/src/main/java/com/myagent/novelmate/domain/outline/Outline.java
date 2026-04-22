package com.myagent.novelmate.domain.outline;

import com.myagent.novelmate.domain.character.Character;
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

@Entity
@Table(name = "outlines",
       indexes = {
           @Index(name = "idx_outline_novel_id", columnList = "novel_id"),
           @Index(name = "idx_outline_parent_id", columnList = "parent_id")
       })
@Comment("大纲表")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Outline {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("大纲ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    @Comment("所属小说ID")
    private Novel novel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    @Comment("父节点ID")
    private Outline parent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "volume_id")
    @Comment("关联卷ID")
    private Volume volume;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private OutlineType type = OutlineType.VOLUME;

    @Column(nullable = false, length = 200)
    @Comment("大纲标题")
    private String title;

    @Column(columnDefinition = "TEXT")
    @Comment("大纲内容")
    private String content;

    @Column(name = "sort_order")
    @Comment("排序序号")
    private Integer sortOrder;

    @Column(name = "start_chapter_number")
    @Comment("起始章节号")
    private Integer startChapterNumber;

    @Column(name = "end_chapter_number")
    @Comment("结束章节号")
    private Integer endChapterNumber;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Outline> children = new ArrayList<>();

    @OneToMany(mappedBy = "outline", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @Builder.Default
    private List<OutlineCharacter> outlineCharacters = new ArrayList<>();

    public List<Character> getCharacters() {
        return outlineCharacters.stream()
                .map(OutlineCharacter::getCharacter)
                .toList();
    }

    public void addCharacter(Character character) {
        OutlineCharacter oc = OutlineCharacter.builder()
                .outline(this)
                .character(character)
                .build();
        outlineCharacters.add(oc);
    }

    public void clearCharacters() {
        outlineCharacters.clear();
    }
}