# 知识中心模块实现计划 (Java v2.0)

> **执行序号**: 010 | **优先级**: P3 | **状态**: ⏳ 待实施 | **预计工时**: 5-7 天
>
> **For agentic workers:** REQUIRED: Use superpowers:subagent-driven-development (if subagents available) or superpowers:executing-plans to implement this plan. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现写作技巧库、案例研究、模板库、术语词典、AI 问答、学习路径功能。

**Architecture:** Spring Boot 3.2.x + Spring AI + RAG(检索增强生成) + 向量数据库，TDD approach with JUnit 5.

**Tech Stack:** Spring Boot 3.2.x, Spring Data JPA, Spring AI, Lombok, JUnit 5, Mockito

---

## Chunk 1: 知识库基础功能

### Task 1: 知识库 Entity & DTO

**Files:**
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/model/knowledge/*.java`
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/dto/knowledge/*.java`
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/service/KnowledgeService.java`
- Test: `novelmate-backend/src/test/java/com/myagent/novelmate/service/KnowledgeServiceTest.java`

- [ ] **Step 1: 创建知识实体**

```java
// src/main/java/com/myagent/novelmate/model/knowledge/KnowledgeArticle.java
package com.myagent.novelmate.model.knowledge;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "knowledge_articles", indexes = {
    @Index(name = "idx_type", columnList = "knowledge_type"),
    @Index(name = "idx_tags", columnList = "tags")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeArticle {

    public enum KnowledgeType {
        TECHNIQUE("technique"),      // 写作技巧
        CASE_STUDY("case_study"),    // 案例研究
        TEMPLATE("template"),        // 模板
        TERM("term");               // 术语

        private final String value;
        KnowledgeType(String value) { this.value = value; }
    }

    public enum KnowledgeLevel {
        BEGINNER("beginner"),
        INTERMEDIATE("intermediate"),
        ADVANCED("advanced");

        private final String value;
        KnowledgeLevel(String value) { this.value = value; }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "knowledge_type", nullable = false, length = 20)
    private KnowledgeType knowledgeType;

    @Column(columnDefinition = "text", nullable = false)
    private String content;

    @Column(length = 500)
    private String summary;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private KnowledgeLevel level = KnowledgeLevel.INTERMEDIATE;

    @Column(columnDefinition = "text")
    private String tags; // JSON 字符串，标签列表

    @Column(length = 200)
    private String source; // 来源

    @Column(name = "references", columnDefinition = "text")
    private String references; // JSON 字符串，参考文献

    @Column(name = "view_count")
    private Integer viewCount = 0;

    @Column(name = "is_public")
    private Boolean isPublic = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Override
    public String toString() {
        return "KnowledgeArticle{" + title + "}";
    }
}

// src/main/java/com/myagent/novelmate/model/knowledge/TermDefinition.java
package com.myagent.novelmate.model.knowledge;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "term_definitions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TermDefinition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String term;

    @Column(columnDefinition = "text", nullable = false)
    private String definition;

    @Column(columnDefinition = "text")
    private String example; // 使用示例

    @Column(name = "related_terms", columnDefinition = "text")
    private String relatedTerms; // JSON 字符串，相关术语

    @Column(length = 50)
    private String category; // 分类

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Override
    public String toString() {
        return "TermDefinition{" + term + "}";
    }
}

// src/main/java/com/myagent/novelmate/model/knowledge/LearningPath.java
package com.myagent.novelmate.model.knowledge;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "learning_paths")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LearningPath {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "target_audience", length = 200)
    private String targetAudience;

    @Column(name = "estimated_hours")
    private Integer estimatedHours;

    @Column(columnDefinition = "text")
    private String steps; // JSON 字符串，学习步骤

    @Column(name = "prerequisite_ids", columnDefinition = "text")
    private String prerequisiteIds; // JSON 字符串，前置知识 ID 列表

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Override
    public String toString() {
        return "LearningPath{" + name + "}";
    }
}

// src/main/java/com/myagent/novelmate/model/knowledge/QARecord.java
package com.myagent.novelmate.model.knowledge;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "qa_records")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QARecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(columnDefinition = "text", nullable = false)
    private String question;

    @Column(columnDefinition = "text", nullable = false)
    private String answer;

    @Column(columnDefinition = "text")
    private String sources; // JSON 字符串，引用来源 ID 列表

    @Column
    private Integer rating; // 用户评分 1-5

    @Column(columnDefinition = "text")
    private String feedback; // 用户反馈

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Override
    public String toString() {
        return "QARecord{userId=" + userId + "}";
    }
}
```

- [ ] **Step 2: 创建 DTOs**

```java
// src/main/java/com/myagent/novelmate/dto/knowledge/KnowledgeArticleResponse.java
package com.myagent.novelmate.dto.knowledge;

import com.myagent.novelmate.model.knowledge.KnowledgeArticle.KnowledgeType;
import com.myagent.novelmate.model.knowledge.KnowledgeArticle.KnowledgeLevel;
import java.time.Instant;
import java.util.List;

public record KnowledgeArticleResponse(
    Long id,
    String title,
    KnowledgeType knowledgeType,
    String content,
    String summary,
    KnowledgeLevel level,
    List<String> tags,
    String source,
    List<String> references,
    Integer viewCount,
    Boolean isPublic,
    Instant createdAt,
    Instant updatedAt
) {
    public static KnowledgeArticleResponse fromEntity(com.myagent.novelmate.model.knowledge.KnowledgeArticle entity) {
        return new KnowledgeArticleResponse(
            entity.getId(),
            entity.getTitle(),
            entity.getKnowledgeType(),
            entity.getContent(),
            entity.getSummary(),
            entity.getLevel(),
            parseJsonArray(entity.getTags()),
            entity.getSource(),
            parseJsonArray(entity.getReferences()),
            entity.getViewCount(),
            entity.getIsPublic(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }

    private static List<String> parseJsonArray(String json) {
        if (json == null || json.length() < 2) return List.of();
        String content = json.substring(1, json.length() - 1);
        return List.of(content.split(",\\s*"));
    }
}

// src/main/java/com/myagent/novelmate/dto/knowledge/KnowledgeArticleCreateRequest.java
package com.myagent.novelmate.dto.knowledge;

import com.myagent.novelmate.model.knowledge.KnowledgeArticle.KnowledgeType;
import com.myagent.novelmate.model.knowledge.KnowledgeArticle.KnowledgeLevel;
import java.util.List;

public record KnowledgeArticleCreateRequest(
    String title,
    KnowledgeType knowledgeType,
    String content,
    String summary,
    KnowledgeLevel level,
    List<String> tags,
    String source
) {}

// src/main/java/com/myagent/novelmate/dto/knowledge/KnowledgeArticleUpdateRequest.java
package com.myagent.novelmate.dto.knowledge;

import com.myagent.novelmate.model.knowledge.KnowledgeArticle.KnowledgeLevel;
import java.util.List;

public record KnowledgeArticleUpdateRequest(
    String title,
    String content,
    String summary,
    KnowledgeLevel level,
    List<String> tags
) {}

// src/main/java/com/myagent/novelmate/dto/knowledge/TermDefinitionResponse.java
package com.myagent.novelmate.dto.knowledge;

import java.time.Instant;
import java.util.List;

public record TermDefinitionResponse(
    Long id,
    String term,
    String definition,
    String example,
    List<String> relatedTerms,
    String category,
    Instant createdAt,
    Instant updatedAt
) {
    public static TermDefinitionResponse fromEntity(com.myagent.novelmate.model.knowledge.TermDefinition entity) {
        return new TermDefinitionResponse(
            entity.getId(),
            entity.getTerm(),
            entity.getDefinition(),
            entity.getExample(),
            parseJsonArray(entity.getRelatedTerms()),
            entity.getCategory(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }

    private static List<String> parseJsonArray(String json) {
        if (json == null || json.length() < 2) return List.of();
        String content = json.substring(1, json.length() - 1);
        return List.of(content.split(",\\s*"));
    }
}

// src/main/java/com/myagent/novelmate/dto/knowledge/LearningPathResponse.java
package com.myagent.novelmate.dto.knowledge;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record LearningPathResponse(
    Long id,
    String name,
    String description,
    String targetAudience,
    Integer estimatedHours,
    List<Map<String, Object>> steps,
    Instant createdAt,
    Instant updatedAt
) {
    public static LearningPathResponse fromEntity(com.myagent.novelmate.model.knowledge.LearningPath entity) {
        return new LearningPathResponse(
            entity.getId(),
            entity.getName(),
            entity.getDescription(),
            entity.getTargetAudience(),
            entity.getEstimatedHours(),
            parseJsonSteps(entity.getSteps()),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }

    private static List<Map<String, Object>> parseJsonSteps(String json) {
        // TODO: 使用 Jackson 解析 JSON
        return List.of();
    }
}

// src/main/java/com/myagent/novelmate/dto/knowledge/QARequest.java
package com.myagent.novelmate.dto.knowledge;

public record QARequest(
    String question,
    String context
) {}

// src/main/java/com/myagent/novelmate/dto/knowledge/QAResponse.java
package com.myagent.novelmate.dto.knowledge;

import java.util.List;
import java.util.Map;

public record QAResponse(
    String answer,
    List<Map<String, Object>> sources,
    Double confidence
) {}

// src/main/java/com/myagent/novelmate/dto/knowledge/QARecordResponse.java
package com.myagent.novelmate.dto.knowledge;

import java.time.Instant;

public record QARecordResponse(
    Long id,
    String question,
    String answer,
    Integer rating,
    Instant createdAt
) {
    public static QARecordResponse fromEntity(com.myagent.novelmate.model.knowledge.QARecord entity) {
        return new QARecordResponse(
            entity.getId(),
            entity.getQuestion(),
            entity.getAnswer(),
            entity.getRating(),
            entity.getCreatedAt()
        );
    }
}
```

- [ ] **Step 3: 创建 Repository**

```java
// src/main/java/com/myagent/novelmate/repository/KnowledgeArticleRepository.java
package com.myagent.novelmate.repository;

import com.myagent.novelmate.model.knowledge.KnowledgeArticle;
import com.myagent.novelmate.model.knowledge.KnowledgeArticle.KnowledgeType;
import com.myagent.novelmate.model.knowledge.KnowledgeArticle.KnowledgeLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KnowledgeArticleRepository extends JpaRepository<KnowledgeArticle, Long> {
    List<KnowledgeArticle> findByKnowledgeTypeAndIsPublicTrueOrderByViewCountDesc(KnowledgeType type, int limit);
    List<KnowledgeArticle> findByLevelAndIsPublicTrueOrderByViewCountDesc(KnowledgeLevel level, int limit);
    List<KnowledgeArticle> findByIsPublicTrueOrderByViewCountDesc(int limit);
}

// src/main/java/com/myagent/novelmate/repository/TermDefinitionRepository.java
package com.myagent.novelmate.repository;

import com.myagent.novelmate.model.knowledge.TermDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TermDefinitionRepository extends JpaRepository<TermDefinition, Long> {
    Optional<TermDefinition> findByTermIgnoreCase(String term);
    List<TermDefinition> findByTermContainingIgnoreCase(String query, int limit);
    List<TermDefinition> findAllByOrderByTerm();
}

// src/main/java/com/myagent/novelmate/repository/LearningPathRepository.java
package com.myagent.novelmate.repository;

import com.myagent.novelmate.model.knowledge.LearningPath;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LearningPathRepository extends JpaRepository<LearningPath, Long> {
    List<LearningPath> findAll();
}

// src/main/java/com/myagent/novelmate/repository/QARecordRepository.java
package com.myagent.novelmate.repository;

import com.myagent.novelmate.model.knowledge.QARecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QARecordRepository extends JpaRepository<QARecord, Long> {
    List<QARecord> findByUserIdOrderByCreatedAtDesc(Long userId, int limit);
}
```

- [ ] **Step 4: 创建知识服务**

```java
// src/main/java/com/myagent/novelmate/service/KnowledgeService.java
package com.myagent.novelmate.service;

import com.myagent.novelmate.model.knowledge.*;
import com.myagent.novelmate.repository.*;
import com.myagent.novelmate.dto.knowledge.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class KnowledgeService {

    private final KnowledgeArticleRepository articleRepository;
    private final TermDefinitionRepository termRepository;
    private final LearningPathRepository pathRepository;
    private final QARecordRepository qaRepository;

    // ==================== 知识文章管理 ====================

    @Transactional
    public KnowledgeArticle createArticle(KnowledgeArticleCreateRequest request) {
        KnowledgeArticle article = KnowledgeArticle.builder()
            .title(request.title())
            .knowledgeType(request.knowledgeType())
            .content(request.content())
            .summary(request.summary())
            .level(request.level())
            .tags(toJsonArray(request.tags()))
            .source(request.source())
            .isPublic(true)
            .build();
        return articleRepository.save(article);
    }

    public List<KnowledgeArticle> getArticles(
        KnowledgeArticle.KnowledgeType type,
        KnowledgeArticle.KnowledgeLevel level,
        int limit
    ) {
        if (type != null) {
            return articleRepository.findByKnowledgeTypeAndIsPublicTrueOrderByViewCountDesc(type, limit);
        }
        if (level != null) {
            return articleRepository.findByLevelAndIsPublicTrueOrderByViewCountDesc(level, limit);
        }
        return articleRepository.findByIsPublicTrueOrderByViewCountDesc(limit);
    }

    @Transactional
    public KnowledgeArticle getArticle(Long articleId) {
        KnowledgeArticle article = articleRepository.findById(articleId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Article not found"));

        // 增加浏览量
        article.setViewCount(article.getViewCount() + 1);
        return articleRepository.save(article);
    }

    @Transactional
    public KnowledgeArticle updateArticle(Long articleId, KnowledgeArticleUpdateRequest request) {
        KnowledgeArticle article = articleRepository.findById(articleId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Article not found"));

        if (request.title() != null) article.setTitle(request.title());
        if (request.content() != null) article.setContent(request.content());
        if (request.summary() != null) article.setSummary(request.summary());
        if (request.level() != null) article.setLevel(request.level());
        if (request.tags() != null) article.setTags(toJsonArray(request.tags()));

        return articleRepository.save(article);
    }

    @Transactional
    public void deleteArticle(Long articleId) {
        KnowledgeArticle article = articleRepository.findById(articleId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Article not found"));
        articleRepository.delete(article);
    }

    // ==================== 术语词典 ====================

    public Optional<TermDefinition> getTerm(String term) {
        return termRepository.findByTermIgnoreCase(term);
    }

    public List<TermDefinition> searchTerms(String query, int limit) {
        return termRepository.findByTermContainingIgnoreCase(query, limit);
    }

    public List<TermDefinition> getAllTerms() {
        return termRepository.findAllByOrderByTerm();
    }

    // ==================== 学习路径 ====================

    public List<LearningPath> getLearningPaths() {
        return pathRepository.findAll();
    }

    public LearningPath getLearningPath(Long pathId) {
        return pathRepository.findById(pathId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Learning path not found"));
    }

    // ==================== QA 记录 ====================

    @Transactional
    public QARecord createQARecord(Long userId, String question, String answer, List<String> sources) {
        QARecord record = QARecord.builder()
            .userId(userId)
            .question(question)
            .answer(answer)
            .sources(toJsonArray(sources))
            .build();
        return qaRepository.save(record);
    }

    public List<QARecord> getUserQAHistory(Long userId, int limit) {
        return qaRepository.findByUserIdOrderByCreatedAtDesc(userId, limit);
    }

    // ==================== 工具方法 ====================

    private String toJsonArray(List<String> list) {
        if (list == null || list.isEmpty()) return null;
        return "[\"" + String.join("\", \"", list) + "\"]";
    }
}
```

---

## Chunk 2: AI 问答功能 (RAG)

### Task 2: RAG 问答服务

**Files:**
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/service/RagService.java`
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/vectordb/ChromaClient.java`
- Test: `novelmate-backend/src/test/java/com/myagent/novelmate/service/RagServiceTest.java`

- [ ] **Step 1: 创建向量数据库客户端**

```java
// src/main/java/com/myagent/novelmate/vectordb/ChromaClient.java
package com.myagent.novelmate.vectordb;

import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ChromaClient {

    private final Map<String, Collection> collections = new HashMap<>();
    private final String persistDirectory = "./chroma_db";

    public ChromaClient() {
        // 初始化 ChromaDB 客户端
        // 实际应使用 ChromaDB Java 客户端或 REST API
    }

    public Collection getOrCreateCollection(String name) {
        return collections.computeIfAbsent(name, k -> new Collection(name));
    }

    public void addDocuments(String collectionName, List<String> documents, List<Map<String, Object>> metadatas, List<String> ids) {
        Collection collection = getOrCreateCollection(collectionName);
        collection.add(documents, metadatas, ids);
    }

    public QueryResult query(String collectionName, String queryText, int nResults) {
        Collection collection = getOrCreateCollection(collectionName);
        return collection.query(queryText, nResults);
    }

    public void deleteCollection(String collectionName) {
        collections.remove(collectionName);
    }

    // 内部类表示集合
    static class Collection {
        private final String name;
        private final List<String> documents = new ArrayList<>();
        private final List<Map<String, Object>> metadatas = new ArrayList<>();
        private final List<String> ids = new ArrayList<>();

        Collection(String name) {
            this.name = name;
        }

        void add(List<String> docs, List<Map<String, Object>> metas, List<String> docIds) {
            documents.addAll(docs);
            metadatas.addAll(metas);
            ids.addAll(docIds);
        }

        QueryResult query(String queryText, int nResults) {
            // TODO: 实际应调用 ChromaDB 进行向量相似度搜索
            // 这里简化返回空结果
            return new QueryResult();
        }
    }

    static class QueryResult {
        private final List<List<String>> documents = new ArrayList<>();
        private final List<List<Map<String, Object>>> metadatas = new ArrayList<>();
        private final List<List<Double>> distances = new ArrayList<>();

        public List<List<String>> getDocuments() { return documents; }
        public List<List<Map<String, Object>>> getMetadatas() { return metadatas; }
        public List<List<Double>> getDistances() { return distances; }
    }
}
```

- [ ] **Step 2: 创建 RAG 服务**

```java
// src/main/java/com/myagent/novelmate/service/RagService.java
package com.myagent.novelmate.service;

import com.myagent.novelmate.model.knowledge.KnowledgeArticle;
import com.myagent.novelmate.repository.KnowledgeArticleRepository;
import com.myagent.novelmate.vectordb.ChromaClient;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RagService {

    private final KnowledgeArticleRepository articleRepository;
    private final ChromaClient chromaClient;
    private final ChatClient chatClient; // Spring AI ChatClient

    private final String collectionName = "knowledge_base";

    @Transactional
    public Map<String, Object> answerQuestion(String question, String context) {
        // 1. 检索相关知识
        List<Map<String, Object>> searchResults = retrieveKnowledge(question);

        // 2. 构建增强提示词
        String prompt = buildRagPrompt(question, searchResults, context);

        // 3. 调用 LLM 生成答案
        String answer = chatClient.call(prompt);

        // 4. 提取答案和来源
        List<Map<String, Object>> sources = extractSources(searchResults);
        double confidence = calculateConfidence(searchResults);

        return Map.of(
            "answer", answer,
            "sources", sources,
            "confidence", confidence
        );
    }

    private List<Map<String, Object>> retrieveKnowledge(String query, int nResults) {
        List<Map<String, Object>> results = new ArrayList<>();

        // 从向量库检索
        ChromaClient.QueryResult vectorResults = chromaClient.query(collectionName, query, nResults);

        // 从数据库检索
        // 注意：实际应使用全文搜索或向量搜索
        List<KnowledgeArticle> dbResults = articleRepository.findByIsPublicTrueOrderByViewCountDesc(nResults);

        // 处理向量检索结果
        if (!vectorResults.getDocuments().isEmpty()) {
            List<String> docs = vectorResults.getDocuments().get(0);
            List<List<Map<String, Object>>> metas = vectorResults.getMetadatas();
            List<List<Double>> distances = vectorResults.getDistances();

            for (int i = 0; i < docs.size(); i++) {
                Map<String, Object> result = new HashMap<>();
                result.put("type", "vector");
                result.put("content", docs.get(i));
                result.put("metadata", metas.isEmpty() ? Map.of() : metas.get(0).get(i));
                result.put("score", distances.isEmpty() ? 0 : distances.get(0).get(i));
                results.add(result);
            }
        }

        // 处理数据库检索结果
        for (KnowledgeArticle article : dbResults) {
            Map<String, Object> result = new HashMap<>();
            result.put("type", "database");
            result.put("content", article.getContent());
            result.put("metadata", Map.of(
                "id", article.getId(),
                "title", article.getTitle(),
                "type", article.getKnowledgeType().name()
            ));
            result.put("score", 0.8);
            results.add(result);
        }

        // 按相关性排序
        results.sort(Comparator.comparing(r -> (Double) r.getOrDefault("score", 0.0), Comparator.reverseOrder()));

        return results.subList(0, Math.min(nResults, results.size()));
    }

    private String buildRagPrompt(String question, List<Map<String, Object>> knowledge, String context) {
        StringBuilder contextText = new StringBuilder();
        for (int i = 0; i < Math.min(3, knowledge.size()); i++) {
            Map<String, Object> k = knowledge.get(i);
            String content = (String) k.get("content");
            contextText.append("[").append(i + 1).append("] ")
                .append(content.length() > 500 ? content.substring(0, 500) + "..." : content)
                .append("\n\n");
        }

        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一个专业的写作助手。请根据以下参考知识回答用户的问题。\n\n");
        prompt.append("参考知识:\n").append(contextText).append("\n");

        if (context != null && !context.isEmpty()) {
            prompt.append("额外上下文:").append(context).append("\n");
        }

        prompt.append("用户问题:").append(question).append("\n\n");
        prompt.append("请根据参考知识给出详细、准确的回答。如果参考知识不足以回答问题，请诚实说明。\n\n");
        prompt.append("回答:");

        return prompt.toString();
    }

    private List<Map<String, Object>> extractSources(List<Map<String, Object>> knowledge) {
        List<Map<String, Object>> sources = new ArrayList<>();
        for (Map<String, Object> k : knowledge) {
            Map<String, Object> metadata = (Map<String, Object>) k.getOrDefault("metadata", Map.of());
            sources.add(Map.of(
                "title", metadata.getOrDefault("title", "Unknown"),
                "type", metadata.getOrDefault("type", "Unknown"),
                "id", metadata.get("id")
            ));
        }
        return sources;
    }

    private double calculateConfidence(List<Map<String, Object>> knowledge) {
        if (knowledge.isEmpty()) {
            return 0.0;
        }
        double baseScore = Math.min(0.9, 0.3 + knowledge.size() * 0.15);
        double avgQuality = knowledge.stream()
            .mapToDouble(k -> (Double) k.getOrDefault("score", 0.5))
            .average()
            .orElse(0.5);
        return Math.round((baseScore + avgQuality) / 2 * 100.0) / 100.0;
    }

    @Transactional
    public void indexArticle(KnowledgeArticle article) {
        chromaClient.addDocuments(
            collectionName,
            List.of(article.getContent()),
            List.of(Map.of(
                "id", article.getId(),
                "title", article.getTitle(),
                "type", article.getKnowledgeType().name()
            )),
            List.of("article_" + article.getId())
        );
    }

    @Transactional
    public void syncKnowledgeBase() {
        List<KnowledgeArticle> articles = articleRepository.findByIsPublicTrueOrderByViewCountDesc(100);
        for (KnowledgeArticle article : articles) {
            indexArticle(article);
        }
    }
}
```

---

## Chunk 3: 知识中心 API

### Task 3: 知识中心 API Controller

**Files:**
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/controller/KnowledgeHubController.java`
- Test: `novelmate-backend/src/test/java/com/myagent/novelmate/controller/KnowledgeHubControllerTest.java`

- [ ] **Step 1: 创建知识中心 API Controller**

```java
// src/main/java/com/myagent/novelmate/controller/KnowledgeHubController.java
package com.myagent.novelmate.controller;

import com.myagent.novelmodel.knowledge.KnowledgeArticle;
import com.myagent.novelmate.dto.knowledge.*;
import com.myagent.novelmate.service.KnowledgeService;
import com.myagent.novelmate.service.RagService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/knowledge")
@RequiredArgsConstructor
@Tag(name = "Knowledge Hub", description = "知识中心 API")
public class KnowledgeHubController {

    private final KnowledgeService knowledgeService;
    private final RagService ragService;

    // ==================== 知识文章 API ====================

    @GetMapping("/articles")
    public ResponseEntity<List<KnowledgeArticleResponse>> getArticles(
        @RequestParam(value = "knowledge_type", required = false) KnowledgeArticle.KnowledgeType type,
        @RequestParam(value = "level", required = false) KnowledgeArticle.KnowledgeLevel level,
        @RequestParam(value = "limit", defaultValue = "20") int limit
    ) {
        return ResponseEntity.ok(knowledgeService.getArticles(type, level, limit)
            .stream()
            .map(KnowledgeArticleResponse::fromEntity)
            .toList());
    }

    @GetMapping("/articles/{articleId}")
    public ResponseEntity<KnowledgeArticleResponse> getArticle(@PathVariable Long articleId) {
        KnowledgeArticle article = knowledgeService.getArticle(articleId);
        return ResponseEntity.ok(KnowledgeArticleResponse.fromEntity(article));
    }

    @PostMapping("/articles")
    public ResponseEntity<KnowledgeArticleResponse> createArticle(@RequestBody KnowledgeArticleCreateRequest request) {
        KnowledgeArticle article = knowledgeService.createArticle(request);
        return ResponseEntity.ok(KnowledgeArticleResponse.fromEntity(article));
    }

    @PutMapping("/articles/{articleId}")
    public ResponseEntity<KnowledgeArticleResponse> updateArticle(
        @PathVariable Long articleId,
        @RequestBody KnowledgeArticleUpdateRequest request
    ) {
        KnowledgeArticle article = knowledgeService.updateArticle(articleId, request);
        return ResponseEntity.ok(KnowledgeArticleResponse.fromEntity(article));
    }

    @DeleteMapping("/articles/{articleId}")
    public ResponseEntity<Void> deleteArticle(@PathVariable Long articleId) {
        knowledgeService.deleteArticle(articleId);
        return ResponseEntity.noContent().build();
    }

    // ==================== 术语词典 API ====================

    @GetMapping("/terms")
    public ResponseEntity<List<TermDefinitionResponse>> getTerms(
        @RequestParam(value = "q", required = false) String query
    ) {
        List<TermDefinitionResponse> terms;
        if (query != null && !query.isEmpty()) {
            terms = knowledgeService.searchTerms(query, 20)
                .stream()
                .map(TermDefinitionResponse::fromEntity)
                .toList();
        } else {
            terms = knowledgeService.getAllTerms()
                .stream()
                .map(TermDefinitionResponse::fromEntity)
                .toList();
        }
        return ResponseEntity.ok(terms);
    }

    @GetMapping("/terms/search")
    public ResponseEntity<Map<String, Object>> searchTerms(
        @RequestParam("q") String query
    ) {
        List<TermDefinitionResponse> results = knowledgeService.searchTerms(query, 20)
            .stream()
            .map(TermDefinitionResponse::fromEntity)
            .toList();
        return ResponseEntity.ok(Map.of(
            "terms", results,
            "total", results.size()
        ));
    }

    // ==================== 学习路径 API ====================

    @GetMapping("/learning-paths")
    public ResponseEntity<List<LearningPathResponse>> getLearningPaths() {
        List<LearningPathResponse> paths = knowledgeService.getLearningPaths()
            .stream()
            .map(LearningPathResponse::fromEntity)
            .toList();
        return ResponseEntity.ok(paths);
    }

    // ==================== AI 问答 API ====================

    @PostMapping("/qa")
    public ResponseEntity<QAResponse> askQuestion(@RequestBody QARequest request) {
        Map<String, Object> result = ragService.answerQuestion(request.question(), request.context());

        // 保存 QA 记录（TODO: 需要用户 ID）
        // knowledgeService.createQARecord(userId, request.question(), (String) result.get("answer"), ...);

        return ResponseEntity.ok(new QAResponse(
            (String) result.get("answer"),
            (List<Map<String, Object>>) result.get("sources"),
            (Double) result.get("confidence")
        ));
    }

    @GetMapping("/qa/history")
    public ResponseEntity<List<QARecordResponse>> getQAHistory(@RequestParam Long userId) {
        List<QARecordResponse> history = knowledgeService.getUserQAHistory(userId, 20)
            .stream()
            .map(QARecordResponse::fromEntity)
            .toList();
        return ResponseEntity.ok(history);
    }

    // ==================== 管理 API ====================

    @PostMapping("/sync")
    public ResponseEntity<Map<String, String>> syncKnowledgeBase() {
        ragService.syncKnowledgeBase();
        return ResponseEntity.ok(Map.of("message", "Knowledge base synced successfully"));
    }
}
```

---

## Chunk 4: 整合测试与数据填充

### Task 4: 整合测试与初始数据

**Files:**
- Create: `novelmate-backend/src/test/java/com/myagent/novelmate/integration/KnowledgeHubIntegrationTest.java`
- Create: `novelmate-backend/src/main/resources/data/seed_knowledge_data.sql`

- [ ] **Step 1: 编写整合测试**

```java
// src/test/java/com/myagent/novelmate/integration/KnowledgeHubIntegrationTest.java
package com.myagent.novelmate.integration;

import com.myagent.novelmate.NovelmateApplication;
import com.myagent.novelmate.model.knowledge.KnowledgeArticle;
import com.myagent.novelmate.repository.KnowledgeArticleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = NovelmateApplication.class)
@AutoConfigureMockMvc
class KnowledgeHubIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KnowledgeArticleRepository articleRepository;

    @BeforeEach
    void seedKnowledge() {
        articleRepository.deleteAll();

        KnowledgeArticle article1 = KnowledgeArticle.builder()
            .title("如何塑造立体角色")
            .knowledgeType(KnowledgeArticle.KnowledgeType.TECHNIQUE)
            .content("塑造立体角色是小说创作的核心技巧之一...")
            .summary("介绍角色塑造的技巧")
            .level(KnowledgeArticle.KnowledgeLevel.INTERMEDIATE)
            .isPublic(true)
            .build();

        KnowledgeArticle article2 = KnowledgeArticle.builder()
            .title("三幕结构详解")
            .knowledgeType(KnowledgeArticle.KnowledgeType.TECHNIQUE)
            .content("三幕结构是最经典的故事结构模型...")
            .summary("介绍三幕结构")
            .level(KnowledgeArticle.KnowledgeLevel.BEGINNER)
            .isPublic(true)
            .build();

        articleRepository.save(article1);
        articleRepository.save(article2);
    }

    @Test
    void testGetArticles() throws Exception {
        mockMvc.perform(get("/api/knowledge/articles")
                .param("limit", "10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].title").exists())
            .andExpect(jsonPath("$[0].knowledgeType").exists());
    }

    @Test
    void testGetTerms() throws Exception {
        mockMvc.perform(get("/api/knowledge/terms"))
            .andExpect(status().isOk());
    }

    @Test
    void testGetLearningPaths() throws Exception {
        mockMvc.perform(get("/api/knowledge/learning-paths"))
            .andExpect(status().isOk());
    }
}
```

---

## Summary

本计划实现知识中心模块全部功能：

1. **写作技巧库**: 文章管理、分类浏览、标签搜索 (FR-064)
2. **案例研究**: 经典作品分析、角色/情节/结构/风格多维度分析 (FR-067) - 见补充文件
3. **模板库**: 写作模板收藏、结构模板/角色模板/节奏模板 (FR-068) - 见补充文件
4. **术语词典**: 写作术语解释、分类检索、相关术语推荐 (FR-069) - 见补充文件
5. **AI 问答**: RAG 检索增强生成、智能回答 (FR-065)
6. **学习路径**: 系统化学习路线、循序渐进 (FR-066)

**补充计划文件**: `2026-04-02-knowledge-hub-addendum.md` 包含案例研究、模板库、术语词典的详细实现计划。

### 覆盖的 FR 需求
- FR-064: 写作技巧库 ✅
- FR-065: AI 问答 ✅
- FR-066: 学习路径 ✅
- FR-067: 案例研究 ✅
- FR-068: 模板库 ✅
- FR-069: 术语词典 ✅

### 依赖关系
- 依赖向量数据库 (ChromaDB 或类似)
- 依赖 LLM API (Spring AI 接入 OpenAI/Claude 等)
- 为 AI 生成提供知识增强

### 预计工作量
- 原计划：5-7 个工作日
- 补充功能：1-2 个工作日
- 总计：6-9 个工作日

### Python/FastAPI → Java/Spring Boot 迁移对照

| Python/FastAPI | Java/Spring Boot |
|----------------|------------------|
| SQLAlchemy Model | JPA Entity (@Entity, @Table) |
| Pydantic Schema | Java Record |
| FastAPI Router | @RestController |
| LangChain | Spring AI |
| ChromaDB Python Client | ChromaDB REST API / Java Client |
| async/await | CompletableFuture / Spring AI 响应式 |
| json.dumps() | Jackson JSON 序列化 |

