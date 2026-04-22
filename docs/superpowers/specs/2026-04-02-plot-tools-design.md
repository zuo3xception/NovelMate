---
title: 情节工具模块设计
date: 2026-04-02
version: 2.0
status: approved
---

# 情节工具模块设计文档

## 1. 模块概述

### 1.1 模块目标
实现情节冲突管理、伏笔管理、时间线管理、角色信息边界管理、角色利益链条管理的核心功能。

### 1.2 对应用户故事
| ID | 用户故事 | 优先级 |
|----|----------|--------|
| US-045 | 作为作者，我想要创建和管理小说中的情节冲突，以便推动故事发展 | 高 |
| US-046 | 作为作者，我想要定义冲突的类型，以便分类管理冲突 | 高 |
| US-047 | 作为作者，我想要设置冲突的起因、发展、高潮、结局，以便完整规划冲突脉络 | 高 |
| US-048 | 作为作者，我想要设置冲突的强度和影响范围，以便控制冲突对情节的影响程度 | 中 |
| US-049 | 作为作者，我想要关联冲突涉及的角色、章节，以便追踪冲突的展开和解决 | 中 |
| US-050 | 作为作者，我想要查看冲突图谱，了解所有冲突之间的关系，以便规划情节交织 | 中 |
| US-051 | 作为作者，我想要 AI 检测章节中的潜在冲突点，以便发现可深化的冲突 | 中 |
| US-052 | 作为作者，我想要创建伏笔，记录伏笔内容、埋设位置、预期揭示位置，以便系统化管理伏笔 | 高 |
| US-053 | 作为作者，我想要设置伏笔的类型，以便分类管理 | 高 |
| US-054 | 作为作者，我想要设置伏笔的状态，以便追踪伏笔生命周期 | 高 |
| US-055 | 作为作者，我想要关联伏笔的埋设章节和揭示章节，以便定位伏笔位置 | 中 |
| US-056 | 作为作者，我想要设置伏笔的重要程度和揭示时机提醒，以便避免遗忘伏笔 | 高 |
| US-057 | 作为作者，我想要查看伏笔矩阵，了解所有伏笔的埋设和揭示状态，以便检查伏笔完整性 | 中 |
| US-058 | 作为作者，我想要 AI 检测未揭示的伏笔并提醒，以便避免悬而未决的伏笔 | 高 |
| US-059 | 作为作者，我想要 AI 建议伏笔的揭示方式，以便获得揭示灵感 | 中 |
| US-060 | 作为作者，我想要创建故事时间线，记录故事发展的时间节点，以便保持时间逻辑一致 | 高 |
| US-061 | 作为作者，我想要创建角色时间线，记录每个角色在不同时间点的状态和经历，以便追踪角色成长 | 高 |
| US-062 | 作为作者，我想要设置时间节点的具体日期、时间段或相对时间，以便灵活管理时间 | 中 |
| US-063 | 作为作者，我想要关联时间节点与章节，以便定位时间点在故事中的位置 | 中 |
| US-064 | 作为作者，我想要查看时间线可视化图表，以便直观了解故事时间脉络 | 中 |
| US-065 | 作为作者，我想要校验时间线一致性，发现时间逻辑问题，以便避免时间混乱 | 高 |
| US-066 | 作为作者，我想要查看多角色时间线对比，了解不同角色在同一时间的状态，以便规划情节交织 | 中 |
| US-067 | 作为作者，我想要定义角色知道的信息和不知道的信息，以便制造信息差推动情节 | 高 |
| US-068 | 作为作者，我想要设置角色之间的信息共享关系，定义谁与谁共享什么信息，以便管理信息流动 | 高 |
| US-069 | 作为作者，我想要记录角色获取信息的时间点和来源，以便追踪信息传播路径 | 中 |
| US-070 | 作为作者，我想要查看信息边界矩阵，了解每个角色知道什么不知道什么，以便利用信息差设计情节 | 高 |
| US-071 | 作为作者，我想要设置信息泄露事件，记录何时何地信息被泄露给谁，以便追踪信息失控 | 中 |
| US-072 | 作为作者，我想要 AI 校验角色行为是否符合其信息边界，以便发现角色"未卜先知"问题 | 高 |
| US-073 | 作为作者，我想要定义角色的利益诉求和目标，以便理解角色行为动机 | 高 |
| US-074 | 作为作者，我想要创建角色之间的利益关系，以便构建角色互动网络 | 高 |
| US-075 | 作为作者，我想要设置利益链条的强弱程度和稳定性，以便控制利益关系的变化 | 中 |
| US-076 | 作为作者，我想要关联利益链条与情节冲突，了解利益关系如何推动冲突，以便规划情节 | 中 |
| US-077 | 作为作者，我想要查看利益关系图谱，直观了解角色间的利益网络，以便设计角色互动 | 中 |
| US-078 | 作为作者，我想要 AI 分析角色行为是否符合其利益诉求，以便发现角色动机不合理问题 | 中 |

### 1.3 对应功能需求
- **情节冲突**: FR-165 ~ FR-171
- **伏笔管理**: FR-172 ~ FR-179
- **时间线管理**: FR-180 ~ FR-186
- **角色信息边界**: FR-187 ~ FR-193
- **角色利益链条**: FR-194 ~ FR-199

---

## 2. API 设计

### 2.1 情节冲突 API

```
POST   /api/novels/{novel_id}/conflicts           - 创建冲突
GET    /api/novels/{novel_id}/conflicts           - 获取冲突列表
GET    /api/conflicts/{id}                        - 获取冲突详情
PUT    /api/conflicts/{id}                        - 更新冲突
DELETE /api/conflicts/{id}                        - 删除冲突
GET    /api/novels/{novel_id}/conflicts/graph     - 获取冲突图谱
POST   /api/chapters/{id}/conflicts/detect        - AI 检测冲突点
```

### 2.2 伏笔管理 API

```
POST   /api/novels/{novel_id}/foreshadowings      - 创建伏笔
GET    /api/novels/{novel_id}/foreshadowings      - 获取伏笔列表
GET    /api/foreshadowings/{id}                   - 获取伏笔详情
PUT    /api/foreshadowings/{id}                   - 更新伏笔
DELETE /api/foreshadowings/{id}                   - 删除伏笔
GET    /api/novels/{novel_id}/foreshadowings/matrix - 获取伏笔矩阵
POST   /api/foreshadowings/{id}/remind            - 设置伏笔提醒
POST   /api/chapters/{id}/foreshadowings/detect   - AI 检测未揭示伏笔
POST   /api/foreshadowings/{id}/reveal-suggest    - AI 建议揭示方式
```

### 2.3 时间线管理 API

