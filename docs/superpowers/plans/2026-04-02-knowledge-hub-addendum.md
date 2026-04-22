# 知识中心模块补充计划 (Java v2.0)

> 补充缺失的 FR-067(案例研究)、FR-068(模板库)、FR-069(术语词典) 详细实现
> 执行序号：010 | 优先级：P3

---

## Chunk A: 案例研究功能

### Task A1: 案例研究 Entity & DTO

**Files:**
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/model/knowledge/CaseStudy.java`
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/dto/casestudy/*.java`
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/service/CaseStudyService.java`
- Test: `novelmate-backend/src/test/java/com/myagent/novelmate/service/CaseStudyServiceTest.java`

- [ ] **Step 1: 创建案例研究实体**

```java
// src/main/java/com/myagent/novelmate/model/knowledge/CaseStudy.java
package com.myagent.novelmate.model.knowledge;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "case_studies", indexes = {
    @Index(name = "idx_work_genre", columnList = "work_title, genre"),
    @Index(name = "idx_genre", columnList = "genre")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaseStudy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "work_title", nullable = false, length = 200)
    private String workTitle; // 作品标题

    @Column(length = 100)
    private String author; // 作者

    @Column(nullable = false, length = 50)
    private String genre; // 题材

    @Column(name = "analysis_type", nullable = false, length = 50)
    private String analysisType; // 分析类型：角色/情节/结构/风格

    // 分析内容
    @Column(columnDefinition = "text")
    private String overview; // 作品概述

    @Column(columnDefinition = "text")
    private String highlights; // JSON 字符串，亮点列表

    @Column(name = "technique_analysis", columnDefinition = "text")
    private String techniqueAnalysis; // 技巧分析

    @Column(name = "character_design", columnDefinition = "text")
    private String characterDesign; // 角色设计分析

    @Column(name = "plot_structure", columnDefinition = "text")
    private String plotStructure; // 情节结构分析

    @Column(name = "writing_style", columnDefinition = "text")
    private String writingStyle; // 写作风格分析

    // 学习点
    @Column(name = "key_takeaways", columnDefinition = "text")
    private String keyTakeaways; // JSON 字符串，关键学习点

    @Column(name = "applicable_scenarios", columnDefinition = "text")
    private String applicableScenarios; // JSON 字符串，适用场景

    @Column(columnDefinition = "text")
    private String warnings; // 注意事项

    // 元数据
    @Column(name = "popularity_score")
    private Double popularityScore = 0.0; // 流行度分数

    @Column(name = "educational_value")
    private Double educationalValue = 0.0; // 教育价值 0-100

    @Column(name = "difficulty_level", length = 20)
    private String difficultyLevel; // beginner/intermediate/advanced

    @Column(name = "estimated_study_time")
    private Integer estimatedStudyTime; // 预计学习时长 (分钟)

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Override
    public String toString() {
        return "CaseStudy{" + workTitle + "}";
    }
}

// src/main/java/com/myagent/novelmate/model/knowledge/CaseStudyComment.java
package com.myagent.novelmate.model.knowledge;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "case_study_comments")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaseStudyComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "case_study_id", nullable = false)
    private Long caseStudyId;

    @Column(nullable = false)
    private Long userId;

    @Column(columnDefinition = "text", nullable = false)
    private String content;

    @Column
    private Integer rating; // 评分 1-5

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}
```

- [ ] **Step 2: 创建 DTOs**

```java
// src/main/java/com/myagent/novelmate/dto/casestudy/CaseStudyResponse.java
package com.myagent.novelmate.dto.casestudy;

import java.time.Instant;
import java.util.List;

