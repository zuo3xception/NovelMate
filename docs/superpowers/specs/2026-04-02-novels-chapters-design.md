---
title: NovelMate 小说与章节管理模块设计
date: 2026-04-02
version: 2.0
status: approved (Java version)
---

# 小说与章节管理模块设计文档

## 1. 模块概述

### 1.1 模块目标
实现小说项目管理和章节编辑的核心功能，包括 CRUD 操作、富文本编辑支持、自动保存、版本历史管理。

### 1.2 对应用户故事
| ID | 用户故事 | 优先级 |
|----|----------|--------|
| US-001 | 作为作者，我想要创建和管理多个小说项目，以便组织我的创作工作 | 高 |
| US-002 | 作为作者，我想要在富文本编辑器中写作章节，支持 Markdown 格式 | 高 |
| US-003 | 作为作者，我想要自动保存章节内容，以便防止内容丢失 | 高 |
| US-026 | 作为作者，我想要查看章节的版本历史，以便追溯修改记录 | 高 |
| US-027 | 作为作者，我想要回滚到之前的版本，以便恢复误删或修改的内容 | 高 |
| US-028 | 作为作者，我想要对比不同版本之间的差异，以便了解修改内容 | 中 |

### 1.3 对应功能需求
- **小说项目管理**: FR-016 ~ FR-019
- **章节编辑**: FR-020 ~ FR-026
- **版本管理**: FR-023 ~ FR-025

---

## 2. API 设计 (Java/Spring Boot)

### 2.1 小说管理 API

```java
@RestController
@RequestMapping("/api/v1/novels")
public class NovelController {
    
    POST   /api/v1/novels                     - 创建小说
    GET    /api/v1/novels                     - 获取小说列表
    GET    /api/v1/novels/{id}                - 获取小说详情
    PUT    /api/v1/novels/{id}                - 更新小说
    DELETE /api/v1/novels/{id}                - 删除小说
    GET    /api/v1/novels/{id}/stats          - 获取小说统计
}
```

### 2.2 章节管理 API

```java
@RestController
@RequestMapping("/api/v1/novels/{novelId}/chapters")
public class ChapterController {
    
    POST   /api/v1/novels/{novelId}/chapters           - 创建章节
    GET    /api/v1/novels/{novelId}/chapters           - 获取章节列表
    GET    /api/v1/chapters/{id}                       - 获取章节详情
    PUT    /api/v1/chapters/{id}                       - 更新章节
    DELETE /api/v1/chapters/{id}                       - 删除章节
    GET    /api/v1/chapters/{id}/versions              - 获取版本历史
    POST   /api/v1/chapters/{id}/versions/{vid}/rollback - 版本回滚
    GET    /api/v1/chapters/{id}/versions/{vid}/diff   - 版本对比
}
```

---

## 3. 数据模型设计 (Java/JPA)

### 3.1 Novel Entity

```java
@Entity
@Table(name = "novels")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Novel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 50)
    private String type;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "target_word_count")
    private Integer targetWordCount;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "word_count")
    private Integer wordCount;

    @Column(name = "chapter_count")
    private Integer chapterCount;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private NovelStatus status;

    @OneToMany(mappedBy = "novelId", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Chapter> chapters;
}
```

### 3.2 Chapter Entity

```java
@Entity
@Table(name = "chapters")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Chapter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long novelId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "word_count")
    private Integer wordCount;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "user_id")
    private Long userId;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ChapterStatus status;
}
```

### 3.3 ChapterVersion Entity

```java
@Entity
@Table(name = "chapter_versions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChapterVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long chapterId;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "word_count")
    private Integer wordCount;

    @Column(name = "version_number")
    private Integer versionNumber;

    @Column(name = "change_summary")
    private String changeSummary;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
```

---

## 4. Repository 设计

### 4.1 NovelRepository

```java
@Repository
public interface NovelRepository extends JpaRepository<Novel, Long> {
    
    List<Novel> findByUserIdOrderByUpdatedAtDesc(Long userId);
    
    List<Novel> findByUserIdAndTitleContainingOrderByUpdatedAtDesc(Long userId, String title);
    
    @Query("SELECT n FROM Novel n WHERE n.userId = :userId AND n.type = :type")
    List<Novel> findByUserIdAndType(@Param("userId") Long userId, @Param("type") String type);
    
    @Modifying
    @Transactional
    @Query("UPDATE Novel n SET n.wordCount = n.wordCount + :addedWords WHERE n.id = :novelId")
    void addWordCount(@Param("novelId") Long novelId, @Param("addedWords") Integer addedWords);
}
```

