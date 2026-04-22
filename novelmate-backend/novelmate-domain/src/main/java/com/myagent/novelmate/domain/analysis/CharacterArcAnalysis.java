package com.myagent.novelmate.domain.analysis;

import com.myagent.novelmate.domain.character.Character;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import java.time.Instant;

@Entity
@Table(name = "character_arc_analyses", indexes = {
    @Index(name = "idx_caa_character_id", columnList = "character_id")
})
@Comment("角色弧光分析")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CharacterArcAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("分析ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    @Comment("关联角色")
    private Character character;

    @Column(name = "arc_type", columnDefinition = "TEXT")
    @Comment("弧光类型：成长型、堕落型、平坦型、复杂型")
    private String arcType;

    @Column(name = "initial_state", columnDefinition = "TEXT")
    @Comment("初始状态描述")
    private String initialState;

    @Column(columnDefinition = "TEXT")
    @Comment("转折点 JSON 数组")
    private String turningPoints;

    @Column(name = "final_state", columnDefinition = "TEXT")
    @Comment("最终状态描述")
    private String finalState;

    @Column(columnDefinition = "TEXT")
    @Comment("成长轨迹分析")
    private String growthAnalysis;

    @Column(name = "key_events", columnDefinition = "TEXT")
    @Comment("关键变化事件 JSON 数组")
    private String keyEvents;

    @Column(name = "analyzed_at")
    @Comment("分析时间")
    private Instant analyzedAt;

    @PrePersist
    protected void onCreate() {
        analyzedAt = Instant.now();
    }
}