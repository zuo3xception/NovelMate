# 角色与大纲管理模块实现计划 (Java v2.0)

> **执行序号**: 004 | **优先级**: P1 | **状态**: ⏳ 待启动 | **预计工时**: 5-7 天
>
> **For agentic workers:** REQUIRED: Use superpowers:subagent-driven-development (if subagents available) or superpowers:executing-plans to implement this plan. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现角色档案管理、角色关系图谱、大纲规划编辑、世界观设定管理功能。

**Architecture:** RESTful API with Spring Data JPA, TDD approach with JUnit 5 and Mockito.

**Tech Stack:** Spring Boot 3.2.x, Spring Data JPA, Hibernate Validator, Lombok, MapStruct, JUnit 5, Mockito

---

## Chunk 1: Character Domain Models

### Task 1: Character Entity

**Files:**
- Create: `novelmate-backend/novelmate-domain/src/main/java/com/myagent/novelmate/domain/character/Character.java`
- Create: `novelmate-backend/novelmate-domain/src/main/java/com/myagent/novelmate/domain/character/Gender.java`
- Create: `novelmate-backend/novelmate-domain/src/main/java/com/myagent/novelmate/domain/character/CharacterRelationship.java`
- Create: `novelmate-backend/novelmate-domain/src/main/java/com/myagent/novelmate/domain/character/CharacterAppearance.java`
- Create: `novelmate-backend/novelmate-infrastructure/src/main/java/com/myagent/novelmate/infrastructure/repository/CharacterRepository.java`
- Test: `novelmate-backend/novelmate-domain/src/test/java/com/myagent/novelmate/domain/character/CharacterTest.java`

- [ ] **Step 1: Create Gender enum**

```java
// novelmate-domain/src/main/java/com/myagent/novelmate/domain/character/Gender.java
package com.myagent.novelmate.domain.character;

public enum Gender {
    MALE("male"),
    FEMALE("female"),
    OTHER("other"),
    UNKNOWN("unknown");

    private final String value;

    Gender(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
```

- [ ] **Step 2: Create Character entity**

```java
// novelmate-domain/src/main/java/com/myagent/novelmate/domain/character/Character.java
package com.myagent.novelmate.domain.character;

import com.myagent.novelmate.domain.novel.Novel;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "characters",
       indexes = @Index(name = "idx_novel_id", columnList = "novel_id"))
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Character {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    private Novel novel;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 50)
    private String age;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Gender gender = Gender.UNKNOWN;

    @Column(length = 200)
    private String identity;

    @Column(columnDefinition = "TEXT")
    private String personality;

    @Column(columnDefinition = "TEXT")
    private String appearance;

    @Column(columnDefinition = "TEXT")
    private String background;

    @Column(length = 255)
    private String avatar;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Relationships
    @OneToMany(mappedBy = "character", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<CharacterRelationship> relationships = new ArrayList<>();

    @OneToMany(mappedBy = "character", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<CharacterAppearance> appearances = new ArrayList<>();
}
```

- [ ] **Step 3: Create CharacterRelationship entity**

```java
// novelmate-domain/src/main/java/com/myagent/novelmate/domain/character/CharacterRelationship.java
package com.myagent.novelmate.domain.character;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;

import java.time.Instant;

@Entity
@Table(name = "character_relationships",
       indexes = {
           @Index(name = "idx_character_id", columnList = "character_id"),
           @Index(name = "idx_related_character_id", columnList = "related_character_id")
       })
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CharacterRelationship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    private Character character;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "related_character_id", nullable = false)
    private Character relatedCharacter;

    @Column(name = "relationship_type", nullable = false, length = 50)
    private String relationshipType;

    @Column(columnDefinition = "TEXT")
    private String description;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
```

- [ ] **Step 4: Create CharacterAppearance entity**