### 4.2 ChapterRepository

```java
@Repository
public interface ChapterRepository extends JpaRepository<Chapter, Long> {
    
    List<Chapter> findByNovelIdOrderBySortOrder(Long novelId);
    
    Optional<Chapter> findByIdAndNovelId(Long id, Long novelId);
    
    @Modifying
    @Transactional
    @Query("UPDATE Chapter c SET c.content = :content, c.wordCount = :wordCount WHERE c.id = :id")
    void updateContent(@Param("id") Long id, @Param("content") String content, @Param("wordCount") Integer wordCount);
    
    List<Chapter> findByNovelIdAndStatus(Long novelId, ChapterStatus status);
}
```

### 4.3 ChapterVersionRepository

```java
@Repository
public interface ChapterVersionRepository extends JpaRepository<ChapterVersion, Long> {
    
    List<ChapterVersion> findByChapterIdOrderByVersionNumberDesc(Long chapterId);
    
    Optional<ChapterVersion> findByIdAndChapterId(Long id, Long chapterId);
    
    void deleteByChapterId(Long chapterId);
    
    @Query("SELECT MAX(cv.versionNumber) FROM ChapterVersion cv WHERE cv.chapterId = :chapterId")
    Integer getMaxVersionNumber(@Param("chapterId") Long chapterId);
}
```

---

## 5. 服务层设计

### 5.1 NovelApplicationService

```java
@Service
@RequiredArgsConstructor
public class NovelApplicationService {

    private final NovelRepository novelRepository;
    private final ChapterRepository chapterRepository;
    private final ModelMapper modelMapper;

    /**
     * 创建小说
     */
    @Transactional
    public NovelResponse createNovel(NovelCreateRequest request, Long userId) {
        Novel novel = Novel.builder()
                .title(request.getTitle())
                .type(request.getType())
                .description(request.getDescription())
                .targetWordCount(request.getTargetWordCount())
                .userId(userId)
                .wordCount(0)
                .chapterCount(0)
                .status(NovelStatus.DRAFT)
                .build();
        
        novelRepository.save(novel);
        return modelMapper.map(novel, NovelResponse.class);
    }

    /**
     * 获取小说列表
     */
    public Page<NovelResponse> getNovels(Long userId, NovelFilter filter, Pageable pageable) {
        // 实现过滤逻辑
        return novelRepository.findByUserIdOrderByUpdatedAtDesc(userId)
                .stream()
                .map(novel -> modelMapper.map(novel, NovelResponse.class))
                .collect(Collectors.toUnmodifiableList());
    }

    /**
     * 获取小说详情
     */
    public NovelResponse getNovelById(Long novelId, Long userId) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("Novel not found"));
        
        if (!novel.getUserId().equals(userId)) {
            throw new AccessDeniedException("Access denied");
        }
        
        return modelMapper.map(novel, NovelResponse.class);
    }

    /**
     * 更新小说
     */
    @Transactional
    public NovelResponse updateNovel(Long novelId, NovelUpdateRequest request, Long userId) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("Novel not found"));
        
        if (!novel.getUserId().equals(userId)) {
            throw new AccessDeniedException("Access denied");
        }
        
        if (request.getTitle() != null) {
            novel.setTitle(request.getTitle());
        }
        if (request.getType() != null) {
            novel.setType(request.getType());
        }
        if (request.getDescription() != null) {
            novel.setDescription(request.getDescription());
        }
        if (request.getTargetWordCount() != null) {
            novel.setTargetWordCount(request.getTargetWordCount());
        }
        if (request.getStatus() != null) {
            novel.setStatus(request.getStatus());
        }
        
        novelRepository.save(novel);
        return modelMapper.map(novel, NovelResponse.class);
    }

    /**
     * 删除小说
     */
    @Transactional
    public void deleteNovel(Long novelId, Long userId) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("Novel not found"));
        
        if (!novel.getUserId().equals(userId)) {
            throw new AccessDeniedException("Access denied");
        }
        
        novelRepository.delete(novel);
    }

    /**
     * 获取小说统计
     */
    public NovelStatistics getNovelStatistics(Long novelId, Long userId) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("Novel not found"));
        
        List<Chapter> chapters = chapterRepository.findByNovelId(novelId);
        
        return NovelStatistics.builder()
                .totalWords(novel.getWordCount())
                .totalChapters(chapters.size())
                .lastUpdatedAt(novel.getUpdatedAt())
                .build();
    }
}
```

