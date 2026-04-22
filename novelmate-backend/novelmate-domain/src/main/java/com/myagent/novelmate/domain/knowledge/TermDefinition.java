package com.myagent.novelmate.domain.knowledge;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * 术语定义实体
 * 用于存储写作术语词典
 */
@Entity
@Table(name = "term_definitions", indexes = {
    @Index(name = "idx_term_term", columnList = "term", unique = true),
    @Index(name = "idx_term_category", columnList = "category")
})
@Comment("术语定义表 - 存储写作术语词典")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TermDefinition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("术语ID")
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    @Comment("术语名称")
    private String term;

    @Column(columnDefinition = "TEXT", nullable = false)
    @Comment("术语定义")
    private String definition;

    @Column(columnDefinition = "TEXT")
    @Comment("使用示例")
    private String example;

    @Column(name = "related_terms", columnDefinition = "TEXT")
    @Comment("相关术语列表，JSON格式")
    private String relatedTerms;

    @Column(length = 50)
    @Comment("术语分类：角色、情节、技巧、设定、流派等")
    private String category;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;
}