package com.myagent.novelmate.domain.user;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;

import java.time.LocalDate;

/**
 * 写作目标实体
 */
@Entity
@Table(name = "writing_goals")
@Comment("写作目标表")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WritingGoal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("目标ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @Comment("关联用户ID")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "goal_type", nullable = false, length = 20)
    @Comment("目标类型：DAILY-每日，WEEKLY-每周，MONTHLY-每月")
    private GoalType goalType;

    @Column(name = "word_count", nullable = false)
    @Comment("目标字数")
    private Integer wordCount;

    @Column(name = "start_date", nullable = false)
    @Comment("目标开始日期")
    private LocalDate startDate;

    @Column(name = "end_date")
    @Comment("目标结束日期")
    private LocalDate endDate;

    @Column(name = "is_active", nullable = false)
    @Comment("激活状态：true-生效中，false-已暂停或完成")
    @Builder.Default
    private Boolean active = true;
}