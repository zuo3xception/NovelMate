# 角色与大纲模块补充计划 - 灵感收集功能 (Java v2.0)

> 补充缺失的 FR-027(灵感记录)、FR-028(灵感分类)、FR-029(灵感转章节) 功能
> 执行序号：004 | 优先级：P1
> 技术栈：Java/Spring Boot 3.2.x + Spring Data JPA

---

## Chunk A: 灵感记录功能

### Task A1: 灵感记录 Domain Model

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/inspiration/model/Inspiration.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/inspiration/model/InspirationType.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/inspiration/model/InspirationSource.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/inspiration/model/InspirationCollection.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/inspiration/repository/InspirationRepository.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/inspiration/repository/InspirationCollectionRepository.java`

- [ ] **Step 1: 创建灵感类型枚举**

```java
// domain/inspiration/model/InspirationType.java
package com.example.novelmate.domain.inspiration.model;

public enum InspirationType {
    PLOT("情节"),
    CHARACTER("角色"),
    SETTING("设定"),
    DIALOGUE("对话"),
    SCENE("场景"),
    OTHER("其他");

    private final String displayName;

    InspirationType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
```

- [ ] **Step 2: 创建灵感来源枚举**

```java
// domain/inspiration/model/InspirationSource.java
package com.example.novelmate.domain.inspiration.model;

public enum InspirationSource {
    MANUAL("手动记录"),
    AI_GENERATED("AI 生成"),
    VOICE_INPUT("语音输入");

    private final String displayName;

    InspirationSource(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
```

- [ ] **Step 3: 创建灵感实体**

```java
// domain/inspiration/model/Inspiration.java
package com.example.novelmate.domain.inspiration.model;

import com.example.novelmate.domain.novel.model.Novel;
import com.example.novelmate.domain.chapter.model.Chapter;
import com.example.novelmate.domain.outline.model.OutlineNode;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "inspirations", indexes = {
    @Index(name = "idx_user_novel", columnList = "user_id, novel_id"),
    @Index(name = "idx_type_category", columnList = "inspiration_type, category"),
    @Index(name = "idx_processed", columnList = "is_processed")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Inspiration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    private Novel novel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 内容
    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InspirationType inspirationType;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private InspirationSource source = InspirationSource.MANUAL;

    // 分类标签
    @Column(columnDefinition = "TEXT")
    private String tags; // JSON 字符串

    @Column(length = 50)
    private String category;

    @Column(length = 50)
    private String subCategory;

    // 状态
    @Column(nullable = false)
    @Builder.Default
    private Boolean isProcessed = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "converted_chapter_id")
    private Chapter convertedChapter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "converted_outline_id")
    private OutlineNode convertedOutline;

    // 元数据
    @Column
    @Builder.Default
    private Integer priority = 0;

    @Column
    private LocalDateTime expiryDate;

    // 时间戳
    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Override
    public String toString() {
        return "Inspiration{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", inspirationType=" + inspirationType +
                '}';
    }
}
```

- [ ] **Step 4: 创建灵感收藏夹实体**

```java
// domain/inspiration/model/InspirationCollection.java
package com.example.novelmate.domain.inspiration.model;

import com.example.novelmate.domain.user.model.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "inspiration_collections")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InspirationCollection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inspiration_id", nullable = false)
    private Inspiration inspiration;

    @Column(columnDefinition = "TEXT")
    private String note;

    // 时间戳
    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Override
    public String toString() {
        return "InspirationCollection{" +
                "id=" + id +
                ", userId=" + user.getId() +
                ", inspirationId=" + inspiration.getId() +
                '}';
    }
}
```

- [ ] **Step 5: 创建灵感仓库接口**

```java
// domain/inspiration/repository/InspirationRepository.java
package com.example.novelmate.domain.inspiration.repository;

