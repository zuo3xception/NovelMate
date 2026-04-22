---
title: 角色与大纲管理模块设计
date: 2026-04-02
version: 2.0
status: approved (Java version)
---

# 角色与大纲管理模块设计文档

## 1. 模块概述

### 1.1 模块目标
实现角色档案管理、角色关系图谱、大纲规划编辑、世界观设定管理的核心功能。

### 1.2 对应用户故事
| ID | 用户故事 | 优先级 |
|----|----------|--------|
| US-012 | 作为作者，我想要创建和管理角色档案，以便维护角色设定的一致性 | 高 |
| US-013 | 作为作者，我想要查看角色关系图谱，以便理解角色之间的关联 | 中 |
| US-014 | 作为作者，我想要 AI 自动从章节中提取角色信息，以便快速建立角色档案 | 中 |
| US-015 | 作为作者，我想要为角色上传头像，以便直观识别角色 | 低 |
| US-016 | 作为作者，我想要查看角色的出场章节记录，以便追踪角色在故事中的活动 | 中 |
| US-017 | 作为作者，我想要规划多级大纲，支持拖拽排序，以便组织情节结构 | 高 |
| US-018 | 作为作者，我想要 AI 辅助生成大纲建议，以便快速构建故事框架 | 中 |
| US-019 | 作为作者，我想要 AI 优化现有大纲，以便改进情节结构 | 中 |
| US-020 | 作为作者，我想要管理世界观设定，以便维护故事背景的一致性 | 中 |

### 1.3 对应功能需求
- **角色管理**: FR-043 ~ FR-050
- **大纲规划**: FR-051 ~ FR-057
- **世界观设定**: FR-058 ~ FR-060

---

## 2. API 设计 (Java/Spring Boot)

### 2.1 角色管理 API

```java
@RestController
@RequestMapping("/api/v1/novels/{novelId}/characters")
public class CharacterController {
    
    POST   /api/v1/novels/{novelId}/characters        - 创建角色
    GET    /api/v1/novels/{novelId}/characters        - 获取角色列表
    GET    /api/v1/characters/{id}                    - 获取角色详情
    PUT    /api/v1/characters/{id}                    - 更新角色
    DELETE /api/v1/characters/{id}                    - 删除角色
    POST   /api/v1/characters/{id}/avatar             - 上传角色头像
    GET    /api/v1/characters/{id}/appearances        - 获取出场章节
    POST   /api/v1/characters/{id}/relationships      - 添加角色关系
    DELETE /api/v1/characters/{id}/relationships/{rid} - 删除角色关系
    GET    /api/v1/novels/{novelId}/characters/graph  - 获取角色关系图谱
    POST   /api/v1/characters/extract                 - AI 提取角色信息
}
```

### 2.2 大纲规划 API

```java
@RestController
@RequestMapping("/api/v1/novels/{novelId}/outlines")
public class OutlineController {
    
    POST   /api/v1/novels/{novelId}/outlines          - 创建大纲节点
    GET    /api/v1/novels/{novelId}/outlines          - 获取大纲树
    GET    /api/v1/outlines/{id}                      - 获取大纲详情
    PUT    /api/v1/outlines/{id}                      - 更新大纲
    DELETE /api/v1/outlines/{id}                      - 删除大纲
    POST   /api/v1/outlines/{id}/reorder              - 调整大纲顺序
    POST   /api/v1/outlines/generate                  - AI 生成大纲建议
    POST   /api/v1/outlines/optimize                  - AI 优化大纲
}
```

### 2.3 世界观设定 API

```java
@RestController
@RequestMapping("/api/v1/novels/{novelId}/world-settings")
public class WorldSettingController {
    
    POST   /api/v1/novels/{novelId}/world-settings    - 创建世界观元素
    GET    /api/v1/novels/{novelId}/world-settings    - 获取世界观列表
    GET    /api/v1/world-settings/{id}                - 获取世界观详情
    PUT    /api/v1/world-settings/{id}                - 更新世界观
    DELETE /api/v1/world-settings/{id}                - 删除世界观
    GET    /api/v1/novels/{novelId}/world-settings/graph - 获取世界观关系图谱
}
```

---

## 3. 数据模型设计 (Java/JPA)

### 3.1 Character Entity

