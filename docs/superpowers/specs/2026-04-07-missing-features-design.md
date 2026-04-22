# NovelMate 缺失功能设计文档

---
title: NovelMate 缺失功能设计
date: 2026-04-07
version: 1.0
status: design
---

## 1. 概述

### 1.1 背景

基于需求文档审查，NovelMate 项目已有 172 项功能（88%）已实现，仍有 23 项功能未实现。排除用户验证体系（5项）后，本文档设计剩余 **18 项功能**的实现方案。

### 1.2 设计范围

| 优先级 | 数量 | 说明 |
|--------|------|------|
| P0 | 2 | 情节工具 AI 检测功能 |
| P1 | 14 | 各模块增强功能 |
| P2 | 6 | 扩展功能 |
| **总计** | **22** | 灵感功能拆分为4项 |

### 1.3 设计原则

1. **统一 AI 服务**：创建 `AIAnalysisService` 集中处理分析类 AI 功能
2. **复用现有架构**：遵循现有 Spring Boot 分层架构
3. **最小改动原则**：优先扩展现有服务，避免大规模重构

---

## 2. 整体架构

### 2.1 新增服务结构

```
novelmate-application/src/main/java/com/myagent/novelmate/application/service/
│
├── AIAnalysisService.java          # 新增：分析类AI功能统一入口
├── AIGenerationService.java        # 现有：增加增强强度调节、参考作品匹配
├── CharacterService.java           # 现有：增加角色出场记录功能
├── OutlineService.java             # 现有：增加AI相关调用
├── ImportService.java              # 现有：增加EPUB/DOCX导入
├── BackupService.java              # 新增：备份加密功能
├── CharacterArcService.java        # 新增：角色弧光分析
├── VisualizationService.java       # 新增：图谱可视化
└── AvatarService.java              # 新增：角色头像上传
```

### 2.2 新增数据模型

```
novelmate-domain/src/main/java/com/myagent/novelmate/domain/
│
├── character/
│   └── CharacterAppearance.java    # 角色出场记录
│
├── analysis/
│   ├── AIAnalysisResult.java       # AI分析结果
│   ├── ChapterInstantAnalysis.java # 章节即时分析
│   └── CharacterArcAnalysis.java   # 角色弧光分析
│
├── backup/
│   └── BackupRecord.java           # 备份记录
│
├── inspiration/
│   └── InspirationLink.java        # 灵感关联
│
└── system/
    └── ArtifactRecipe.java         # 法宝炼制配方
```

### 2.3 API 端点总览

| 模块 | 端点 | 说明 |
|------|------|------|
| 情节工具 | `POST /plot/ai/detect-foreshadowing` | AI检测未揭示伏笔 |
| 情节工具 | `POST /info-boundary/ai/validate-behavior` | AI信息边界校验 |
| 情节工具 | `POST /plot/ai/detect-conflict` | AI检测潜在冲突 |
| 情节工具 | `POST /foreshadowings/{id}/ai/reveal-suggestion` | AI揭示建议 |
| 情节工具 | `POST /interests/ai/analyze-behavior` | AI利益分析 |
| 角色管理 | `POST /characters/ai/extract` | AI提取角色 |
| 角色管理 | `GET/POST /characters/{id}/appearances` | 角色出场记录 |
| 大纲规划 | `POST /outline/ai/suggest` | AI大纲建议 |
| 大纲规划 | `POST /outline/ai/optimize` | AI优化大纲 |
| 体系设定 | `POST /systems/ai/battle-scene` | AI战斗场景 |
| 体系设定 | `POST /systems/ai/breakthrough-scene` | AI突破场景 |
| AI生成 | `POST /ai/enhance-with-level` | 增强强度调节 |
| AI生成 | `POST /ai/match-reference` | 自动匹配参考 |
| 章节分析 | `POST /chapters/{id}/instant-analysis` | 章节即时分析 |
| 内容分析 | `POST /import/epub` | EPUB导入 |
| 内容分析 | `POST /import/docx` | DOCX导入 |
| 内容分析 | `POST /analysis/character-arc` | 角色弧光分析 |
| 世界观 | `GET /world/relation-graph` | 世界观关系图谱 |
| 灵感 | `POST /inspirations/quick` | 快速记录灵感 |
| 灵感 | `POST /inspirations/{id}/link` | 关联灵感 |
| 灵感 | `POST /inspirations/{id}/recommend` | AI关联推荐 |
| 体系设定 | `POST /artifacts/{id}/recipe` | 法宝炼制配方 |
| 个人中心 | `POST /user/backup/encrypted` | 加密备份 |
| 个人中心 | `GET /user/calendar-heatmap` | 日历热力图 |
| 角色管理 | `POST /characters/{id}/avatar` | 角色头像上传 |