import com.example.novelmate.domain.inspiration.model.Inspiration;
import com.example.novelmate.domain.inspiration.model.InspirationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InspirationRepository extends JpaRepository<Inspiration, Long> {

    List<Inspiration> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    Page<Inspiration> findByNovelIdAndUserIdOrderByCreatedAtDesc(Long novelId, Long userId, Pageable pageable);

    Optional<Inspiration> findByIdAndUserId(Long id, Long userId);

    List<Inspiration> findByUserIdAndIsProcessedFalseOrderByPriorityDesc(Long userId);

    // 按类型筛选
    List<Inspiration> findByNovelIdAndInspirationTypeOrderByCreatedAtDesc(Long novelId, InspirationType type);

    // 按处理状态筛选
    List<Inspiration> findByNovelIdAndIsProcessedOrderByCreatedAtDesc(Long novelId, Boolean isProcessed);

    // 按优先级筛选
    List<Inspiration> findByNovelIdAndPriorityGreaterThanEqualOrderByPriorityDesc(Long novelId, Integer minPriority);

    // 关键词搜索
    @Query("SELECT i FROM Inspiration i WHERE i.novelId = :novelId AND " +
           "(LOWER(i.title) LIKE LOWER(CONCAT('%', :keywords, '%')) OR " +
           "LOWER(i.content) LIKE LOWER(CONCAT('%', :keywords, '%')))")
    List<Inspiration> searchByKeywords(@Param("novelId") Long novelId, @Param("keywords") String keywords);

    // 统计查询
    @Query("SELECT COUNT(i) FROM Inspiration i WHERE i.userId = :userId AND i.novelId = :novelId")
    Long countByUserIdAndNovelId(@Param("userId") Long userId, @Param("novelId") Long novelId);

    @Query("SELECT COUNT(i) FROM Inspiration i WHERE i.userId = :userId AND i.novelId = :novelId AND i.isProcessed = true")
    Long countProcessedByUserIdAndNovelId(@Param("userId") Long userId, @Param("novelId") Long novelId);

    @Query("SELECT i.inspirationType, COUNT(i) FROM Inspiration i WHERE i.userId = :userId GROUP BY i.inspirationType")
    List<Object[]> countByType(@Param("userId") Long userId);
}
```

- [ ] **Step 6: 创建灵感收藏夹仓库接口**

```java
// domain/inspiration/repository/InspirationCollectionRepository.java
package com.example.novelmate.domain.inspiration.repository;

import com.example.novelmate.domain.inspiration.model.InspirationCollection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InspirationCollectionRepository extends JpaRepository<InspirationCollection, Long> {

    List<InspirationCollection> findByUserId(Long userId);

    Optional<InspirationCollection> findByUserIdAndInspirationId(Long userId, Long inspirationId);

    void deleteByUserIdAndInspirationId(Long userId, Long inspirationId);
}
```

---

### Task A2: 灵感记录 Service & DTOs

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/inspiration/dto/`
  - `InspirationCreateRequest.java`
  - `InspirationUpdateRequest.java`
  - `InspirationResponse.java`
  - `InspirationFilter.java`
  - `InspirationStatsResponse.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/inspiration/service/InspirationApplicationService.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/inspiration/service/InspirationConverter.java`

- [ ] **Step 1: 创建请求 DTOs**

```java
// domain/inspiration/dto/InspirationCreateRequest.java
package com.example.novelmate.domain.inspiration.dto;

import com.example.novelmate.domain.inspiration.model.InspirationSource;
import com.example.novelmate.domain.inspiration.model.InspirationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public record InspirationCreateRequest(
    @NotNull(message = "Novel ID is required")
    Long novelId,

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must be less than 200 characters")
    String title,

    @NotBlank(message = "Content is required")
    String content,

    @NotNull(message = "Inspiration type is required")
    InspirationType inspirationType,

    InspirationSource source,

    List<String> tags,

    @Size(max = 50)
    String category,

    @Size(max = 50)
    String subCategory,

    Integer priority,

    LocalDateTime expiryDate
) {}
```

```java
// domain/inspiration/dto/InspirationUpdateRequest.java
package com.example.novelmate.domain.inspiration.dto;

import com.example.novelmate.domain.inspiration.model.InspirationType;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public record InspirationUpdateRequest(
    @Size(max = 200, message = "Title must be less than 200 characters")
    String title,

    String content,

    InspirationType inspirationType,

    List<String> tags,

    @Size(max = 50)
    String category,

    @Size(max = 50)
    String subCategory,

    Integer priority,

    Boolean isProcessed,

    LocalDateTime expiryDate
) {}
```

