package com.myagent.novelmate.infrastructure.vector;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.*;

/**
 * ChromaDB 客户端
 * 提供向量存储和相似性检索功能
 */
@Slf4j
public class ChromaDbClient {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final String tenant;
    private final String database;

    public ChromaDbClient(WebClient webClient, String tenant, String database) {
        this.webClient = webClient;
        this.objectMapper = new ObjectMapper();
        this.tenant = tenant;
        this.database = database;
    }

    /**
     * 创建集合
     */
    public void createCollection(String collectionName, Map<String, Object> metadata) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("name", collectionName);
            if (metadata != null) {
                body.put("metadata", metadata);
            }

            webClient.post()
                    .uri("/collections")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            log.info("Created collection: {}", collectionName);
        } catch (Exception e) {
            log.error("Failed to create collection: {}", collectionName, e);
            throw new VectorStoreException("Failed to create collection", e);
        }
    }

    /**
     * 获取或创建集合
     */
    public void getOrCreateCollection(String collectionName) {
        try {
            // 先尝试获取
            String result = webClient.get()
                    .uri("/collections/{name}", collectionName)
                    .retrieve()
                    .bodyToMono(String.class)
                    .onErrorResume(e -> {
                        // 如果不存在，创建新集合
                        log.info("Collection {} not found, creating...", collectionName);
                        return Mono.empty();
                    })
                    .block();

            if (result == null) {
                createCollection(collectionName, null);
            }
        } catch (Exception e) {
            log.warn("Error getting/creating collection: {}", e.getMessage());
        }
    }

    /**
     * 添加向量
     */
    public void addVectors(String collectionName, List<String> ids, List<float[]> embeddings,
                           List<Map<String, Object>> metadatas, List<String> documents) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("ids", ids);
            body.put("embeddings", embeddings);

            if (metadatas != null && !metadatas.isEmpty()) {
                body.put("metadatas", metadatas);
            }
            if (documents != null && !documents.isEmpty()) {
                body.put("documents", documents);
            }

            webClient.post()
                    .uri("/collections/{name}/add", collectionName)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            log.debug("Added {} vectors to collection: {}", ids.size(), collectionName);
        } catch (Exception e) {
            log.error("Failed to add vectors to collection: {}", collectionName, e);
            throw new VectorStoreException("Failed to add vectors", e);
        }
    }

    /**
     * 添加单个文档（自动生成 embedding）
     */
    public void addDocument(String collectionName, String id, String document, Map<String, Object> metadata) {
        // 注意：ChromaDB 可以自动生成 embedding，需要配置 embedding function
        // 这里假设使用默认的 embedding function
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("ids", Collections.singletonList(id));
            body.put("documents", Collections.singletonList(document));

            if (metadata != null) {
                body.put("metadatas", Collections.singletonList(metadata));
            }

            webClient.post()
                    .uri("/collections/{name}/add", collectionName)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            log.debug("Added document to collection: {}", collectionName);
        } catch (Exception e) {
            log.error("Failed to add document to collection: {}", collectionName, e);
            throw new VectorStoreException("Failed to add document", e);
        }
    }

    /**
     * 批量添加文档
     */
    public void addDocuments(String collectionName, List<String> ids, List<String> documents,
                             List<Map<String, Object>> metadatas) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("ids", ids);
            body.put("documents", documents);

            if (metadatas != null && !metadatas.isEmpty()) {
                body.put("metadatas", metadatas);
            }

            webClient.post()
                    .uri("/collections/{name}/add", collectionName)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            log.info("Added {} documents to collection: {}", ids.size(), collectionName);
        } catch (Exception e) {
            log.error("Failed to add documents to collection: {}", collectionName, e);
            throw new VectorStoreException("Failed to add documents", e);
        }
    }

    /**
     * 相似性检索
     */
    public List<SearchResult> similaritySearch(String collectionName, String query, int topK) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("query_texts", Collections.singletonList(query));
            body.put("n_results", topK);

            String response = webClient.post()
                    .uri("/collections/{name}/query", collectionName)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            return parseQueryResponse(response);
        } catch (Exception e) {
            log.error("Failed to search collection: {}", collectionName, e);
            return Collections.emptyList();
        }
    }

    /**
     * 根据向量相似性检索
     */
    public List<SearchResult> similaritySearchByVector(String collectionName, float[] embedding, int topK) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("query_embeddings", Collections.singletonList(embedding));
            body.put("n_results", topK);

            String response = webClient.post()
                    .uri("/collections/{name}/query", collectionName)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            return parseQueryResponse(response);
        } catch (Exception e) {
            log.error("Failed to search collection by vector: {}", collectionName, e);
            return Collections.emptyList();
        }
    }

    /**
     * 删除文档
     */
    public void deleteDocuments(String collectionName, List<String> ids) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("ids", ids);

            webClient.post()
                    .uri("/collections/{name}/delete", collectionName)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            log.debug("Deleted {} documents from collection: {}", ids.size(), collectionName);
        } catch (Exception e) {
            log.error("Failed to delete documents from collection: {}", collectionName, e);
        }
    }

    /**
     * 删除集合
     */
    public void deleteCollection(String collectionName) {
        try {
            webClient.delete()
                    .uri("/collections/{name}", collectionName)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            log.info("Deleted collection: {}", collectionName);
        } catch (Exception e) {
            log.error("Failed to delete collection: {}", collectionName, e);
        }
    }

    /**
     * 解析查询响应
     */
    @SuppressWarnings("unchecked")
    private List<SearchResult> parseQueryResponse(String response) {
        List<SearchResult> results = new ArrayList<>();
        try {
            Map<String, Object> data = objectMapper.readValue(response, Map.class);

            List<List<String>> ids = (List<List<String>>) data.get("ids");
            List<List<Map<String, Object>>> metadatas = (List<List<Map<String, Object>>>) data.get("metadatas");
            List<List<String>> documents = (List<List<String>>) data.get("documents");
            List<List<Double>> distances = (List<List<Double>>) data.get("distances");

            if (ids == null || ids.isEmpty()) {
                return results;
            }

            List<String> queryIds = ids.get(0);
            List<Map<String, Object>> queryMetadatas = metadatas != null && !metadatas.isEmpty() ? metadatas.get(0) : null;
            List<String> queryDocuments = documents != null && !documents.isEmpty() ? documents.get(0) : null;
            List<Double> queryDistances = distances != null && !distances.isEmpty() ? distances.get(0) : null;

            for (int i = 0; i < queryIds.size(); i++) {
                String id = queryIds.get(i);
                String document = queryDocuments != null ? queryDocuments.get(i) : null;
                Map<String, Object> metadata = queryMetadatas != null ? queryMetadatas.get(i) : null;
                Double distance = queryDistances != null ? queryDistances.get(i) : null;

                results.add(new SearchResult(id, document, metadata, distance));
            }
        } catch (Exception e) {
            log.error("Failed to parse query response", e);
        }
        return results;
    }

    /**
     * 搜索结果
     */
    public record SearchResult(
            String id,
            String document,
            Map<String, Object> metadata,
            Double distance
    ) {}
}