```
POST   /api/novels/{novel_id}/timelines           - 创建时间线
GET    /api/novels/{novel_id}/timelines           - 获取时间线列表
GET    /api/timelines/{id}                        - 获取时间线详情
PUT    /api/timelines/{id}                        - 更新时间线
DELETE /api/timelines/{id}                        - 删除时间线
POST   /api/timelines/{id}/events                 - 创建时间事件
GET    /api/novels/{novel_id}/timelines/visualize - 时间线可视化
POST   /api/novels/{novel_id}/timelines/validate  - 校验时间线一致性
GET    /api/characters/{id}/timeline              - 获取角色时间线
GET    /api/timelines/compare                     - 多角色时间线对比
```

### 2.4 角色信息边界 API

```
POST   /api/characters/{id}/info-boundary         - 设置信息边界
GET    /api/characters/{id}/info-boundary         - 获取信息边界
PUT    /api/characters/{id}/info-boundary         - 更新信息边界
POST   /api/characters/{id}/info-sharing          - 设置信息共享关系
GET    /api/novels/{novel_id}/info-boundary/matrix - 获取信息边界矩阵
POST   /api/characters/{id}/info-leak             - 记录信息泄露事件
POST   /api/chapters/{id}/info-boundary/validate  - AI 校验信息边界
```

### 2.5 角色利益链条 API

```
POST   /api/characters/{id}/interests             - 创建利益诉求
GET    /api/characters/{id}/interests             - 获取利益诉求
PUT    /api/characters/{id}/interests             - 更新利益诉求
POST   /api/characters/{id}/interest-relations   - 创建利益关系
GET    /api/novels/{novel_id}/interests/graph     - 获取利益关系图谱
POST   /api/chapters/{id}/interests/analyze       - AI 分析角色行为一致性
```

---

## 3. 数据模型设计

### 3.1 MySQL 表结构

```sql
-- 情节冲突表
CREATE TABLE plot_conflicts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    novel_id BIGINT NOT NULL,
    name VARCHAR(200) NOT NULL,
    conflict_type VARCHAR(50) NOT NULL,
    intensity ENUM('LOW', 'MEDIUM', 'HIGH') DEFAULT 'MEDIUM',
    scope ENUM('LOCAL', 'GLOBAL') DEFAULT 'LOCAL',
    cause TEXT,
    development TEXT,
    climax TEXT,
    resolution TEXT,
    status ENUM('ACTIVE', 'RESOLVED', 'ABANDONED') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_novel_id (novel_id),
    FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE
);

-- 冲突参与方表
CREATE TABLE conflict_participants (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    conflict_id BIGINT NOT NULL,
    character_id BIGINT,
    side ENUM('PROTAGONIST', 'ANTAGONIST', 'NEUTRAL') NOT NULL,
    FOREIGN KEY (conflict_id) REFERENCES plot_conflicts(id) ON DELETE CASCADE,
    FOREIGN KEY (character_id) REFERENCES characters(id) ON DELETE CASCADE
);

-- 冲突章节关联表
CREATE TABLE conflict_chapters (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    conflict_id BIGINT NOT NULL,
    chapter_id BIGINT NOT NULL,
    phase ENUM('CAUSE', 'DEVELOPMENT', 'CLIMAX', 'RESOLUTION') NOT NULL,
    UNIQUE KEY uk_conflict_chapter (conflict_id, chapter_id),
    FOREIGN KEY (conflict_id) REFERENCES plot_conflicts(id) ON DELETE CASCADE,
    FOREIGN KEY (chapter_id) REFERENCES chapters(id) ON DELETE CASCADE
);

-- 伏笔表
CREATE TABLE foreshadowings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    novel_id BIGINT NOT NULL,
    name VARCHAR(200) NOT NULL,
    foreshadowing_type VARCHAR(50) NOT NULL,
    content TEXT NOT NULL,
    status ENUM('PLANTED', 'REVEALED', 'PENDING', 'ABANDONED') DEFAULT 'PLANTED',
    importance ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') DEFAULT 'MEDIUM',
    planted_chapter_id BIGINT,
    expected_reveal_chapter_id BIGINT,
    actual_reveal_chapter_id BIGINT,
    reminder_threshold_chapter INT,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_novel_id (novel_id),
    INDEX idx_status (status),
    FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE,
    FOREIGN KEY (planted_chapter_id) REFERENCES chapters(id) ON DELETE SET NULL,
    FOREIGN KEY (expected_reveal_chapter_id) REFERENCES chapters(id) ON DELETE SET NULL,
    FOREIGN KEY (actual_reveal_chapter_id) REFERENCES chapters(id) ON DELETE SET NULL
);

-- 时间线表
CREATE TABLE timelines (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    novel_id BIGINT NOT NULL,
    name VARCHAR(200) NOT NULL,
    timeline_type ENUM('STORY', 'CHARACTER') NOT NULL,
    character_id BIGINT,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_novel_id (novel_id),
    FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE,
    FOREIGN KEY (character_id) REFERENCES characters(id) ON DELETE CASCADE
);

-- 时间事件表
CREATE TABLE timeline_events (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    timeline_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    time_type ENUM('ABSOLUTE', 'RELATIVE') NOT NULL,
    absolute_time DATETIME,
    relative_time_description VARCHAR(200),
    chapter_id BIGINT,
    sort_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_timeline_id (timeline_id),
    FOREIGN KEY (timeline_id) REFERENCES timelines(id) ON DELETE CASCADE,
    FOREIGN KEY (chapter_id) REFERENCES chapters(id) ON DELETE SET NULL
);

-- 角色信息边界表
CREATE TABLE character_info_boundaries (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    character_id BIGINT NOT NULL,
    info_type VARCHAR(100) NOT NULL,
    info_content TEXT NOT NULL,
    info_status ENUM('KNOWN', 'UNKNOWN', 'SECRET') NOT NULL,
    acquired_at TIMESTAMP,
    source VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_character_id (character_id),
    FOREIGN KEY (character_id) REFERENCES characters(id) ON DELETE CASCADE
);

-- 信息共享关系表
CREATE TABLE info_sharing (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    from_character_id BIGINT NOT NULL,
    to_character_id BIGINT NOT NULL,
    info_boundary_id BIGINT NOT NULL,
    shared_at TIMESTAMP,
    method VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (from_character_id) REFERENCES characters(id) ON DELETE CASCADE,
    FOREIGN KEY (to_character_id) REFERENCES characters(id) ON DELETE CASCADE,
    FOREIGN KEY (info_boundary_id) REFERENCES character_info_boundaries(id) ON DELETE CASCADE
);

-- 信息泄露事件表
CREATE TABLE info_leak_events (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    info_boundary_id BIGINT NOT NULL,
    leak_chapter_id BIGINT,
    leaked_to_character_id BIGINT,
    consequences TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (info_boundary_id) REFERENCES character_info_boundaries(id) ON DELETE CASCADE,
    FOREIGN KEY (leak_chapter_id) REFERENCES chapters(id) ON DELETE SET NULL,
    FOREIGN KEY (leaked_to_character_id) REFERENCES characters(id) ON DELETE SET NULL
);

-- 角色利益诉求表
CREATE TABLE character_interests (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    character_id BIGINT NOT NULL,
    interest_type VARCHAR(50) NOT NULL,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    priority INT DEFAULT 5,
    is_achieved BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_character_id (character_id),
    FOREIGN KEY (character_id) REFERENCES characters(id) ON DELETE CASCADE
);

-- 角色利益关系表
CREATE TABLE character_interest_relations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    character1_id BIGINT NOT NULL,
    character2_id BIGINT NOT NULL,
    relation_type ENUM('COOPERATION', 'OPPOSITION', 'UTILIZATION', 'COMPETITION', 'ALLIANCE') NOT NULL,
    strength ENUM('WEAK', 'MEDIUM', 'STRONG') DEFAULT 'MEDIUM',
    stability ENUM('UNSTABLE', 'STABLE', 'FIXED') DEFAULT 'STABLE',
    description TEXT,
    conflict_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (character1_id) REFERENCES characters(id) ON DELETE CASCADE,
    FOREIGN KEY (character2_id) REFERENCES characters(id) ON DELETE CASCADE,
    FOREIGN KEY (conflict_id) REFERENCES plot_conflicts(id) ON DELETE SET NULL
);
```