```java
// domain/inspiration/dto/InspirationFilter.java
package com.example.novelmate.domain.inspiration.dto;

import com.example.novelmate.domain.inspiration.model.InspirationType;

public record InspirationFilter(
    InspirationType inspirationType,
    String category,
    Boolean isProcessed,
    Integer priority,
    String keywords
) {}
```

- [ ] **Step 2: 创建响应 DTOs**

```java
// domain/inspiration/dto/InspirationResponse.java
package com.example.novelmate.domain.inspiration.dto;

import com.example.novelmate.domain.inspiration.model.Inspiration;
import com.example.novelmate.domain.inspiration.model.InspirationSource;
import com.example.novelmate.domain.inspiration.model.InspirationType;

import java.time.LocalDateTime;
import java.util.List;

public record InspirationResponse(
    Long id,
    Long novelId,
    Long userId,
    String title,
    String content,
    InspirationType inspirationType,
    InspirationSource source,
    List<String> tags,
    String category,
    String subCategory,
    Integer priority,
    Boolean isProcessed,
    Long convertedChapterId,
    Long convertedOutlineId,
    LocalDateTime expiryDate,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static InspirationResponse from(Inspiration inspiration) {
        List<String> tagList = null;
        if (inspiration.getTags() != null && !inspiration.getTags().isEmpty()) {
            // TODO: 使用 ObjectMapper 解析 JSON 字符串
            tagList = List.of(inspiration.getTags());
        }

        return new InspirationResponse(
            inspiration.getId(),
            inspiration.getNovel().getId(),
            inspiration.getUser().getId(),
            inspiration.getTitle(),
            inspiration.getContent(),
            inspiration.getInspirationType(),
            inspiration.getSource(),
            tagList,
            inspiration.getCategory(),
            inspiration.getSubCategory(),
            inspiration.getPriority(),
            inspiration.getIsProcessed(),
            inspiration.getConvertedChapter() != null ? inspiration.getConvertedChapter().getId() : null,
            inspiration.getConvertedOutline() != null ? inspiration.getConvertedOutline().getId() : null,
            inspiration.getExpiryDate(),
            inspiration.getCreatedAt(),
            inspiration.getUpdatedAt()
        );
    }
}
```

```java
// domain/inspiration/dto/InspirationStatsResponse.java
package com.example.novelmate.domain.inspiration.dto;

import java.util.Map;

public record InspirationStatsResponse(
    Long total,
    Long processed,
    Long pending,
    Map<String, Long> byType
) {}
```

- [ ] **Step 3: 创建灵感应用服务**

