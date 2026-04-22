package com.myagent.novelmate.infrastructure.storage;

import com.myagent.novelmate.infrastructure.vector.VectorStoreService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

/**
 * 存储初始化组件
 * 在应用启动时初始化 MinIO 存储桶和 ChromaDB 集合
 */
@Slf4j
@Component
@ConditionalOnBean(MinioStorageService.class)
public class StorageInitializer {

    private final MinioStorageService minioStorageService;

    @Autowired(required = false)
    private VectorStoreService vectorStoreService;

    public StorageInitializer(MinioStorageService minioStorageService) {
        this.minioStorageService = minioStorageService;
    }

    @PostConstruct
    public void initialize() {
        log.info("Initializing storage systems...");

        // 初始化 MinIO 存储桶
        try {
            minioStorageService.initializeBucket();
            log.info("MinIO bucket initialized successfully");
        } catch (Exception e) {
            log.warn("Failed to initialize MinIO bucket, will retry on demand: {}", e.getMessage());
        }

        // 初始化 ChromaDB 集合 (可选)
        if (vectorStoreService != null) {
            try {
                vectorStoreService.initializeCollections();
                log.info("ChromaDB collections initialized successfully");
            } catch (Exception e) {
                log.warn("Failed to initialize ChromaDB collections, will retry on demand: {}", e.getMessage());
            }
        } else {
            log.info("ChromaDB is disabled, skipping vector store initialization");
        }

        log.info("Storage initialization completed");
    }
}