```java
@Entity
@Table(name = "characters")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Character {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long novelId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 50)
    private String age;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Gender gender;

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

    @Column(name = "user_id")
    private Long userId;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "characterId", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CharacterRelationship> relationships;

    @OneToMany(mappedBy = "characterId", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CharacterAppearance> appearances;
}

public enum Gender {
    MALE("male"),
    FEMALE("female"),
    OTHER("other"),
    UNKNOWN("unknown");

    private final String value;

    Gender(String value) {
        this.value = value;
    }
}
```

### 3.2 CharacterRelationship Entity

```java
@Entity
@Table(name = "character_relationships")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CharacterRelationship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long characterId;

    @Column(nullable = false)
    private Long relatedCharacterId;

    @Column(nullable = false, length = 50)
    private String relationshipType;

    @Column(length = 200)
    private String description;

    @Column(name = "user_id")
    private Long userId;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
```

### 3.3 OutlineNode Entity

```java
@Entity
@Table(name = "outline_nodes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OutlineNode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long novelId;

    @Column(name = "parent_id")
    private Long parentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OutlineNodeType nodeType;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String keyPlot;

    @Column(name = "expected_word_count")
    private Integer expectedWordCount;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "is_completed")
    private Boolean completed;

    @Column(name = "chapter_id")
    private Long chapterId;

    @Column(name = "user_id")
    private Long userId;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "parentId", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OutlineNode> children;
}

public enum OutlineNodeType {
    volume("volume"),    // 卷
    chapter("chapter"),  // 章
    section("section");  // 节

    private final String value;

    OutlineNodeType(String value) {
        this.value = value;
    }
}
```

### 3.4 WorldSetting Entity

```java
@Entity
@Table(name = "world_settings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorldSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long novelId;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private SettingCategory category;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String rules;

    @Column(name = "user_id")
    private Long userId;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "settingId", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SettingRelationship> relationships;
}

public enum SettingCategory {
    LOCATION("location"),      // 地点
    FACTION("faction"),        // 势力
    RULE("rule"),              // 规则
    ITEM("item"),              // 物品
    CULTURE("culture"),        // 文化
    HISTORY("history");        // 历史
}
```

---

## 4. Repository 设计

### 4.1 CharacterRepository

```java
@Repository
public interface CharacterRepository extends JpaRepository<Character, Long> {

    List<Character> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    Optional<Character> findByIdAndNovelId(Long id, Long novelId);

    @Query("SELECT c FROM Character c WHERE c.novelId = :novelId AND c.name LIKE %:name%")
    List<Character> searchByNovelIdAndName(@Param("novelId") Long novelId, @Param("name") String name);

    @Modifying
    @Transactional
    @Query("DELETE FROM Character c WHERE c.id = :id AND c.novelId = :novelId")
    void deleteByIdAndNovelId(@Param("id") Long id, @Param("novelId") Long novelId);
}
```

### 4.2 CharacterRelationshipRepository

```java
@Repository
public interface CharacterRelationshipRepository extends JpaRepository<CharacterRelationship, Long> {

    List<CharacterRelationship> findByCharacterId(Long characterId);

    @Modifying
    @Transactional
    @Query("DELETE FROM CharacterRelationship cr WHERE cr.characterId = :characterId AND cr.relatedCharacterId = :relatedCharacterId")
    void deleteByCharacterIdAndRelatedCharacterId(@Param("characterId") Long characterId, @Param("relatedCharacterId") Long relatedCharacterId);
}
```

### 4.3 OutlineNodeRepository

```java
@Repository
public interface OutlineNodeRepository extends JpaRepository<OutlineNode, Long> {

    @Query("SELECT o FROM OutlineNode o WHERE o.novelId = :novelId AND o.parentId IS NULL ORDER BY o.sortOrder")
    List<OutlineNode> findRootNodesByNovelId(@Param("novelId") Long novelId);

    @Query("SELECT o FROM OutlineNode o WHERE o.novelId = :novelId AND o.parentId = :parentId ORDER BY o.sortOrder")
    List<OutlineNode> findChildrenByParentId(@Param("novelId") Long novelId, @Param("parentId") Long parentId);

    Optional<OutlineNode> findByIdAndNovelId(Long id, Long novelId);

    @Modifying
    @Transactional
    @Query("UPDATE OutlineNode o SET o.sortOrder = :sortOrder WHERE o.id = :id")
    void updateSortOrder(@Param("id") Long id, @Param("sortOrder") Integer sortOrder);

    @Query("SELECT MAX(o.sortOrder) FROM OutlineNode o WHERE o.novelId = :novelId AND o.parentId = :parentId")
    Integer findMaxSortOrderByNovelIdAndParentId(@Param("novelId") Long novelId, @Param("parentId") Long parentId);
}
```