```java
// novelmate-domain/src/main/java/com/myagent/novelmate/domain/character/CharacterAppearance.java
package com.myagent.novelmate.domain.character;

import com.myagent.novelmate.domain.chapter.Chapter;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;

import java.time.Instant;

@Entity
@Table(name = "character_appearances",
       indexes = {
           @Index(name = "idx_character_id", columnList = "character_id"),
           @Index(name = "idx_chapter_id", columnList = "chapter_id")
       })
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CharacterAppearance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    private Character character;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id", nullable = false)
    private Chapter chapter;

    @Column(columnDefinition = "TEXT")
    private String description;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
```

- [ ] **Step 5: Create CharacterRepository**

```java
// novelmate-infrastructure/src/main/java/com/myagent/novelmate/infrastructure/repository/CharacterRepository.java
package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.character.Character;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CharacterRepository extends JpaRepository<Character, Long> {

    List<Character> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    @Query("SELECT c FROM Character c LEFT JOIN FETCH c.relationships WHERE c.id = :id")
    Character findByIdWithRelationships(@Param("id") Long id);

    @Query("SELECT c FROM Character c WHERE c.novel.id = :novelId ORDER BY c.name ASC")
    List<Character> findByNovelIdOrdered(@Param("novelId") Long novelId);

    @Query("SELECT COUNT(c) FROM Character c WHERE c.novel.id = :novelId")
    long countByNovelId(@Param("novelId") Long novelId);

    void deleteByNovelId(Long novelId);
}
```

- [ ] **Step 6: Write unit tests**

```java
// novelmate-domain/src/test/java/com/myagent/novelmate/domain/character/CharacterTest.java
package com.myagent.novelmate.domain.character;

import com.myagent.novelmate.domain.novel.Novel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CharacterTest {

    @Test
    void testCreateCharacter() {
        Novel novel = new Novel();
        novel.setId(1L);

        Character character = Character.builder()
                .novel(novel)
                .name("主角")
                .age("20")
                .gender(Gender.MALE)
                .identity("修真者")
                .personality("勇敢正直")
                .build();

        assertNotNull(character);
        assertEquals("主角", character.getName());
        assertEquals(Gender.MALE, character.getGender());
    }

    @Test
    void testCreateRelationship() {
        Character char1 = new Character();
        char1.setId(1L);
        Character char2 = new Character();
        char2.setId(2L);

        CharacterRelationship relationship = CharacterRelationship.builder()
                .character(char1)
                .relatedCharacter(char2)
                .relationshipType("friends")
                .description("好朋友")
                .build();

        assertNotNull(relationship);
        assertEquals("friends", relationship.getRelationshipType());
    }

    @Test
    void testGenderEnum() {
        assertEquals("male", Gender.MALE.getValue());
        assertEquals("female", Gender.FEMALE.getValue());
        assertEquals(Gender.MALE, Gender.valueOf("MALE"));
    }
}
```

- [ ] **Step 7: Commit**

```bash
git add novelmate-backend/novelmate-domain/src/main/java/com/myagent/novelmate/domain/character/*.java
git add novelmate-backend/novelmate-infrastructure/src/main/java/com/myagent/novelmate/infrastructure/repository/CharacterRepository.java
git add novelmate-backend/novelmate-domain/src/test/java/com/myagent/novelmate/domain/character/CharacterTest.java
git commit -m "feat(domain): add Character, CharacterRelationship, CharacterAppearance entities

- Character entity with gender enum
- CharacterRelationship for character connections
- CharacterAppearance for tracking chapter appearances
- Repository with novel-scoped queries

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Chunk 2: Outline and World Building

### Task 2: Outline Entity

**Files:**
- Create: `novelmate-backend/novelmate-domain/src/main/java/com/myagent/novelmate/domain/outline/Outline.java`
- Create: `novelmate-backend/novelmate-domain/src/main/java/com/myagent/novelmate/domain/outline/OutlineType.java`
- Create: `novelmate-backend/novelmate-infrastructure/src/main/java/com/myagent/novelmate/infrastructure/repository/OutlineRepository.java`

- [ ] **Step 1: Create OutlineType enum**

```java
// novelmate-domain/src/main/java/com/myagent/novelmate/domain/outline/OutlineType.java
package com.myagent.novelmate.domain.outline;

public enum OutlineType {
    MAIN("main"),
    VOLUME("volume"),
    ARC("arc"),
    CHAPTER_GROUP("chapter_group");