### 5.2 ChapterApplicationService

```java
@Service
@RequiredArgsConstructor
public class ChapterApplicationService {

    private final ChapterRepository chapterRepository;
    private final NovelRepository novelRepository;
    private final ChapterVersionRepository versionRepository;

    /**
     * 创建章节
     */
    @Transactional
    public ChapterResponse createChapter(Long novelId, ChapterCreateRequest request, Long userId) {
        // 验证小说存在
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("Novel not found"));
        
        // 获取最大排序号
        Integer maxSortOrder = chapterRepository.findByNovelId(novelId)
                .stream()
                .mapToInt(Chapter::getSortOrder)
                .max()
                .orElse(0);
        
        Chapter chapter = Chapter.builder()
                .novelId(novelId)
                .title(request.getTitle())
                .content(request.getContent())
                .wordCount(request.getContent() != null ? request.getContent().length() : 0)
                .sortOrder(maxSortOrder + 1)
                .userId(userId)
                .status(ChapterStatus.DRAFT)
                .build();
        
        chapterRepository.save(chapter);
        
        // 更新小说字数统计
        novel.setWordCount(novel.getWordCount() + chapter.getWordCount());
        novel.setChapterCount(novel.getChapterCount() + 1);
        novelRepository.save(novel);
        
        return toResponse(chapter);
    }

    /**
     * 更新章节（自动创建版本）
     */
    @Transactional
    public ChapterResponse updateChapter(Long chapterId, ChapterUpdateRequest request, Long userId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("Chapter not found"));
        
        // 创建版本快照
        Integer maxVersion = versionRepository.getMaxVersionNumber(chapterId);
        ChapterVersion version = ChapterVersion.builder()
                .chapterId(chapterId)
                .content(chapter.getContent())
                .wordCount(chapter.getWordCount())
                .versionNumber(maxVersion != null ? maxVersion + 1 : 1)
                .changeSummary(request.getChangeSummary())
                .build();
        versionRepository.save(version);
        
        // 更新章节内容
        if (request.getTitle() != null) {
            chapter.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            int oldWordCount = chapter.getWordCount();
            chapter.setContent(request.getContent());
            chapter.setWordCount(request.getContent().length());
            
            // 更新小说字数统计
            Novel novel = novelRepository.findById(chapter.getNovelId())
                    .orElseThrow(() -> new ResourceNotFoundException("Novel not found"));
            novel.setWordCount(novel.getWordCount() - oldWordCount + chapter.getWordCount());
            novelRepository.save(novel);
        }
        
        chapterRepository.save(chapter);
        return toResponse(chapter);
    }

    /**
     * 获取版本历史
     */
    public List<ChapterVersionResponse> getChapterVersions(Long chapterId, Long userId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("Chapter not found"));
        
        List<ChapterVersion> versions = versionRepository.findByChapterIdOrderByVersionNumberDesc(chapterId);
        return versions.stream()
                .map(this::toVersionResponse)
                .toList();
    }

    /**
     * 版本回滚
     */
    @Transactional
    public ChapterResponse rollbackToVersion(Long chapterId, Long versionId, Long userId) {
        ChapterVersion version = versionRepository.findByIdAndChapterId(versionId, chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("Version not found"));
        
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("Chapter not found"));
        
        // 创建当前版本快照
        Integer maxVersion = versionRepository.getMaxVersionNumber(chapterId);
        ChapterVersion currentSnapshot = ChapterVersion.builder()
                .chapterId(chapterId)
                .content(chapter.getContent())
                .wordCount(chapter.getWordCount())
                .versionNumber(maxVersion != null ? maxVersion + 1 : 1)
                .changeSummary("回滚前快照")
                .build();
        versionRepository.save(currentSnapshot);
        
        // 回滚内容
        int oldWordCount = chapter.getWordCount();
        chapter.setContent(version.getContent());
        chapter.setWordCount(version.getWordCount());
        chapterRepository.save(chapter);
        
        // 更新小说字数统计
        Novel novel = novelRepository.findById(chapter.getNovelId())
                .orElseThrow(() -> new ResourceNotFoundException("Novel not found"));
        novel.setWordCount(novel.getWordCount() - oldWordCount + chapter.getWordCount());
        novelRepository.save(novel);
        
        return toResponse(chapter);
    }
}
```