### 4.4 WorldSettingRepository

```java
@Repository
public interface WorldSettingRepository extends JpaRepository<WorldSetting, Long> {

    List<WorldSetting> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    List<WorldSetting> findByNovelIdAndCategory(Long novelId, SettingCategory category);

    Optional<WorldSetting> findByIdAndNovelId(Long id, Long novelId);

    @Modifying
    @Transactional
    @Query("DELETE FROM WorldSetting w WHERE w.id = :id AND w.novelId = :novelId")
    void deleteByIdAndNovelId(@Param("id") Long id, @Param("novelId") Long novelId);
}
```

---

## 5. 服务层设计

### 5.1 CharacterApplicationService

```java
@Service
@RequiredArgsConstructor
public class CharacterApplicationService {

    private final CharacterRepository characterRepository;
    private final CharacterRelationshipRepository relationshipRepository;
    private final NovelRepository novelRepository;
    private final ModelMapper modelMapper;

    /**
     * 创建角色
     */
    @Transactional
    public CharacterResponse createCharacter(Long novelId, CharacterCreateRequest request, Long userId) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("Novel not found"));

        Character character = Character.builder()
                .novelId(novelId)
                .name(request.getName())
                .age(request.getAge())
                .gender(request.getGender())
                .identity(request.getIdentity())
                .personality(request.getPersonality())
                .appearance(request.getAppearance())
                .background(request.getBackground())
                .userId(userId)
                .build();

        characterRepository.save(character);
        return toResponse(character);
    }

    /**
     * 获取角色列表
     */
    public List<CharacterResponse> getCharacters(Long novelId) {
        return characterRepository.findByNovelIdOrderByCreatedAtDesc(novelId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * 获取角色详情
     */
    public CharacterDetailResponse getCharacter(Long characterId, Long novelId) {
        Character character = characterRepository.findByIdAndNovelId(characterId, novelId)
                .orElseThrow(() -> new ResourceNotFoundException("Character not found"));

        List<CharacterRelationship> relationships = relationshipRepository.findByCharacterId(characterId);

        return CharacterDetailResponse.builder()
                .id(character.getId())
                .name(character.getName())
                .age(character.getAge())
                .gender(character.getGender())
                .identity(character.getIdentity())
                .personality(character.getPersonality())
                .appearance(character.getAppearance())
                .background(character.getBackground())
                .avatar(character.getAvatar())
                .relationships(relationships.stream()
                        .map(r -> modelMapper.map(r, RelationshipResponse.class))
                        .toList())
                .build();
    }

    /**
     * 更新角色
     */
    @Transactional
    public CharacterResponse updateCharacter(Long characterId, Long novelId, CharacterUpdateRequest request, Long userId) {
        Character character = characterRepository.findByIdAndNovelId(characterId, novelId)
                .orElseThrow(() -> new ResourceNotFoundException("Character not found"));

        if (request.getName() != null) {
            character.setName(request.getName());
        }
        if (request.getAge() != null) {
            character.setAge(request.getAge());
        }
        if (request.getGender() != null) {
            character.setGender(request.getGender());
        }
        if (request.getIdentity() != null) {
            character.setIdentity(request.getIdentity());
        }
        if (request.getPersonality() != null) {
            character.setPersonality(request.getPersonality());
        }
        if (request.getAppearance() != null) {
            character.setAppearance(request.getAppearance());
        }
        if (request.getBackground() != null) {
            character.setBackground(request.getBackground());
        }
        if (request.getAvatar() != null) {
            character.setAvatar(request.getAvatar());
        }

        characterRepository.save(character);
        return toResponse(character);
    }

    /**
     * 删除角色
     */
    @Transactional
    public void deleteCharacter(Long characterId, Long novelId) {
        characterRepository.deleteByIdAndNovelId(characterId, novelId);
    }

    /**
     * 添加角色关系
     */
    @Transactional
    public RelationshipResponse addRelationship(Long characterId, Long novelId, RelationshipRequest request, Long userId) {
        Character character = characterRepository.findByIdAndNovelId(characterId, novelId)
                .orElseThrow(() -> new ResourceNotFoundException("Character not found"));

        CharacterRelationship relationship = CharacterRelationship.builder()
                .characterId(characterId)
                .relatedCharacterId(request.getRelatedCharacterId())
                .relationshipType(request.getRelationshipType())
                .description(request.getDescription())
                .userId(userId)
                .build();

        relationshipRepository.save(relationship);
        return modelMapper.map(relationship, RelationshipResponse.class);
    }

    /**
     * 获取角色关系图谱
     */
    public CharacterGraphResponse getCharacterGraph(Long novelId) {
        List<Character> characters = characterRepository.findByNovelIdOrderByCreatedAtDesc(novelId);
        List<CharacterRelationship> relationships = characters.stream()
                .flatMap(c -> relationshipRepository.findByCharacterId(c.getId()).stream())
                .toList();

        return CharacterGraphResponse.builder()
                .nodes(characters.stream()
                        .map(c -> CharacterNode.builder()
                                .id(c.getId())
                                .name(c.getName())
                                .identity(c.getIdentity())
                                .build())
                        .toList())
                .links(relationships.stream()
                        .map(r -> RelationshipLink.builder()
                                .source(r.getCharacterId())
                                .target(r.getRelatedCharacterId())
                                .type(r.getRelationshipType())
                                .description(r.getDescription())
                                .build())
                        .toList())
                .build();
    }

    private CharacterResponse toResponse(Character character) {
        return CharacterResponse.builder()
                .id(character.getId())
                .novelId(character.getNovelId())
                .name(character.getName())
                .age(character.getAge())
                .gender(character.getGender())
                .identity(character.getIdentity())
                .avatar(character.getAvatar())
                .createdAt(character.getCreatedAt())
                .build();
    }
}
```

