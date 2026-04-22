package com.myagent.novelmate.infrastructure.config;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.SerializationException;

/**
 * Redis JSON 序列化器
 * 支持 Java 8 时间类型和类型信息
 */
public class JsonRedisSerializer implements RedisSerializer<Object> {

    private final ObjectMapper mapper;

    public JsonRedisSerializer() {
        this.mapper = new ObjectMapper();
        // 注册 Java 8 时间模块
        this.mapper.registerModule(new JavaTimeModule());
        // 启用默认类型信息，添加 @class 属性
        this.mapper.activateDefaultTyping(
            LaissezFaireSubTypeValidator.instance,
            ObjectMapper.DefaultTyping.EVERYTHING,
            JsonTypeInfo.As.PROPERTY
        );
    }

    @Override
    public byte[] serialize(Object source) throws SerializationException {
        if (source == null) {
            return new byte[0];
        }
        try {
            return mapper.writeValueAsBytes(source);
        } catch (Exception e) {
            throw new SerializationException("Serialization failed", e);
        }
    }

    @Override
    public Object deserialize(byte[] source) throws SerializationException {
        if (source == null || source.length == 0) {
            return null;
        }
        try {
            return mapper.readValue(source, Object.class);
        } catch (Exception e) {
            throw new SerializationException("Deserialization failed", e);
        }
    }
}