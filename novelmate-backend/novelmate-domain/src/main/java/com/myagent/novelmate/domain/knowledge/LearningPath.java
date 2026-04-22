package com.myagent.novelmate.domain.knowledge;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * 学习路径实体
 * 用于存储系统化的学习路线规划
 */
@Entity
@Table(name = "learning_paths")
@Comment("学习路径表 - 存储系统化的学习路线规划")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LearningPath {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("路径ID")
    private Long id;

    @Column(nullable = false, length = 200)
    @Comment("路径名称")
    private String name;

    @Column(columnDefinition = "TEXT")
    @Comment("路径描述")
    private String description;

    @Column(name = "target_audience", length = 200)
    @Comment("目标受众描述")
    private String targetAudience;

    @Column(name = "estimated_hours")
    @Comment("预计学习时长（小时）")
    private Integer estimatedHours;

    @Column(columnDefinition = "TEXT")
    @Comment("学习步骤，JSON格式数组")
    private String steps;

    @Column(name = "prerequisite_ids", columnDefinition = "TEXT")
    @Comment("前置知识ID列表，JSON格式")
    private String prerequisiteIds;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    @Comment("更新时间")
    private Instant updatedAt;
}