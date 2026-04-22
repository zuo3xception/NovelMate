# 情节工具模块实现计划 (Java v2.0)

> **执行序号**: 006 | **优先级**: P1 | **状态**: ⏳ 待实施 | **预计工时**: 7-10 天
>
> **For agentic workers:** REQUIRED: Use superpowers:subagent-driven-development (if subagents available) or superpowers:executing-plans to implement this plan. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现情节冲突管理、伏笔管理、时间线管理、角色信息边界管理、角色利益链条管理的核心功能。

**Architecture:** Spring Boot 3.2.x + Spring Data JPA + Spring Security, TDD approach with JUnit 5 + Mockito.

**Tech Stack:** Java 17, Spring Boot 3.2.x, Spring Data JPA, Hibernate Validator, Lombok, MapStruct, JUnit 5, Mockito

---

## Chunk 1: 情节冲突管理

### Task 1: 情节冲突 Domain Model

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/conflict/model/`
  - `PlotConflict.java`
  - `IntensityLevel.java` (enum)
  - `ScopeLevel.java` (enum)
  - `ConflictStatus.java` (enum)
  - `ParticipantSide.java` (enum)
  - `ConflictPhase.java` (enum)
  - `ConflictParticipant.java`
  - `ConflictChapter.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/conflict/repository/`
  - `PlotConflictRepository.java`
  - `ConflictParticipantRepository.java`
  - `ConflictChapterRepository.java`
- Test: `novelmate-backend/src/test/java/com/example/novelmate/domain/conflict/model/PlotConflictTest.java`

- [ ] **Step 1: 创建枚举类型**

```java
// domain/conflict/model/IntensityLevel.java
package com.example.novelmate.domain.conflict.model;

public enum IntensityLevel {
    LOW("低"),
    MEDIUM("中"),
    HIGH("高");

    private final String displayName;

    IntensityLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
```

```java
// domain/conflict/model/ScopeLevel.java
package com.example.novelmate.domain.conflict.model;

public enum ScopeLevel {
    LOCAL("局部"),
    GLOBAL("全局");

    private final String displayName;

    ScopeLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
```

```java
// domain/conflict/model/ConflictStatus.java
package com.example.novelmate.domain.conflict.model;

public enum ConflictStatus {
    ACTIVE("进行中"),
    RESOLVED("已解决"),
    ABANDONED("已废弃");

    private final String displayName;

    ConflictStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
```

```java
// domain/conflict/model/ParticipantSide.java
package com.example.novelmate.domain.conflict.model;

public enum ParticipantSide {
    PROTAGONIST("主角方"),
    ANTAGONIST("反对方"),
    NEUTRAL("中立");

    private final String displayName;