---

## 4. 服务层设计

### 4.1 实体类设计

```java
/**
 * 情节冲突实体
 */
@Entity
@Table(name = "plot_conflicts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlotConflict {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long novelId;
    
    @Column(nullable = false, length = 200)
    private String name;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ConflictType conflictType;
    
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private IntensityLevel intensity = IntensityLevel.MEDIUM;
    
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ScopeLevel scope = ScopeLevel.LOCAL;
    
    @Column(columnDefinition = "TEXT")
    private String cause;
    
    @Column(columnDefinition = "TEXT")
    private String development;
    
    @Column(columnDefinition = "TEXT")
    private String climax;
    
    @Column(columnDefinition = "TEXT")
    private String resolution;
    
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ConflictStatus status = ConflictStatus.ACTIVE;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}

public enum ConflictType {
    CHARACTER_VS_CHARACTER,      // 人物 vs 人物
    CHARACTER_VS_ENVIRONMENT,    // 人物 vs 环境
    CHARACTER_VS_SELF,           // 人物 vs 自我
    CHARACTER_VS_SOCIETY,        // 人物 vs 社会
    CHARACTER_VS_FATE,           // 人物 vs 命运
    CHARACTER_VS_NATURE          // 人物 vs 自然
}

public enum IntensityLevel {
    LOW, MEDIUM, HIGH
}

public enum ScopeLevel {
    LOCAL, GLOBAL
}

public enum ConflictStatus {
    ACTIVE, RESOLVED, ABANDONED
}

/**
 * 冲突参与方实体
 */
@Entity
@Table(name = "conflict_participants")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConflictParticipant {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long conflictId;
    
    private Long characterId;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ParticipantSide side;
}

public enum ParticipantSide {
    PROTAGONIST, ANTAGONIST, NEUTRAL
}

/**
 * 冲突章节关联实体
 */
@Entity
@Table(name = "conflict_chapters")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConflictChapter {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long conflictId;
    
    @Column(nullable = false)
    private Long chapterId;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ConflictPhase phase;
}

public enum ConflictPhase {
    CAUSE, DEVELOPMENT, CLIMAX, RESOLUTION
}

/**
 * 伏笔实体
 */
@Entity
@Table(name = "foreshadowings")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Foreshadowing {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long novelId;
    
    @Column(nullable = false, length = 200)
    private String name;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ForeshadowingType foreshadowingType;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ForeshadowingStatus status = ForeshadowingStatus.PLANTED;
    
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ImportanceLevel importance = ImportanceLevel.MEDIUM;
    
    private Long plantedChapterId;
    
    private Long expectedRevealChapterId;
    
    private Long actualRevealChapterId;
    
    private Integer reminderThresholdChapter;
    
    @Column(columnDefinition = "TEXT")
    private String notes;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}

public enum ForeshadowingType {
    OBJECT,           // 物品伏笔
    DIALOGUE,         // 对话伏笔
    ACTION,           // 行为伏笔
    SETTING,          // 场景伏笔
    CHARACTER,        // 角色伏笔
    PLOT              // 情节伏笔
}

public enum ForeshadowingStatus {
    PLANTED,      // 已埋设
    REVEALED,     // 已揭示
    PENDING,      // 待揭示
    ABANDONED     // 已废弃
}

public enum ImportanceLevel {
    LOW, MEDIUM, HIGH, CRITICAL
}

/**
 * 时间线实体
 */
@Entity
@Table(name = "timelines")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Timeline {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long novelId;
    
    @Column(nullable = false, length = 200)
    private String name;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TimelineType timelineType;
    
    private Long characterId;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}

public enum TimelineType {
    STORY,      // 故事时间线
    CHARACTER   // 角色时间线
}

/**
 * 时间事件实体
 */
@Entity
@Table(name = "timeline_events")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimelineEvent {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long timelineId;
    
    @Column(nullable = false, length = 200)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TimeType timeType;
    
    private LocalDateTime absoluteTime;
    
    @Column(length = 200)
    private String relativeTimeDescription;
    
    private Long chapterId;
    
    @Builder.Default
    private Integer sortOrder = 0;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}

public enum TimeType {
    ABSOLUTE,     // 绝对时间
    RELATIVE      // 相对时间
}

/**
 * 角色信息边界实体
 */
@Entity
@Table(name = "character_info_boundaries")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CharacterInfoBoundary {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long characterId;
    
    @Column(nullable = false, length = 100)
    private String infoType;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String infoContent;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InfoStatus infoStatus;
    
    private LocalDateTime acquiredAt;
    
    @Column(length = 200)
    private String source;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}

public enum InfoStatus {
    KNOWN,      // 已知
    UNKNOWN,    // 未知
    SECRET      // 秘密
}

/**
 * 信息共享关系实体
 */
@Entity
@Table(name = "info_sharing")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InfoSharing {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long fromCharacterId;
    
    @Column(nullable = false)
    private Long toCharacterId;
    
    @Column(nullable = false)
    private Long infoBoundaryId;
    
    private LocalDateTime sharedAt;
    
    @Column(length = 100)
    private String method;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}

/**
 * 信息泄露事件实体
 */
@Entity
@Table(name = "info_leak_events")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InfoLeakEvent {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long infoBoundaryId;
    
    private Long leakChapterId;
    
    private Long leakedToCharacterId;
    
    @Column(columnDefinition = "TEXT")
    private String consequences;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}

/**
 * 角色利益诉求实体
 */
@Entity
@Table(name = "character_interests")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CharacterInterest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long characterId;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private InterestType interestType;
    
    @Column(nullable = false, length = 200)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Builder.Default
    private Integer priority = 5;
    
    @Builder.Default
    private Boolean isAchieved = false;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}

public enum InterestType {
    SURVIVAL,           // 生存
    POWER,              // 权力
    WEALTH,             // 财富
    LOVE,               // 爱情
    REVENGE,            // 复仇
    JUSTICE,            // 正义
    FREEDOM,            // 自由
    KNOWLEDGE,          // 知识
    RECOGNITION,        // 认可
    PROTECTION          // 保护
}

/**
 * 角色利益关系实体
 */
@Entity
@Table(name = "character_interest_relations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CharacterInterestRelation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long character1Id;
    
    @Column(nullable = false)
    private Long character2Id;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RelationType relationType;
    
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private StrengthLevel strength = StrengthLevel.MEDIUM;
    
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private StabilityLevel stability = StabilityLevel.STABLE;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    private Long conflictId;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}

public enum RelationType {
    COOPERATION,    // 合作
    OPPOSITION,     // 对立
    UTILIZATION,    // 利用
    COMPETITION,    // 竞争
    ALLIANCE        // 同盟
}

public enum StrengthLevel {
    WEAK, MEDIUM, STRONG
}

public enum StabilityLevel {
    UNSTABLE, STABLE, FIXED
}
```

