package com.myagent.novelmate.domain.outline;

import com.myagent.novelmate.domain.character.Character;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;

@Entity
@Table(name = "outline_characters",
       indexes = {
           @Index(name = "idx_outline_char_outline_id", columnList = "outline_id"),
           @Index(name = "idx_outline_char_character_id", columnList = "character_id")
       },
       uniqueConstraints = @UniqueConstraint(name = "uk_outline_character", columnNames = {"outline_id", "character_id"}))
@Comment("大纲角色关联表")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutlineCharacter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("关联ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "outline_id", nullable = false)
    @Comment("大纲ID")
    private Outline outline;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    @Comment("角色ID")
    private Character character;
}