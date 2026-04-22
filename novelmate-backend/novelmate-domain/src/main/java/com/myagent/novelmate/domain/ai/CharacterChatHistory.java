package com.myagent.novelmate.domain.ai;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.Instant;

/**
 * 角色对话历史实体
 * 记录用户与 AI 扮演角色的对话
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "character_chat_history", indexes = {
    @Index(name = "idx_chat_novel_id", columnList = "novel_id"),
    @Index(name = "idx_chat_character_id", columnList = "character_id")
})
@Comment("角色对话历史表 - 记录用户与AI扮演角色的对话")
public class CharacterChatHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("对话记录ID")
    private Long id;

    @Column(nullable = false)
    @Comment("小说ID")
    private Long novelId;

    @Column(nullable = false)
    @Comment("角色ID")
    private Long characterId;

    @Column(nullable = false, columnDefinition = "TEXT")
    @Comment("用户消息")
    private String userMessage;

    @Column(nullable = false, columnDefinition = "TEXT")
    @Comment("角色回复")
    private String characterResponse;

    @Column(columnDefinition = "TEXT")
    @Comment("上下文摘要")
    private String contextSummary;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}