package com.myagent.novelmate.infrastructure.config;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Jackson ObjectMapper 配置
 * 用于 JSON 序列化/反序列化，包括 Redis 缓存
 */
@Configuration
public class JacksonConfig {

    /**
     * 主 ObjectMapper，用于 REST API 的请求/响应序列化
     * 不包含类型信息（避免暴露内部类信息）
     */
    @Bean
    @Primary
    public ObjectMapper primaryObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        // 支持 Java 8 时间类型
        mapper.registerModule(new JavaTimeModule());
        // 禁用将日期写为时间戳
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        // 忽略未知属性
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        return mapper;
    }

    /**
     * Redis 缓存专用 ObjectMapper
     * 启用类型信息，确保缓存的对象可以正确反序列化
     */
    @Bean
    public ObjectMapper redisObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        // 支持 Java 8 时间类型
        mapper.registerModule(new JavaTimeModule());
        // 禁用将日期写为时间戳
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        // 忽略未知属性
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

        // 启用默认类型信息，确保反序列化时能还原为正确的类型
        // 使用 LaissezFaireSubTypeValidator 允许所有类型（因为只在内部缓存使用）
        mapper.activateDefaultTyping(
                LaissezFaireSubTypeValidator.instance,
                ObjectMapper.DefaultTyping.NON_FINAL,
                JsonTypeInfo.As.PROPERTY
        );

        return mapper;
    }
}