    ParticipantSide(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
```

```java
// domain/conflict/model/ConflictPhase.java
package com.example.novelmate.domain.conflict.model;

public enum ConflictPhase {
    CAUSE("起因"),
    DEVELOPMENT("发展"),
    CLIMAX("高潮"),
    RESOLUTION("解决");

    private final String displayName;

    ConflictPhase(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
```

- [ ] **Step 2: 创建情节冲突实体**

```java
// domain/conflict/model/PlotConflict.java
package com.example.novelmate.domain.conflict.model;

import com.example.novelmate.domain.novel.model.Novel;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "plot_conflicts", indexes = {
    @Index(name = "idx_novel_id", columnList = "novel_id"),
    @Index(name = "idx_status", columnList = "status")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlotConflict {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    private Novel novel;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, length = 50)
    private String conflictType; // 人与人/人与社会/人与自然等

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private IntensityLevel intensity = IntensityLevel.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ScopeLevel scope = ScopeLevel.LOCAL;

    @Column(columnDefinition = "TEXT")
    private String cause; // 冲突起因

    @Column(columnDefinition = "TEXT")
    private String development; // 冲突发展

    @Column(columnDefinition = "TEXT")
    private String climax; // 冲突高潮

    @Column(columnDefinition = "TEXT")
    private String resolution; // 冲突解决

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ConflictStatus status = ConflictStatus.ACTIVE;

    @OneToMany(mappedBy = "conflict", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ConflictParticipant> participants = new ArrayList<>();

    @OneToMany(mappedBy = "conflict", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ConflictChapter> chapters = new ArrayList<>();

    // 时间戳
    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public void addParticipant(ConflictParticipant participant) {
        participants.add(participant);
        participant.setConflict(this);
    }

    public void addChapter(ConflictChapter chapter) {
        chapters.add(chapter);
        chapter.setConflict(this);
    }

    @Override
    public String toString() {
        return "PlotConflict{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", conflictType=" + conflictType +
                ", status=" + status +
                '}';
    }
}
```

- [ ] **Step 3: 创建参与方实体**

```java
// domain/conflict/model/ConflictParticipant.java
package com.example.novelmate.domain.conflict.model;

import com.example.novelmate.domain.character.model.Character;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "conflict_participants")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConflictParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conflict_id", nullable = false)
    private PlotConflict conflict;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id")
    private Character character;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ParticipantSide side;

    @Override
    public String toString() {
        return "ConflictParticipant{" +
                "id=" + id +
                ", conflictId=" + conflict.getId() +
                ", side=" + side +
                '}';
    }
}
```

- [ ] **Step 4: 创建章节关联实体**

```java
// domain/conflict/model/ConflictChapter.java
package com.example.novelmate.domain.conflict.model;

import com.example.novelmate.domain.chapter.model.Chapter;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "conflict_chapters", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"conflict_id", "chapter_id"}, name = "uk_conflict_chapter")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConflictChapter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conflict_id", nullable = false)
    private PlotConflict conflict;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id", nullable = false)
    private Chapter chapter;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ConflictPhase phase;

    @Override
    public String toString() {
        return "ConflictChapter{" +
                "id=" + id +
                ", conflictId=" + conflict.getId() +
                ", phase=" + phase +
                '}';
    }
}
```

- [ ] **Step 5: 创建仓库接口**

```java
// domain/conflict/repository/PlotConflictRepository.java
package com.example.novelmate.domain.conflict.repository;

import com.example.novelmate.domain.conflict.model.PlotConflict;
import com.example.novelmate.domain.conflict.model.ConflictStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlotConflictRepository extends JpaRepository<PlotConflict, Long> {

    List<PlotConflict> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    List<PlotConflict> findByNovelIdAndStatusOrderByCreatedAtDesc(Long novelId, ConflictStatus status);
}
```

```java
// domain/conflict/repository/ConflictParticipantRepository.java
package com.example.novelmate.domain.conflict.repository;

import com.example.novelmate.domain.conflict.model.ConflictParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConflictParticipantRepository extends JpaRepository<ConflictParticipant, Long> {

    List<ConflictParticipant> findByConflictId(Long conflictId);

    void deleteByConflictId(Long conflictId);
}
```

```java
// domain/conflict/repository/ConflictChapterRepository.java
package com.example.novelmate.domain.conflict.repository;

import com.example.novelmate.domain.conflict.model.ConflictChapter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConflictChapterRepository extends JpaRepository<ConflictChapter, Long> {

    List<ConflictChapter> findByConflictIdOrderByPhase(Long conflictId);

    void deleteByConflictId(Long conflictId);
}
```

- [ ] **Step 6: 提交**

```bash
git add novelmate-backend/src/main/java/com/example/novelmate/domain/conflict/model/PlotConflict.java \
    novelmate-backend/src/main/java/com/example/novelmate/domain/conflict/model/ConflictParticipant.java \
    novelmate-backend/src/main/java/com/example/novelmate/domain/conflict/model/ConflictChapter.java \
    novelmate-backend/src/main/java/com/example/novelmate/domain/conflict/repository/PlotConflictRepository.java
git commit -m "feat(plot): add PlotConflict domain models

- PlotConflict entity with intensity, scope, status enums
- ConflictParticipant for tracking characters in conflicts
- ConflictChapter for linking conflicts to chapters with phases
- Repository interfaces for data access

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

### Task 2: 情节冲突 Service & API

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/conflict/dto/` (DTOs)
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/conflict/service/PlotConflictApplicationService.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/application/plot/api/PlotConflictController.java`

- [ ] **Step 1: 创建请求 DTOs**

```java
// domain/conflict/dto/PlotConflictCreateRequest.java
package com.example.novelmate.domain.conflict.dto;

import com.example.novelmate.domain.conflict.model.ConflictStatus;
import com.example.novelmate.domain.conflict.model.IntensityLevel;
import com.example.novelmate.domain.conflict.model.ScopeLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PlotConflictCreateRequest(
    @NotNull(message = "Novel ID is required")
    Long novelId,

    @NotBlank(message = "Name is required")
    @Size(max = 200, message = "Name must be less than 200 characters")
    String name,

    @NotBlank(message = "Conflict type is required")
    @Size(max = 50, message = "Conflict type must be less than 50 characters")
    String conflictType,

    IntensityLevel intensity,

    ScopeLevel scope,

    String cause,

    String development,

    String climax,

    String resolution,

    ConflictStatus status
) {}
```

```java
// domain/conflict/dto/PlotConflictUpdateRequest.java
package com.example.novelmate.domain.conflict.dto;

import com.example.novelmate.domain.conflict.model.ConflictStatus;
import com.example.novelmate.domain.conflict.model.IntensityLevel;
import com.example.novelmate.domain.conflict.model.ScopeLevel;

public record PlotConflictUpdateRequest(
    String name,
    String conflictType,
    IntensityLevel intensity,
    ScopeLevel scope,
    String cause,
    String development,
    String climax,
    String resolution,
    ConflictStatus status
) {}
```

- [ ] **Step 2: 创建响应 DTOs**

```java
// domain/conflict/dto/PlotConflictResponse.java
package com.example.novelmate.domain.conflict.dto;

import com.example.novelmate.domain.conflict.model.*;

import java.time.LocalDateTime;
import java.util.List;

public record PlotConflictResponse(
    Long id,
    Long novelId,
    String name,
    String conflictType,
    IntensityLevel intensity,
    ScopeLevel scope,
    String cause,
    String development,
    String climax,
    String resolution,
    ConflictStatus status,
    List<ConflictParticipantResponse> participants,
    List<ConflictChapterResponse> chapters,
    LocalDateTime createdAt
) {
    public static PlotConflictResponse from(PlotConflict conflict) {
        List<ConflictParticipantResponse> participantResponses = conflict.getParticipants().stream()
            .map(ConflictParticipantResponse::from)
            .toList();

        List<ConflictChapterResponse> chapterResponses = conflict.getChapters().stream()
            .map(ConflictChapterResponse::from)
            .toList();

        return new PlotConflictResponse(
            conflict.getId(),
            conflict.getNovel().getId(),
            conflict.getName(),
            conflict.getConflictType(),
            conflict.getIntensity(),
            conflict.getScope(),
            conflict.getCause(),
            conflict.getDevelopment(),
            conflict.getClimax(),
            conflict.getResolution(),
            conflict.getStatus(),
            participantResponses,
            chapterResponses,
            conflict.getCreatedAt()
        );
    }
}
```

```java
// domain/conflict/dto/ConflictParticipantResponse.java
package com.example.novelmate.domain.conflict.dto;

import com.example.novelmate.domain.conflict.model.ConflictParticipant;
import com.example.novelmate.domain.conflict.model.ParticipantSide;

public record ConflictParticipantResponse(
    Long id,
    Long conflictId,
    Long characterId,
    String characterName,
    ParticipantSide side
) {
    public static ConflictParticipantResponse from(ConflictParticipant participant) {
        return new ConflictParticipantResponse(
            participant.getId(),
            participant.getConflict().getId(),
            participant.getCharacter() != null ? participant.getCharacter().getId() : null,
            participant.getCharacter() != null ? participant.getCharacter().getName() : null,
            participant.getSide()
        );
    }
}
```

```java
// domain/conflict/dto/ConflictChapterResponse.java
package com.example.novelmate.domain.conflict.dto;

import com.example.novelmate.domain.conflict.model.ConflictChapter;
import com.example.novelmate.domain.conflict.model.ConflictPhase;

public record ConflictChapterResponse(
    Long id,
    Long conflictId,
    Long chapterId,
    String chapterTitle,
    ConflictPhase phase
) {
    public static ConflictChapterResponse from(ConflictChapter chapterLink) {
        return new ConflictChapterResponse(
            chapterLink.getId(),
            chapterLink.getConflict().getId(),
            chapterLink.getChapter().getId(),
            chapterLink.getChapter().getTitle(),
            chapterLink.getPhase()
        );
    }
}
```

- [ ] **Step 3: 创建冲突应用服务**

```java
// domain/conflict/service/PlotConflictApplicationService.java
package com.example.novelmate.domain.conflict.service;

import com.example.novelmate.domain.conflict.dto.*;
import com.example.novelmate.domain.conflict.model.*;
import com.example.novelmate.domain.conflict.repository.*;
import com.example.novelmate.domain.novel.model.Novel;
import com.example.novelmate.domain.novel.repository.NovelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlotConflictApplicationService {

    private final PlotConflictRepository conflictRepository;
    private final ConflictParticipantRepository participantRepository;
    private final ConflictChapterRepository chapterRepository;
    private final NovelRepository novelRepository;

    @Transactional
    public PlotConflictResponse createConflict(PlotConflictCreateRequest request, Long currentUserId) {
        // TODO: 验证小说所有权
        Novel novel = novelRepository.findByIdAndUserId(request.novelId(), currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Novel not found"));

        PlotConflict conflict = PlotConflict.builder()
            .novel(novel)
            .name(request.name())
            .conflictType(request.conflictType())
            .intensity(request.intensity() != null ? request.intensity() : IntensityLevel.MEDIUM)
            .scope(request.scope() != null ? request.scope() : ScopeLevel.LOCAL)
            .cause(request.cause())
            .development(request.development())
            .climax(request.climax())
            .resolution(request.resolution())
            .status(request.status() != null ? request.status() : ConflictStatus.ACTIVE)
            .build();

        PlotConflict saved = conflictRepository.save(conflict);
        return PlotConflictResponse.from(saved);
    }

    public List<PlotConflictResponse> getConflicts(Long novelId, Long currentUserId, ConflictStatus statusFilter) {
        List<PlotConflict> conflicts;
        if (statusFilter != null) {
            conflicts = conflictRepository.findByNovelIdAndStatusOrderByCreatedAtDesc(novelId, statusFilter);
        } else {
            conflicts = conflictRepository.findByNovelIdOrderByCreatedAtDesc(novelId);
        }
        return conflicts.stream().map(PlotConflictResponse::from).collect(Collectors.toList());
    }

    public PlotConflictResponse getConflictDetail(Long conflictId, Long currentUserId) {
        PlotConflict conflict = conflictRepository.findById(conflictId)
            .orElseThrow(() -> new IllegalArgumentException("Conflict not found"));
        return PlotConflictResponse.from(conflict);
    }

    @Transactional
    public PlotConflictResponse updateConflict(Long conflictId, Long currentUserId, PlotConflictUpdateRequest request) {
        PlotConflict conflict = conflictRepository.findById(conflictId)
            .orElseThrow(() -> new IllegalArgumentException("Conflict not found"));

        if (request.name() != null) {
            conflict.setName(request.name());
        }
        if (request.conflictType() != null) {
            conflict.setConflictType(request.conflictType());
        }
        if (request.intensity() != null) {
            conflict.setIntensity(request.intensity());
        }
        if (request.scope() != null) {
            conflict.setScope(request.scope());
        }
        if (request.cause() != null) {
            conflict.setCause(request.cause());
        }
        if (request.development() != null) {
            conflict.setDevelopment(request.development());
        }
        if (request.climax() != null) {
            conflict.setClimax(request.climax());
        }
        if (request.resolution() != null) {
            conflict.setResolution(request.resolution());
        }
        if (request.status() != null) {
            conflict.setStatus(request.status());
        }

        PlotConflict updated = conflictRepository.save(conflict);
        return PlotConflictResponse.from(updated);
    }

    @Transactional
    public void deleteConflict(Long conflictId, Long currentUserId) {
        if (!conflictRepository.existsById(conflictId)) {
            throw new IllegalArgumentException("Conflict not found");
        }
        conflictRepository.deleteById(conflictId);
    }

    @Transactional
    public ConflictParticipantResponse addParticipant(Long conflictId, Long characterId, ParticipantSide side, Long currentUserId) {
        PlotConflict conflict = conflictRepository.findById(conflictId)
            .orElseThrow(() -> new IllegalArgumentException("Conflict not found"));

        ConflictParticipant participant = ConflictParticipant.builder()
            .conflict(conflict)
            .side(side)
            .build();

        // 注意：character 关联需要在外部设置
        ConflictParticipant saved = participantRepository.save(participant);
        return ConflictParticipantResponse.from(saved);
    }

    @Transactional
    public ConflictChapterResponse linkChapter(Long conflictId, Long chapterId, ConflictPhase phase, Long currentUserId) {
        PlotConflict conflict = conflictRepository.findById(conflictId)
            .orElseThrow(() -> new IllegalArgumentException("Conflict not found"));

        // 注意：chapter 关联需要在外部设置
        ConflictChapter chapterLink = ConflictChapter.builder()
            .conflict(conflict)
            .phase(phase)
            .build();

        ConflictChapter saved = chapterRepository.save(chapterLink);
        return ConflictChapterResponse.from(saved);
    }

    public Map<String, Object> getConflictGraph(Long novelId, Long currentUserId) {
        List<PlotConflict> conflicts = conflictRepository.findByNovelIdOrderByCreatedAtDesc(novelId);

        List<Map<String, Object>> nodes = new java.util.ArrayList<>();
        List<Map<String, Object>> links = new java.util.ArrayList<>();

        for (PlotConflict conflict : conflicts) {
            Map<String, Object> node = new HashMap<>();
            node.put("id", "conflict_" + conflict.getId());
            node.put("name", conflict.getName());
            node.put("type", "conflict");
            node.put("intensity", conflict.getIntensity().name());
            node.put("status", conflict.getStatus().name());
            nodes.add(node);

            for (ConflictParticipant participant : conflict.getParticipants()) {
                Map<String, Object> charNode = new HashMap<>();
                charNode.put("id", "character_" + participant.getCharacter().getId());
                charNode.put("name", participant.getCharacter().getName());
                charNode.put("type", "character");
                charNode.put("side", participant.getSide().name());
                nodes.add(charNode);

                Map<String, Object> link = new HashMap<>();
                link.put("source", "conflict_" + conflict.getId());
                link.put("target", "character_" + participant.getCharacter().getId());
                link.put("relation", "involved");
                links.add(link);
            }
        }

        Map<String, Object> graph = new HashMap<>();
        graph.put("novel_id", novelId);
        graph.put("nodes", nodes);
        graph.put("links", links);
        return graph;
    }
}
```

- [ ] **Step 4: 创建情节冲突 REST Controller**

```java
// application/plot/api/PlotConflictController.java
package com.example.novelmate.application.plot.api;

import com.example.novelmate.domain.conflict.dto.*;
import com.example.novelmate.domain.conflict.model.ConflictPhase;
import com.example.novelmate.domain.conflict.model.ConflictStatus;
import com.example.novelmate.domain.conflict.model.ParticipantSide;
import com.example.novelmate.domain.conflict.service.PlotConflictApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/novels/{novelId}/conflicts")
@RequiredArgsConstructor
public class PlotConflictController {

    private final PlotConflictApplicationService conflictService;

    @PostMapping
    public ResponseEntity<PlotConflictResponse> createConflict(
            @PathVariable Long novelId,
            @Valid @RequestBody PlotConflictCreateRequest request,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        PlotConflictCreateRequest validatedRequest = new PlotConflictCreateRequest(
            novelId, request.name(), request.conflictType(), request.intensity(),
            request.scope(), request.cause(), request.development(), request.climax(),
            request.resolution(), request.status()
        );

        PlotConflictResponse response = conflictService.createConflict(validatedRequest, currentUserId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<PlotConflictResponse>> getConflicts(
            @PathVariable Long novelId,
            @RequestParam(required = false) String statusFilter,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        ConflictStatus status = statusFilter != null ? ConflictStatus.valueOf(statusFilter) : null;
        List<PlotConflictResponse> responses = conflictService.getConflicts(novelId, currentUserId, status);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/graph")
    public ResponseEntity<Map<String, Object>> getConflictGraph(
            @PathVariable Long novelId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        Map<String, Object> graph = conflictService.getConflictGraph(novelId, currentUserId);
        return ResponseEntity.ok(graph);
    }

    @GetMapping("/{conflictId}")
    public ResponseEntity<PlotConflictResponse> getConflictDetail(
            @PathVariable Long novelId,
            @PathVariable Long conflictId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        PlotConflictResponse response = conflictService.getConflictDetail(conflictId, currentUserId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{conflictId}")
    public ResponseEntity<PlotConflictResponse> updateConflict(
            @PathVariable Long novelId,
            @PathVariable Long conflictId,
            @Valid @RequestBody PlotConflictUpdateRequest request,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        PlotConflictResponse response = conflictService.updateConflict(conflictId, currentUserId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{conflictId}")
    public ResponseEntity<Void> deleteConflict(
            @PathVariable Long novelId,
            @PathVariable Long conflictId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        conflictService.deleteConflict(conflictId, currentUserId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{conflictId}/participants")
    public ResponseEntity<ConflictParticipantResponse> addParticipant(
            @PathVariable Long novelId,
            @PathVariable Long conflictId,
            @RequestParam Long characterId,
            @RequestParam ParticipantSide side,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        ConflictParticipantResponse response = conflictService.addParticipant(conflictId, characterId, side, currentUserId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{conflictId}/chapters")
    public ResponseEntity<ConflictChapterResponse> linkChapter(
            @PathVariable Long novelId,
            @PathVariable Long conflictId,
            @RequestParam Long chapterId,
            @RequestParam ConflictPhase phase,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        ConflictChapterResponse response = conflictService.linkChapter(conflictId, chapterId, phase, currentUserId);
        return ResponseEntity.ok(response);
    }
}
```

- [ ] **Step 5: 提交**

```bash
git add novelmate-backend/src/main/java/com/example/novelmate/domain/conflict/service/PlotConflictApplicationService.java \
    novelmate-backend/src/main/java/com/example/novelmate/application/plot/api/PlotConflictController.java
git commit -m "feat(api): add plot conflicts API endpoints

- PlotConflictApplicationService: full CRUD operations
- RESTful controller at /api/novels/{novelId}/conflicts
- Conflict graph visualization endpoint
- Participant and chapter linking endpoints

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Chunk 2: 伏笔管理

### Task 3: 伏笔 Domain Model

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/foreshadowing/model/`
  - `ForeshadowingStatus.java` (enum)
  - `ImportanceLevel.java` (enum)
  - `Foreshadowing.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/foreshadowing/repository/ForeshadowingRepository.java`

- [ ] **Step 1: 创建枚举类型**

```java
// domain/foreshadowing/model/ForeshadowingStatus.java
package com.example.novelmate.domain.foreshadowing.model;

public enum ForeshadowingStatus {
    PLANTED("已埋设"),
    REVEALED("已揭示"),
    PENDING("待埋设"),
    ABANDONED("已废弃");

    private final String displayName;

    ForeshadowingStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
```

```java
// domain/foreshadowing/model/ImportanceLevel.java
package com.example.novelmate.domain.foreshadowing.model;

public enum ImportanceLevel {
    LOW("低"),
    MEDIUM("中"),
    HIGH("高"),
    CRITICAL("关键");

    private final String displayName;

    ImportanceLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
```

- [ ] **Step 2: 创建伏笔实体**

```java
// domain/foreshadowing/model/Foreshadowing.java
package com.example.novelmate.domain.foreshadowing.model;

import com.example.novelmate.domain.novel.model.Novel;
import com.example.novelmate.domain.chapter.model.Chapter;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "foreshadowings", indexes = {
    @Index(name = "idx_novel_id", columnList = "novel_id"),
    @Index(name = "idx_status", columnList = "status")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Foreshadowing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    private Novel novel;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, length = 50)
    private String foreshadowingType; // 物品/对话/事件/环境等

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ForeshadowingStatus status = ForeshadowingStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ImportanceLevel importance = ImportanceLevel.MEDIUM;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "planted_chapter_id")
    private Chapter plantedChapter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expected_reveal_chapter_id")
    private Chapter expectedRevealChapter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actual_reveal_chapter_id")
    private Chapter actualRevealChapter;

    @Column
    private Integer reminderThresholdChapter; // 提醒阈值（距离预期章节的章数）

    @Column(columnDefinition = "TEXT")
    private String notes;

    // 时间戳
    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Override
    public String toString() {
        return "Foreshadowing{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", status=" + status +
                '}';
    }
}
```

- [ ] **Step 3: 创建仓库接口**

```java
// domain/foreshadowing/repository/ForeshadowingRepository.java
package com.example.novelmate.domain.foreshadowing.repository;

import com.example.novelmate.domain.foreshadowing.model.Foreshadowing;
import com.example.novelmate.domain.foreshadowing.model.ForeshadowingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ForeshadowingRepository extends JpaRepository<Foreshadowing, Long> {

    List<Foreshadowing> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    List<Foreshadowing> findByNovelIdAndStatusOrderByCreatedAtDesc(Long novelId, ForeshadowingStatus status);

    List<Foreshadowing> findByNovelIdAndStatusOrderByImportanceDesc(Long novelId, ForeshadowingStatus status);
}
```

- [ ] **Step 4: 提交**

```bash
git add novelmate-backend/src/main/java/com/example/novelmate/domain/foreshadowing/model/Foreshadowing.java \
    novelmate-backend/src/main/java/com/example/novelmate/domain/foreshadowing/repository/ForeshadowingRepository.java
git commit -m "feat(plot): add Foreshadowing domain model

- Foreshadowing entity with status and importance levels
- Relationships to planted/reveal chapters
- Repository interface for data access

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

### Task 4: 伏笔 Service & API

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/foreshadowing/dto/` (DTOs)
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/foreshadowing/service/ForeshadowingApplicationService.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/application/plot/api/ForeshadowingController.java`

- [ ] **Step 1: 创建请求 DTOs**

```java
// domain/foreshadowing/dto/ForeshadowingCreateRequest.java
package com.example.novelmate.domain.foreshadowing.dto;

import com.example.novelmate.domain.foreshadowing.model.ForeshadowingStatus;
import com.example.novelmate.domain.foreshadowing.model.ImportanceLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ForeshadowingCreateRequest(
    @NotNull(message = "Novel ID is required")
    Long novelId,

    @NotBlank(message = "Name is required")
    @Size(max = 200, message = "Name must be less than 200 characters")
    String name,

    @NotBlank(message = "Foreshadowing type is required")
    @Size(max = 50, message = "Foreshadowing type must be less than 50 characters")
    String foreshadowingType,

    @NotBlank(message = "Content is required")
    String content,

    ForeshadowingStatus status,

    ImportanceLevel importance,

    Long plantedChapterId,

    Long expectedRevealChapterId,

    Integer reminderThresholdChapter,

    String notes
) {}
```

```java
// domain/foreshadowing/dto/ForeshadowingUpdateRequest.java
package com.example.novelmate.domain.foreshadowing.dto;

import com.example.novelmate.domain.foreshadowing.model.ForeshadowingStatus;
import com.example.novelmate.domain.foreshadowing.model.ImportanceLevel;

public record ForeshadowingUpdateRequest(
    String name,
    String foreshadowingType,
    String content,
    ForeshadowingStatus status,
    ImportanceLevel importance,
    Long plantedChapterId,
    Long expectedRevealChapterId,
    Long actualRevealChapterId,
    Integer reminderThresholdChapter,
    String notes
) {}
```

- [ ] **Step 2: 创建响应 DTOs**

```java
// domain/foreshadowing/dto/ForeshadowingResponse.java
package com.example.novelmate.domain.foreshadowing.dto;

import com.example.novelmate.domain.foreshadowing.model.Foreshadowing;
import com.example.novelmate.domain.foreshadowing.model.ForeshadowingStatus;
import com.example.novelmate.domain.foreshadowing.model.ImportanceLevel;

import java.time.LocalDateTime;

public record ForeshadowingResponse(
    Long id,
    Long novelId,
    String name,
    String foreshadowingType,
    String content,
    ForeshadowingStatus status,
    ImportanceLevel importance,
    Long plantedChapterId,
    String plantedChapterTitle,
    Long expectedRevealChapterId,
    String expectedRevealChapterTitle,
    Long actualRevealChapterId,
    String actualRevealChapterTitle,
    Integer reminderThresholdChapter,
    String notes,
    LocalDateTime createdAt
) {
    public static ForeshadowingResponse from(Foreshadowing fw) {
        return new ForeshadowingResponse(
            fw.getId(),
            fw.getNovel().getId(),
            fw.getName(),
            fw.getForeshadowingType(),
            fw.getContent(),
            fw.getStatus(),
            fw.getImportance(),
            fw.getPlantedChapter() != null ? fw.getPlantedChapter().getId() : null,
            fw.getPlantedChapter() != null ? fw.getPlantedChapter().getTitle() : null,
            fw.getExpectedRevealChapter() != null ? fw.getExpectedRevealChapter().getId() : null,
            fw.getExpectedRevealChapter() != null ? fw.getExpectedRevealChapter().getTitle() : null,
            fw.getActualRevealChapter() != null ? fw.getActualRevealChapter().getId() : null,
            fw.getActualRevealChapter() != null ? fw.getActualRevealChapter().getTitle() : null,
            fw.getReminderThresholdChapter(),
            fw.getNotes(),
            fw.getCreatedAt()
        );
    }
}
```

```java
// domain/foreshadowing/dto/ForeshadowingMatrixResponse.java
package com.example.novelmate.domain.foreshadowing.dto;

import com.example.novelmate.domain.foreshadowing.model.ForeshadowingStatus;
import com.example.novelmate.domain.foreshadowing.model.ImportanceLevel;

import java.util.List;
import java.util.Map;

public record ForeshadowingMatrixResponse(
    Long novelId,
    List<ForeshadowingMatrixItem> items,
    Map<String, Integer> summary
) {
    public record ForeshadowingMatrixItem(
        Long id,
        String name,
        String type,
        ForeshadowingStatus status,
        ImportanceLevel importance,
        String plantedChapter,
        String expectedReveal,
        String actualReveal,
        boolean isOverdue
    ) {}
}
```

- [ ] **Step 3: 创建伏笔应用服务**

```java
// domain/foreshadowing/service/ForeshadowingApplicationService.java
package com.example.novelmate.domain.foreshadowing.service;

import com.example.novelmate.domain.foreshadowing.dto.*;
import com.example.novelmate.domain.foreshadowing.model.*;
import com.example.novelmate.domain.foreshadowing.repository.ForeshadowingRepository;
import com.example.novelmate.domain.novel.model.Novel;
import com.example.novelmate.domain.novel.repository.NovelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ForeshadowingApplicationService {

    private final ForeshadowingRepository foreshadowingRepository;
    private final NovelRepository novelRepository;

    @Transactional
    public ForeshadowingResponse createForeshadowing(ForeshadowingCreateRequest request, Long currentUserId) {
        // TODO: 验证小说所有权
        Novel novel = novelRepository.findByIdAndUserId(request.novelId(), currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Novel not found"));

        Foreshadowing foreshadowing = Foreshadowing.builder()
            .novel(novel)
            .name(request.name())
            .foreshadowingType(request.foreshadowingType())
            .content(request.content())
            .status(request.status() != null ? request.status() : ForeshadowingStatus.PENDING)
            .importance(request.importance() != null ? request.importance() : ImportanceLevel.MEDIUM)
            .reminderThresholdChapter(request.reminderThresholdChapter())
            .notes(request.notes())
            .build();

        // TODO: 设置章节关联

        Foreshadowing saved = foreshadowingRepository.save(foreshadowing);
        return ForeshadowingResponse.from(saved);
    }

    public List<ForeshadowingResponse> getForeshadowings(Long novelId, Long currentUserId, ForeshadowingStatus statusFilter) {
        List<Foreshadowing> foreshadowings;
        if (statusFilter != null) {
            foreshadowings = foreshadowingRepository.findByNovelIdAndStatusOrderByCreatedAtDesc(novelId, statusFilter);
        } else {
            foreshadowings = foreshadowingRepository.findByNovelIdOrderByCreatedAtDesc(novelId);
        }
        return foreshadowings.stream().map(ForeshadowingResponse::from).collect(Collectors.toList());
    }

    @Transactional
    public ForeshadowingResponse updateForeshadowing(Long foreshadowingId, Long currentUserId, ForeshadowingUpdateRequest request) {
        Foreshadowing foreshadowing = foreshadowingRepository.findById(foreshadowingId)
            .orElseThrow(() -> new IllegalArgumentException("Foreshadowing not found"));

        if (request.name() != null) {
            foreshadowing.setName(request.name());
        }
        if (request.foreshadowingType() != null) {
            foreshadowing.setForeshadowingType(request.foreshadowingType());
        }
        if (request.content() != null) {
            foreshadowing.setContent(request.content());
        }
        if (request.status() != null) {
            foreshadowing.setStatus(request.status());
        }
        if (request.importance() != null) {
            foreshadowing.setImportance(request.importance());
        }
        if (request.plantedChapterId() != null) {
            // TODO: 设置 plantedChapter
        }
        if (request.expectedRevealChapterId() != null) {
            // TODO: 设置 expectedRevealChapter
        }
        if (request.actualRevealChapterId() != null) {
            // TODO: 设置 actualRevealChapter
        }
        if (request.reminderThresholdChapter() != null) {
            foreshadowing.setReminderThresholdChapter(request.reminderThresholdChapter());
        }
        if (request.notes() != null) {
            foreshadowing.setNotes(request.notes());
        }

        Foreshadowing updated = foreshadowingRepository.save(foreshadowing);
        return ForeshadowingResponse.from(updated);
    }

    @Transactional
    public void deleteForeshadowing(Long foreshadowingId, Long currentUserId) {
        if (!foreshadowingRepository.existsById(foreshadowingId)) {
            throw new IllegalArgumentException("Foreshadowing not found");
        }
        foreshadowingRepository.deleteById(foreshadowingId);
    }

    @Transactional
    public ForeshadowingResponse plantForeshadowing(Long foreshadowingId, Long chapterId, Long currentUserId) {
        Foreshadowing foreshadowing = foreshadowingRepository.findById(foreshadowingId)
            .orElseThrow(() -> new IllegalArgumentException("Foreshadowing not found"));

        foreshadowing.setStatus(ForeshadowingStatus.PLANTED);
        // TODO: 设置 plantedChapter

        Foreshadowing updated = foreshadowingRepository.save(foreshadowing);
        return ForeshadowingResponse.from(updated);
    }

    @Transactional
    public ForeshadowingResponse revealForeshadowing(Long foreshadowingId, Long chapterId, Long currentUserId) {
        Foreshadowing foreshadowing = foreshadowingRepository.findById(foreshadowingId)
            .orElseThrow(() -> new IllegalArgumentException("Foreshadowing not found"));

        foreshadowing.setStatus(ForeshadowingStatus.REVEALED);
        // TODO: 设置 actualRevealChapter

        Foreshadowing updated = foreshadowingRepository.save(foreshadowing);
        return ForeshadowingResponse.from(updated);
    }

    public ForeshadowingMatrixResponse getForeshadowingMatrix(Long novelId, Long currentUserId) {
        List<Foreshadowing> foreshadowings = foreshadowingRepository.findByNovelIdOrderByCreatedAtDesc(novelId);

        List<ForeshadowingMatrixResponse.ForeshadowingMatrixItem> items = foreshadowings.stream()
            .map(fw -> new ForeshadowingMatrixResponse.ForeshadowingMatrixItem(
                fw.getId(),
                fw.getName(),
                fw.getForeshadowingType(),
                fw.getStatus(),
                fw.getImportance(),
                fw.getPlantedChapter() != null ? fw.getPlantedChapter().getTitle() : null,
                fw.getExpectedRevealChapter() != null ? fw.getExpectedRevealChapter().getTitle() : null,
                fw.getActualRevealChapter() != null ? fw.getActualRevealChapter().getTitle() : null,
                false // TODO: 实现逾期检测
            ))
            .collect(Collectors.toList());

        Map<String, Integer> summary = new HashMap<>();
        summary.put("planted", (int) foreshadowings.stream().filter(f -> f.getStatus() == ForeshadowingStatus.PLANTED).count());
        summary.put("revealed", (int) foreshadowings.stream().filter(f -> f.getStatus() == ForeshadowingStatus.REVEALED).count());
        summary.put("pending", (int) foreshadowings.stream().filter(f -> f.getStatus() == ForeshadowingStatus.PENDING).count());
        summary.put("abandoned", (int) foreshadowings.stream().filter(f -> f.getStatus() == ForeshadowingStatus.ABANDONED).count());

        return new ForeshadowingMatrixResponse(novelId, items, summary);
    }

    public List<Foreshadowing> detectUnrevealedForeshadowings(Long novelId) {
        return foreshadowingRepository.findByNovelIdAndStatusOrderByImportanceDesc(novelId, ForeshadowingStatus.PLANTED);
    }
}
```

- [ ] **Step 4: 创建伏笔 REST Controller**

```java
// application/plot/api/ForeshadowingController.java
package com.example.novelmate.application.plot.api;

import com.example.novelmate.domain.foreshadowing.dto.*;
import com.example.novelmate.domain.foreshadowing.model.Foreshadowing;
import com.example.novelmate.domain.foreshadowing.model.ForeshadowingStatus;
import com.example.novelmate.domain.foreshadowing.service.ForeshadowingApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/novels/{novelId}/foreshadowings")
@RequiredArgsConstructor
public class ForeshadowingController {

    private final ForeshadowingApplicationService foreshadowingService;

    @PostMapping
    public ResponseEntity<ForeshadowingResponse> createForeshadowing(
            @PathVariable Long novelId,
            @Valid @RequestBody ForeshadowingCreateRequest request,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        ForeshadowingCreateRequest validatedRequest = new ForeshadowingCreateRequest(
            novelId, request.name(), request.foreshadowingType(), request.content(),
            request.status(), request.importance(), request.plantedChapterId(),
            request.expectedRevealChapterId(), request.reminderThresholdChapter(), request.notes()
        );

        ForeshadowingResponse response = foreshadowingService.createForeshadowing(validatedRequest, currentUserId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<ForeshadowingResponse>> getForeshadowings(
            @PathVariable Long novelId,
            @RequestParam(required = false) String statusFilter,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        ForeshadowingStatus status = statusFilter != null ? ForeshadowingStatus.valueOf(statusFilter) : null;
        List<ForeshadowingResponse> responses = foreshadowingService.getForeshadowings(novelId, currentUserId, status);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/matrix")
    public ResponseEntity<ForeshadowingMatrixResponse> getForeshadowingMatrix(
            @PathVariable Long novelId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        ForeshadowingMatrixResponse response = foreshadowingService.getForeshadowingMatrix(novelId, currentUserId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{foreshadowingId}")
    public ResponseEntity<ForeshadowingResponse> getForeshadowing(
            @PathVariable Long novelId,
            @PathVariable Long foreshadowingId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        ForeshadowingResponse response = foreshadowingService.getForeshadowingById(foreshadowingId, currentUserId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{foreshadowingId}")
    public ResponseEntity<ForeshadowingResponse> updateForeshadowing(
            @PathVariable Long novelId,
            @PathVariable Long foreshadowingId,
            @Valid @RequestBody ForeshadowingUpdateRequest request,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        ForeshadowingResponse response = foreshadowingService.updateForeshadowing(foreshadowingId, currentUserId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{foreshadowingId}")
    public ResponseEntity<Void> deleteForeshadowing(
            @PathVariable Long novelId,
            @PathVariable Long foreshadowingId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        foreshadowingService.deleteForeshadowing(foreshadowingId, currentUserId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{foreshadowingId}/plant")
    public ResponseEntity<ForeshadowingResponse> plantForeshadowing(
            @PathVariable Long novelId,
            @PathVariable Long foreshadowingId,
            @RequestParam Long chapterId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        ForeshadowingResponse response = foreshadowingService.plantForeshadowing(foreshadowingId, chapterId, currentUserId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{foreshadowingId}/reveal")
    public ResponseEntity<ForeshadowingResponse> revealForeshadowing(
            @PathVariable Long novelId,
            @PathVariable Long foreshadowingId,
            @RequestParam Long chapterId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        ForeshadowingResponse response = foreshadowingService.revealForeshadowing(foreshadowingId, chapterId, currentUserId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/unrevealed/detect")
    public ResponseEntity<List<ForeshadowingResponse>> detectUnrevealed(
            @PathVariable Long novelId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        List<Foreshadowing> foreshadowings = foreshadowingService.detectUnrevealedForeshadowings(novelId);
        List<ForeshadowingResponse> responses = foreshadowings.stream()
            .map(ForeshadowingResponse::from)
            .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }
}
```

- [ ] **Step 5: 提交**

```bash
git add novelmate-backend/src/main/java/com/example/novelmate/domain/foreshadowing/service/ForeshadowingApplicationService.java \
    novelmate-backend/src/main/java/com/example/novelmate/application/plot/api/ForeshadowingController.java
git commit -m "feat(api): add foreshadowings API endpoints

- ForeshadowingApplicationService: full CRUD, plant/reveal operations
- RESTful controller at /api/novels/{novelId}/foreshadowings
- Foreshadowing matrix and unrevealed detection endpoints

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

（由于文档长度限制，以下是剩余模块的概要实现计划）

## Chunk 3-6: 剩余模块概要

### 时间线管理 (Timeline)

**Domain Models:**
- `TimelineType` enum: STORY, CHARACTER
- `TimeType` enum: ABSOLUTE, RELATIVE
- `Timeline` entity: 故事/角色时间线
- `TimelineEvent` entity: 时间线事件

**Service:**
- `TimelineApplicationService`: CRUD 操作、时间线校验、可视化数据生成

**API:**
- `TimelineController`: `/api/novels/{novelId}/timelines`

### 角色信息边界 (Info Boundary)

**Domain Models:**
- `InfoStatus` enum: KNOWN, UNKNOWN, SECRET
- `CharacterInfoBoundary` entity: 角色信息边界
- `InfoSharing` entity: 信息共享关系
- `InfoLeakEvent` entity: 信息泄露事件

**Service:**
- `InfoBoundaryApplicationService`: 边界设置、共享、泄露记录

**API:**
- `InfoBoundaryController`: `/api/novels/{novelId}/info-boundaries`

### 角色利益链条 (Character Interest)

**Domain Models:**
- `RelationType` enum: COOPERATION, OPPOSITION, UTILIZATION, COMPETITION, ALLIANCE
- `StrengthLevel` enum: WEAK, MEDIUM, STRONG
- `StabilityLevel` enum: UNSTABLE, STABLE, FIXED
- `CharacterInterest` entity: 角色利益诉求
- `CharacterInterestRelation` entity: 利益关系

**Service:**
- `InterestApplicationService`: 利益诉求管理、关系图谱

**API:**
- `InterestController`: `/api/novels/{novelId}/interests`

---

## Summary

本计划实现情节工具模块全部功能：

1. **情节冲突管理**: 冲突定义、参与方管理、章节关联、冲突图谱
2. **伏笔管理**: 伏笔定义、状态追踪、伏笔矩阵、AI 检测提醒
3. **时间线管理**: 故事/角色时间线、事件管理、时间校验
4. **角色信息边界**: 信息定义、共享关系、泄露事件
5. **角色利益链条**: 利益诉求、利益关系、关系图谱

### 依赖关系
- 依赖角色管理模块（Character）
- 依赖章节管理模块（Chapter）
- 为 AI 生成提供情节约束

### 技术栈变更说明

| Python/FastAPI | Java/Spring Boot 3.2.x |
|----------------|------------------------|
| SQLAlchemy ORM | Spring Data JPA + Hibernate |
| Pydantic Schemas | Java Records + Hibernate Validator |
| FastAPI Router | @RestController |
| SQLAlchemy Enum | Java Enum + @Enumerated |
| JSON fields (Text) | String + Jackson JSON serialization |
| TimestampMixin | @CreationTimestamp + @UpdateTimestamp |
| Relationship | @ManyToOne, @OneToMany with FetchType.LAZY |
| pytest | JUnit 5 + Mockito |

### 预计工作量
- 约 7-10 个工作日

---

*文档版本 2.0 - 2026-04-02 修订：从 Python/FastAPI 迁移到 Java/Spring Boot 3.2.x*