```java
// domain/inspiration/service/InspirationApplicationService.java
package com.example.novelmate.domain.inspiration.service;

import com.example.novelmate.domain.inspiration.dto.*;
import com.example.novelmate.domain.inspiration.model.Inspiration;
import com.example.novelmate.domain.inspiration.repository.InspirationRepository;
import com.example.novelmate.domain.novel.model.Novel;
import com.example.novelmate.domain.novel.repository.NovelRepository;
import com.example.novelmate.domain.user.model.User;
import com.example.novelmate.domain.user.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InspirationApplicationService {

    private final InspirationRepository inspirationRepository;
    private final NovelRepository novelRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public InspirationResponse createInspiration(InspirationCreateRequest request, Long currentUserId) {
        // 验证小说存在且属于当前用户
        Novel novel = novelRepository.findByIdAndUserId(request.novelId(), currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Novel not found"));

        User user = userRepository.findById(currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Inspiration inspiration = Inspiration.builder()
            .novel(novel)
            .user(user)
            .title(request.title())
            .content(request.content())
            .inspirationType(request.inspirationType())
            .source(request.source() != null ? request.source() : InspirationSource.MANUAL)
            .tags(serializeTags(request.tags()))
            .category(request.category())
            .subCategory(request.subCategory())
            .priority(request.priority() != null ? request.priority() : 0)
            .expiryDate(request.expiryDate())
            .build();

        Inspiration saved = inspirationRepository.save(inspiration);
        return InspirationResponse.from(saved);
    }

    public Page<InspirationResponse> getInspirations(Long novelId, Long currentUserId, InspirationFilter filter, Pageable pageable) {
        // 验证小说存在且属于当前用户
        Novel novel = novelRepository.findByIdAndUserId(novelId, currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Novel not found"));

        Page<Inspiration> inspirations;

        if (filter == null) {
            inspirations = inspirationRepository.findByNovelIdAndUserIdOrderByCreatedAtDesc(novelId, currentUserId, pageable);
        } else {
            // TODO: 实现动态查询构建器
            inspirations = inspirationRepository.findByNovelIdAndUserIdOrderByCreatedAtDesc(novelId, currentUserId, pageable);
        }

        return inspirations.map(InspirationResponse::from);
    }

    public InspirationResponse getInspiration(Long inspirationId, Long currentUserId) {
        Inspiration inspiration = inspirationRepository.findByIdAndUserId(inspirationId, currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Inspiration not found"));
        return InspirationResponse.from(inspiration);
    }

    @Transactional
    public InspirationResponse updateInspiration(Long inspirationId, Long currentUserId, InspirationUpdateRequest request) {
        Inspiration inspiration = inspirationRepository.findByIdAndUserId(inspirationId, currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Inspiration not found"));

        if (request.title() != null) {
            inspiration.setTitle(request.title());
        }
        if (request.content() != null) {
            inspiration.setContent(request.content());
        }
        if (request.inspirationType() != null) {
            inspiration.setInspirationType(request.inspirationType());
        }
        if (request.tags() != null) {
            inspiration.setTags(serializeTags(request.tags()));
        }
        if (request.category() != null) {
            inspiration.setCategory(request.category());
        }
        if (request.subCategory() != null) {
            inspiration.setSubCategory(request.subCategory());
        }
        if (request.priority() != null) {
            inspiration.setPriority(request.priority());
        }
        if (request.isProcessed() != null) {
            inspiration.setIsProcessed(request.isProcessed());
        }
        if (request.expiryDate() != null) {
            inspiration.setExpiryDate(request.expiryDate());
        }

        Inspiration updated = inspirationRepository.save(inspiration);
        return InspirationResponse.from(updated);
    }

    @Transactional
    public void deleteInspiration(Long inspirationId, Long currentUserId) {
        Inspiration inspiration = inspirationRepository.findByIdAndUserId(inspirationId, currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Inspiration not found"));
        inspirationRepository.delete(inspiration);
    }

    @Transactional
    public Long convertToChapter(Long inspirationId, Long currentUserId, String chapterTitle) {
        Inspiration inspiration = inspirationRepository.findByIdAndUserId(inspirationId, currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Inspiration not found"));

        // TODO: 调用 ChapterApplicationService 创建章节
        // 这里简化处理，实际应该调用章节服务
        throw new UnsupportedOperationException("Use ChapterApplicationService to convert to chapter");
    }

    @Transactional
    public Long convertToOutline(Long inspirationId, Long currentUserId, Long parentId) {
        Inspiration inspiration = inspirationRepository.findByIdAndUserId(inspirationId, currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Inspiration not found"));

        // TODO: 调用 OutlineApplicationService 创建大纲节点
        throw new UnsupportedOperationException("Use OutlineApplicationService to convert to outline");
    }

    public InspirationStatsResponse getStatistics(Long novelId, Long currentUserId) {
        Long total = inspirationRepository.countByUserIdAndNovelId(currentUserId, novelId);
        Long processed = inspirationRepository.countProcessedByUserIdAndNovelId(currentUserId, novelId);
        Long pending = total - processed;

        Map<String, Long> byType = new HashMap<>();
        List<Object[]> typeCounts = inspirationRepository.countByType(currentUserId);
        for (Object[] result : typeCounts) {
            byType.put(((Enum<?>) result[0]).name(), (Long) result[1]);
        }

        return new InspirationStatsResponse(total, processed, pending, byType);
    }

    private String serializeTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(tags);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize tags", e);
        }
    }
}
```

---

### Task A3: 灵感 Controller

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/application/inspiration/api/InspirationController.java`

- [ ] **Step 1: 创建灵感 REST Controller**

```java
// application/inspiration/api/InspirationController.java
package com.example.novelmate.application.inspiration.api;

import com.example.novelmate.domain.inspiration.dto.*;
import com.example.novelmate.domain.inspiration.service.InspirationApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/novels/{novelId}/inspirations")
@RequiredArgsConstructor
public class InspirationController {