### 5.2 OutlineApplicationService

```java
@Service
@RequiredArgsConstructor
public class OutlineApplicationService {

    private final OutlineNodeRepository outlineRepository;
    private final NovelRepository novelRepository;

    /**
     * 创建大纲节点
     */
    @Transactional
    public OutlineNodeResponse createOutlineNode(Long novelId, OutlineNodeCreateRequest request, Long userId) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("Novel not found"));

        Integer sortOrder = outlineRepository.findMaxSortOrderByNovelIdAndParentId(novelId, request.getParentId());

        OutlineNode node = OutlineNode.builder()
                .novelId(novelId)
                .parentId(request.getParentId())
                .nodeType(request.getNodeType())
                .title(request.getTitle())
                .summary(request.getSummary())
                .keyPlot(request.getKeyPlot())
                .expectedWordCount(request.getExpectedWordCount())
                .sortOrder(sortOrder != null ? sortOrder + 1 : 0)
                .completed(false)
                .userId(userId)
                .build();

        outlineRepository.save(node);
        return toResponse(node);
    }

    /**
     * 获取大纲树
     */
    public List<OutlineNodeResponse> getOutlineTree(Long novelId) {
        List<OutlineNode> rootNodes = outlineRepository.findRootNodesByNovelId(novelId);
        return rootNodes.stream()
                .map(this::toResponseWithChildren)
                .toList();
    }

    /**
     * 调整大纲顺序
     */
    @Transactional
    public void reorderOutline(Long outlineId, Long novelId, Integer newSortOrder) {
        OutlineNode node = outlineRepository.findByIdAndNovelId(outlineId, novelId)
                .orElseThrow(() -> new ResourceNotFoundException("Outline node not found"));

        outlineRepository.updateSortOrder(outlineId, newSortOrder);
    }

    private OutlineNodeResponse toResponse(OutlineNode node) {
        return OutlineNodeResponse.builder()
                .id(node.getId())
                .novelId(node.getNovelId())
                .parentId(node.getParentId())
                .nodeType(node.getNodeType())
                .title(node.getTitle())
                .summary(node.getSummary())
                .keyPlot(node.getKeyPlot())
                .expectedWordCount(node.getExpectedWordCount())
                .sortOrder(node.getSortOrder())
                .completed(node.getCompleted())
                .chapterId(node.getChapterId())
                .createdAt(node.getCreatedAt())
                .updatedAt(node.getUpdatedAt())
                .build();
    }

    private OutlineNodeResponse toResponseWithChildren(OutlineNode node) {
        OutlineNodeResponse response = toResponse(node);
        List<OutlineNode> children = outlineRepository.findChildrenByParentId(node.getNovelId(), node.getId());
        response.setChildren(children.stream()
                .map(this::toResponseWithChildren)
                .toList());
        return response;
    }
}
```