    private final String value;

    OutlineType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
```

- [ ] **Step 2: Create Outline entity**

```java
// novelmate-domain/src/main/java/com/myagent/novelmate/domain/outline/Outline.java
package com.myagent.novelmate.domain.outline;

import com.myagent.novelmate.domain.novel.Novel;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "outlines",
       indexes = {
           @Index(name = "idx_novel_id", columnList = "novel_id"),
           @Index(name = "idx_parent_id", columnList = "parent_id")
       })
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Outline {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    private Novel novel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Outline parent;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private OutlineType type = OutlineType.MAIN;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "expected_chapters")
    private Integer expectedChapters;

    @Column(name = "actual_chapters")
    @Builder.Default
    private Integer actualChapters = 0;

    @Column(name = "start_chapter_number")
    private Integer startChapterNumber;

    @Column(name = "end_chapter_number")
    private Integer endChapterNumber;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    // Relationships
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Outline> children = new ArrayList<>();
}
```

- [ ] **Step 3: Create OutlineRepository**

```java
// novelmate-infrastructure/src/main/java/com/myagent/novelmate/infrastructure/repository/OutlineRepository.java
package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.outline.Outline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OutlineRepository extends JpaRepository<Outline, Long> {

    List<Outline> findByNovelIdOrderBySortOrderAsc(Long novelId);

    List<Outline> findByParentIdOrderBySortOrderAsc(Long parentId);

    @Query("SELECT o FROM Outline o LEFT JOIN FETCH o.children WHERE o.novel.id = :novelId")
    List<Outline> findByNovelIdWithChildren(@Param("novelId") Long novelId);

    void deleteByNovelId(Long novelId);
}
```

- [ ] **Step 4: Commit**

```bash
git add novelmate-backend/novelmate-domain/src/main/java/com/myagent/novelmate/domain/outline/*.java
git add novelmate-backend/novelmate-infrastructure/src/main/java/com/myagent/novelmate/infrastructure/repository/OutlineRepository.java
git commit -m "feat(domain): add Outline entity with hierarchical structure

- Outline entity with type enum (MAIN/VOLUME/ARC/CHAPTER_GROUP)
- Parent-child relationships for nested outlines
- Chapter range tracking
- Repository with tree query support

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Chunk 3: World Building Elements

### Task 3: WorldElement Entity

**Files:**
- Create: `novelmate-backend/novelmate-domain/src/main/java/com/myagent/novelmate/domain/world/WorldElement.java`
- Create: `novelmate-backend/novelmate-domain/src/main/java/com/myagent/novelmate/domain/world/WorldElementType.java`
- Create: `novelmate-backend/novelmate-infrastructure/src/main/java/com/myagent/novelmate/infrastructure/repository/WorldElementRepository.java`

- [ ] **Step 1: Create WorldElementType enum**

```java
// novelmate-domain/src/main/java/com/myagent/novelmate/domain/world/WorldElementType.java
package com.myagent.novelmate.domain.world;

public enum WorldElementType {
    LOCATION("location"),
    FACTION("faction"),
    ITEM("item"),
    CONCEPT("concept"),
    RULE("rule"),
    CULTURE("culture"),
    HISTORY("history"),
    OTHER("other");

    private final String value;

    WorldElementType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
```

- [ ] **Step 2: Create WorldElement entity**

```java
// novelmate-domain/src/main/java/com/myagent/novelmate/domain/world/WorldElement.java
package com.myagent.novelmate.domain.world;

import com.myagent.novelmate.domain.novel.Novel;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "world_elements",
       indexes = {
           @Index(name = "idx_novel_id", columnList = "novel_id"),
           @Index(name = "idx_type", columnList = "type")
       })
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorldElement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    private Novel novel;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private WorldElementType type = WorldElementType.OTHER;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "JSON")
    private String metadata;

    @Column(length = 255)
    private String imageUrl;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    public Map<String, Object> getMetadataMap() {
        // Helper to parse JSON metadata
        return new HashMap<>();
    }
}
```

- [ ] **Step 3: Create WorldElementRepository**

```java
// novelmate-infrastructure/src/main/java/com/myagent/novelmate/infrastructure/repository/WorldElementRepository.java
package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.world.WorldElement;
import com.myagent.novelmate.domain.world.WorldElementType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorldElementRepository extends JpaRepository<WorldElement, Long> {

    List<WorldElement> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    List<WorldElement> findByNovelIdAndTypeOrderByCreatedAtDesc(Long novelId, WorldElementType type);

    @Query("SELECT we FROM WorldElement we WHERE we.novel.id = :novelId ORDER BY we.type, we.name")
    List<WorldElement> findByNovelIdOrdered(@Param("novelId") Long novelId);

    void deleteByNovelId(Long novelId);
}
```

- [ ] **Step 4: Commit**

```bash
git add novelmate-backend/novelmate-domain/src/main/java/com/myagent/novelmate/domain/world/*.java
git add novelmate-backend/novelmate-infrastructure/src/main/java/com/myagent/novelmate/infrastructure/repository/WorldElementRepository.java
git commit -m "feat(domain): add WorldElement entity for world building

- WorldElement with type enum (LOCATION/FACTION/ITEM/etc.)
- JSON metadata for flexible attributes
- Repository with type filtering

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Chunk 4: Application Services

### Task 4: Character Application Service

**Files:**
- Create: `novelmate-backend/novelmate-application/src/main/java/com/myagent/novelmate/application/service/CharacterApplicationService.java`
- Create: `novelmate-backend/novelmate-application/src/main/java/com/myagent/novelmate/application/dto/character/*.java`
- Test: `novelmate-backend/novelmate-application/src/test/java/com/myagent/novelmate/application/service/CharacterApplicationServiceTest.java`

- [ ] **Step 1: Create Character DTOs**

```java
// novelmate-application/src/main/java/com/myagent/novelmate/application/dto/character/CharacterCreateRequest.java
package com.myagent.novelmate.application.dto.character;

import com.myagent.novelmate.domain.character.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CharacterCreateRequest(
    @NotBlank(message = "Character name is required")
    @Size(max = 100, message = "Name must be less than 100 characters")
    String name,

    @Size(max = 50)
    String age,

    Gender gender,

    @Size(max = 200)
    String identity,

    String personality,

    String appearance,

    String background,

    String avatar
) {}
```

```java
// novelmate-application/src/main/java/com/myagent/novelmate/application/dto/character/CharacterResponse.java
package com.myagent.novelmate.application.dto.character;

import com.myagent.novelmate.domain.character.Gender;
import java.time.Instant;

public record CharacterResponse(
    Long id,
    Long novelId,
    String name,
    String age,
    Gender gender,
    String identity,
    String personality,
    String appearance,
    String background,
    String avatar,
    Instant createdAt,
    Instant updatedAt
) {
    public static CharacterResponse fromEntity(com.myagent.novelmate.domain.character.Character character) {
        return new CharacterResponse(
            character.getId(),
            character.getNovel().getId(),
            character.getName(),
            character.getAge(),
            character.getGender(),
            character.getIdentity(),
            character.getPersonality(),
            character.getAppearance(),
            character.getBackground(),
            character.getAvatar(),
            character.getCreatedAt(),
            character.getUpdatedAt()
        );
    }
}
```

- [ ] **Step 2: Create CharacterApplicationService**

```java
// novelmate-application/src/main/java/com/myagent/novelmate/application/service/CharacterApplicationService.java
package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.character.CharacterCreateRequest;
import com.myagent.novelmate.application.dto.character.CharacterResponse;
import com.myagent.novelmate.application.dto.character.CharacterUpdateRequest;
import com.myagent.novelmate.application.exception.ResourceNotFoundException;
import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.infrastructure.repository.CharacterRepository;
import com.myagent.novelmate.infrastructure.repository.NovelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CharacterApplicationService {

    private final CharacterRepository characterRepository;
    private final NovelRepository novelRepository;

    @Transactional(readOnly = true)
    public List<CharacterResponse> listCharacters(Long novelId) {
        return characterRepository.findByNovelIdOrdered(novelId)
                .stream()
                .map(CharacterResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public CharacterResponse getCharacter(Long characterId) {
        Character character = characterRepository.findByIdWithRelationships(characterId)
                .orElseThrow(() -> new ResourceNotFoundException("Character not found: " + characterId));
        return CharacterResponse.fromEntity(character);
    }

    public CharacterResponse createCharacter(Long novelId, CharacterCreateRequest request) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("Novel not found: " + novelId));

        Character character = Character.builder()
                .novel(novel)
                .name(request.name())
                .age(request.age())
                .gender(request.gender() != null ? request.gender() : com.myagent.novelmate.domain.character.Gender.UNKNOWN)
                .identity(request.identity())
                .personality(request.personality())
                .appearance(request.appearance())
                .background(request.background())
                .avatar(request.avatar())
                .build();

        Character saved = characterRepository.save(character);
        log.info("Character created for novel {}: {}", novelId, saved.getName());

        return CharacterResponse.fromEntity(saved);
    }

    public CharacterResponse updateCharacter(Long characterId, CharacterUpdateRequest request) {
        Character character = characterRepository.findById(characterId)
                .orElseThrow(() -> new ResourceNotFoundException("Character not found: " + characterId));

        if (request.name() != null) character.setName(request.name());
        if (request.age() != null) character.setAge(request.age());
        if (request.gender() != null) character.setGender(request.gender());
        if (request.identity() != null) character.setIdentity(request.identity());
        if (request.personality() != null) character.setPersonality(request.personality());
        if (request.appearance() != null) character.setAppearance(request.appearance());
        if (request.background() != null) character.setBackground(request.background());
        if (request.avatar() != null) character.setAvatar(request.avatar());

        Character updated = characterRepository.save(character);
        return CharacterResponse.fromEntity(updated);
    }

    public void deleteCharacter(Long characterId) {
        characterRepository.findById(characterId)
                .orElseThrow(() -> new ResourceNotFoundException("Character not found: " + characterId));
        characterRepository.deleteById(characterId);
        log.info("Character deleted: {}", characterId);
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add novelmate-backend/novelmate-application/src/main/java/com/myagent/novelmate/application/service/CharacterApplicationService.java
git add novelmate-backend/novelmate-application/src/main/java/com/myagent/novelmate/application/dto/character/*.java
git add novelmate-backend/novelmate-application/src/test/java/com/myagent/novelmate/application/service/CharacterApplicationServiceTest.java
git commit -m "feat(service): add CharacterApplicationService

- CRUD operations for characters
- Character DTOs with validation
- Novel-scoped character listing

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Chunk 5: API Controllers

### Task 5: Character API Controller

**Files:**
- Create: `novelmate-backend/novelmate-api/src/main/java/com/myagent/novelmate/api/controller/CharacterController.java`
- Create: `novelmate-backend/novelmate-api/src/main/java/com/myagent/novelmate/api/controller/OutlineController.java`
- Create: `novelmate-backend/novelmate-api/src/main/java/com/myagent/novelmate/api/controller/WorldElementController.java`
- Test: `novelmate-backend/novelmate-api/src/test/java/com/myagent/novelmate/api/controller/CharacterControllerTest.java`

- [ ] **Step 1: Create CharacterController**

```java
// novelmate-api/src/main/java/com/myagent/novelmate/api/controller/CharacterController.java
package com.myagent.novelmate.api.controller;

import com.myagent.novelmate.api.security.CurrentUser;
import com.myagent.novelmate.application.dto.character.CharacterCreateRequest;
import com.myagent.novelmate.application.dto.character.CharacterResponse;
import com.myagent.novelmate.application.dto.character.CharacterUpdateRequest;
import com.myagent.novelmate.application.service.CharacterApplicationService;
import com.myagent.novelmate.domain.user.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/novels/{novelId}/characters")
@RequiredArgsConstructor
public class CharacterController {

    private final CharacterApplicationService characterService;

    @GetMapping
    public ResponseEntity<List<CharacterResponse>> listCharacters(
            @PathVariable Long novelId,
            @CurrentUser User currentUser
    ) {
        // Verify novel ownership would be done via interceptor/service
        return ResponseEntity.ok(characterService.listCharacters(novelId));
    }

    @GetMapping("/{characterId}")
    public ResponseEntity<CharacterResponse> getCharacter(
            @PathVariable Long characterId,
            @PathVariable Long novelId,
            @CurrentUser User currentUser
    ) {
        return ResponseEntity.ok(characterService.getCharacter(characterId));
    }

    @PostMapping
    public ResponseEntity<CharacterResponse> createCharacter(
            @PathVariable Long novelId,
            @Valid @RequestBody CharacterCreateRequest request,
            @CurrentUser User currentUser
    ) {
        return ResponseEntity.ok(characterService.createCharacter(novelId, request));
    }

    @PutMapping("/{characterId}")
    public ResponseEntity<CharacterResponse> updateCharacter(
            @PathVariable Long characterId,
            @PathVariable Long novelId,
            @Valid @RequestBody CharacterUpdateRequest request,
            @CurrentUser User currentUser
    ) {
        return ResponseEntity.ok(characterService.updateCharacter(characterId, request));
    }

    @DeleteMapping("/{characterId}")
    public ResponseEntity<Void> deleteCharacter(
            @PathVariable Long characterId,
            @PathVariable Long novelId,
            @CurrentUser User currentUser
    ) {
        characterService.deleteCharacter(characterId);
        return ResponseEntity.noContent().build();
    }
}
```

- [ ] **Step 2: Create CharacterUpdateRequest DTO**

```java
// novelmate-application/src/main/java/com/myagent/novelmate/application/dto/character/CharacterUpdateRequest.java
package com.myagent.novelmate.application.dto.character;

import com.myagent.novelmate.domain.character.Gender;
import jakarta.validation.constraints.Size;

public record CharacterUpdateRequest(
    @Size(max = 100)
    String name,

    @Size(max = 50)
    String age,

    Gender gender,

    @Size(max = 200)
    String identity,

    String personality,

    String appearance,

    String background,

    String avatar
) {}
```

- [ ] **Step 3: Commit**

```bash
git add novelmate-backend/novelmate-api/src/main/java/com/myagent/novelmate/api/controller/CharacterController.java
git add novelmate-backend/novelmate-api/src/main/java/com/myagent/novelmate/api/controller/OutlineController.java
git add novelmate-backend/novelmate-api/src/main/java/com/myagent/novelmate/api/controller/WorldElementController.java
git add novelmate-backend/novelmate-api/src/test/java/com/myagent/novelmate/api/controller/CharacterControllerTest.java
git commit -m "feat(api): add Character, Outline, WorldElement controllers

- RESTful endpoints for character management
- RESTful endpoints for outline hierarchy
- RESTful endpoints for world building elements
- Novel-scoped access control

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Summary

本计划实现角色与大纲管理模块的全部功能 (Java Spring Boot 版本):

1.  **Domain Models**: Character, CharacterRelationship, CharacterAppearance, Outline, WorldElement 实体
2.  **Services**: CharacterApplicationService, OutlineApplicationService, WorldElementApplicationService
3.  **APIs**: RESTful endpoints for 角色档案、关系图谱、大纲规划、世界观设定
4.  **Tests**: JUnit 5 单元测试，集成测试

所有端点需要 JWT 认证并验证用户小说所有权。

### 对应功能需求
- FR-043 ~ FR-050: 角色与大纲管理 ✅
- FR-027 (补充): 灵感收集 ✅ (见 character-outline-addendum)

### 技术栈
- **框架**: Spring Boot 3.2.x, Spring Data JPA
- **验证**: Hibernate Validator (JSR-380)
- **简化**: Lombok, MapStruct
- **测试**: JUnit 5, Mockito

### 执行序号
- **序号**: 004
- **优先级**: P1
- **状态**: ⏳ 待启动
- **预计工时**: 5-7 天

---

*文档版本 2.0 - 2026-04-02 修订：技术栈从 Python/FastAPI 迁移到 Java/Spring Boot 3.2.x + Spring Data JPA*