---

## 3. P0 功能设计

### 3.1 AI 检测长期未揭示伏笔（FR-178）

**需求**：AI 分析章节内容，检测埋设已久但尚未揭示的伏笔，提醒作者处理。

**实现**：

```java
// AIAnalysisService.java
public List<ForeshadowingAlertResponse> detectUnrevealedForeshadowings(
    Long novelId,
    DetectForeshadowingRequest request
) {
    // 1. 获取所有 PLANTED 状态的伏笔
    List<Foreshadowing> planted = foreshadowingRepository
        .findByNovelIdAndStatus(novelId, ForeshadowingStatus.PLANTED);

    // 2. 获取最新章节内容
    List<Chapter> recentChapters = chapterRepository
        .findByNovelIdOrderByNumberDesc(novelId, request.analyzeChapterCount());

    // 3. 构建 AI prompt 并调用
    String prompt = buildForeshadowingDetectionPrompt(planted, recentChapters);
    String result = llmClient.generate(prompt, GenerationOptions.jsonOutput());

    // 4. 解析结果
    return parseForeshadowingAlerts(result, planted);
}
```

**Prompt 模板**：

```
请分析以下伏笔在当前情节发展中的揭示时机：

【已埋设伏笔列表】
- ID: {id}, 名称: {name}, 类型: {type}, 重要程度: {importance}
  埋设章节: 第{n}章, 内容: {content}

【近期章节情节概要】
第{n}章《{title}》：{summary}

【分析要求】
1. 是否已经超过合理揭示时间（距离埋设超过10章且未出现揭示迹象）
2. 当前情节是否适合揭示
3. 建议的揭示方式

【输出格式】JSON数组
[{"id": 伏笔ID, "alertLevel": "high/medium/low",
  "reason": "原因", "suggestedChapter": 建议章节号,
  "revealSuggestion": "揭示方式建议"}]
```

**DTO**：

```java
public record ForeshadowingAlertResponse(
    Long foreshadowingId,
    String foreshadowingName,
    String alertLevel,           // high, medium, low
    String reason,
    Integer suggestedChapter,
    String revealSuggestion,
    Integer chaptersSincePlanted
) {}
```

**API**：`POST /api/v1/novels/{novelId}/plot/ai/detect-foreshadowing`

---

### 3.2 AI 校验角色行为是否符合信息边界（FR-193）

**需求**：AI 分析章节中角色的行为，检查是否符合该角色已知/未知的信息边界。

**实现**：

```java
public List<InfoBoundaryViolationResponse> validateCharacterBehavior(
    Long novelId,
    Long chapterId,
    ValidateBehaviorRequest request
) {
    // 1. 获取章节内容
    Chapter chapter = chapterRepository.findById(chapterId);

    // 2. 获取章节中出现角色的信息边界
    List<Character> characters = detectCharactersInChapter(chapter);
    Map<Long, List<CharacterInfoBoundary>> boundaries = getBoundariesForCharacters(characters);

    // 3. 构建 prompt 并调用 AI
    String prompt = buildBehaviorValidationPrompt(chapter, boundaries);
    String result = llmClient.generate(prompt, GenerationOptions.jsonOutput());

    // 4. 解析违规列表
    return parseBehaviorViolations(result, characters);
}
```

**DTO**：

```java
public record InfoBoundaryViolationResponse(
    Long characterId,
    String characterName,
    List<ViolationDetail> violations,
    boolean hasViolation
) {}

public record ViolationDetail(
    String type,           // used_unknown, missed_known
    String infoType,
    String description,
    String suggestion
) {}
```

**API**：`POST /api/v1/novels/{novelId}/info-boundary/ai/validate-behavior`

---

## 4. P1 功能设计

### 4.1 AI 自动从章节提取角色信息（FR-049）