### 4.2 PlotToolsApplicationService

```java
@Service
@RequiredArgsConstructor
@Transactional
public class PlotToolsApplicationService {

    private final PlotConflictService conflictService;
    private final ForeshadowingService foreshadowingService;
    private final TimelineService timelineService;
    private final InfoBoundaryService infoBoundaryService;
    private final InterestService interestService;

    // ==================== 情节冲突 ====================

    public PlotConflict createConflict(Long novelId, ConflictCreateRequest request) {
        return conflictService.createConflict(novelId, request);
    }

    @Transactional(readOnly = true)
    public List<PlotConflictResponse> getConflicts(Long novelId) {
        return conflictService.getConflicts(novelId);
    }

    @Transactional(readOnly = true)
    public PlotConflictDetailResponse getConflict(Long conflictId) {
        return conflictService.getConflict(conflictId);
    }

    public PlotConflict updateConflict(Long conflictId, ConflictUpdateRequest request) {
        return conflictService.updateConflict(conflictId, request);
    }

    public void deleteConflict(Long conflictId) {
        conflictService.deleteConflict(conflictId);
    }

    @Transactional(readOnly = true)
    public ConflictGraphResponse getConflictGraph(Long novelId) {
        return conflictService.getConflictGraph(novelId);
    }

    public ConflictDetectionResult detectConflictsInChapter(Long chapterId) {
        return conflictService.detectConflictsInChapter(chapterId);
    }

    public ConflictParticipant addParticipant(Long conflictId, Long characterId, String side) {
        return conflictService.addParticipant(conflictId, characterId, side);
    }

    public ConflictChapter linkChapter(Long conflictId, Long chapterId, String phase) {
        return conflictService.linkChapter(conflictId, chapterId, phase);
    }

    // ==================== 伏笔管理 ====================

    public Foreshadowing createForeshadowing(Long novelId, ForeshadowingCreateRequest request) {
        return foreshadowingService.createForeshadowing(novelId, request);
    }

    @Transactional(readOnly = true)
    public List<ForeshadowingResponse> getForeshadowings(Long novelId, String status) {
        return foreshadowingService.getForeshadowings(novelId, status);
    }

    @Transactional(readOnly = true)
    public ForeshadowingDetailResponse getForeshadowing(Long foreshadowingId) {
        return foreshadowingService.getForeshadowing(foreshadowingId);
    }

    public Foreshadowing updateForeshadowing(Long foreshadowingId, ForeshadowingUpdateRequest request) {
        return foreshadowingService.updateForeshadowing(foreshadowingId, request);
    }

    public void deleteForeshadowing(Long foreshadowingId) {
        foreshadowingService.deleteForeshadowing(foreshadowingId);
    }

    @Transactional(readOnly = true)
    public ForeshadowingMatrixResponse getForeshadowingMatrix(Long novelId) {
        return foreshadowingService.getForeshadowingMatrix(novelId);
    }

    public void setForeshadowingReminder(Long foreshadowingId, ReminderRequest request) {
        foreshadowingService.setForeshadowingReminder(foreshadowingId, request);
    }

    public List<ForeshadowingResponse> detectUnrevealedForeshadowings(Long novelId) {
        return foreshadowingService.detectUnrevealedForeshadowings(novelId);
    }

    public String suggestRevealMethod(Long foreshadowingId) {
        return foreshadowingService.suggestRevealMethod(foreshadowingId);
    }

    public void plantForeshadowing(Long foreshadowingId, Long chapterId) {
        foreshadowingService.plantForeshadowing(foreshadowingId, chapterId);
    }

    public void revealForeshadowing(Long foreshadowingId, Long chapterId) {
        foreshadowingService.revealForeshadowing(foreshadowingId, chapterId);
    }

    // ==================== 时间线管理 ====================

    public Timeline createTimeline(Long novelId, TimelineCreateRequest request) {
        return timelineService.createTimeline(novelId, request);
    }

    @Transactional(readOnly = true)
    public List<TimelineResponse> getTimelines(Long novelId) {
        return timelineService.getTimelines(novelId);
    }

    public TimelineEvent createEvent(Long timelineId, TimelineEventCreateRequest request) {
        return timelineService.createEvent(timelineId, request);
    }

    public TimelineValidationReport validateTimeline(Long timelineId) {
        return timelineService.validateTimeline(timelineId);
    }

    @Transactional(readOnly = true)
    public TimelineVisualizationResponse getVisualizationData(Long novelId) {
        return timelineService.getVisualizationData(novelId);
    }

    public TimelineComparisonResponse compareCharacterTimelines(List<Long> characterIds) {
        return timelineService.compareCharacterTimelines(characterIds);
    }

    // ==================== 角色信息边界 ====================

    public CharacterInfoBoundary setBoundary(Long characterId, InfoBoundaryCreateRequest request) {
        return infoBoundaryService.setBoundary(characterId, request);
    }

    @Transactional(readOnly = true)
    public List<CharacterInfoBoundaryResponse> getBoundaries(Long characterId) {
        return infoBoundaryService.getBoundaries(characterId);
    }

    @Transactional(readOnly = true)
    public InfoBoundaryMatrixResponse getBoundaryMatrix(Long novelId) {
        return infoBoundaryService.getBoundaryMatrix(novelId);
    }

    public InfoSharing shareInfo(InfoSharingCreateRequest request) {
        return infoBoundaryService.shareInfo(request);
    }

    public InfoLeakEvent recordLeak(InfoLeakCreateRequest request) {
        return infoBoundaryService.recordLeak(request);
    }

    public InfoBoundaryValidationReport validateChapterBoundaries(Long chapterId) {
        return infoBoundaryService.validateChapterBoundaries(chapterId);
    }

    // ==================== 角色利益链条 ====================

    public CharacterInterest createInterest(Long characterId, InterestCreateRequest request) {
        return interestService.createInterest(characterId, request);
    }

    public CharacterInterestRelation createInterestRelation(InterestRelationCreateRequest request) {
        return interestService.createInterestRelation(request);
    }

    @Transactional(readOnly = true)
    public InterestGraphResponse getInterestGraph(Long novelId) {
        return interestService.getInterestGraph(novelId);
    }

    public BehaviorAnalysisResult analyzeCharacterBehavior(Long characterId, Long chapterId) {
        return interestService.analyzeCharacterBehavior(characterId, chapterId);
    }
}
```