public record CaseStudyResponse(
    Long id,
    String workTitle,
    String author,
    String genre,
    String analysisType,
    String overview,
    List<String> highlights,
    String techniqueAnalysis,
    List<String> keyTakeaways,
    Double educationalValue,
    String difficultyLevel,
    Integer estimatedStudyTime,
    Instant createdAt,
    Instant updatedAt
) {
    public static CaseStudyResponse fromEntity(com.myagent.novelmate.model.knowledge.CaseStudy entity) {
        return new CaseStudyResponse(
            entity.getId(),
            entity.getWorkTitle(),
            entity.getAuthor(),
            entity.getGenre(),
            entity.getAnalysisType(),
            entity.getOverview(),
            parseJsonArray(entity.getHighlights()),
            entity.getTechniqueAnalysis(),
            parseJsonArray(entity.getKeyTakeaways()),
            entity.getEducationalValue(),
            entity.getDifficultyLevel(),
            entity.getEstimatedStudyTime(),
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

// src/main/java/com/myagent/novelmate/dto/casestudy/CaseStudyCreateRequest.java
package com.myagent.novelmate.dto.casestudy;

import java.util.List;

public record CaseStudyCreateRequest(
    String workTitle,
    String author,
    String genre,
    String analysisType,
    String overview,
    List<String> highlights,
    String techniqueAnalysis,
    List<String> keyTakeaways,
    Double educationalValue,
    String difficultyLevel,
    Integer estimatedStudyTime
) {}

// src/main/java/com/myagent/novelmate/dto/casestudy/CaseStudyAnalysisRequest.java
package com.myagent.novelmate.dto.casestudy;

public record CaseStudyAnalysisRequest(
    String workTitle,
    String analysisFocus
) {}

// src/main/java/com/myagent/novelmate/dto/casestudy/CaseStudyAnalysisResult.java
package com.myagent.novelmate.dto.casestudy;

import java.util.List;
import java.util.Map;

public record CaseStudyAnalysisResult(
    Map<String, Object> workInfo,
    Map<String, Object> analysis,
    List<String> recommendations
) {}
```

- [ ] **Step 3: 创建 Repository**

```java
// src/main/java/com/myagent/novelmate/repository/CaseStudyRepository.java
package com.myagent.novelmate.repository;

import com.myagent.novelmate.model.knowledge.CaseStudy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CaseStudyRepository extends JpaRepository<CaseStudy, Long> {
    List<CaseStudy> findByGenreOrderByEducationalValueDesc(String genre, int limit);
    List<CaseStudy> findByAnalysisTypeOrderByEducationalValueDesc(String analysisType, int limit);
    List<CaseStudy> findByDifficultyLevelOrderByEducationalValueDesc(String difficultyLevel, int limit);
    List<CaseStudy> findAllByOrderByEducationalValueDesc(int limit);
}

// src/main/java/com/myagent/novelmate/repository/CaseStudyCommentRepository.java
package com.myagent.novelmate.repository;

import com.myagent.novelmate.model.knowledge.CaseStudyComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CaseStudyCommentRepository extends JpaRepository<CaseStudyComment, Long> {
    List<CaseStudyComment> findByCaseStudyIdOrderByCreatedAtDesc(Long caseStudyId);
}
```

- [ ] **Step 4: 创建案例研究服务**

```java
// src/main/java/com/myagent/novelmate/service/CaseStudyService.java
package com.myagent.novelmate.service;

import com.myagent.novelmate.model.knowledge.*;
import com.myagent.novelmate.repository.CaseStudyRepository;
import com.myagent.novelmate.dto.casestudy.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CaseStudyService {

    private final CaseStudyRepository caseStudyRepository;
    private final CaseStudyCommentRepository commentRepository;

    @Transactional
    public CaseStudy createCaseStudy(CaseStudyCreateRequest request) {
        CaseStudy caseStudy = CaseStudy.builder()
            .workTitle(request.workTitle())
            .author(request.author())
            .genre(request.genre())
            .analysisType(request.analysisType())
            .overview(request.overview())
            .highlights(toJsonArray(request.highlights()))
            .techniqueAnalysis(request.techniqueAnalysis())
            .keyTakeaways(toJsonArray(request.keyTakeaways()))
            .educationalValue(request.educationalValue() != null ? request.educationalValue() : 50.0)
            .difficultyLevel(request.difficultyLevel() != null ? request.difficultyLevel() : "intermediate")
            .estimatedStudyTime(request.estimatedStudyTime())
            .build();
        return caseStudyRepository.save(caseStudy);
    }

    public List<CaseStudy> getCaseStudies(
        String genre,
        String analysisType,
        String difficultyLevel,
        int limit
    ) {
        if (genre != null) {
            return caseStudyRepository.findByGenreOrderByEducationalValueDesc(genre, limit);
        }
        if (analysisType != null) {
            return caseStudyRepository.findByAnalysisTypeOrderByEducationalValueDesc(analysisType, limit);
        }
        if (difficultyLevel != null) {
            return caseStudyRepository.findByDifficultyLevelOrderByEducationalValueDesc(difficultyLevel, limit);
        }
        return caseStudyRepository.findAllByOrderByEducationalValueDesc(limit);
    }

    public CaseStudy getCaseStudy(Long caseId) {
        return caseStudyRepository.findById(caseId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Case study not found"));
    }

    @Transactional
    public CaseStudyComment addComment(Long caseId, Long userId, String content, Integer rating) {
        CaseStudyComment comment = CaseStudyComment.builder()
            .caseStudyId(caseId)
            .userId(userId)
            .content(content)
            .rating(rating)
            .build();
        return commentRepository.save(comment);
    }

    public List<CaseStudyComment> getComments(Long caseId) {
        return commentRepository.findByCaseStudyIdOrderByCreatedAtDesc(caseId);
    }

    @Transactional
    public void seedMockData() {
        List<CaseStudy> caseStudies = List.of(
            CaseStudy.builder()
                .workTitle("斗破苍穹")
                .author("天蚕土豆")
                .genre("玄幻")
                .analysisType("角色成长")
                .overview("《斗破苍穹》是天蚕土豆的代表作，讲述了萧炎从废柴到强者的成长历程。")
                .highlights(toJsonArray(List.of("废柴流开局", "退婚名场面", "药老师徒情", "异火设定")))
                .techniqueAnalysis("作品采用了经典的'废柴开局 - 遭遇羞辱 - 获得机缘 - 不断成长'模式...")
                .keyTakeaways(toJsonArray(List.of("强烈的对比制造爽点", "师徒关系的刻画", "持续的升级体系")))
                .educationalValue(88.5)
                .difficultyLevel("beginner")
                .estimatedStudyTime(60)
                .build(),
            CaseStudy.builder()
                .workTitle("诡秘之主")
                .author("爱潜水的乌贼")
                .genre("玄幻")
                .analysisType("世界观构建")
                .overview("《诡秘之主》构建了独特的克苏鲁 + 蒸汽朋克世界观。")
                .highlights(toJsonArray(List.of("22 条神之途径", "扮演法", "克苏鲁元素", "精细的力量体系")))
                .techniqueAnalysis("作品最大的亮点在于其精心构建的世界观和力量体系...")
                .keyTakeaways(toJsonArray(List.of("世界观与故事紧密结合", "力量体系的设计原则", "信息揭露的节奏控制")))
                .educationalValue(95.0)
                .difficultyLevel("advanced")
                .estimatedStudyTime(120)
                .build(),
            CaseStudy.builder()
                .workTitle("庆余年")
                .author("猫腻")
                .genre("历史")
                .analysisType("情节设计")
                .overview("《庆余年》以穿越为背景，展现了复杂的人物关系和权力斗争。")
                .highlights(toJsonArray(List.of("多层反转", "群像刻画", "权谋设计", "现代与古代碰撞")))
                .techniqueAnalysis("作品在情节设计上的特点是草蛇灰线，伏笔千里...")
                .keyTakeaways(toJsonArray(List.of("伏笔的埋设与回收", "多线叙事的处理", "权谋戏的写法")))
                .educationalValue(92.0)
                .difficultyLevel("intermediate")
                .estimatedStudyTime(90)
                .build()
        );

        caseStudyRepository.saveAll(caseStudies);
    }

    private String toJsonArray(List<String> list) {
        if (list == null || list.isEmpty()) return null;
        return "[\"" + String.join("\", \"", list) + "\"]";
    }
}
```

---

## Chunk B: 模板库功能

### Task B1: 模板库 Entity & DTO

**Files:**
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/model/knowledge/WritingTemplate.java`
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/dto/template/*.java`
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/service/TemplateService.java`
- Test: `novelmate-backend/src/test/java/com/myagent/novelmate/service/TemplateServiceTest.java`

- [ ] **Step 1: 创建写作模板实体**

```java
// src/main/java/com/myagent/novelmate/model/knowledge/WritingTemplate.java
package com.myagent.novelmate.model.knowledge;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "writing_templates", indexes = {
    @Index(name = "idx_category_genre", columnList = "category, genre"),
    @Index(name = "idx_category", columnList = "category")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WritingTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name; // 模板名称

    @Column(nullable = false, length = 50)
    private String category; // 分类

    @Column(length = 50)
    private String genre; // 适用题材

    @Column(columnDefinition = "text")
    private String description; // 模板描述

    // 模板内容
    @Column(name = "template_structure", columnDefinition = "text", nullable = false)
    private String templateStructure; // JSON 字符串，模板结构

    @Column(name = "usage_guide", columnDefinition = "text")
    private String usageGuide; // 使用说明

    @Column(columnDefinition = "text")
    private String example; // 使用示例

    @Column(columnDefinition = "text")
    private String tips; // JSON 字符串，使用技巧

    // 元数据
    @Column(length = 20)
    private String difficulty; // beginner/intermediate/advanced

    @Column(name = "estimated_time")
    private Integer estimatedTime; // 预计使用时长 (分钟)

    @Column
    private Integer popularity = 0; // 使用次数

    @Column(name = "is_public")
    private Boolean isPublic = true; // 是否公开

    @Column(name = "created_by")
    private Long createdBy; // 创建者

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Override
    public String toString() {
        return "WritingTemplate{" + name + "}";
    }
}

// src/main/java/com/myagent/novelmate/model/knowledge/UserTemplateCollection.java
package com.myagent.novelmate.model.knowledge;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "user_template_collections", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_template_id", columnList = "template_id")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserTemplateCollection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(name = "template_id", nullable = false)
    private Long templateId;

    @Column(columnDefinition = "text")
    private String notes; // 个人笔记

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}
```

- [ ] **Step 2: 创建 DTOs**

```java
// src/main/java/com/myagent/novelmate/dto/template/WritingTemplateResponse.java
package com.myagent.novelmate.dto.template;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record WritingTemplateResponse(
    Long id,
    String name,
    String category,
    String genre,
    String description,
    Map<String, Object> templateStructure,
    String usageGuide,
    String example,
    List<String> tips,
    String difficulty,
    Integer estimatedTime,
    Integer popularity,
    Boolean isPublic,
    Instant createdAt,
    Instant updatedAt
) {
    public static WritingTemplateResponse fromEntity(com.myagent.novelmate.model.knowledge.WritingTemplate entity) {
        return new WritingTemplateResponse(
            entity.getId(),
            entity.getName(),
            entity.getCategory(),
            entity.getGenre(),
            entity.getDescription(),
            parseJsonObject(entity.getTemplateStructure()),
            entity.getUsageGuide(),
            entity.getExample(),
            parseJsonArray(entity.getTips()),
            entity.getDifficulty(),
            entity.getEstimatedTime(),
            entity.getPopularity(),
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

    private static Map<String, Object> parseJsonObject(String json) {
        // TODO: 使用 Jackson 解析 JSON
        return Map.of();
    }
}

// src/main/java/com/myagent/novelmate/dto/template/WritingTemplateCreateRequest.java
package com.myagent.novelmate.dto.template;

import java.util.List;
import java.util.Map;

public record WritingTemplateCreateRequest(
    String name,
    String category,
    String genre,
    String description,
    Map<String, Object> templateStructure,
    String usageGuide,
    String example,
    List<String> tips,
    String difficulty,
    Integer estimatedTime
) {}

// src/main/java/com/myagent/novelmate/dto/template/TemplateSearchRequest.java
package com.myagent.novelmate.dto.template;

public record TemplateSearchRequest(
    String category,
    String genre,
    String difficulty,
    String keywords
) {}
```

- [ ] **Step 3: 创建 Repository**

```java
// src/main/java/com/myagent/novelmate/repository/WritingTemplateRepository.java
package com.myagent.novelmate.repository;

import com.myagent.novelmate.model.knowledge.WritingTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WritingTemplateRepository extends JpaRepository<WritingTemplate, Long> {
    List<WritingTemplate> findByCategoryAndIsPublicTrueOrderByPopularityDesc(String category, int limit);
    List<WritingTemplate> findByGenreAndIsPublicTrueOrderByPopularityDesc(String genre, int limit);
    List<WritingTemplate> findByDifficultyAndIsPublicTrueOrderByPopularityDesc(String difficulty, int limit);
    List<WritingTemplate> findByIsPublicTrueOrderByPopularityDesc(int limit);
    List<WritingTemplate> findByNameContainingIgnoreCaseAndIsPublicTrue(String keywords, int limit);
}

// src/main/java/com/myagent/novelmate/repository/UserTemplateCollectionRepository.java
package com.myagent.novelmate.repository;

import com.myagent.novelmate.model.knowledge.UserTemplateCollection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserTemplateCollectionRepository extends JpaRepository<UserTemplateCollection, Long> {
    List<UserTemplateCollection> findByUserId(Long userId);
    Optional<UserTemplateCollection> findByUserIdAndTemplateId(Long userId, Long templateId);
}
```

- [ ] **Step 4: 创建模板服务**

```java
// src/main/java/com/myagent/novelmate/service/TemplateService.java
package com.myagent.novelmate.service;

import com.myagent.novelmate.model.knowledge.*;
import com.myagent.novelmate.repository.*;
import com.myagent.novelmate.dto.template.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TemplateService {

    private final WritingTemplateRepository templateRepository;
    private final UserTemplateCollectionRepository collectionRepository;

    @Transactional
    public WritingTemplate createTemplate(Long userId, WritingTemplateCreateRequest request) {
        WritingTemplate template = WritingTemplate.builder()
            .name(request.name())
            .category(request.category())
            .genre(request.genre())
            .description(request.description())
            .templateStructure(toJsonString(request.templateStructure()))
            .usageGuide(request.usageGuide())
            .example(request.example())
            .tips(toJsonArray(request.tips()))
            .difficulty(request.difficulty() != null ? request.difficulty() : "intermediate")
            .estimatedTime(request.estimatedTime())
            .createdBy(userId)
            .isPublic(true)
            .build();
        return templateRepository.save(template);
    }

    public List<WritingTemplate> getTemplates(
        String category,
        String genre,
        String difficulty,
        int limit
    ) {
        if (category != null) {
            return templateRepository.findByCategoryAndIsPublicTrueOrderByPopularityDesc(category, limit);
        }
        if (genre != null) {
            return templateRepository.findByGenreAndIsPublicTrueOrderByPopularityDesc(genre, limit);
        }
        if (difficulty != null) {
            return templateRepository.findByDifficultyAndIsPublicTrueOrderByPopularityDesc(difficulty, limit);
        }
        return templateRepository.findByIsPublicTrueOrderByPopularityDesc(limit);
    }

    public WritingTemplate getTemplate(Long templateId) {
        WritingTemplate template = templateRepository.findById(templateId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Template not found"));

        // 增加使用次数
        template.setPopularity(template.getPopularity() + 1);
        return templateRepository.save(template);
    }

    public List<WritingTemplate> searchTemplates(TemplateSearchRequest request) {
        List<WritingTemplate> results = templateRepository.findByIsPublicTrueOrderByPopularityDesc(20);
        // TODO: 实现更复杂的搜索逻辑
        return results;
    }

    @Transactional
    public UserTemplateCollection addToCollection(Long userId, Long templateId, String notes) {
        // 检查是否已收藏
        var existing = collectionRepository.findByUserIdAndTemplateId(userId, templateId);
        if (existing.isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Already in collection");
        }

        UserTemplateCollection collection = UserTemplateCollection.builder()
            .userId(userId)
            .templateId(templateId)
            .notes(notes)
            .build();
        return collectionRepository.save(collection);
    }

    public List<UserTemplateCollection> getUserCollections(Long userId) {
        return collectionRepository.findByUserId(userId);
    }

    @Transactional
    public void seedMockData() {
        List<WritingTemplate> templates = List.of(
            WritingTemplate.builder()
                .name("三幕结构模板")
                .category("结构")
                .genre("通用")
                .description("经典的三幕结构写作模板")
                .templateStructure("{\"act1\":{\"name\":\"第一幕：铺垫\",\"percentage\":\"25%\"},\"act2\":{\"name\":\"第二幕：对抗\",\"percentage\":\"50%\"},\"act3\":{\"name\":\"第三幕：解决\",\"percentage\":\"25%\"}}")
                .usageGuide("按照三幕结构的比例和要素来规划你的故事")
                .example("《哈利波特与魔法石》：第一幕 (1-7 章) 哈利的悲惨生活到收到录取通知书...")
                .tips(toJsonArray(List.of("不必严格遵循比例", "可以根据需要调整", "适合大部分商业小说")))
                .difficulty("beginner")
                .estimatedTime(30)
                .isPublic(true)
                .build(),
            WritingTemplate.builder()
                .name("角色档案模板")
                .category("角色")
                .genre("通用")
                .description("创建完整角色档案的模板")
                .templateStructure("{\"basic_info\":[\"姓名\",\"年龄\",\"性别\",\"外貌\"],\"background\":[\"出身\",\"教育\",\"职业\",\"重要经历\"],\"personality\":[\"性格特点\",\"优点\",\"缺点\",\"恐惧\"],\"motivation\":[\"表面目标\",\"深层需求\",\"内在冲突\"],\"relationships\":[\"家人\",\"朋友\",\"敌人\",\"爱人\"]}")
                .usageGuide("为每个主要角色填写完整的档案")
                .example("萧炎（斗破苍穹）：15 岁，萧家少主，天才变废柴，性格坚韧...")
                .tips(toJsonArray(List.of("越详细越好", "注意角色的一致性", "预留成长空间")))
                .difficulty("beginner")
                .estimatedTime(60)
                .isPublic(true)
                .build(),
            WritingTemplate.builder()
                .name("爽文节奏模板")
                .category("节奏")
                .genre("玄幻")
                .description("网文爽文的节奏控制模板")
                .templateStructure("{\"oppression\":\"压抑：主角被看不起/欺负\",\"buildup\":\"铺垫：展示主角的努力/机缘\",\"face_slap\":\"打脸：主角展现实力，震惊众人\",\"reward\":\"收获：获得奖励/美女青睐\",\"new_challenge\":\"新挑战：引出更大的舞台/敌人\"}")
                .usageGuide("按照'压抑 - 爆发 - 收获'的循环来设计情节")
                .example("退婚流：被退婚 (压抑) → 获得药老 (铺垫) → 展现天赋 (打脸) → 成为焦点 (收获)")
                .tips(toJsonArray(List.of("节奏要紧凑", "爽点要密集", "避免重复套路")))
                .difficulty("intermediate")
                .estimatedTime(20)
                .isPublic(true)
                .build()
        );

        templateRepository.saveAll(templates);
    }

    private String toJsonArray(List<String> list) {
        if (list == null || list.isEmpty()) return null;
        return "[\"" + String.join("\", \"", list) + "\"]";
    }

    private String toJsonString(Object obj) {
        // TODO: 使用 Jackson 序列化 JSON
        return obj != null ? obj.toString() : null;
    }
}
```

---

## Chunk C: 术语词典功能

### Task C1: 术语词典 Service

**Files:**
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/service/TermService.java`
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/dto/term/*.java`

- [ ] **Step 1: 创建术语服务**

```java
// src/main/java/com/myagent/novelmate/service/TermService.java
package com.myagent.novelmate.service;

import com.myagent.novelmate.model.knowledge.TermDefinition;
import com.myagent.novelmate.repository.TermDefinitionRepository;
import com.myagent.novelmate.dto.knowledge.TermDefinitionResponse;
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
public class TermService {

    private final TermDefinitionRepository termRepository;

    public Optional<TermDefinition> getTerm(String term) {
        return termRepository.findByTermIgnoreCase(term);
    }

    public List<TermDefinition> searchTerms(String query, int limit) {
        return termRepository.findByTermContainingIgnoreCase(query, limit);
    }

    public List<TermDefinition> getTermsByCategory(String category, int limit) {
        return termRepository.findAllByOrderByTerm(); // TODO: 添加分类查询方法
    }

    public List<String> getAllCategories() {
        // TODO: 实现获取所有分类
        return List.of("角色", "情节", "技巧", "设定", "流派");
    }

    @Transactional
    public TermDefinition createTerm(
        String term,
        String definition,
        String example,
        List<String> relatedTerms,
        String category
    ) {
        // 检查是否已存在
        Optional<TermDefinition> existing = termRepository.findByTermIgnoreCase(term);
        if (existing.isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Term already exists");
        }

        TermDefinition newTerm = TermDefinition.builder()
            .term(term)
            .definition(definition)
            .example(example)
            .relatedTerms(toJsonArray(relatedTerms))
            .category(category)
            .build();

        return termRepository.save(newTerm);
    }

    @Transactional
    public TermDefinition updateTerm(
        String termStr,
        String definition,
        String example,
        List<String> relatedTerms
    ) {
        TermDefinition term = termRepository.findByTermIgnoreCase(termStr)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Term not found"));

        if (definition != null) {
            term.setDefinition(definition);
        }
        if (example != null) {
            term.setExample(example);
        }
        if (relatedTerms != null) {
            term.setRelatedTerms(toJsonArray(relatedTerms));
        }

        return termRepository.save(term);
    }

    @Transactional
    public void seedMockData() {
        List<TermDefinition> terms = List.of(
            createTermEntity("主角", "故事的核心人物，读者主要通过其视角体验故事。", "《哈利波特》中的哈利波特", "角色"),
            createTermEntity("反派", "与主角对立的角色，阻碍主角达成目标。", "《哈利波特》中的伏地魔", "角色"),
            createTermEntity("配角", "除主角外的重要角色，辅助推动故事发展。", "《哈利波特》中的罗恩和赫敏", "角色"),
            createTermEntity("激励事件", "打破主角生活平衡，推动故事开始的关键事件。", "收到霍格沃茨录取通知书", "情节"),
            createTermEntity("伏笔", "在前文暗示或提示后文将要发生的事件。", "第一章提到的枪在第三章响了", "技巧"),
            createTermEntity("照应", "后文对前文伏笔的回应和解释。", "第三章枪响了是对第一章伏笔的照应", "技巧"),
            createTermEntity("金手指", "主角拥有的特殊优势或外挂。", "系统、老爷爷、特殊血脉", "设定"),
            createTermEntity("废柴流", "主角初始状态极差，后逆袭成长的流派。", "《斗破苍穹》萧炎", "流派"),
            createTermEntity("无敌流", "主角开局就无敌，主要看如何碾压的流派。", "《一拳超人》琦玉", "流派"),
            createTermEntity("系统流", "主角获得游戏化系统辅助成长的流派。", "《全职高手》君莫笑", "流派"),
            createTermEntity("爽点", "让读者感到愉悦、满足的情节设计。", "打脸、逆袭、收获", "技巧"),
            createTermEntity("毒点", "让读者感到不适、反感的情节设计。", "主角憋屈、送女、虐主", "技巧"),
            createTermEntity("黄金三章", "网文开头三章，决定读者是否继续阅读的关键。", "需要快速展现冲突和金手指", "技巧"),
            createTermEntity("世界观", "故事发生的背景设定，包括地理、历史、规则等。", "中土世界、修真界、魔法世界", "设定"),
            createTermEntity("力量体系", "作品中角色能力等级的设定体系。", "斗者→斗师→大斗师...→斗帝", "设定")
        );

        termRepository.saveAll(terms);
    }

    private TermDefinition createTermEntity(String term, String definition, String example, String category) {
        return TermDefinition.builder()
            .term(term)
            .definition(definition)
            .example(example)
            .category(category)
            .build();
    }

    private String toJsonArray(List<String> list) {
        if (list == null || list.isEmpty()) return null;
        return "[\"" + String.join("\", \"", list) + "\"]";
    }
}
```

---

## Chunk D: 更新知识中心 API Controller

### Task D1: 更新知识中心 API

**Files:**
- Update: `novelmate-backend/src/main/java/com/myagent/novelmate/controller/KnowledgeHubController.java`

- [ ] **Step 1: 添加案例研究、模板库、术语词典 API 端点**

```java
// 添加到 KnowledgeHubController.java

private final CaseStudyService caseStudyService;
private final TemplateService templateService;
private final TermService termService;

// ==================== 案例研究 API ====================

@GetMapping("/case-studies")
public ResponseEntity<List<CaseStudyResponse>> getCaseStudies(
    @RequestParam(value = "genre", required = false) String genre,
    @RequestParam(value = "analysis_type", required = false) String analysisType,
    @RequestParam(value = "difficulty", required = false) String difficulty,
    @RequestParam(value = "limit", defaultValue = "20") int limit
) {
    List<CaseStudyResponse> results = caseStudyService.getCaseStudies(genre, analysisType, difficulty, limit)
        .stream()
        .map(CaseStudyResponse::fromEntity)
        .toList();
    return ResponseEntity.ok(results);
}

@GetMapping("/case-studies/{caseId}")
public ResponseEntity<CaseStudyResponse> getCaseStudy(@PathVariable Long caseId) {
    CaseStudy caseStudy = caseStudyService.getCaseStudy(caseId);
    return ResponseEntity.ok(CaseStudyResponse.fromEntity(caseStudy));
}

@PostMapping("/case-studies")
public ResponseEntity<CaseStudyResponse> createCaseStudy(@RequestBody CaseStudyCreateRequest request) {
    CaseStudy caseStudy = caseStudyService.createCaseStudy(request);
    return ResponseEntity.ok(CaseStudyResponse.fromEntity(caseStudy));
}

// ==================== 模板库 API ====================

@GetMapping("/templates")
public ResponseEntity<List<WritingTemplateResponse>> getTemplates(
    @RequestParam(value = "category", required = false) String category,
    @RequestParam(value = "genre", required = false) String genre,
    @RequestParam(value = "difficulty", required = false) String difficulty,
    @RequestParam(value = "limit", defaultValue = "20") int limit
) {
    List<WritingTemplateResponse> results = templateService.getTemplates(category, genre, difficulty, limit)
        .stream()
        .map(WritingTemplateResponse::fromEntity)
        .toList();
    return ResponseEntity.ok(results);
}

@GetMapping("/templates/{templateId}")
public ResponseEntity<WritingTemplateResponse> getTemplate(@PathVariable Long templateId) {
    WritingTemplate template = templateService.getTemplate(templateId);
    return ResponseEntity.ok(WritingTemplateResponse.fromEntity(template));
}

@PostMapping("/templates")
public ResponseEntity<WritingTemplateResponse> createTemplate(
    @RequestBody WritingTemplateCreateRequest request,
    @RequestParam Long userId
) {
    WritingTemplate template = templateService.createTemplate(userId, request);
    return ResponseEntity.ok(WritingTemplateResponse.fromEntity(template));
}

@PostMapping("/templates/{templateId}/collect")
public ResponseEntity<UserTemplateCollection> addToCollection(
    @PathVariable Long templateId,
    @RequestParam Long userId,
    @RequestParam(required = false) String notes
) {
    UserTemplateCollection collection = templateService.addToCollection(userId, templateId, notes);
    return ResponseEntity.ok(collection);
}

@GetMapping("/templates/collections")
public ResponseEntity<List<UserTemplateCollection>> getUserCollections(@RequestParam Long userId) {
    return ResponseEntity.ok(templateService.getUserCollections(userId));
}

// ==================== 术语词典 API ====================

@GetMapping("/terms/categories")
public ResponseEntity<List<String>> getTermCategories() {
    return ResponseEntity.ok(termService.getAllCategories());
}

@GetMapping("/terms/category/{category}")
public ResponseEntity<List<TermDefinitionResponse>> getTermsByCategory(
    @PathVariable String category,
    @RequestParam(value = "limit", defaultValue = "50") int limit
) {
    List<TermDefinitionResponse> results = termService.getTermsByCategory(category, limit)
        .stream()
        .map(TermDefinitionResponse::fromEntity)
        .toList();
    return ResponseEntity.ok(results);
}

@PostMapping("/terms")
public ResponseEntity<TermDefinitionResponse> createTerm(
    @RequestParam String term,
    @RequestParam String definition,
    @RequestParam(required = false) String example,
    @RequestParam(required = false) List<String> relatedTerms,
    @RequestParam(required = false) String category
) {
    TermDefinition newTerm = termService.createTerm(term, definition, example, relatedTerms, category);
    return ResponseEntity.ok(TermDefinitionResponse.fromEntity(newTerm));
}

// ==================== 更新 seed-data API ====================

@PostMapping("/seed-data")
public ResponseEntity<Map<String, String>> seedKnowledgeData() {
    caseStudyService.seedMockData();
    templateService.seedMockData();
    termService.seedMockData();
    return ResponseEntity.ok(Map.of("message", "Knowledge hub mock data seeded successfully"));
}
```

---

## 覆盖的 FR 需求

- FR-064: 写作技巧库 ✅ (原有)
- FR-065: AI 问答 ✅ (原有)
- FR-066: 学习路径 ✅ (原有)
- FR-067: 案例研究 ✅ (新增)
- FR-068: 模板库 ✅ (新增)
- FR-069: 术语词典 ✅ (新增)

## 预计工作量
- 补充功能约 1-2 个工作日

### Python/FastAPI → Java/Spring Boot 迁移对照

| Python/FastAPI | Java/Spring Boot |
|----------------|------------------|
| SQLAlchemy Model | JPA Entity |
| Pydantic Schema | Java Record |
| FastAPI Router | @RestController |
| json.dumps() | Jackson JSON 序列化 |
| query.ilike() | JPA Specification 或原生查询 |