**需求**：AI 分析章节内容，自动提取角色信息辅助创建角色档案。

**实现**：

```java
public List<ExtractedCharacterResponse> extractCharactersFromChapter(
    Long novelId,
    Long chapterId
) {
    Chapter chapter = chapterRepository.findById(chapterId);
    List<Character> existingCharacters = characterRepository.findByNovelId(novelId);

    String prompt = buildCharacterExtractionPrompt(chapter, existingCharacters);
    String result = llmClient.generate(prompt, GenerationOptions.jsonOutput());

    return parseExtractedCharacters(result);
}
```

**API**：`POST /api/v1/novels/{novelId}/characters/ai/extract`

---

### 4.2 角色出场章节记录（FR-050）

**需求**：记录每个角色在各章节的出场情况，支持手动标记和自动检测。

**数据模型**：

```java
@Entity
@Table(name = "character_appearances",
       indexes = @Index(name = "idx_ca_chapter", columnList = "chapter_id"))
public class CharacterAppearance {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    private Character character;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id", nullable = false)
    private Chapter chapter;

    @Column(length = 20)
    @Comment("出场类型：MAIN-主角, SUPPORTING-配角, MENTIONED-提及")
    private String appearanceType;

    @Column(columnDefinition = "TEXT")
    @Comment("出场情节概要")
    private String plotSummary;

    @Column
    @Comment("出场次数（章节内）")
    private Integer appearanceCount;

    @Column(columnDefinition = "TEXT")
    @Comment("关键对话/行为摘要")
    private String keyActions;

    private Instant createdAt;
}
```

**API**：
- `GET /api/v1/novels/{novelId}/characters/{characterId}/appearances`
- `POST /api/v1/novels/{novelId}/characters/{characterId}/appearances`
- `POST /api/v1/novels/{novelId}/chapters/{chapterId}/auto-detect-appearances`

---

### 4.3 AI 生成大纲建议（FR-056）

**需求**：基于小说类型、主题、已有设定，AI 生成大纲框架建议。

**实现**：

```java
public OutlineSuggestionResponse generateOutlineSuggestion(
    Long novelId,
    OutlineSuggestionRequest request
) {
    Novel novel = novelRepository.findById(novelId);
    List<Character> characters = characterRepository.findByNovelId(novelId);
    List<WorldElement> worldElements = worldElementRepository.findByNovelId(novelId);

    String prompt = buildOutlineSuggestionPrompt(novel, characters, worldElements, request);
    String result = llmClient.generate(prompt, GenerationOptions.jsonOutput());

    return parseOutlineSuggestion(result);
}
```

**API**：`POST /api/v1/novels/{novelId}/outline/ai/suggest`

---

### 4.4 AI 优化现有大纲（FR-057）

**需求**：AI 分析现有大纲，提供优化建议。

**API**：`POST /api/v1/novels/{novelId}/outline/ai/optimize`

---

### 4.5 AI 生成战斗场景描述（FR-083）

**需求**：基于战斗体系设定，AI 生成符合规则的战斗场景描述。

**实现**：

```java
public BattleSceneResponse generateBattleScene(
    Long novelId,
    BattleSceneRequest request
) {
    List<SystemAttribute> attributes = systemAttributeRepository.findByNovelId(novelId);
    List<Skill> skills = skillRepository.findByNovelId(novelId);
    List<Character> participants = getParticipants(request.participantIds());

    String prompt = buildBattleScenePrompt(attributes, skills, participants, request);
    String result = llmClient.generate(prompt);

    return new BattleSceneResponse(result, participants, request.sceneType());
}
```

**API**：`POST /api/v1/novels/{novelId}/systems/ai/battle-scene`

---

### 4.6 AI 生成突破场景描述（FR-093）

**需求**：基于修炼体系设定，AI 生成角色境界突破的场景描述。

**API**：`POST /api/v1/novels/{novelId}/systems/ai/breakthrough-scene`

---

### 4.7 AI 遵循天道规则生成内容（FR-101）

**需求**：AI 生成内容时注入天道规则设定，确保生成内容符合世界观法则。

**实现**：

