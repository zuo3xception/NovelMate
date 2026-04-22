package com.myagent.novelmate.infrastructure.vector;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 向量存储服务
 * 提供知识库向量化和检索的高层接口
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnBean(ChromaDbClient.class)
public class VectorStoreService {

    private final ChromaDbClient chromaDbClient;

    // 集合名称常量
    public static final String COLLECTION_KNOWLEDGE = "knowledge_base";
    public static final String COLLECTION_WORLD_SETTING = "world_setting";
    public static final String COLLECTION_CHARACTERS = "characters";
    public static final String COLLECTION_PLOTS = "plots";
    public static final String COLLECTION_TEMPLATES = "templates";

    /**
     * 初始化所有集合
     */
    public void initializeCollections() {
        log.info("Initializing vector store collections...");
        chromaDbClient.getOrCreateCollection(COLLECTION_KNOWLEDGE);
        chromaDbClient.getOrCreateCollection(COLLECTION_WORLD_SETTING);
        chromaDbClient.getOrCreateCollection(COLLECTION_CHARACTERS);
        chromaDbClient.getOrCreateCollection(COLLECTION_PLOTS);
        chromaDbClient.getOrCreateCollection(COLLECTION_TEMPLATES);
        log.info("Vector store collections initialized");
    }

    /**
     * 添加知识条目
     */
    public void addKnowledge(String id, String content, Map<String, Object> metadata) {
        chromaDbClient.addDocument(COLLECTION_KNOWLEDGE, id, content, metadata);
    }

    /**
     * 批量添加知识条目
     */
    public void addKnowledgeBatch(List<KnowledgeEntry> entries) {
        List<String> ids = entries.stream().map(KnowledgeEntry::id).toList();
        List<String> documents = entries.stream().map(KnowledgeEntry::content).toList();
        List<Map<String, Object>> metadatas = entries.stream().map(KnowledgeEntry::metadata).toList();
        chromaDbClient.addDocuments(COLLECTION_KNOWLEDGE, ids, documents, metadatas);
    }

    /**
     * 搜索知识库
     */
    public List<ChromaDbClient.SearchResult> searchKnowledge(String query, int topK) {
        return chromaDbClient.similaritySearch(COLLECTION_KNOWLEDGE, query, topK);
    }

    /**
     * 添加世界观设定
     */
    public void addWorldSetting(String novelId, String elementId, String content, String type) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("novelId", novelId);
        metadata.put("type", type);
        chromaDbClient.addDocument(COLLECTION_WORLD_SETTING, elementId, content, metadata);
    }

    /**
     * 搜索世界观设定
     */
    public List<ChromaDbClient.SearchResult> searchWorldSetting(String novelId, String query, int topK) {
        List<ChromaDbClient.SearchResult> results = chromaDbClient.similaritySearch(
                COLLECTION_WORLD_SETTING, query, topK * 2);
        // 过滤出指定小说的结果
        return results.stream()
                .filter(r -> novelId.equals(r.metadata().get("novelId")))
                .limit(topK)
                .collect(Collectors.toList());
    }

    /**
     * 添加角色信息
     */
    public void addCharacter(String novelId, String characterId, String profile) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("novelId", novelId);
        chromaDbClient.addDocument(COLLECTION_CHARACTERS, characterId, profile, metadata);
    }

    /**
     * 搜索角色
     */
    public List<ChromaDbClient.SearchResult> searchCharacters(String novelId, String query, int topK) {
        List<ChromaDbClient.SearchResult> results = chromaDbClient.similaritySearch(
                COLLECTION_CHARACTERS, query, topK * 2);
        return results.stream()
                .filter(r -> novelId.equals(r.metadata().get("novelId")))
                .limit(topK)
                .collect(Collectors.toList());
    }

    /**
     * 添加情节模板
     */
    public void addPlotTemplate(String id, String template, String category) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("category", category);
        chromaDbClient.addDocument(COLLECTION_PLOTS, id, template, metadata);
    }

    /**
     * 搜索情节模板
     */
    public List<ChromaDbClient.SearchResult> searchPlotTemplates(String query, int topK) {
        return chromaDbClient.similaritySearch(COLLECTION_PLOTS, query, topK);
    }

    /**
     * 删除小说相关的所有向量数据
     */
    public void deleteNovelData(String novelId) {
        // 删除世界观设定
        deleteByNovelId(COLLECTION_WORLD_SETTING, novelId);
        // 删除角色数据
        deleteByNovelId(COLLECTION_CHARACTERS, novelId);
        log.info("Deleted vector data for novel: {}", novelId);
    }

    /**
     * 根据小说ID删除数据
     */
    private void deleteByNovelId(String collectionName, String novelId) {
        try {
            // 先查询所有相关数据
            List<ChromaDbClient.SearchResult> results = chromaDbClient.similaritySearch(
                    collectionName, novelId, 1000);
            if (!results.isEmpty()) {
                List<String> ids = results.stream()
                        .filter(r -> novelId.equals(r.metadata().get("novelId")))
                        .map(ChromaDbClient.SearchResult::id)
                        .toList();
                if (!ids.isEmpty()) {
                    chromaDbClient.deleteDocuments(collectionName, ids);
                }
            }
        } catch (Exception e) {
            log.warn("Failed to delete data from collection {} for novel {}", collectionName, novelId, e);
        }
    }

    /**
     * 知识条目
     */
    public record KnowledgeEntry(
            String id,
            String content,
            Map<String, Object> metadata
    ) {}
}