### 4.3 核心服务类

```java
@Service
@RequiredArgsConstructor
public class PlotConflictService {

    private final PlotConflictRepository conflictRepository;
    private final ConflictParticipantRepository participantRepository;
    private final ConflictChapterRepository chapterRepository;
    private final LlmAdapter llmAdapter;

    @Transactional
    public PlotConflict createConflict(Long novelId, ConflictCreateRequest request) {
        PlotConflict conflict = PlotConflict.builder()
                .novelId(novelId)
                .name(request.getName())
                .conflictType(request.getConflictType())
                .intensity(request.getIntensity())
                .scope(request.getScope())
                .cause(request.getCause())
                .development(request.getDevelopment())
                .climax(request.getClimax())
                .resolution(request.getResolution())
                .status(ConflictStatus.ACTIVE)
                .build();
        return conflictRepository.save(conflict);
    }

    @Transactional(readOnly = true)
    public List<PlotConflictResponse> getConflicts(Long novelId) {
        return conflictRepository.findByNovelIdOrderByCreatedAtDesc(novelId)
                .stream()
                .map(PlotConflictResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PlotConflictDetailResponse getConflict(Long conflictId) {
        PlotConflict conflict = conflictRepository.findById(conflictId)
                .orElseThrow(() -> new ResourceNotFoundException("Conflict not found"));
        
        List<ConflictParticipant> participants = participantRepository.findByConflictId(conflictId);
        List<ConflictChapter> chapters = chapterRepository.findByConflictIdOrderByPhase(conflictId);
        
        return PlotConflictDetailResponse.fromEntity(conflict, participants, chapters);
    }

    @Transactional
    public PlotConflict updateConflict(Long conflictId, ConflictUpdateRequest request) {
        PlotConflict conflict = conflictRepository.findById(conflictId)
                .orElseThrow(() -> new ResourceNotFoundException("Conflict not found"));
        
        conflict.setName(request.getName());
        conflict.setConflictType(request.getConflictType());
        conflict.setIntensity(request.getIntensity());
        conflict.setScope(request.getScope());
        conflict.setCause(request.getCause());
        conflict.setDevelopment(request.getDevelopment());
        conflict.setClimax(request.getClimax());
        conflict.setResolution(request.getResolution());
        conflict.setStatus(request.getStatus());
        
        return conflictRepository.save(conflict);
    }

    public void deleteConflict(Long conflictId) {
        conflictRepository.deleteById(conflictId);
    }

    @Transactional(readOnly = true)
    public ConflictGraphResponse getConflictGraph(Long novelId) {
        List<PlotConflict> conflicts = conflictRepository.findByNovelId(novelId);
        List<ConflictParticipant> participants = participantRepository.findAllByConflictIdIn(
                conflicts.stream().map(PlotConflict::getId).collect(Collectors.toList()));
        
        return ConflictGraphResponse.builder()
                .conflicts(conflicts.stream().map(PlotConflictResponse::fromEntity).collect(Collectors.toList()))
                .participants(participants.stream().map(ConflictParticipantResponse::fromEntity).collect(Collectors.toList()))
                .build();
    }

    public ConflictDetectionResult detectConflictsInChapter(Long chapterId) {
        Chapter chapter = getChapter(chapterId);
        
        String prompt = String.format("""
            请分析以下章节内容，检测其中包含的情节冲突：
            
            章节内容：
            %s
            
            请识别：
            1. 冲突类型（人物 vs 人物/环境/自我/社会）
            2. 冲突强度（低/中/高）
            3. 冲突涉及的角色
            4. 冲突处于哪个阶段（起因/发展/高潮/结局）
            
            以 JSON 格式返回分析结果。
            """, chapter.getContent());
        
        String result = llmAdapter.generate(prompt, GenerationOptions.builder()
                .temperature(0.3)
                .responseFormat("json")
                .build());
        
        return parseConflictDetectionResult(result);
    }

    @Transactional
    public ConflictParticipant addParticipant(Long conflictId, Long characterId, String side) {
        ConflictParticipant participant = ConflictParticipant.builder()
                .conflictId(conflictId)
                .characterId(characterId)
                .side(ParticipantSide.valueOf(side.toUpperCase()))
                .build();
        return participantRepository.save(participant);
    }

    @Transactional
    public ConflictChapter linkChapter(Long conflictId, Long chapterId, String phase) {
        ConflictChapter conflictChapter = ConflictChapter.builder()
                .conflictId(conflictId)
                .chapterId(chapterId)
                .phase(ConflictPhase.valueOf(phase.toUpperCase()))
                .build();
        return chapterRepository.save(conflictChapter);
    }
}

@Service
@RequiredArgsConstructor
public class ForeshadowingService {

    private final ForeshadowingRepository foreshadowingRepository;
    private final LlmAdapter llmAdapter;

    @Transactional
    public Foreshadowing createForeshadowing(Long novelId, ForeshadowingCreateRequest request) {
        Foreshadowing foreshadowing = Foreshadowing.builder()
                .novelId(novelId)
                .name(request.getName())
                .foreshadowingType(request.getForeshadowingType())
                .content(request.getContent())
                .status(ForeshadowingStatus.PLANTED)
                .importance(request.getImportance())
                .plantedChapterId(request.getPlantedChapterId())
                .expectedRevealChapterId(request.getExpectedRevealChapterId())
                .reminderThresholdChapter(request.getReminderThresholdChapter())
                .notes(request.getNotes())
                .build();
        return foreshadowingRepository.save(foreshadowing);
    }

    @Transactional(readOnly = true)
    public List<ForeshadowingResponse> getForeshadowings(Long novelId, String status) {
        List<Foreshadowing> foreshadowings;
        if (status != null) {
            foreshadowings = foreshadowingRepository.findByNovelIdAndStatus(novelId, 
                    ForeshadowingStatus.valueOf(status.toUpperCase()));
        } else {
            foreshadowings = foreshadowingRepository.findByNovelIdOrderByCreatedAtDesc(novelId);
        }
        return foreshadowings.stream()
                .map(ForeshadowingResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ForeshadowingDetailResponse getForeshadowing(Long foreshadowingId) {
        Foreshadowing foreshadowing = foreshadowingRepository.findById(foreshadowingId)
                .orElseThrow(() -> new ResourceNotFoundException("Foreshadowing not found"));
        return ForeshadowingDetailResponse.fromEntity(foreshadowing);
    }

    @Transactional
    public Foreshadowing updateForeshadowing(Long foreshadowingId, ForeshadowingUpdateRequest request) {
        Foreshadowing foreshadowing = foreshadowingRepository.findById(foreshadowingId)
                .orElseThrow(() -> new ResourceNotFoundException("Foreshadowing not found"));
        
        foreshadowing.setName(request.getName());
        foreshadowing.setForeshadowingType(request.getForeshadowingType());
        foreshadowing.setContent(request.getContent());
        foreshadowing.setStatus(request.getStatus());
        foreshadowing.setImportance(request.getImportance());
        foreshadowing.setExpectedRevealChapterId(request.getExpectedRevealChapterId());
        foreshadowing.setActualRevealChapterId(request.getActualRevealChapterId());
        foreshadowing.setReminderThresholdChapter(request.getReminderThresholdChapter());
        foreshadowing.setNotes(request.getNotes());
        
        return foreshadowingRepository.save(foreshadowing);
    }

    public void deleteForeshadowing(Long foreshadowingId) {
        foreshadowingRepository.deleteById(foreshadowingId);
    }

    @Transactional(readOnly = true)
    public ForeshadowingMatrixResponse getForeshadowingMatrix(Long novelId) {
        List<Foreshadowing> foreshadowings = foreshadowingRepository.findByNovelIdOrderByImportanceDesc(novelId);
        return ForeshadowingMatrixResponse.fromEntities(foreshadowings);
    }

    @Transactional
    public void setForeshadowingReminder(Long foreshadowingId, ReminderRequest request) {
        Foreshadowing foreshadowing = foreshadowingRepository.findById(foreshadowingId)
                .orElseThrow(() -> new ResourceNotFoundException("Foreshadowing not found"));
        foreshadowing.setReminderThresholdChapter(request.getReminderThresholdChapter());
        foreshadowingRepository.save(foreshadowing);
    }

    @Transactional(readOnly = true)
    public List<ForeshadowingResponse> detectUnrevealedForeshadowings(Long novelId) {
        return foreshadowingRepository.findByNovelIdAndStatus(novelId, ForeshadowingStatus.PLANTED)
                .stream()
                .map(ForeshadowingResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public String suggestRevealMethod(Long foreshadowingId) {
        Foreshadowing foreshadowing = foreshadowingRepository.findById(foreshadowingId)
                .orElseThrow(() -> new ResourceNotFoundException("Foreshadowing not found"));
        
        String prompt = String.format("""
            请为以下伏笔建议揭示方式：
            
            伏笔名称：%s
            伏笔类型：%s
            伏笔内容：%s
            重要程度：%s
            
            请提供 3 种不同的揭示方式建议，并说明每种方式的优缺点。
            """, foreshadowing.getName(), foreshadowing.getForeshadowingType(), 
                foreshadowing.getContent(), foreshadowing.getImportance());
        
        return llmAdapter.generate(prompt, GenerationOptions.builder()
                .temperature(0.7)
                .maxTokens(500)
                .build());
    }

    @Transactional
    public void plantForeshadowing(Long foreshadowingId, Long chapterId) {
        Foreshadowing foreshadowing = foreshadowingRepository.findById(foreshadowingId)
                .orElseThrow(() -> new ResourceNotFoundException("Foreshadowing not found"));
        foreshadowing.setPlantedChapterId(chapterId);
        foreshadowing.setStatus(ForeshadowingStatus.PLANTED);
        foreshadowingRepository.save(foreshadowing);
    }

    @Transactional
    public void revealForeshadowing(Long foreshadowingId, Long chapterId) {
        Foreshadowing foreshadowing = foreshadowingRepository.findById(foreshadowingId)
                .orElseThrow(() -> new ResourceNotFoundException("Foreshadowing not found"));
        foreshadowing.setActualRevealChapterId(chapterId);
        foreshadowing.setStatus(ForeshadowingStatus.REVEALED);
        foreshadowingRepository.save(foreshadowing);
    }
}

@Service
@RequiredArgsConstructor
public class TimelineService {

    private final TimelineRepository timelineRepository;
    private final TimelineEventRepository eventRepository;
    private final LlmAdapter llmAdapter;

    @Transactional
    public Timeline createTimeline(Long novelId, TimelineCreateRequest request) {
        Timeline timeline = Timeline.builder()
                .novelId(novelId)
                .name(request.getName())
                .timelineType(request.getTimelineType())
                .characterId(request.getCharacterId())
                .description(request.getDescription())
                .build();
        return timelineRepository.save(timeline);
    }

    @Transactional(readOnly = true)
    public List<TimelineResponse> getTimelines(Long novelId) {
        return timelineRepository.findByNovelIdOrderByCreatedAtDesc(novelId)
                .stream()
                .map(TimelineResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public TimelineEvent createEvent(Long timelineId, TimelineEventCreateRequest request) {
        TimelineEvent event = TimelineEvent.builder()
                .timelineId(timelineId)
                .title(request.getTitle())
                .description(request.getDescription())
                .timeType(request.getTimeType())
                .absoluteTime(request.getAbsoluteTime())
                .relativeTimeDescription(request.getRelativeTimeDescription())
                .chapterId(request.getChapterId())
                .sortOrder(request.getSortOrder())
                .build();
        return eventRepository.save(event);
    }

    @Transactional(readOnly = true)
    public TimelineValidationReport validateTimeline(Long timelineId) {
        Timeline timeline = timelineRepository.findById(timelineId)
                .orElseThrow(() -> new ResourceNotFoundException("Timeline not found"));
        
        List<TimelineEvent> events = eventRepository.findByTimelineIdOrderBySortOrder(timelineId);
        
        // 校验时间线逻辑
        List<String> issues = new ArrayList<>();
        for (int i = 0; i < events.size() - 1; i++) {
            TimelineEvent current = events.get(i);
            TimelineEvent next = events.get(i + 1);
            
            if (current.getTimeType() == TimeType.ABSOLUTE && next.getTimeType() == TimeType.ABSOLUTE) {
                if (current.getAbsoluteTime().isAfter(next.getAbsoluteTime())) {
                    issues.add(String.format("时间顺序错误：%s 晚于 %s", current.getTitle(), next.getTitle()));
                }
            }
        }
        
        return TimelineValidationReport.builder()
                .timelineId(timelineId)
                .isValid(issues.isEmpty())
                .issues(issues)
                .build();
    }

    @Transactional(readOnly = true)
    public TimelineVisualizationResponse getVisualizationData(Long novelId) {
        List<Timeline> timelines = timelineRepository.findByNovelId(novelId);
        List<TimelineEvent> allEvents = new ArrayList<>();
        
        for (Timeline timeline : timelines) {
            allEvents.addAll(eventRepository.findByTimelineIdOrderBySortOrder(timeline.getId()));
        }
        
        return TimelineVisualizationResponse.builder()
                .timelines(timelines.stream().map(TimelineResponse::fromEntity).collect(Collectors.toList()))
                .events(allEvents.stream().map(TimelineEventResponse::fromEntity).collect(Collectors.toList()))
                .build();
    }

    @Transactional(readOnly = true)
    public TimelineComparisonResponse compareCharacterTimelines(List<Long> characterIds) {
        List<Timeline> characterTimelines = timelineRepository.findByCharacterIdIn(characterIds);
        // 实现多角色时间线对比逻辑
        return TimelineComparisonResponse.builder().build();
    }
}

@Service
@RequiredArgsConstructor
public class InfoBoundaryService {

    private final InfoBoundaryRepository boundaryRepository;
    private final InfoSharingRepository sharingRepository;
    private final InfoLeakEventRepository leakRepository;
    private final LlmAdapter llmAdapter;

    @Transactional
    public CharacterInfoBoundary setBoundary(Long characterId, InfoBoundaryCreateRequest request) {
        CharacterInfoBoundary boundary = CharacterInfoBoundary.builder()
                .characterId(characterId)
                .infoType(request.getInfoType())
                .infoContent(request.getInfoContent())
                .infoStatus(request.getInfoStatus())
                .acquiredAt(request.getAcquiredAt())
                .source(request.getSource())
                .build();
        return boundaryRepository.save(boundary);
    }

    @Transactional(readOnly = true)
    public List<CharacterInfoBoundaryResponse> getBoundaries(Long characterId) {
        return boundaryRepository.findByCharacterIdOrderByCreatedAtDesc(characterId)
                .stream()
                .map(CharacterInfoBoundaryResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public InfoBoundaryMatrixResponse getBoundaryMatrix(Long novelId) {
        // 获取小说下所有角色的信息边界
        return InfoBoundaryMatrixResponse.builder().build();
    }

    @Transactional
    public InfoSharing shareInfo(InfoSharingCreateRequest request) {
        InfoSharing sharing = InfoSharing.builder()
                .fromCharacterId(request.getFromCharacterId())
                .toCharacterId(request.getToCharacterId())
                .infoBoundaryId(request.getInfoBoundaryId())
                .method(request.getMethod())
                .build();
        return sharingRepository.save(sharing);
    }

    @Transactional
    public InfoLeakEvent recordLeak(InfoLeakCreateRequest request) {
        InfoLeakEvent leak = InfoLeakEvent.builder()
                .infoBoundaryId(request.getInfoBoundaryId())
                .leakChapterId(request.getLeakChapterId())
                .leakedToCharacterId(request.getLeakedToCharacterId())
                .consequences(request.getConsequences())
                .build();
        return leakRepository.save(leak);
    }

    public InfoBoundaryValidationReport validateChapterBoundaries(Long chapterId) {
        Chapter chapter = getChapter(chapterId);
        
        String prompt = String.format("""
            请校验以下章节内容是否符合角色的信息边界设定：
            
            章节内容：
            %s
            
            检查是否有角色知道了它不应该知道的信息（"未卜先知"问题）。
            
            以 JSON 格式返回校验结果。
            """, chapter.getContent());
        
        String result = llmAdapter.generate(prompt, GenerationOptions.builder()
                .temperature(0.3)
                .responseFormat("json")
                .build());
        
        return parseValidationReport(result);
    }
}

@Service
@RequiredArgsConstructor
public class InterestService {

    private final InterestRepository interestRepository;
    private final InterestRelationRepository relationRepository;
    private final LlmAdapter llmAdapter;

    @Transactional
    public CharacterInterest createInterest(Long characterId, InterestCreateRequest request) {
        CharacterInterest interest = CharacterInterest.builder()
                .characterId(characterId)
                .interestType(request.getInterestType())
                .name(request.getName())
                .description(request.getDescription())
                .priority(request.getPriority())
                .isAchieved(false)
                .build();
        return interestRepository.save(interest);
    }

    @Transactional
    public CharacterInterestRelation createInterestRelation(InterestRelationCreateRequest request) {
        CharacterInterestRelation relation = CharacterInterestRelation.builder()
                .character1Id(request.getCharacter1Id())
                .character2Id(request.getCharacter2Id())
                .relationType(request.getRelationType())
                .strength(request.getStrength())
                .stability(request.getStability())
                .description(request.getDescription())
                .conflictId(request.getConflictId())
                .build();
        return relationRepository.save(relation);
    }

    @Transactional(readOnly = true)
    public InterestGraphResponse getInterestGraph(Long novelId) {
        // 获取小说的利益关系图谱
        return InterestGraphResponse.builder().build();
    }

    public BehaviorAnalysisResult analyzeCharacterBehavior(Long characterId, Long chapterId) {
        Chapter chapter = getChapter(chapterId);
        List<CharacterInterest> interests = interestRepository.findByCharacterId(characterId);
        
        String prompt = String.format("""
            请分析以下角色的行为是否符合其利益诉求：
            
            角色利益诉求：
            %s
            
            章节内容：
            %s
            
            分析角色行为是否与其利益诉求一致，如不一致请说明原因。
            
            以 JSON 格式返回分析结果。
            """, interests.toString(), chapter.getContent());
        
        String result = llmAdapter.generate(prompt, GenerationOptions.builder()
                .temperature(0.3)
                .responseFormat("json")
                .build());
        
        return parseBehaviorAnalysis(result);
    }
}
```