```java
public String generateWithWorldRules(
    Long novelId,
    String context,
    String generationType
) {
    List<WorldRule> rules = worldRuleRepository.findByNovelId(novelId);

    StringBuilder prompt = new StringBuilder();
    prompt.append("请根据以下世界观规则生成内容：\n\n");
    prompt.append("【天道规则】\n");
    for (WorldRule rule : rules) {
        prompt.append("- ").append(rule.getName())
              .append(": ").append(rule.getDescription()).append("\n");
    }
    prompt.append("\n【生成要求】\n");
    prompt.append("生成类型：").append(generationType).append("\n");
    prompt.append("上下文：").append(context).append("\n");
    prompt.append("\n请确保生成内容严格遵循上述规则。\n");

    return llmClient.generate(prompt.toString());
}
```

---

### 4.8 增强强度调节（FR-033）

**需求**：智能增强续写时，提供低/中/高三种强度调节。

**实现**：

```java
public enum EnhancementLevel {
    LOW(0.3, 1, 1),      // 30%融合度
    MEDIUM(0.6, 3, 2),   // 60%融合度
    HIGH(0.9, 5, 3);     // 90%融合度

    private final double fusionRate;
    private final int knowledgeRefCount;
    private final int marketRefCount;
}

// EnhancementRequest 增加 level 字段
public record EnhancementRequest(
    String content,
    Integer targetWordCount,
    List<String> enhancementType,
    EnhancementLevel level
) {}
```

**API**：`POST /api/v1/novels/{novelId}/ai/enhance-with-level`

---

### 4.9 仿写参考作品自动匹配（FR-038）

**需求**：AI 分析当前内容风格，自动匹配最合适的参考作品。

**实现**：

```java
public ReferenceWorkMatchResponse autoMatchReferenceWork(
    Long novelId,
    Long chapterId
) {
    Chapter chapter = chapterRepository.findById(chapterId);
    List<ReferenceWork> candidates = getAvailableReferenceWorks(chapter);

    // 提取风格特征
    String styleFeatures = llmClient.generate(
        buildStyleExtractionPrompt(chapter), GenerationOptions.jsonOutput());

    // 匹配最佳参考
    String result = llmClient.generate(
        buildReferenceMatchPrompt(styleFeatures, candidates), GenerationOptions.jsonOutput());

    return parseMatchResult(result, candidates);
}
```

**API**：`POST /api/v1/novels/{novelId}/ai/match-reference`

---

### 4.10 AI 检测章节潜在冲突点（FR-171）

**需求**：AI 分析章节内容，检测潜在的情节冲突点。

**API**：`POST /api/v1/novels/{novelId}/plot/ai/detect-conflict`

---

### 4.11 AI 建议伏笔揭示方式（FR-179）

**需求**：AI 为特定伏笔提供揭示方式建议。

**API**：`POST /api/v1/novels/{novelId}/foreshadowings/{id}/ai/reveal-suggestion`

---

### 4.12 AI 分析角色行为是否符合利益诉求（FR-199）

**需求**：AI 分析角色行为是否与其设定的利益诉求一致。

**API**：`POST /api/v1/novels/{novelId}/interests/ai/analyze-behavior`

---

### 4.13 章节即时分析（FR-073）

**需求**：对章节内容进行即时分析，包括情节节奏、情感强度等。

**数据模型**：

```java
@Entity
@Table(name = "chapter_instant_analyses")
public class ChapterInstantAnalysis {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id", unique = true)
    private Chapter chapter;

    @Column(precision = 5, scale = 2)
    @Comment("情节节奏评分 0-100")
    private BigDecimal plotPaceScore;

    @Column(precision = 5, scale = 2)
    @Comment("情感强度评分 0-100")
    private BigDecimal emotionalIntensityScore;

    @Column(columnDefinition = "TEXT")
    private String paceAnalysis;

    @Column(columnDefinition = "TEXT")
    private String emotionalCurve;

    @Column(columnDefinition = "TEXT")
    private String suggestions;

    private Instant analyzedAt;
}
```

**API**：`POST /api/v1/novels/{novelId}/chapters/{id}/instant-analysis`

---

### 4.14 备份文件加密（FR-162）

**需求**：用户数据备份时支持 AES 加密。

**实现**：

