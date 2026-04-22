package com.myagent.novelmate.domain.knowledge;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * QA问答记录实体
 * 用于存储用户与AI的问答历史
 */
@Entity
@Table(name = "qa_records", indexes = {
    @Index(name = "idx_qa_user_id", columnList = "user_id"),
    @Index(name = "idx_qa_created_at", columnList = "created_at")
})
@Comment("QA问答记录表 - 存储用户与AI的问答历史")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QARecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("记录ID")
    private Long id;

    @Column(nullable = false)
    @Comment("用户ID")
    private Long userId;

    @Column(columnDefinition = "TEXT", nullable = false)
    @Comment("用户问题")
    private String question;

    @Column(columnDefinition = "TEXT", nullable = false)
    @Comment("AI回答")
    private String answer;

    @Column(columnDefinition = "TEXT")
    @Comment("引用来源ID列表，JSON格式")
    private String sources;

    @Column
    @Comment("用户评分，1-5分")
    private Integer rating;

    @Column(columnDefinition = "TEXT")
    @Comment("用户反馈")
    private String feedback;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;
}