### 4.5 Repository 设计

```java
/**
 * 情节冲突 Repository
 */
public interface PlotConflictRepository extends JpaRepository<PlotConflict, Long> {
    List<PlotConflict> findByNovelIdOrderByCreatedAtDesc(Long novelId);
    
    List<PlotConflict> findByNovelIdAndStatus(Long novelId, ConflictStatus status);
    
    void deleteByNovelId(Long novelId);
}

/**
 * 冲突参与方 Repository
 */
public interface ConflictParticipantRepository extends JpaRepository<ConflictParticipant, Long> {
    List<ConflictParticipant> findByConflictId(Long conflictId);
    
    List<ConflictParticipant> findAllByConflictIdIn(List<Long> conflictIds);
    
    void deleteByConflictId(Long conflictId);
}

/**
 * 冲突章节关联 Repository
 */
public interface ConflictChapterRepository extends JpaRepository<ConflictChapter, Long> {
    List<ConflictChapter> findByConflictIdOrderByPhase(Long conflictId);
    
    void deleteByConflictId(Long conflictId);
}

/**
 * 伏笔 Repository
 */
public interface ForeshadowingRepository extends JpaRepository<Foreshadowing, Long> {
    List<Foreshadowing> findByNovelIdOrderByCreatedAtDesc(Long novelId);
    
    List<Foreshadowing> findByNovelIdAndStatusOrderByImportanceDesc(Long novelId, ForeshadowingStatus status);
    
    List<Foreshadowing> findByNovelIdOrderByImportanceDesc(Long novelId);
    
    void deleteByNovelId(Long novelId);
}

/**
 * 时间线 Repository
 */
public interface TimelineRepository extends JpaRepository<Timeline, Long> {
    List<Timeline> findByNovelIdOrderByCreatedAtDesc(Long novelId);
    
    List<Timeline> findByNovelIdAndTimelineType(Long novelId, TimelineType type);
    
    List<Timeline> findByCharacterIdIn(List<Long> characterIds);
    
    void deleteByNovelId(Long novelId);
}

/**
 * 时间事件 Repository
 */
public interface TimelineEventRepository extends JpaRepository<TimelineEvent, Long> {
    List<TimelineEvent> findByTimelineIdOrderBySortOrder(Long timelineId);
    
    void deleteByTimelineId(Long timelineId);
}

/**
 * 角色信息边界 Repository
 */
public interface InfoBoundaryRepository extends JpaRepository<CharacterInfoBoundary, Long> {
    List<CharacterInfoBoundary> findByCharacterIdOrderByCreatedAtDesc(Long characterId);
    
    void deleteByCharacterId(Long characterId);
}

/**
 * 信息共享关系 Repository
 */
public interface InfoSharingRepository extends JpaRepository<InfoSharing, Long> {
    List<InfoSharing> findByFromCharacterIdAndToCharacterId(Long fromId, Long toId);
    
    void deleteByInfoBoundaryId(Long boundaryId);
}

/**
 * 信息泄露事件 Repository
 */
public interface InfoLeakEventRepository extends JpaRepository<InfoLeakEvent, Long> {
    List<InfoLeakEvent> findByInfoBoundaryId(Long boundaryId);
    
    void deleteByInfoBoundaryId(Long boundaryId);
}

/**
 * 角色利益诉求 Repository
 */
public interface InterestRepository extends JpaRepository<CharacterInterest, Long> {
    List<CharacterInterest> findByCharacterIdOrderByPriorityDesc(Long characterId);
    
    void deleteByCharacterId(Long characterId);
}

/**
 * 角色利益关系 Repository
 */
public interface InterestRelationRepository extends JpaRepository<CharacterInterestRelation, Long> {
    List<CharacterInterestRelation> findByCharacter1IdOrCharacter2Id(Long character1Id, Long character2Id);
    
    void deleteByCharacter1IdOrCharacter2Id(Long character1Id, Long character2Id);
}
```