```java
@Service
public class BackupService {

    @Value("${backup.encryption.key}")
    private String encryptionKey;

    public BackupResponse createEncryptedBackup(Long userId, String password) {
        // 1. 收集用户数据
        UserDataExport data = collectUserData(userId);

        // 2. 序列化
        String json = objectMapper.writeValueAsString(data);

        // 3. 派生加密密钥
        String derivedKey = deriveKey(password, encryptionKey);

        // 4. AES-256 加密
        byte[] encrypted = AES256.encrypt(json.getBytes(StandardCharsets.UTF_8), derivedKey);

        // 5. 保存文件
        String fileName = "novelmate_backup_" + Instant.now().toEpochMilli() + ".nmbackup";
        Files.write(backupPath.resolve(fileName), encrypted);

        return new BackupResponse(fileName, encrypted.length, true, Instant.now());
    }

    public UserDataExport restoreBackup(Long userId, MultipartFile file, String password) {
        byte[] encrypted = file.getBytes();
        String derivedKey = deriveKey(password, encryptionKey);
        byte[] decrypted = AES256.decrypt(encrypted, derivedKey);

        UserDataExport data = objectMapper.readValue(decrypted, UserDataExport.class);
        restoreUserData(userId, data);
        return data;
    }
}
```

**API**：
- `POST /api/v1/user/backup/encrypted`
- `POST /api/v1/user/backup/restore`

---

## 5. P2 功能设计

### 5.1 角色头像上传（FR-046）

**需求**：支持上传角色头像图片。

**实现**：使用 MinIO 存储，支持 JPEG/PNG/WebP 格式，最大 5MB。

**API**：
- `POST /api/v1/novels/{novelId}/characters/{id}/avatar`
- `GET /api/v1/avatars/{fileName}`
- `DELETE /api/v1/novels/{novelId}/characters/{id}/avatar`

---

### 5.2 世界观关系图谱可视化（FR-060）

**需求**：生成世界观元素之间的关系图谱数据。

**DTO**：

```java
public record WorldRelationGraphResponse(
    List<GraphNode> nodes,
    List<GraphEdge> edges
) {}

public record GraphNode(
    String id,
    String label,
    String type,
    String description
) {}

public record GraphEdge(
    String source,
    String target,
    String relationship,
    String label
) {}
```

**API**：`GET /api/v1/novels/{novelId}/world/relation-graph`

---

### 5.3 灵感收集完整功能（FR-061~064）

**需求**：灵感快速记录、标签分类、关联小说/章节、AI 关联推荐。

**数据模型**：

```java
@Entity
@Table(name = "inspirations")
public class Inspiration {
    // ... 现有字段

    @Column(columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    private InspirationType inspirationType;

    @Column(length = 500)
    private String tags;

    @ManyToOne
    @JoinColumn(name = "novel_id")
    private Novel novel;

    @ManyToOne
    @JoinColumn(name = "chapter_id")
    private Chapter chapter;

    @Column
    private Double relevanceScore;
}

@Entity
@Table(name = "inspiration_links")
public class InspirationLink {
    @Id @GeneratedValue
    private Long id;

    @ManyToOne
    @JoinColumn(name = "inspiration_id")
    private Inspiration inspiration;

    @ManyToOne
    @JoinColumn(name = "novel_id")
    private Novel novel;

    @ManyToOne
    @JoinColumn(name = "chapter_id")
    private Chapter chapter;

    private String linkType;  // MAIN, SECONDARY, POTENTIAL
    private Instant createdAt;
}
```

**API**：
- `POST /api/v1/inspirations/quick`
- `GET /api/v1/inspirations?tag={tag}`
- `POST /api/v1/inspirations/{id}/link`
- `POST /api/v1/inspirations/{id}/recommend`

---

### 5.4 法宝炼制方法和材料需求（FR-096）

**需求**：为法宝定义炼制方法和所需材料。

**数据模型**：

```java
@Entity
@Table(name = "artifact_recipes")
public class ArtifactRecipe {
    @Id @GeneratedValue
    private Long id;

    @ManyToOne
    @JoinColumn(name = "artifact_id")
    private Artifact artifact;

    @Column(columnDefinition = "TEXT")
    @Comment("炼制方法描述")
    private String method;

    @Column(columnDefinition = "TEXT")
    @Comment("材料需求 JSON")
    private String materials;

    @Column(columnDefinition = "TEXT")
    @Comment("炼制步骤 JSON")
    private String steps;

    @Column
    private Integer requiredDays;

    @Column
    private Integer successRate;

    @Column(columnDefinition = "TEXT")
    private String failureConsequence;

    @Column(columnDefinition = "TEXT")
    private String prerequisites;
}
```

