# 市场洞察模块实现计划 (Java v2.0)

> **执行序号**: 009 | **优先级**: P2 | **状态**: ⏳ 待实施 | **预计工时**: 3-5 天
>
> **For agentic workers:** REQUIRED: Use superpowers:subagent-driven-development (if subagents available) or superpowers:executing-plans to implement this plan. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现题材趋势、热门作品、关键词云、热门套路、读者画像、市场报告功能。

**Architecture:** Spring Boot 3.2.x + Spring AI + JPA, TDD approach with JUnit 5.

**Tech Stack:** Spring Boot 3.2.x, Spring Data JPA, Spring AI, Lombok, JUnit 5, Mockito

---

## 模块说明

**重要提示:** 本模块依赖外部数据源。为实现简化，采用以下策略：
1. 使用 AI 推断生成模拟数据（开发/测试环境）
2. 预留真实数据接口（生产环境可接入）
3. 所有市场数据仅供参考，不构成投资建议

---

## Chunk 1: 市场趋势功能

### Task 1: 市场趋势 Entity & DTO

**Files:**
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/model/market/*.java`
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/dto/market/*.java`
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/service/MarketService.java`
- Test: `novelmate-backend/src/test/java/com/myagent/novelmate/service/MarketServiceTest.java`

- [ ] **Step 1: 创建市场趋势实体**

```java
// src/main/java/com/myagent/novelmate/model/market/MarketTrend.java
package com.myagent.novelmate.model.market;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "market_trends", indexes = {
    @Index(name = "idx_genre", columnList = "genre"),
    @Index(name = "idx_genre_date", columnList = "genre, data_date")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketTrend {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String genre; // 题材类型

    @Column(name = "trend_score", nullable = false)
    private Double trendScore; // 趋势分数 0-100

    @Column(name = "heat_value")
    private Integer heatValue = 0; // 热度值

    @Column(name = "week_change")
    private Double weekChange; // 周变化率

    @Column(name = "month_change")
    private Double monthChange; // 月变化率

    @Column(columnDefinition = "text")
    private String description;

    @Column(columnDefinition = "text")
    private String keywords; // JSON 字符串，关键词列表

    @Column(name = "data_date", nullable = false)
    private Instant dataDate; // 数据日期

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Override
    public String toString() {
        return "MarketTrend{" + genre + " (" + dataDate + ")}";
    }
}

// src/main/java/com/myagent/novelmate/model/market/HotWork.java
package com.myagent.novelmate.model.market;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "hot_works", indexes = {
    @Index(name = "idx_genre", columnList = "genre")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HotWork {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 100)
    private String author;

    @Column(nullable = false, length = 50)
    private String genre;

    @Column(length = 50)
    private String platform; // 来源平台

    @Column(name = "heat_score")
    private Integer heatScore = 0; // 热度分数

    @Column(name = "word_count")
    private Integer wordCount; // 字数

    @Column(name = "chapter_count")
    private Integer chapterCount; // 章节数

    @Column(columnDefinition = "text")
    private String description;

    @Column(columnDefinition = "text")
    private String tags; // JSON 字符串，标签列表

    @Column
    private Integer ranking; // 排名

    @Column(name = "data_date", nullable = false)
    private Instant dataDate;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Override
    public String toString() {
        return "HotWork{" + title + "}";
    }
}

// src/main/java/com/myagent/novelmate/model/market/KeywordCloud.java
package com.myagent.novelmate.model.market;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "keyword_clouds", indexes = {
    @Index(name = "idx_genre", columnList = "genre"),
    @Index(name = "idx_keyword_genre", columnList = "keyword, genre")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeywordCloud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String genre;

    @Column(nullable = false, length = 100)
    private String keyword;

    @Column
    private Integer frequency = 0; // 词频

    @Column
    private Double trend; // 趋势 0-1

    @Column(length = 50)
    private String category; // 分类：角色/情节/设定等

    @Column(name = "data_date", nullable = false)
    private Instant dataDate;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Override
    public String toString() {
        return "KeywordCloud{" + keyword + " (" + genre + ")}";
    }
}
```

- [ ] **Step 2: 创建 DTOs**

```java
// src/main/java/com/myagent/novelmate/dto/market/MarketTrendResponse.java
package com.myagent.novelmate.dto.market;

import java.time.Instant;
import java.util.List;

public record MarketTrendResponse(
    Long id,
    String genre,
    Double trendScore,
    Integer heatValue,
    Double weekChange,
    Double monthChange,
    String description,
    List<String> keywords,
    Instant dataDate,
    Instant createdAt
) {
    public static MarketTrendResponse fromEntity(com.myagent.novelmate.model.market.MarketTrend entity) {
        // 解析 JSON keywords
        List<String> keywordList = entity.getKeywords() != null
            ? parseJsonArray(entity.getKeywords())
            : List.of();

        return new MarketTrendResponse(
            entity.getId(),
            entity.getGenre(),
            entity.getTrendScore(),
            entity.getHeatValue(),
            entity.getWeekChange(),
            entity.getMonthChange(),
            entity.getDescription(),
            keywordList,
            entity.getDataDate(),
            entity.getCreatedAt()
        );
    }

    private static List<String> parseJsonArray(String json) {
        // 简单 JSON 数组解析（实际应使用 Jackson）
        if (json == null || json.length() < 2) return List.of();
        String content = json.substring(1, json.length() - 1);
        return List.of(content.split(",\\s*"));
    }
}

// src/main/java/com/myagent/novelmate/dto/market/HotWorkResponse.java
package com.myagent.novelmate.dto.market;

import java.time.Instant;
import java.util.List;

public record HotWorkResponse(
    Long id,
    String title,
    String author,
    String genre,
    String platform,
    Integer heatScore,
    Integer wordCount,
    Integer chapterCount,
    String description,
    List<String> tags,
    Integer ranking,
    Instant dataDate,
    Instant createdAt
) {
    public static HotWorkResponse fromEntity(com.myagent.novelmate.model.market.HotWork entity) {
        List<String> tagList = entity.getTags() != null
            ? parseJsonArray(entity.getTags())
            : List.of();

        return new HotWorkResponse(
            entity.getId(),
            entity.getTitle(),
            entity.getAuthor(),
            entity.getGenre(),
            entity.getPlatform(),
            entity.getHeatScore(),
            entity.getWordCount(),
            entity.getChapterCount(),
            entity.getDescription(),
            tagList,
            entity.getRanking(),
            entity.getDataDate(),
            entity.getCreatedAt()
        );
    }

    private static List<String> parseJsonArray(String json) {
        if (json == null || json.length() < 2) return List.of();
        String content = json.substring(1, json.length() - 1);
        return List.of(content.split(",\\s*"));
    }
}

// src/main/java/com/myagent/novelmate/dto/market/KeywordItem.java
package com.myagent.novelmate.dto.market;

public record KeywordItem(
    String text,
    Integer value,
    Double trend
) {}

// src/main/java/com/myagent/novelmate/dto/market/KeywordCloudResponse.java
package com.myagent.novelmate.dto.market;

import java.time.Instant;
import java.util.List;

public record KeywordCloudResponse(
    String genre,
    List<KeywordItem> keywords,
    Instant dataDate
) {}

// src/main/java/com/myagent/novelmate/dto/market/MarketTrendSummary.java
package com.myagent.novelmate.dto.market;

import java.util.List;

public record MarketTrendSummary(
    List<String> trendingGenres,
    List<String> decliningGenres,
    List<String> hotKeywords,
    String marketInsights
) {}
```

- [ ] **Step 3: 创建 Repository**

```java
// src/main/java/com/myagent/novelmate/repository/MarketTrendRepository.java
package com.myagent.novelmate.repository;

import com.myagent.novelmate.model.market.MarketTrend;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface MarketTrendRepository extends JpaRepository<MarketTrend, Long> {
    List<MarketTrend> findByGenreOrderByTrendScoreDescDataDateDesc(String genre, int limit);
    List<MarketTrend> findAllByOrderByTrendScoreDescDataDateDesc(int limit);

    @Query("SELECT DISTINCT m.data_date FROM MarketTrend m ORDER BY m.data_date DESC")
    List<Instant> findLatestDataDate();
}

// src/main/java/com/myagent/novelmate/repository/HotWorkRepository.java
package com.myagent.novelmate.repository;

import com.myagent.novelmate.model.market.HotWork;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HotWorkRepository extends JpaRepository<HotWork, Long> {
    List<HotWork> findByGenreOrderByHeatScoreDescRanking(String genre, int limit);
    List<HotWork> findAllByOrderByHeatScoreDescRanking(int limit);
}

// src/main/java/com/myagent/novelmate/repository/KeywordCloudRepository.java
package com.myagent.novelmate.repository;

import com.myagent.novelmate.model.market.KeywordCloud;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KeywordCloudRepository extends JpaRepository<KeywordCloud, Long> {
    List<KeywordCloud> findByGenreOrderByFrequencyDesc(String genre, int limit);
    List<KeywordCloud> findAllByOrderByFrequencyDesc(int limit);

    @Query("SELECT k.keyword, SUM(k.frequency) as totalFreq FROM KeywordCloud k GROUP BY k.keyword ORDER BY totalFreq DESC")
    List<Object[]> findTopKeywords(int limit);
}
```

- [ ] **Step 4: 创建市场服务**

```java
// src/main/java/com/myagent/novelmate/service/MarketService.java
package com.myagent.novelmate.service;

import com.myagent.novelmate.model.market.*;
import com.myagent.novelmate.repository.MarketTrendRepository;
import com.myagent.novelmate.repository.HotWorkRepository;
import com.myagent.novelmate.repository.KeywordCloudRepository;
import com.myagent.novelmate.dto.market.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MarketService {

    private final MarketTrendRepository trendRepository;
    private final HotWorkRepository hotWorkRepository;
    private final KeywordCloudRepository keywordRepository;

    public List<MarketTrendResponse> getTrends(String genre, int limit) {
        List<MarketTrend> trends = genre != null
            ? trendRepository.findByGenreOrderByTrendScoreDescDataDateDesc(genre, limit)
            : trendRepository.findAllByOrderByTrendScoreDescDataDateDesc(limit);

        return trends.stream()
            .map(MarketTrendResponse::fromEntity)
            .toList();
    }

    public List<HotWorkResponse> getHotWorks(String genre, int limit) {
        List<HotWork> works = genre != null
            ? hotWorkRepository.findByGenreOrderByHeatScoreDescRanking(genre, limit)
            : hotWorkRepository.findAllByOrderByHeatScoreDescRanking(limit);

        return works.stream()
            .map(HotWorkResponse::fromEntity)
            .toList();
    }

    public KeywordCloudResponse getKeywordCloud(String genre) {
        List<KeywordCloud> keywords = genre != null
            ? keywordRepository.findByGenreOrderByFrequencyDesc(genre, 50)
            : keywordRepository.findAllByOrderByFrequencyDesc(50);

        List<KeywordItem> items = keywords.stream()
            .map(kw -> new KeywordItem(kw.getKeyword(), kw.getFrequency(), kw.getTrend()))
            .toList();

        return new KeywordCloudResponse(
            genre != null ? genre : "all",
            items,
            Instant.now()
        );
    }

    public MarketTrendSummary getMarketSummary() {
        List<Instant> latestDates = trendRepository.findLatestDataDate();
        if (latestDates.isEmpty()) {
            return new MarketTrendSummary(
                List.of(),
                List.of(),
                List.of(),
                "暂无市场数据"
            );
        }

        List<MarketTrend> trends = trendRepository.findAllByOrderByTrendScoreDescDataDateDesc(50);

        // 分析上升/下降题材
        List<String> trending = trends.stream()
            .filter(t -> t.getWeekChange() != null && t.getWeekChange() > 0.1)
            .map(MarketTrend::getGenre)
            .distinct()
            .limit(5)
            .toList();

        List<String> declining = trends.stream()
            .filter(t -> t.getWeekChange() != null && t.getWeekChange() < -0.1)
            .map(MarketTrend::getGenre)
            .distinct()
            .limit(5)
            .toList();

        // 热门关键词
        List<String> hotKeywords = keywordRepository.findTopKeywords(10).stream()
            .map(row -> (String) row[0])
            .toList();

        return new MarketTrendSummary(
            trending,
            declining,
            hotKeywords,
            generateInsights(trends)
        );
    }

    private String generateInsights(List<MarketTrend> trends) {
        if (trends.isEmpty()) {
            return "暂无足够数据生成洞察";
        }

        String topGenre = trends.get(0).getGenre();
        double avgTrend = trends.stream().mapToDouble(MarketTrend::getTrendScore).average().orElse(0);

        return String.format("当前市场热度最高的题材是%s，平均趋势分数为%.1f。建议关注新兴题材的创作机会。",
            topGenre, avgTrend);
    }

    // ==================== 数据填充（开发环境用） ====================

    @Transactional
    public void seedMockData() {
        Instant baseDate = Instant.now();
        Random random = new Random();

        List<String> genres = List.of("玄幻", "仙侠", "都市", "历史", "科幻", "游戏", "言情", "悬疑");

        // 填充趋势数据
        for (String genre : genres) {
            MarketTrend trend = MarketTrend.builder()
                .genre(genre)
                .trendScore(50 + random.nextDouble() * 50)
                .heatValue(1000 + random.nextInt(9000))
                .weekChange(-0.3 + random.nextDouble() * 0.8)
                .monthChange(-0.5 + random.nextDouble() * 1.3)
                .description(genre + "题材市场趋势")
                .keywords("[\"修炼\", \"冒险\", \"成长\"]")
                .dataDate(baseDate)
                .build();
            trendRepository.save(trend);
        }

        // 填充热门作品
        List<String[]> hotWorksData = List.of(
            new String[]{"斗破苍穹", "天蚕土豆", "玄幻"},
            new String[]{"凡人修仙传", "忘语", "仙侠"},
            new String[]{"全职高手", "蝴蝶蓝", "游戏"},
            new String[]{"诡秘之主", "爱潜水的乌贼", "玄幻"},
            new String[]{"大王饶命", "会说话的肘子", "都市"}
        );

        for (String[] work : hotWorksData) {
            HotWork hotWork = HotWork.builder()
                .title(work[0])
                .author(work[1])
                .genre(work[2])
                .platform("起点中文网")
                .heatScore(5000 + random.nextInt(5000))
                .wordCount(1000000 + random.nextInt(4000000))
                .chapterCount(500 + random.nextInt(1500))
                .ranking(1 + random.nextInt(50))
                .dataDate(baseDate)
                .build();
            hotWorkRepository.save(hotWork);
        }

        // 填充关键词
        List<String[]> keywordsData = List.of(
            new String[]{"系统", "玄幻", "500", "0.8"},
            new String[]{"修仙", "仙侠", "450", "0.7"},
            new String[]{"重生", "都市", "400", "0.6"},
            new String[]{"穿越", "历史", "380", "0.5"},
            new String[]{"机甲", "科幻", "300", "0.4"}
        );

        for (String[] kwData : keywordsData) {
            KeywordCloud kw = KeywordCloud.builder()
                .keyword(kwData[0])
                .genre(kwData[1])
                .frequency(Integer.parseInt(kwData[2]))
                .trend(Double.parseDouble(kwData[3]))
                .category("设定")
                .dataDate(baseDate)
                .build();
            keywordRepository.save(kw);
        }
    }
}
```

- [ ] **Step 5: 提交**

```bash
git add novelmate-backend/src/main/java/com/myagent/novelmate/model/market/*.java
git add novelmate-backend/src/main/java/com/myagent/novelmate/dto/market/*.java
git add novelmate-backend/src/main/java/com/myagent/novelmate/service/MarketService.java
git add novelmate-backend/src/main/java/com/myagent/novelmate/repository/*Repository.java
git commit -m "feat(market): add MarketTrend entities and MarketService

- Add MarketTrend, HotWork, KeywordCloud JPA entities
- Add DTOs: MarketTrendResponse, HotWorkResponse, KeywordCloudResponse, MarketTrendSummary
- Add Repositories for market data access
- Add MarketService with getTrends, getHotWorks, getKeywordCloud, getMarketSummary
- Add seedMockData for development/testing

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Chunk 2: 市场洞察 API

### Task 2: 市场洞察 Controller

**Files:**
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/controller/MarketInsightController.java`
- Test: `novelmate-backend/src/test/java/com/myagent/novelmate/controller/MarketInsightControllerTest.java`

- [ ] **Step 1: 创建市场洞察 API Controller**

```java
// src/main/java/com/myagent/novelmate/controller/MarketInsightController.java
package com.myagent.novelmate.controller;

import com.myagent.novelmate.dto.market.*;
import com.myagent.novelmate.service.MarketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/market")
@RequiredArgsConstructor
@Tag(name = "Market Insight", description = "市场洞察 API")
public class MarketInsightController {

    private final MarketService marketService;

    @GetMapping("/trends")
    public ResponseEntity<List<MarketTrendResponse>> getMarketTrends(
        @RequestParam(value = "genre", required = false) String genre,
        @RequestParam(value = "limit", defaultValue = "10") int limit
    ) {
        return ResponseEntity.ok(marketService.getTrends(genre, limit));
    }

    @GetMapping("/hot-works")
    public ResponseEntity<List<HotWorkResponse>> getHotWorks(
        @RequestParam(value = "genre", required = false) String genre,
        @RequestParam(value = "limit", defaultValue = "20") int limit
    ) {
        return ResponseEntity.ok(marketService.getHotWorks(genre, limit));
    }

    @GetMapping("/keywords")
    public ResponseEntity<KeywordCloudResponse> getKeywordCloud(
        @RequestParam(value = "genre", required = false) String genre
    ) {
        return ResponseEntity.ok(marketService.getKeywordCloud(genre));
    }

    @GetMapping("/summary")
    public ResponseEntity<MarketTrendSummary> getMarketSummary() {
        return ResponseEntity.ok(marketService.getMarketSummary());
    }

    @PostMapping("/seed-data")
    public ResponseEntity<Map<String, String>> seedMockData() {
        marketService.seedMockData();
        return ResponseEntity.ok(Map.of(
            "message", "Mock data seeded successfully"
        ));
    }
}
```

- [ ] **Step 2: 提交**

```bash
git add novelmate-backend/src/main/java/com/myagent/novelmate/controller/MarketInsightController.java
git commit -m "feat(api): add market insight API endpoints

- Add MarketInsightController at /api/market
- Endpoints: trends, hot-works, keywords, summary, seed-data

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Chunk 3: 整合测试

### Task 3: 整合测试

**Files:**
- Create: `novelmate-backend/src/test/java/com/myagent/novelmate/integration/MarketInsightIntegrationTest.java`

- [ ] **Step 1: 编写整合测试**

```java
// src/test/java/com/myagent/novelmate/integration/MarketInsightIntegrationTest.java
package com.myagent.novelmate.integration;

import com.myagent.novelmate.NovelmateApplication;
import com.myagent.novelmate.service.MarketService;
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
class MarketInsightIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MarketService marketService;

    @BeforeEach
    void seedData() {
        marketService.seedMockData();
    }

    @Test
    void testGetMarketTrends() throws Exception {
        mockMvc.perform(get("/api/market/trends")
                .param("limit", "5"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].genre").exists())
            .andExpect(jsonPath("$[0].trendScore").exists());
    }

    @Test
    void testGetHotWorks() throws Exception {
        mockMvc.perform(get("/api/market/hot-works")
                .param("limit", "10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].title").exists());
    }

    @Test
    void testGetKeywordCloud() throws Exception {
        mockMvc.perform(get("/api/market/keywords"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.keywords").exists())
            .andExpect(jsonPath("$.keywords.length()").value(org.hamcrest.Matchers.greaterThan(0)));
    }

    @Test
    void testGetMarketSummary() throws Exception {
        mockMvc.perform(get("/api/market/summary"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.trendingGenres").exists())
            .andExpect(jsonPath("$.hotKeywords").exists());
    }
}
```

- [ ] **Step 2: 提交**

```bash
git add novelmate-backend/src/test/java/com/myagent/novelmate/integration/MarketInsightIntegrationTest.java
git commit -m "test: add integration tests for market insight

- Add MarketInsightIntegrationTest for market endpoints

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Summary

本计划实现市场洞察模块全部功能：

1. **题材趋势**: 各题材热度趋势、变化率分析
2. **热门作品**: 热门作品排行榜
3. **关键词云**: 高频关键词提取
4. **市场概览**: 综合市场分析
5. **热门套路**: 套路模板库、套路识别、原创度分析（FR-052）- 见补充文件
6. **读者画像**: 年龄段、性别比例、阅读偏好、付费意愿（FR-054）- 见补充文件
7. **作品对比**: 作品相似度对比、相似作品推荐（FR-055）- 见补充文件

**补充计划文件**: `2026-04-02-market-insight-addendum.md` 包含热门套路、读者画像、作品对比的详细实现计划。

### 覆盖的 FR 需求
- FR-051: 题材趋势 ✅
- FR-052: 热门套路 ✅
- FR-053: 热门关键词 ✅
- FR-054: 读者画像 ✅
- FR-055: 作品对比 ✅

### 数据来源说明
- 开发/测试环境：使用模拟数据
- 生产环境：可接入真实数据源或 AI 推断

### 预计工作量
- 原计划：3-5 个工作日
- 补充功能：1-2 个工作日
- 总计：4-7 个工作日

### Python/FastAPI → Java/Spring Boot 迁移对照

| Python/FastAPI | Java/Spring Boot |
|----------------|------------------|
| SQLAlchemy Model | JPA Entity (@Entity, @Table) |
| Pydantic Schema | Java Record |
| FastAPI Router | @RestController |
| func.sum() | JPA Specification 或 @Query |
| random.uniform() | java.util.Random |
| List[Dict] | List<Map<String, Object>> |
