package com.myagent.novelmate.domain.market;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * 关键词云实体
 */
@Entity
@Table(name = "keyword_clouds", indexes = {
    @Index(name = "idx_kw_genre", columnList = "genre"),
    @Index(name = "idx_kw_keyword_genre", columnList = "keyword, genre")
})
@Comment("关键词云表")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeywordCloud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("关键词ID")
    private Long id;

    @Column(nullable = false, length = 50)
    @Comment("题材类型")
    private String genre;

    @Column(nullable = false, length = 100)
    @Comment("关键词")
    private String keyword;

    @Column
    @Comment("词频")
    @Builder.Default
    private Integer frequency = 0;

    @Column
    @Comment("趋势 0-1")
    private Double trend;

    @Column(length = 50)
    @Comment("分类：角色/情节/设定等")
    private String category;

    @Column(name = "data_date", nullable = false)
    @Comment("数据日期")
    private Instant dataDate;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;

    @Override
    public String toString() {
        return "KeywordCloud{" + keyword + " (" + genre + ")}";
    }
}