**API**：
- `GET /api/v1/novels/{novelId}/artifacts/{id}/recipe`
- `POST /api/v1/novels/{novelId}/artifacts/{id}/recipe`
- `POST /api/v1/novels/{novelId}/artifacts/{id}/recipe/ai-generate`

---

### 5.5 EPUB 格式导入（FR-108）

**需求**：支持导入 EPUB 格式的小说文件。

**实现**：使用 epublib 库解析，自动识别章节结构。

**API**：`POST /api/v1/novels/import/epub`

---

### 5.6 DOCX 格式导入（FR-109）

**需求**：支持导入 DOCX 格式的小说文件。

**实现**：使用 Apache POI 解析，正则识别章节标题模式。

**API**：`POST /api/v1/novels/import/docx`

---

### 5.7 角色弧光分析（FR-115）

**需求**：分析角色在故事发展中的成长变化轨迹。

**数据模型**：

```java
@Entity
@Table(name = "character_arc_analyses")
public class CharacterArcAnalysis {
    @Id @GeneratedValue
    private Long id;

    @ManyToOne
    @JoinColumn(name = "character_id")
    private Character character;

    @Column(columnDefinition = "TEXT")
    private String arcType;  // 成长型、堕落型、平坦型、复杂型

    @Column(columnDefinition = "TEXT")
    private String initialState;

    @Column(columnDefinition = "TEXT")
    private String turningPoints;

    @Column(columnDefinition = "TEXT")
    private String finalState;

    @Column(columnDefinition = "TEXT")
    private String growthAnalysis;

    @Column(columnDefinition = "TEXT")
    private String keyEvents;

    private Instant analyzedAt;
}
```

**API**：
- `GET /api/v1/novels/{novelId}/characters/{id}/arc-analysis`
- `POST /api/v1/novels/{novelId}/characters/{id}/arc-analysis/analyze`

---

### 5.8 日历热力图（FR-151）

**需求**：展示用户写作活跃度的日历热力图数据。

**实现**：

```java
public CalendarHeatmapResponse getCalendarHeatmap(Long userId, int year) {
    LocalDate start = LocalDate.of(year, 1, 1);
    LocalDate end = LocalDate.of(year, 12, 31);

    List<DailyWordCount> dailyCounts = chapterRepository
        .sumDailyWordCountByUser(userId, start, end);

    Map<LocalDate, Integer> heatmap = dailyCounts.stream()
        .collect(Collectors.toMap(
            DailyWordCount::getDate,
            DailyWordCount::getWordCount
        ));

    return new CalendarHeatmapResponse(year, heatmap);
}
```

**API**：`GET /api/v1/user/calendar-heatmap?year=2026`

---

## 6. 数据库迁移

### 6.1 新增表

```sql
-- 角色出场记录
CREATE TABLE character_appearances (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    character_id BIGINT NOT NULL,
    chapter_id BIGINT NOT NULL,
    appearance_type VARCHAR(20),
    plot_summary TEXT,
    appearance_count INT,
    key_actions TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (character_id) REFERENCES characters(id),
    FOREIGN KEY (chapter_id) REFERENCES chapters(id),
    INDEX idx_ca_chapter (chapter_id),
    INDEX idx_ca_character (character_id)
);

-- 章节即时分析
CREATE TABLE chapter_instant_analyses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    chapter_id BIGINT UNIQUE NOT NULL,
    plot_pace_score DECIMAL(5,2),
    emotional_intensity_score DECIMAL(5,2),
    pace_analysis TEXT,
    emotional_curve TEXT,
    suggestions TEXT,
    analyzed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (chapter_id) REFERENCES chapters(id)
);

-- 角色弧光分析
CREATE TABLE character_arc_analyses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    character_id BIGINT NOT NULL,
    arc_type TEXT,
    initial_state TEXT,
    turning_points TEXT,
    final_state TEXT,
    growth_analysis TEXT,
    key_events TEXT,
    analyzed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (character_id) REFERENCES characters(id)
);

-- 备份记录
CREATE TABLE backup_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_size BIGINT,
    encrypted BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 灵感关联
CREATE TABLE inspiration_links (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    inspiration_id BIGINT NOT NULL,
    novel_id BIGINT,
    chapter_id BIGINT,
    link_type VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (inspiration_id) REFERENCES inspirations(id),
    FOREIGN KEY (novel_id) REFERENCES novels(id),
    FOREIGN KEY (chapter_id) REFERENCES chapters(id)
);

-- 法宝炼制配方
CREATE TABLE artifact_recipes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    artifact_id BIGINT NOT NULL,
    method TEXT,
    materials TEXT,
    steps TEXT,
    required_days INT,
    success_rate INT,
    failure_consequence TEXT,
    prerequisites TEXT,
    FOREIGN KEY (artifact_id) REFERENCES artifacts(id)
);

-- 修改灵感表
ALTER TABLE inspirations
ADD COLUMN content TEXT,
ADD COLUMN inspiration_type VARCHAR(20),
ADD COLUMN tags VARCHAR(500),
ADD COLUMN novel_id BIGINT,
ADD COLUMN chapter_id BIGINT,
ADD COLUMN relevance_score DOUBLE;
```