---

## 6. DTO 设计

### 6.1 Character DTOs

```java
@Data
public class CharacterCreateRequest {

    @NotBlank(message = "角色名称不能为空")
    @Size(max = 100, message = "角色名称长度不能超过 100")
    private String name;

    private String age;

    private Gender gender;

    private String identity;

    private String personality;

    private String appearance;

    private String background;
}

@Data
public class CharacterUpdateRequest {

    private String name;

    private String age;

    private Gender gender;

    private String identity;

    private String personality;

    private String appearance;

    private String background;

    private String avatar;
}

@Data
@Builder
public class CharacterResponse {
    private Long id;
    private Long novelId;
    private String name;
    private String age;
    private Gender gender;
    private String identity;
    private String avatar;
    private LocalDateTime createdAt;
}

@Data
@Builder
public class CharacterDetailResponse {
    private Long id;
    private String name;
    private String age;
    private Gender gender;
    private String identity;
    private String personality;
    private String appearance;
    private String background;
    private String avatar;
    private List<RelationshipResponse> relationships;
}

@Data
public class RelationshipRequest {
    private Long relatedCharacterId;

    @NotBlank(message = "关系类型不能为空")
    private String relationshipType;

    private String description;
}

@Data
@Builder
public class RelationshipResponse {
    private Long id;
    private Long relatedCharacterId;
    private String relationshipType;
    private String description;
}

@Data
@Builder
public class CharacterGraphResponse {
    private List<CharacterNode> nodes;
    private List<RelationshipLink> links;
}

@Data
@Builder
public class CharacterNode {
    private Long id;
    private String name;
    private String identity;
}

@Data
@Builder
public class RelationshipLink {
    private Long source;
    private Long target;
    private String type;
    private String description;
}
```

### 6.2 Outline DTOs

```java
@Data
public class OutlineNodeCreateRequest {

    @NotNull(message = "节点类型不能为空")
    private OutlineNodeType nodeType;

    private Long parentId;

    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过 200")
    private String title;

    private String summary;

    private String keyPlot;

    private Integer expectedWordCount;
}

@Data
public class OutlineNodeUpdateRequest {

    private String title;

    private String summary;

    private String keyPlot;

    private Integer expectedWordCount;

    private Boolean completed;

    private Long chapterId;
}

@Data
@Builder
public class OutlineNodeResponse {
    private Long id;
    private Long novelId;
    private Long parentId;
    private OutlineNodeType nodeType;
    private String title;
    private String summary;
    private String keyPlot;
    private Integer expectedWordCount;
    private Integer sortOrder;
    private Boolean completed;
    private Long chapterId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<OutlineNodeResponse> children;
}
```

### 6.3 WorldSetting DTOs

```java
@Data
public class WorldSettingCreateRequest {

    @NotBlank(message = "名称不能为空")
    @Size(max = 100, message = "名称长度不能超过 100")
    private String name;

    @NotNull(message = "类别不能为空")
    private SettingCategory category;

    private String description;

    private String rules;
}

@Data
public class WorldSettingUpdateRequest {

    private String name;

    private SettingCategory category;

    private String description;

    private String rules;
}

@Data
@Builder
public class WorldSettingResponse {
    private Long id;
    private Long novelId;
    private String name;
    private SettingCategory category;
    private String description;
    private String rules;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

---

## 7. 异常处理

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("NOT_FOUND", ex.getMessage()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(new ErrorResponse("ACCESS_DENIED", ex.getMessage()));
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidation(ValidationException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("VALIDATION_ERROR", ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("VALIDATION_ERROR", errors.toString()));
    }
}
```

---

*文档版本 2.0 - 2026-04-02 修订：技术栈从 Python/FastAPI 迁移到 Java/Spring Boot 3.2.x*
