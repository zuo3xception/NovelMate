package com.myagent.novelmate.domain.user;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;

import java.time.Instant;

/**
 * LLM配置实体
 */
@Entity
@Table(name = "llm_configs")
@Comment("LLM配置表")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LLMConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("配置ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @Comment("关联用户ID")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Comment("LLM提供商：OPENAI/ANTHROPIC/QWEN/DEEPSEEK/OLLAMA")
    private LLMProvider provider;

    @Column(name = "model_name", nullable = false, length = 50)
    @Comment("模型名称，如gpt-4、claude-3-opus")
    private String modelName;

    @Column(name = "api_key_encrypted", length = 255)
    @Comment("加密后的API密钥")
    private String apiKeyEncrypted;

    @Column(name = "api_base", length = 255)
    @Comment("API基础URL，用于私有部署或代理")
    private String apiBase;

    @Column(name = "is_default", nullable = false)
    @Comment("是否为默认配置")
    @Builder.Default
    private Boolean isDefault = false;

    @Column(name = "config_json", columnDefinition = "JSON")
    @Comment("自定义配置JSON，存储模型参数等")
    private String configJson;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @Comment("创建时间")
    private Instant createdAt;
}