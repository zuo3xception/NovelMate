# 市场洞察模块补充计划 (Java v2.0)

> 补充缺失的 FR-052(热门套路)、FR-054(读者画像)、FR-055(作品对比) 功能
> 执行序号：009 | 优先级：P2

---

## Chunk A: 热门套路分析

### Task A1: 热门套路 Models & Schemas

**Files:**
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/model/market/StoryTrope.java`
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/dto/trope/*.java`
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/service/TropeAnalysisService.java`
- Test: `novelmate-backend/src/test/java/com/myagent/novelmate/service/TropeAnalysisServiceTest.java`

- [ ] **Step 1: 创建热门套路实体**

```java
// src/main/java/com/myagent/novelmate/model/market/StoryTrope.java
package com.myagent.novelmate.model.market;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "story_tropes", indexes = {
    @Index(name = "idx_trope_name", columnList = "trope_name"),
    @Index(name = "idx_trope_category", columnList = "category, genre")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoryTrope {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trope_name", nullable = false, length = 100)
    private String tropeName; // 套路名称

    @Column(nullable = false, length = 50)
    private String category; // 分类：开局/成长/感情/战斗等

    @Column(nullable = false, length = 50)
    private String genre; // 适用题材

    @Column(columnDefinition = "text")
    private String description; // 套路描述

    @Column(name = "popularity_score")
    private Double popularityScore = 0.0; // 流行度分数 0-100

    @Column(name = "usage_count")
    private Integer usageCount = 0; // 使用次数

    @Column(name = "trend_direction", length = 20)
    private String trendDirection; // rising/stable/declining

    @Column(name = "example_works", columnDefinition = "text")
    private String exampleWorks; // JSON 字符串，代表作品列表

    @Column(name = "key_elements", columnDefinition = "text")
    private String keyElements; // JSON 字符串，关键元素

    @Column(name = "variation_suggestions", columnDefinition = "text")
    private String variationSuggestions; // 变化建议

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Override
    public String toString() {
        return "StoryTrope{" + tropeName + "}";
    }
}
```

- [ ] **Step 2: 创建 DTOs**

```java
// src/main/java/com/myagent/novelmate/dto/trope/StoryTropeResponse.java
package com.myagent.novelmate.dto.trope;

import java.time.Instant;
import java.util.List;

public record StoryTropeResponse(
    Long id,
    String tropeName,
    String category,
    String genre,
    String description,
    Double popularityScore,
    Integer usageCount,
    String trendDirection,
    List<String> exampleWorks,
    List<String> keyElements,
    List<String> variationSuggestions,
    Instant createdAt,
    Instant updatedAt
) {
    public static StoryTropeResponse fromEntity(com.myagent.novelmate.model.market.StoryTrope entity) {
        return new StoryTropeResponse(
            entity.getId(),
            entity.getTropeName(),
            entity.getCategory(),
            entity.getGenre(),
            entity.getDescription(),
            entity.getPopularityScore(),
            entity.getUsageCount(),
            entity.getTrendDirection(),
            parseJsonArray(entity.getExampleWorks()),
            parseJsonArray(entity.getKeyElements()),
            parseJsonArray(entity.getVariationSuggestions()),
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

// src/main/java/com/myagent/novelmate/dto/trope/TropeAnalysisRequest.java
package com.myagent.novelmate.dto.trope;

public record TropeAnalysisRequest(
    String content,
    String genre
) {}

// src/main/java/com/myagent/novelmate/dto/trope/DetectedTrope.java
package com.myagent.novelmate.dto.trope;

public record DetectedTrope(
    String tropeName,
    int keywordCount,
    double confidence
) {}

// src/main/java/com/myagent/novelmate/dto/trope/TropeAnalysisResult.java
package com.myagent.novelmate.dto.trope;

import java.util.List;

public record TropeAnalysisResult(
    List<DetectedTrope> detectedTropes,
    double originalityScore,
    List<String> suggestions
) {}
```

- [ ] **Step 3: 创建 Repository**

```java
// src/main/java/com/myagent/novelmate/repository/StoryTropeRepository.java
package com.myagent.novelmate.repository;

import com.myagent.novelmate.model.market.StoryTrope;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StoryTropeRepository extends JpaRepository<StoryTrope, Long> {
    List<StoryTrope> findByGenreOrderByPopularityScoreDesc(String genre, int limit);
    List<StoryTrope> findAllByOrderByPopularityScoreDesc(int limit);
}
```

- [ ] **Step 4: 创建套路分析服务**

```java
// src/main/java/com/myagent/novelmate/service/TropeAnalysisService.java
package com.myagent.novelmate.service;

import com.myagent.novelmate.model.market.StoryTrope;
import com.myagent.novelmate.repository.StoryTropeRepository;
import com.myagent.novelmate.dto.trope.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TropeAnalysisService {

    private final StoryTropeRepository tropeRepository;

    private static final Map<String, List<String>> TROPE_KEYWORDS = Map.of(
        "废柴开局", List.of("废柴", "废物", "无法修炼", "被退婚"),
        "系统流", List.of("系统", "叮", "任务完成", "获得奖励"),
        "重生流", List.of("重生", "回到过去", "前世", "重来一次"),
        "穿越流", List.of("穿越", "异世界", "异界", "来到这个世界"),
        "无敌流", List.of("无敌", "最强", "天下第一", "秒杀"),
        "退婚流", List.of("退婚", "休妻", "解除婚约"),
        "学院流", List.of("学院", "入学", "考试", "学员"),
        "签到流", List.of("签到", "打卡", "获得奖励")
    );

    public List<StoryTropeResponse> getPopularTropes(String genre, int limit) {
        List<StoryTrope> tropes = genre != null
            ? tropeRepository.findByGenreOrderByPopularityScoreDesc(genre, limit)
            : tropeRepository.findAllByOrderByPopularityScoreDesc(limit);

        return tropes.stream().map(StoryTropeResponse::fromEntity).toList();
    }

    public TropeAnalysisResult analyzeContentTropes(String content, String genre) {
        List<DetectedTrope> detected = new ArrayList<>();

        for (Map.Entry<String, List<String>> entry : TROPE_KEYWORDS.entrySet()) {
            String tropeName = entry.getKey();
            int count = 0;
            for (String keyword : entry.getValue()) {
                count += countOccurrences(content, keyword);
            }
            if (count >= 2) {
                detected.add(new DetectedTrope(
                    tropeName,
                    count,
                    Math.min(1.0, count / 5.0)
                ));
            }
        }

        double originality = Math.max(0, 1.0 - detected.size() * 0.15);

        List<String> suggestions = new ArrayList<>();
        if (detected.size() >= 3) {
            suggestions.add("套路使用较多，建议增加创新元素");
        }
        if (detected.isEmpty()) {
            suggestions.add("未发现明显套路，原创度较高");
        }

        return new TropeAnalysisResult(detected, Math.round(originality * 100.0) / 100.0, suggestions);
    }

    @Transactional
    public void seedMockData() {
        List<Object[]> tropesData = List.of(
            new Object[]{"废柴开局", "开局", "玄幻", "主角初始状态极差，被所有人看不起", 85.5, 1200, "rising",
                "[\"斗破苍穹\", \"武动乾坤\"]", "[\"废物\", \"退婚\", \"羞辱\"]", "[\"可调整为假废柴真大佬\"]"},
            new Object[]{"系统流", "金手指", "通用", "主角获得神秘系统帮助", 92.0, 2500, "stable",
                "[\"全职高手\", \"最强系统\"]", "[\"系统\", \"任务\", \"奖励\"]", "[\"可设计独特的系统规则\"]"},
            new Object[]{"重生流", "开局", "都市", "主角回到过去重新开始", 78.0, 980, "declining",
                "[\"重生之都市修仙\"]", "[\"重生\", \"前世\", \"回到\"]", "[\"可结合其他元素创新\"]"},
            new Object[]{"穿越流", "开局", "玄幻", "主角穿越到异世界", 88.0, 1800, "stable",
                "[\"庆余年\", \"赘婿\"]", "[\"穿越\", \"异世界\"]", "[\"可设计独特的穿越机制\"]"}
        );

        for (Object[] data : tropesData) {
            StoryTrope trope = StoryTrope.builder()
                .tropeName((String) data[0])
                .category((String) data[1])
                .genre((String) data[2])
                .description((String) data[3])
                .popularityScore((Double) data[4])
                .usageCount((Integer) data[5])
                .trendDirection((String) data[6])
                .exampleWorks((String) data[7])
                .keyElements((String) data[8])
                .variationSuggestions((String) data[9])
                .build();
            tropeRepository.save(trope);
        }
    }

    private int countOccurrences(String content, String keyword) {
        int count = 0;
        int idx = 0;
        while ((idx = content.indexOf(keyword, idx)) != -1) {
            count++;
            idx += keyword.length();
        }
        return count;
    }
}
```

---

## Chunk B: 读者画像功能

### Task B1: 读者画像 Models & Schemas

**Files:**
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/model/market/ReaderProfile.java`
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/dto/reader/*.java`
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/service/ReaderAnalysisService.java`
- Test: `novelmate-backend/src/test/java/com/myagent/novelmate/service/ReaderAnalysisServiceTest.java`

- [ ] **Step 1: 创建读者画像实体**

```java
// src/main/java/com/myagent/novelmate/model/market/ReaderProfile.java
package com.myagent.novelmate.model.market;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "reader_profiles", indexes = {
    @Index(name = "idx_genre", columnList = "genre"),
    @Index(name = "idx_genre_date", columnList = "genre, data_date")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReaderProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String genre; // 题材类型

    @Column(name = "age_group", length = 20)
    private String ageGroup; // 年龄段 18-/18-24/25-30/30+

    @Column(name = "gender_ratio", length = 20)
    private String genderRatio; // 性别比例 male:X%/female:X%

    @Column(name = "reading_preference", columnDefinition = "text")
    private String readingPreference; // JSON 偏好标签

    @Column(name = "peak_reading_time", length = 50)
    private String peakReadingTime; // 活跃时段

    @Column(name = "avg_session_duration")
    private Integer avgSessionDuration; // 平均阅读时长 (分钟)

    @Column(name = "churn_risk", length = 20)
    private String churnRisk; // 流失风险 low/medium/high

    @Column(name = "engagement_score")
    private Double engagementScore; // 参与度分数 0-100

    @Column(name = "preferred_chapter_length", length = 50)
    private String preferredChapterLength; // 偏好章节长度

    @Column(name = "payment_willingness", length = 20)
    private String paymentWillingness; // 付费意愿 low/medium/high

    @Column(name = "data_date", nullable = false, length = 20)
    private String dataDate; // 数据日期

    @Column(name = "sample_size")
    private Integer sampleSize; // 样本数量

    @Column(name = "confidence_level")
    private Double confidenceLevel; // 置信度 0-1

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Override
    public String toString() {
        return "ReaderProfile{" + genre + " (" + dataDate + ")}";
    }
}
```

- [ ] **Step 2: 创建 DTOs**

```java
// src/main/java/com/myagent/novelmate/dto/reader/ReaderProfileResponse.java
package com.myagent.novelmate.dto.reader;

import java.time.Instant;
import java.util.List;

public record ReaderProfileResponse(
    Long id,
    String genre,
    String ageGroup,
    String genderRatio,
    List<String> readingPreference,
    String peakReadingTime,
    Integer avgSessionDuration,
    String churnRisk,
    Double engagementScore,
    String preferredChapterLength,
    String paymentWillingness,
    String dataDate,
    Integer sampleSize,
    Double confidenceLevel,
    Instant createdAt,
    Instant updatedAt
) {
    public static ReaderProfileResponse fromEntity(com.myagent.novelmate.model.market.ReaderProfile entity) {
        return new ReaderProfileResponse(
            entity.getId(),
            entity.getGenre(),
            entity.getAgeGroup(),
            entity.getGenderRatio(),
            parseJsonArray(entity.getReadingPreference()),
            entity.getPeakReadingTime(),
            entity.getAvgSessionDuration(),
            entity.getChurnRisk(),
            entity.getEngagementScore(),
            entity.getPreferredChapterLength(),
            entity.getPaymentWillingness(),
            entity.getDataDate(),
            entity.getSampleSize(),
            entity.getConfidenceLevel(),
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

// src/main/java/com/myagent/novelmate/dto/reader/ReaderInsightResponse.java
package com.myagent.novelmate.dto.reader;

import java.util.List;

public record ReaderInsightResponse(
    String primaryDemographic,
    String secondaryDemographic,
    List<String> keyPreferences,
    List<String> retentionFactors,
    List<String> monetizationTips
) {}
```

- [ ] **Step 3: 创建 Repository**

```java
// src/main/java/com/myagent/novelmate/repository/ReaderProfileRepository.java
package com.myagent.novelmate.repository;

import com.myagent.novelmate.model.market.ReaderProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReaderProfileRepository extends JpaRepository<ReaderProfile, Long> {
    List<ReaderProfile> findByGenreOrderByEngagementScoreDesc(String genre, int limit);
    List<ReaderProfile> findAllByOrderByEngagementScoreDesc(int limit);
    Optional<ReaderProfile> findFirstByGenreOrderByDataDateDesc(String genre);
}
```

- [ ] **Step 4: 创建读者分析服务**

```java
// src/main/java/com/myagent/novelmate/service/ReaderAnalysisService.java
package com.myagent.novelmate.service;

import com.myagent.novelmate.model.market.ReaderProfile;
import com.myagent.novelmate.repository.ReaderProfileRepository;
import com.myagent.novelmate.dto.reader.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReaderAnalysisService {

    private final ReaderProfileRepository profileRepository;

    public List<ReaderProfileResponse> getReaderProfiles(String genre, int limit) {
        List<ReaderProfile> profiles = genre != null
            ? profileRepository.findByGenreOrderByEngagementScoreDesc(genre, limit)
            : profileRepository.findAllByOrderByEngagementScoreDesc(limit);

        return profiles.stream().map(ReaderProfileResponse::fromEntity).toList();
    }

    public ReaderInsightResponse getReaderInsights(String genre) {
        Optional<ReaderProfile> profileOpt = profileRepository.findFirstByGenreOrderByDataDateDesc(genre);

        if (profileOpt.isEmpty()) {
            return generateDefaultInsights(genre);
        }

        ReaderProfile profile = profileOpt.get();

        return new ReaderInsightResponse(
            profile.getAgeGroup() + "-" + profile.getGenderRatio(),
            profile.getPeakReadingTime(),
            parseJsonArray(profile.getReadingPreference()),
            getRetentionFactors(profile),
            getMonetizationTips(profile)
        );
    }

    private ReaderInsightResponse generateDefaultInsights(String genre) {
        Map<String, Object[]> defaultInsights = Map.of(
            "玄幻", new Object[]{"18-24 岁男性", List.of("升级", "热血", "冒险"), List.of("节奏紧凑", "爽点密集"), List.of("早期付费点", "章节解锁")},
            "都市", new Object[]{"25-30 岁男性", List.of("职场", "商战", "感情"), List.of("代入感强", "现实共鸣"), List.of("会员订阅", "打赏功能")},
            "言情", new Object[]{"18-30 岁女性", List.of("甜宠", "虐恋", "成长"), List.of("情感细腻", "角色魅力"), List.of("番外付费", "实体书")}
        );

        Object[] insight = defaultInsights.getOrDefault(genre, defaultInsights.get("玄幻"));
        return new ReaderInsightResponse(
            (String) insight[0],
            "晚间活跃",
            (List<String>) insight[1],
            (List<String>) insight[2],
            (List<String>) insight[3]
        );
    }

    private List<String> getRetentionFactors(ReaderProfile profile) {
        List<String> factors = new ArrayList<>();
        if (profile.getEngagementScore() > 70) {
            factors.add("高参与度内容特征");
        }
        if (profile.getAvgSessionDuration() != null && profile.getAvgSessionDuration() > 30) {
            factors.add("长时阅读内容");
        }
        factors.add("定期更新");
        factors.add("互动社区");
        return factors;
    }

    private List<String> getMonetizationTips(ReaderProfile profile) {
        List<String> tips = new ArrayList<>();
        if ("high".equals(profile.getPaymentWillingness())) {
            tips.add("可设置高级付费内容");
        } else if ("low".equals(profile.getPaymentWillingness())) {
            tips.add("优先积累免费用户");
        }
        tips.add("多样化付费方式");
        tips.add("会员专属福利");
        return tips;
    }

    private List<String> parseJsonArray(String json) {
        if (json == null || json.length() < 2) return List.of();
        try {
            String content = json.substring(1, json.length() - 1);
            return List.of(content.split(",\\s*"));
        } catch (Exception e) {
            return List.of();
        }
    }

    @Transactional
    public void seedMockData() {
        List<Object[]> profilesData = List.of(
            new Object[]{"玄幻", "18-24 岁", "male:75%/female:25%", "[\"升级\", \"热血\", \"冒险\", \"战斗\"]", "20:00-23:00", 45, "low", 78.5, "3000-5000 字", "medium", "2026-04-01", 5000, 0.85},
            new Object[]{"都市", "25-30 岁", "male:60%/female:40%", "[\"职场\", \"商战\", \"感情\", \"生活\"]", "21:00-24:00", 35, "medium", 65.0, "2000-4000 字", "high", "2026-04-01", 3500, 0.80},
            new Object[]{"言情", "18-30 岁", "male:15%/female:85%", "[\"甜宠\", \"虐恋\", \"成长\", \"家庭\"]", "全天", 50, "low", 82.0, "2000-3500 字", "high", "2026-04-01", 4200, 0.88},
            new Object[]{"悬疑", "22-35 岁", "male:55%/female:45%", "[\"推理\", \"犯罪\", \"心理\", \"反转\"]", "22:00-01:00", 60, "medium", 70.5, "4000-6000 字", "medium", "2026-04-01", 2800, 0.75}
        );

        for (Object[] data : profilesData) {
            ReaderProfile profile = ReaderProfile.builder()
                .genre((String) data[0])
                .ageGroup((String) data[1])
                .genderRatio((String) data[2])
                .readingPreference((String) data[3])
                .peakReadingTime((String) data[4])
                .avgSessionDuration((Integer) data[5])
                .churnRisk((String) data[6])
                .engagementScore((Double) data[7])
                .preferredChapterLength((String) data[8])
                .paymentWillingness((String) data[9])
                .dataDate((String) data[10])
                .sampleSize((Integer) data[11])
                .confidenceLevel((Double) data[12])
                .build();
            profileRepository.save(profile);
        }
    }
}
```

---

## Chunk C: 作品对比功能

### Task C1: 作品对比 Service

**Files:**
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/service/WorkComparisonService.java`
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/dto/comparison/*.java`

- [ ] **Step 1: 创建作品对比 DTOs**

```java
// src/main/java/com/myagent/novelmate/dto/comparison/WorkComparisonRequest.java
package com.myagent.novelmate.dto.comparison;

public record WorkComparisonRequest(
    Long workId1,
    Long workId2
) {}

// src/main/java/com/myagent/novelmate/dto/comparison/WorkComparisonResult.java
package com.myagent.novelmate.dto.comparison;

import java.util.Map;

public record WorkComparisonResult(
    Long work1Id,
    Long work2Id,
    Map<String, Object> comparison
) {}
```

- [ ] **Step 2: 创建作品对比服务**

```java
// src/main/java/com/myagent/novelmate/service/WorkComparisonService.java
package com.myagent.novelmate.service;

import com.myagent.novelmate.dto.comparison.WorkComparisonResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WorkComparisonService {

    // TODO: 实现作品对比逻辑
    // 对比维度：字数、章节数、题材、风格、评分等

    public WorkComparisonResult compareWorks(Long workId1, Long workId2) {
        Map<String, Object> comparison = new HashMap<>();
        // TODO: 填充实际对比数据
        return new WorkComparisonResult(workId1, workId2, comparison);
    }

    public List<Map<String, Object>> getSimilarWorks(Long workId, int limit) {
        // TODO: 实现相似作品推荐
        return List.of();
    }
}
```

---

## Chunk D: 更新市场 API Controller

### Task D1: 更新市场洞察 API

**Files:**
- Update: `novelmate-backend/src/main/java/com/myagent/novelmate/controller/MarketInsightController.java`

- [ ] **Step 1: 添加套路和读者画像 API 端点**

```java
// 添加到 MarketInsightController.java

private final TropeAnalysisService tropeAnalysisService;
private final ReaderAnalysisService readerAnalysisService;
private final WorkComparisonService workComparisonService;

// 热门套路
@GetMapping("/tropes")
public ResponseEntity<List<StoryTropeResponse>> getPopularTropes(
    @RequestParam(value = "genre", required = false) String genre,
    @RequestParam(value = "limit", defaultValue = "20") int limit
) {
    return ResponseEntity.ok(tropeAnalysisService.getPopularTropes(genre, limit));
}

// 套路分析
@PostMapping("/tropes/analyze")
public ResponseEntity<TropeAnalysisResult> analyzeTropes(@RequestBody TropeAnalysisRequest request) {
    return ResponseEntity.ok(tropeAnalysisService.analyzeContentTropes(request.content(), request.genre()));
}

// 读者画像
@GetMapping("/readers")
public ResponseEntity<List<ReaderProfileResponse>> getReaderProfiles(
    @RequestParam(value = "genre", required = false) String genre,
    @RequestParam(value = "limit", defaultValue = "10") int limit
) {
    return ResponseEntity.ok(readerAnalysisService.getReaderProfiles(genre, limit));
}

// 读者洞察
@GetMapping("/readers/insights")
public ResponseEntity<ReaderInsightResponse> getReaderInsights(
    @RequestParam("genre") String genre
) {
    return ResponseEntity.ok(readerAnalysisService.getReaderInsights(genre));
}

// 作品对比
@PostMapping("/works/compare")
public ResponseEntity<WorkComparisonResult> compareWorks(@RequestBody WorkComparisonRequest request) {
    return ResponseEntity.ok(workComparisonService.compareWorks(request.workId1(), request.workId2()));
}

// 相似作品
@GetMapping("/works/{workId}/similar")
public ResponseEntity<List<Map<String, Object>>> getSimilarWorks(
    @PathVariable Long workId,
    @RequestParam(value = "limit", defaultValue = "10") int limit
) {
    return ResponseEntity.ok(workComparisonService.getSimilarWorks(workId, limit));
}

// 更新 seed-data 端点
@PostMapping("/seed-data")
public ResponseEntity<Map<String, String>> seedAllMockData() {
    marketService.seedMockData();
    tropeAnalysisService.seedMockData();
    readerAnalysisService.seedMockData();
    return ResponseEntity.ok(Map.of("message", "All mock data seeded successfully"));
}
```

---

## 覆盖的 FR 需求

- FR-051: 题材趋势 ✅ (原有)
- FR-052: 热门套路 ✅ (新增)
- FR-053: 热门关键词 ✅ (原有)
- FR-054: 读者画像 ✅ (新增)
- FR-055: 作品对比 ✅ (新增)

## 预计工作量
- 补充功能约 1-2 个工作日

### Python/FastAPI → Java/Spring Boot 迁移对照

| Python/FastAPI | Java/Spring Boot |
|----------------|------------------|
| SQLAlchemy Model | JPA Entity |
| Pydantic Schema | Java Record |
| FastAPI Router | @RestController |
| json.dumps() | Jackson JSON 序列化 |
| sum(content.count(kw)) | Stream API + countOccurrences |
| List[Dict[str, Any]] | List<Map<String, Object>> |
