package com.myagent.novelmate.domain.knowledge;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * 案例研究评论实体
 * 用于存储用户对案例研究的评论和评分
 */
@Entity
@Table(name = "case_study_comments", indexes = {
    @Index(name = "idx_csc_case_study_id", columnList = "case_study_id"),
    @Index(name = "idx_csc_user_id", columnList = "user_id")
})
@Comment("案例研究评论表 - 存储用户对案例研究的评论和评分")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaseStudyComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("评论ID")
    private Long id;

    @Column(name = "case_study_id", nullable = false)
    @Comment("案例研究ID")
    private Long caseStudyId;

    @Column(nullable = false)
    @Comment("用户ID")
    private Long userId;

    @Column(columnDefinition = "TEXT", nullable = false)
    @Comment("评论内容")
    private String content;

    @Column
    @Comment("评分，1-5分")
    private Integer rating;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;
}