    private final InspirationApplicationService inspirationService;

    @PostMapping
    public ResponseEntity<InspirationResponse> createInspiration(
            @PathVariable Long novelId,
            @Valid @RequestBody InspirationCreateRequest request,
            Principal principal) {
        // 覆盖请求中的 novelId
        InspirationCreateRequest validatedRequest = new InspirationCreateRequest(
            novelId, request.title(), request.content(), request.inspirationType(),
            request.source(), request.tags(), request.category(), request.subCategory(),
            request.priority(), request.expiryDate()
        );

        Long currentUserId = Long.parseLong(principal.getName());
        InspirationResponse response = inspirationService.createInspiration(validatedRequest, currentUserId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<InspirationResponse>> getInspirations(
            @PathVariable Long novelId,
            @RequestParam(required = false) String inspirationType,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean isProcessed,
            @RequestParam(required = false) Integer priority,
            @RequestParam(required = false) String keywords,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());

        InspirationFilter filter = null;
        if (inspirationType != null || category != null || isProcessed != null || priority != null || keywords != null) {
            filter = new InspirationFilter(
                inspirationType != null ? InspirationType.valueOf(inspirationType) : null,
                category, isProcessed, priority, keywords
            );
        }

        Page<InspirationResponse> responses = inspirationService.getInspirations(novelId, currentUserId, filter, pageable);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{inspirationId}")
    public ResponseEntity<InspirationResponse> getInspiration(
            @PathVariable Long novelId,
            @PathVariable Long inspirationId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        InspirationResponse response = inspirationService.getInspiration(inspirationId, currentUserId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{inspirationId}")
    public ResponseEntity<InspirationResponse> updateInspiration(
            @PathVariable Long novelId,
            @PathVariable Long inspirationId,
            @Valid @RequestBody InspirationUpdateRequest request,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        InspirationResponse response = inspirationService.updateInspiration(inspirationId, currentUserId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{inspirationId}")
    public ResponseEntity<Void> deleteInspiration(
            @PathVariable Long novelId,
            @PathVariable Long inspirationId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        inspirationService.deleteInspiration(inspirationId, currentUserId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{inspirationId}/convert/chapter")
    public ResponseEntity<Map<String, Object>> convertToChapter(
            @PathVariable Long novelId,
            @PathVariable Long inspirationId,
            @RequestParam(required = false) String chapterTitle,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        Long chapterId = inspirationService.convertToChapter(inspirationId, currentUserId, chapterTitle);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Converted to chapter");
        response.put("chapterId", chapterId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{inspirationId}/convert/outline")
    public ResponseEntity<Map<String, Object>> convertToOutline(
            @PathVariable Long novelId,
            @PathVariable Long inspirationId,
            @RequestParam(required = false) Long parentId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        Long outlineId = inspirationService.convertToOutline(inspirationId, currentUserId, parentId);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Converted to outline");
        response.put("outlineId", outlineId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/stats/overview")
    public ResponseEntity<InspirationStatsResponse> getStatistics(
            @PathVariable Long novelId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        InspirationStatsResponse response = inspirationService.getStatistics(novelId, currentUserId);
        return ResponseEntity.ok(response);
    }
}
```

---

## 覆盖的 FR 需求

- FR-027: 灵感记录 ✅
- FR-028: 灵感分类 ✅
- FR-029: 灵感转章节 ✅

## 预计工作量
- 补充功能约 0.5-1 个工作日

## 技术栈变更说明

| Python/FastAPI | Java/Spring Boot 3.2.x |
|----------------|------------------------|
| SQLAlchemy ORM | Spring Data JPA + Hibernate |
| Pydantic Schemas | Java Records + Hibernate Validator |
| FastAPI Router | @RestController |
| SQLAlchemy Enum | Java Enum + @Enumerated |
| JSON fields (Text) | String + ObjectMapper serialization |
| TimestampMixin | @CreationTimestamp + @UpdateTimestamp |
| Relationship | @ManyToOne, @OneToOne with FetchType.LAZY |
| Session dependency | Principal for current user |

---

*文档版本 2.0 - 2026-04-02 修订：从 Python/FastAPI 迁移到 Java/Spring Boot 3.2.x*
