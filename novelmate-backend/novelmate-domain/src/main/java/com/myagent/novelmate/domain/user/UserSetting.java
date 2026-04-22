package com.myagent.novelmate.domain.user;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;

/**
 * 用户设置实体
 */
@Entity
@Table(name = "user_settings")
@Comment("用户设置表")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("设置ID")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @Comment("关联用户ID")
    private User user;

    @Column(name = "default_llm_id")
    @Comment("默认LLM配置ID")
    private Long defaultLlmId;

    @Column(name = "auto_save_interval")
    @Comment("自动保存间隔（秒），默认30秒")
    @Builder.Default
    private Integer autoSaveInterval = 30;

    @Column(length = 20)
    @Comment("界面主题：light-浅色，dark-深色")
    @Builder.Default
    private String theme = "light";

    @Column(length = 10)
    @Comment("界面语言代码，默认zh-CN")
    @Builder.Default
    private String language = "zh-CN";
}