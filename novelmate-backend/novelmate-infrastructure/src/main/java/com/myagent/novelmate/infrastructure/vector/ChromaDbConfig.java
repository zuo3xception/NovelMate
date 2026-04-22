package com.myagent.novelmate.infrastructure.vector;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * ChromaDB 配置
 */
@Slf4j
@Configuration
@ConditionalOnProperty(name = "chromadb.enabled", havingValue = "true", matchIfMissing = false)
public class ChromaDbConfig {

    @Value("${chromadb.url:http://localhost:8000}")
    private String chromaDbUrl;

    @Value("${chromadb.tenant:default_tenant}")
    private String tenant;

    @Value("${chromadb.database:default_database}")
    private String database;

    @Bean
    public WebClient chromaDbWebClient() {
        log.info("Initializing ChromaDB client with URL: {}", chromaDbUrl);
        return WebClient.builder()
                .baseUrl(chromaDbUrl + "/api/v1")
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024))
                .build();
    }

    @Bean
    public ChromaDbClient chromaDbClient(WebClient chromaDbWebClient) {
        return new ChromaDbClient(chromaDbWebClient, tenant, database);
    }
}