### 4.6 DTO 设计（关键示例）

```java
/**
 * 冲突创建请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConflictCreateRequest {
    
    @NotBlank(message = "冲突名称不能为空")
    private String name;
    
    @NotNull(message = "冲突类型不能为空")
    private ConflictType conflictType;
    
    @Builder.Default
    private IntensityLevel intensity = IntensityLevel.MEDIUM;
    
    @Builder.Default
    private ScopeLevel scope = ScopeLevel.LOCAL;
    
    private String cause;
    private String development;
    private String climax;
    private String resolution;
}

/**
 * 冲突响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlotConflictResponse {
    private Long id;
    private Long novelId;
    private String name;
    private ConflictType conflictType;
    private IntensityLevel intensity;
    private ScopeLevel scope;
    private ConflictStatus status;
    private LocalDateTime createdAt;
    
    public static PlotConflictResponse fromEntity(PlotConflict conflict) {
        return PlotConflictResponse.builder()
                .id(conflict.getId())
                .novelId(conflict.getNovelId())
                .name(conflict.getName())
                .conflictType(conflict.getConflictType())
                .intensity(conflict.getIntensity())
                .scope(conflict.getScope())
                .status(conflict.getStatus())
                .createdAt(conflict.getCreatedAt())
                .build();
    }
}

/**
 * 冲突图谱响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConflictGraphResponse {
    private List<PlotConflictResponse> conflicts;
    private List<ConflictParticipantResponse> participants;
}

// ... 其他 DTO 类似设计
```

