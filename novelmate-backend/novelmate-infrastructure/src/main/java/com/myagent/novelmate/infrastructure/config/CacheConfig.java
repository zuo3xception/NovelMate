package com.myagent.novelmate.infrastructure.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        StringRedisSerializer keySerializer = new StringRedisSerializer(StandardCharsets.UTF_8);
        JsonRedisSerializer valueSerializer = new JsonRedisSerializer();

        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(keySerializer))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(valueSerializer))
                .entryTtl(Duration.ofMinutes(30))
                .disableCachingNullValues();

        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
        cacheConfigurations.put("novels", defaultConfig.entryTtl(Duration.ofMinutes(10)));
        cacheConfigurations.put("chapters", defaultConfig.entryTtl(Duration.ofMinutes(5)));
        cacheConfigurations.put("characters", defaultConfig.entryTtl(Duration.ofMinutes(15)));
        cacheConfigurations.put("outlines", defaultConfig.entryTtl(Duration.ofMinutes(15)));
        cacheConfigurations.put("worldElements", defaultConfig.entryTtl(Duration.ofMinutes(15)));
        cacheConfigurations.put("inspirations", defaultConfig.entryTtl(Duration.ofMinutes(15)));
        cacheConfigurations.put("userSettings", defaultConfig.entryTtl(Duration.ofMinutes(60)));

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigurations)
                .build();
    }
}