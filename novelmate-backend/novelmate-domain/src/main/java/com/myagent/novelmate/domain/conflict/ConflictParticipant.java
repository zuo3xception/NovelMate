package com.myagent.novelmate.domain.conflict;

import com.myagent.novelmate.domain.character.Character;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;

/**
 * 冲突参与方实体
 * 记录参与冲突的角色及其立场
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "conflict_participants", indexes = {
    @Index(name = "idx_participant_conflict_id", columnList = "conflict_id"),
    @Index(name = "idx_participant_character_id", columnList = "character_id")
})
@Comment("冲突参与方表 - 记录参与冲突的角色及其立场")
public class ConflictParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("参与方ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conflict_id", nullable = false)
    @Comment("冲突ID")
    private PlotConflict conflict;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id")
    @Comment("参与角色ID")
    private Character character;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Comment("立场：PROTAGONIST-主角方，ANTAGONIST-对立面，NEUTRAL-中立，BYSTANDER-旁观者")
    private ParticipantSide side;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}