---

## 5. 错误处理

### 5.1 业务错误

| 异常类型 | HTTP 状态码 | 错误码 | 说明 |
|----------|-----------|--------|------|
| ResourceNotFoundException | 404 | RESOURCE_NOT_FOUND | 资源不存在 |
| InvalidTimelineException | 400 | INVALID_TIMELINE | 时间线逻辑错误 |
| ForeshadowingAlreadyRevealedException | 409 | FORESHADOWING_ALREADY_REVEALED | 伏笔已揭示 |
| InfoBoundaryViolationException | 400 | INFO_BOUNDARY_VIOLATION | 信息边界违规 |

---

## 6. 验收标准

### 6.1 功能验收
- [ ] 可创建、编辑、删除情节冲突
- [ ] 可查看冲突图谱
- [ ] 可创建、编辑、删除伏笔
- [ ] 可查看伏笔矩阵
- [ ] AI 可检测未揭示伏笔
- [ ] 可创建时间线和事件
- [ ] 可校验时间线一致性
- [ ] 可设置角色信息边界
- [ ] 可查看信息边界矩阵
- [ ] 可创建角色利益关系
- [ ] 可查看利益关系图谱

### 6.2 性能验收
- [ ] 冲突图谱加载 < 3 秒
- [ ] 伏笔矩阵加载 < 2 秒
- [ ] 时间线可视化 < 3 秒

### 6.3 安全验收
- [ ] JWT 认证正常
- [ ] 只能访问自己小说的数据