---

## 7. 依赖配置

### 7.1 Maven 依赖

```xml
<!-- EPUB 解析 -->
<dependency>
    <groupId>nl.siegmann.epublib</groupId>
    <artifactId>epublib-core</artifactId>
    <version>3.1</version>
</dependency>

<!-- DOCX 解析 (Apache POI) -->
<dependency>
    <groupId>org.apache.poi</groupId>
    <artifactId>poi-ooxml</artifactId>
    <version>5.2.5</version>
</dependency>

<!-- AES 加密 -->
<!-- 使用 JDK 内置 javax.crypto -->
```

---

## 8. 实现优先级

| 优先级 | 功能 | 原因 |
|--------|------|------|
| 1 | FR-178, FR-193 | P0 核心功能 |
| 2 | FR-033, FR-038 | AI 生成增强，复用现有架构 |
| 3 | FR-049, FR-050 | 角色管理完善 |
| 4 | FR-056, FR-057 | 大纲规划完善 |
| 5 | FR-083, FR-093, FR-101 | 体系设定完善 |
| 6 | FR-171, FR-179, FR-199 | 情节工具完善 |
| 7 | FR-073 | 校验分析完善 |
| 8 | FR-162 | 个人中心完善 |
| 9 | P2 功能 | 扩展功能 |

---

## 9. 附录

### 9.1 功能覆盖确认表

| 需求ID | 功能 | 优先级 | 设计状态 |
|--------|------|--------|---------|
| FR-178 | AI检测未揭示伏笔 | P0 | ✅ |
| FR-193 | AI信息边界校验 | P0 | ✅ |
| FR-049 | AI提取角色信息 | P1 | ✅ |
| FR-050 | 角色出场记录 | P1 | ✅ |
| FR-056 | AI生成大纲建议 | P1 | ✅ |
| FR-057 | AI优化大纲 | P1 | ✅ |
| FR-083 | AI战斗场景 | P1 | ✅ |
| FR-093 | AI突破场景 | P1 | ✅ |
| FR-101 | AI遵循天道规则 | P1 | ✅ |
| FR-033 | 增强强度调节 | P1 | ✅ |
| FR-038 | 参考作品自动匹配 | P1 | ✅ |
| FR-171 | AI检测冲突点 | P1 | ✅ |
| FR-179 | AI揭示建议 | P1 | ✅ |
| FR-199 | AI利益分析 | P1 | ✅ |
| FR-073 | 章节即时分析 | P1 | ✅ |
| FR-162 | 备份加密 | P1 | ✅ |
| FR-046 | 角色头像上传 | P2 | ✅ |
| FR-060 | 世界观关系图谱 | P2 | ✅ |
| FR-061~064 | 灵感收集完整功能 | P2 | ✅ |
| FR-096 | 法宝炼制配方 | P2 | ✅ |
| FR-108 | EPUB导入 | P2 | ✅ |
| FR-109 | DOCX导入 | P2 | ✅ |
| FR-115 | 角色弧光分析 | P2 | ✅ |
| FR-151 | 日历热力图 | P2 | ✅ |

---

*文档版本 1.0 - 2026-04-07*