---

## 6. DTO 设计

### 6.1 Novel DTOs

```java
@Data
public class NovelCreateRequest {
    
    @NotBlank(message = "小说标题不能为空")
    @Size(max = 200, message = "标题长度不能超过 200")
    private String title;
    
    private String type;
    
    private String description;
    
    private Integer targetWordCount;
}

@Data
public class NovelUpdateRequest {
    
    private String title;
    
    private String type;
    
    private String description;
    
    private Integer targetWordCount;
    
    private NovelStatus status;
}

@Data
public class NovelResponse {
    
    private Long id;
    
    private String title;
    
    private String type;
    
    private String description;
    
    private Integer targetWordCount;
    
    private Integer wordCount;
    
    private Integer chapterCount;
    
    private NovelStatus status;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}

@Data
public class NovelStatistics {
    
    private Integer totalWords;
    
    private Integer totalChapters;
    
    private LocalDateTime lastUpdatedAt;
}
```

### 6.2 Chapter DTOs

```java
@Data
public class ChapterCreateRequest {
    
    @NotBlank(message = "章节标题不能为空")
    @Size(max = 200, message = "标题长度不能超过 200")
    private String title;
    
    private String content;
    
    private String changeSummary;
}

@Data
public class ChapterUpdateRequest {
    
    private String title;
    
    private String content;
    
    private String changeSummary;
}

@Data
public class ChapterResponse {
    
    private Long id;
    
    private Long novelId;
    
    private String title;
    
    private String content;
    
    private Integer wordCount;
    
    private Integer sortOrder;
    
    private ChapterStatus status;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}

@Data
public class ChapterVersionResponse {
    
    private Long id;
    
    private Long chapterId;
    
    private String content;
    
    private Integer wordCount;
    
    private Integer versionNumber;
    
    private String changeSummary;
    
    private LocalDateTime createdAt;
}
```

---

## 7. 自动保存机制

### 7.1 定时任务配置

```java
@Configuration
@EnableScheduling
public class SchedulerConfig {
    
    @Bean
    public TaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(10);
        scheduler.setThreadNamePrefix("auto-save-");
        return scheduler;
    }
}
```

### 7.2 自动保存服务

```java
@Service
@RequiredArgsConstructor
public class AutoSaveService {

    private final ChapterRepository chapterRepository;
    private final ChapterVersionRepository versionRepository;
    
    // 默认保存间隔 30 秒
    @Scheduled(fixedRate = 30000)
    public void autoSaveAllDraftChapters() {
        // 实现自动保存逻辑
    }
}
```

---

## 8. 版本对比工具

```java
@Component
public class DiffUtil {

    /**
     * 对比两个版本的差异
     */
    public DiffResult compareVersions(String oldContent, String newContent) {
        // 使用 diff-match-patch 或类似库
        DiffMatchPatch dmp = new DiffMatchPatch();
        List<Diff> diffs = dmp.diffMain(oldContent, newContent);
        
        int added = 0;
        int removed = 0;
        
        for (Diff diff : diffs) {
            if (diff.operation == Operation.INSERT) {
                added += diff.text.length();
            } else if (diff.operation == Operation.DELETE) {
                removed += diff.text.length();
            }
        }
        
        return DiffResult.builder()
                .added(added)
                .removed(removed)
                .diffs(diffs)
                .build();
    }
}
```

---

## 9. 异常处理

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
}
```

---

*文档版本 2.0 - 2026-04-02 修订：技术栈从 Python/FastAPI 迁移到 Java/Spring Boot 3.2.x*
