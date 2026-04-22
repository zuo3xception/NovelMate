# NovelMate 缺失功能实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现 NovelMate 项目 22 项缺失功能，包括 AI 分析服务、情节工具增强、角色管理完善等。

**Architecture:** 创建统一的 AIAnalysisService 处理所有分析类 AI 功能，扩展现有服务增加新功能，遵循 Spring Boot 分层架构（Domain → Infrastructure → Application → Interfaces）。

**Tech Stack:** Spring Boot 3.2, Spring Data JPA, MySQL 8.0, LlmClient 接口, MinIO, Apache POI, epublib

---

## 文件结构概览

### 新增文件

```
novelmate-domain/src/main/java/com/myagent/novelmate/domain/
├── analysis/
│   ├── AIAnalysisResult.java
│   ├── ChapterInstantAnalysis.java
│   └── CharacterArcAnalysis.java
├── backup/
│   └── BackupRecord.java
├── character/
│   └── CharacterAppearance.java
├── inspiration/
│   └── InspirationLink.java
└── system/
    └── ArtifactRecipe.java

novelmate-infrastructure/src/main/java/com/myagent/novelmate/infrastructure/repository/
├── AIAnalysisResultRepository.java
├── ChapterInstantAnalysisRepository.java
├── CharacterArcAnalysisRepository.java
├── BackupRecordRepository.java
├── CharacterAppearanceRepository.java
├── InspirationLinkRepository.java
└── ArtifactRecipeRepository.java

novelmate-application/src/main/java/com/myagent/novelmate/application/service/
├── AIAnalysisService.java
├── BackupService.java
├── AvatarService.java
└── VisualizationService.java

novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/
├── ForeshadowingAlertResponse.java
├── DetectForeshadowingRequest.java
├── InfoBoundaryViolationResponse.java
├── ValidateBehaviorRequest.java
├── ViolationDetail.java
├── ExtractedCharacterResponse.java
├── OutlineSuggestionResponse.java
├── OutlineSuggestionRequest.java
├── OutlineOptimizationResponse.java
├── OutlineOptimizeRequest.java
├── BattleSceneResponse.java
├── BattleSceneRequest.java
├── BreakthroughSceneResponse.java
├── BreakthroughSceneRequest.java
├── ConflictDetectionResponse.java
├── ForeshadowingRevealSuggestionResponse.java
├── InterestAnalysisResponse.java
├── ChapterInstantAnalysisResponse.java
├── CharacterArcAnalysisResponse.java
├── ReferenceWorkMatchResponse.java
├── EnhancementLevel.java
├── CalendarHeatmapResponse.java
├── BackupResponse.java
├── WorldRelationGraphResponse.java
├── GraphNode.java
├── GraphEdge.java
├── AppearanceCreateRequest.java
├── CharacterAppearanceResponse.java
├── ArtifactRecipeResponse.java
├── ArtifactRecipeCreateRequest.java
├── QuickCaptureRequest.java
├── InspirationLinkRequest.java
└── InspirationRecommendationResponse.java

novelmate-interfaces/src/main/java/com/myagent/novelmate/interfaces/controller/
├── AIAnalysisController.java
├── BackupController.java
├── AvatarController.java
└── VisualizationController.java

novelmate-infrastructure/src/main/resources/db/migration/
└── V20260407__missing_features_tables.sql
```

### 修改文件

```
novelmate-application/src/main/java/com/myagent/novelmate/application/service/
├── AIGenerationService.java      # 增加强度调节、参考匹配
├── CharacterService.java          # 增加出场记录
├── OutlineService.java            # 增加 AI 调用
├── ImportService.java             # 增加 EPUB/DOCX
└── InspirationService.java        # 增加完整功能

novelmate-domain/src/main/java/com/myagent/novelmate/domain/inspiration/Inspiration.java
├── EnhancementRequest.java        # 增加 level 字段
```

---

## Phase 1: 基础设施层

### Task 1.1: 创建 Domain 实体 - 分析模块

**Files:**
- Create: `novelmate-domain/src/main/java/com/myagent/novelmate/domain/analysis/AIAnalysisResult.java`
- Create: `novelmate-domain/src/main/java/com/myagent/novelmate/domain/analysis/ChapterInstantAnalysis.java`
- Create: `novelmate-domain/src/main/java/com/myagent/novelmate/domain/analysis/CharacterArcAnalysis.java`

- [ ] **Step 1: 创建 AIAnalysisResult 实体**

```java
package com.myagent.novelmate.domain.analysis;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import java.time.Instant;

@Entity
@Table(name = "ai_analysis_results", indexes = {
    @Index(name = "idx_aar_novel_id", columnList = "novel_id"),
    @Index(name = "idx_aar_type", columnList = "analysis_type")
})
@Comment("AI分析结果通用表")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIAnalysisResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("结果ID")
    private Long id;

    @Column(name = "novel_id")
    @Comment("小说ID")
    private Long novelId;

    @Column(name = "chapter_id")
    @Comment("章节ID（可选）")
    private Long chapterId;

    @Column(name = "analysis_type", length = 50, nullable = false)
    @Comment("分析类型：FORESHADOWING_DETECT, CONFLICT_DETECT, BEHAVIOR_VALIDATE等")
    private String analysisType;

    @Column(columnDefinition = "TEXT")
    @Comment("分析输入数据 JSON")
    private String inputJson;

    @Column(columnDefinition = "TEXT")
    @Comment("分析结果 JSON")
    private String resultJson;

    @Column(name = "model_name", length = 100)
    @Comment("使用的模型名称")
    private String modelName;

    @Column(name = "tokens_used")
    @Comment("消耗的 token 数")
    private Integer tokensUsed;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
```

- [ ] **Step 2: 创建 ChapterInstantAnalysis 实体**

```java
package com.myagent.novelmate.domain.analysis;

import com.myagent.novelmate.domain.chapter.Chapter;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "chapter_instant_analyses")
@Comment("章节即时分析结果")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChapterInstantAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("分析ID")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id", unique = true, nullable = false)
    @Comment("关联章节")
    private Chapter chapter;

    @Column(name = "plot_pace_score", precision = 5, scale = 2)
    @Comment("情节节奏评分 0-100")
    private BigDecimal plotPaceScore;

    @Column(name = "emotional_intensity_score", precision = 5, scale = 2)
    @Comment("情感强度评分 0-100")
    private BigDecimal emotionalIntensityScore;

    @Column(columnDefinition = "TEXT")
    @Comment("节奏分析详情")
    private String paceAnalysis;

    @Column(columnDefinition = "TEXT")
    @Comment("情感曲线数据 JSON")
    private String emotionalCurve;

    @Column(columnDefinition = "TEXT")
    @Comment("改进建议")
    private String suggestions;

    @Column(name = "analyzed_at")
    @Comment("分析时间")
    private Instant analyzedAt;

    @Column(name = "model_name", length = 100)
    @Comment("使用的模型")
    private String modelName;

    @PrePersist
    protected void onCreate() {
        analyzedAt = Instant.now();
    }
}
```

- [ ] **Step 3: 创建 CharacterArcAnalysis 实体**

```java
package com.myagent.novelmate.domain.analysis;

import com.myagent.novelmate.domain.character.Character;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import java.time.Instant;

@Entity
@Table(name = "character_arc_analyses", indexes = {
    @Index(name = "idx_caa_character_id", columnList = "character_id")
})
@Comment("角色弧光分析")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CharacterArcAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("分析ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    @Comment("关联角色")
    private Character character;

    @Column(name = "arc_type", columnDefinition = "TEXT")
    @Comment("弧光类型：成长型、堕落型、平坦型、复杂型")
    private String arcType;

    @Column(name = "initial_state", columnDefinition = "TEXT")
    @Comment("初始状态描述")
    private String initialState;

    @Column(columnDefinition = "TEXT")
    @Comment("转折点 JSON 数组")
    private String turningPoints;

    @Column(name = "final_state", columnDefinition = "TEXT")
    @Comment("最终状态描述")
    private String finalState;

    @Column(columnDefinition = "TEXT")
    @Comment("成长轨迹分析")
    private String growthAnalysis;

    @Column(name = "key_events", columnDefinition = "TEXT")
    @Comment("关键变化事件 JSON 数组")
    private String keyEvents;

    @Column(name = "analyzed_at")
    @Comment("分析时间")
    private Instant analyzedAt;

    @PrePersist
    protected void onCreate() {
        analyzedAt = Instant.now();
    }
}
```

- [ ] **Step 4: 提交**

```bash
git add novelmate-domain/src/main/java/com/myagent/novelmate/domain/analysis/
git commit -m "feat(domain): add analysis entities for AI analysis features"
```

---

### Task 1.2: 创建 Domain 实体 - 其他模块

**Files:**
- Create: `novelmate-domain/src/main/java/com/myagent/novelmate/domain/backup/BackupRecord.java`
- Create: `novelmate-domain/src/main/java/com/myagent/novelmate/domain/character/CharacterAppearance.java`
- Create: `novelmate-domain/src/main/java/com/myagent/novelmate/domain/inspiration/InspirationLink.java`
- Create: `novelmate-domain/src/main/java/com/myagent/novelmate/domain/system/ArtifactRecipe.java`

- [ ] **Step 1: 创建 BackupRecord 实体**

```java
package com.myagent.novelmate.domain.backup;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import java.time.Instant;

@Entity
@Table(name = "backup_records", indexes = {
    @Index(name = "idx_br_user_id", columnList = "user_id")
})
@Comment("备份记录表")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BackupRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("记录ID")
    private Long id;

    @Column(name = "user_id", nullable = false)
    @Comment("用户ID")
    private Long userId;

    @Column(name = "file_name", length = 255, nullable = false)
    @Comment("备份文件名")
    private String fileName;

    @Column(name = "file_size")
    @Comment("文件大小（字节）")
    private Long fileSize;

    @Column
    @Comment("是否加密")
    @Builder.Default
    private Boolean encrypted = true;

    @Column(name = "backup_type", length = 20)
    @Comment("备份类型：FULL, PARTIAL")
    @Builder.Default
    private String backupType = "FULL";

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
```

- [ ] **Step 2: 创建 CharacterAppearance 实体**

```java
package com.myagent.novelmate.domain.character;

import com.myagent.novelmate.domain.chapter.Chapter;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import java.time.Instant;

@Entity
@Table(name = "character_appearances", indexes = {
    @Index(name = "idx_ca_character_id", columnList = "character_id"),
    @Index(name = "idx_ca_chapter_id", columnList = "chapter_id")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_ca_character_chapter", columnNames = {"character_id", "chapter_id"})
})
@Comment("角色出场记录")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CharacterAppearance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("记录ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    @Comment("角色")
    private Character character;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id", nullable = false)
    @Comment("章节")
    private Chapter chapter;

    @Column(name = "appearance_type", length = 20)
    @Comment("出场类型：MAIN-主角, SUPPORTING-配角, MENTIONED-提及")
    private String appearanceType;

    @Column(columnDefinition = "TEXT")
    @Comment("出场情节概要")
    private String plotSummary;

    @Column(name = "appearance_count")
    @Comment("出场次数（章节内）")
    private Integer appearanceCount;

    @Column(name = "key_actions", columnDefinition = "TEXT")
    @Comment("关键对话/行为摘要")
    private String keyActions;

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
```

- [ ] **Step 3: 创建 InspirationLink 实体**

```java
package com.myagent.novelmate.domain.inspiration;

import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.novel.Novel;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import java.time.Instant;

@Entity
@Table(name = "inspiration_links", indexes = {
    @Index(name = "idx_il_inspiration_id", columnList = "inspiration_id"),
    @Index(name = "idx_il_novel_id", columnList = "novel_id")
})
@Comment("灵感关联表")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InspirationLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("关联ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inspiration_id", nullable = false)
    @Comment("灵感")
    private Inspiration inspiration;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id")
    @Comment("关联小说")
    private Novel novel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id")
    @Comment("关联章节")
    private Chapter chapter;

    @Column(name = "link_type", length = 20)
    @Comment("关联类型：MAIN-主要, SECONDARY-次要, POTENTIAL-潜在")
    @Builder.Default
    private String linkType = "MAIN";

    @Column(name = "created_at", updatable = false)
    @Comment("创建时间")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
```

- [ ] **Step 4: 创建 ArtifactRecipe 实体**

```java
package com.myagent.novelmate.domain.system;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;
import java.time.Instant;

@Entity
@Table(name = "artifact_recipes", indexes = {
    @Index(name = "idx_ar_artifact_id", columnList = "artifact_id")
})
@Comment("法宝炼制配方")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArtifactRecipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("配方ID")
    private Long id;

    @Column(name = "artifact_id", nullable = false)
    @Comment("法宝ID")
    private Long artifactId;

    @Column(name = "novel_id", nullable = false)
    @Comment("小说ID")
    private Long novelId;

    @Column(columnDefinition = "TEXT")
    @Comment("炼制方法描述")
    private String method;

    @Column(columnDefinition = "TEXT")
    @Comment("材料需求 JSON 数组")
    private String materials;

    @Column(columnDefinition = "TEXT")
    @Comment("炼制步骤 JSON 数组")
    private String steps;

    @Column(name = "required_days")
    @Comment("所需时间（天）")
    private Integer requiredDays;

    @Column(name = "success_rate")
    @Comment("成功率（百分比）")
    private Integer successRate;

    @Column(columnDefinition = "TEXT")
    @Comment("失败后果")
    private String failureConsequence;

    @Column(columnDefinition = "TEXT")
    @Comment("前置条件")
    private String prerequisites;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
```

- [ ] **Step 5: 提交**

```bash
git add novelmate-domain/src/main/java/com/myagent/novelmate/domain/backup/
git add novelmate-domain/src/main/java/com/myagent/novelmate/domain/character/CharacterAppearance.java
git add novelmate-domain/src/main/java/com/myagent/novelmate/domain/inspiration/InspirationLink.java
git add novelmate-domain/src/main/java/com/myagent/novelmate/domain/system/ArtifactRecipe.java
git commit -m "feat(domain): add backup, character appearance, inspiration link and artifact recipe entities"
```

---

### Task 1.3: 创建 Repository 接口

**Files:**
- Create: `novelmate-infrastructure/src/main/java/com/myagent/novelmate/infrastructure/repository/AIAnalysisResultRepository.java`
- Create: `novelmate-infrastructure/src/main/java/com/myagent/novelmate/infrastructure/repository/ChapterInstantAnalysisRepository.java`
- Create: `novelmate-infrastructure/src/main/java/com/myagent/novelmate/infrastructure/repository/CharacterArcAnalysisRepository.java`
- Create: `novelmate-infrastructure/src/main/java/com/myagent/novelmate/infrastructure/repository/BackupRecordRepository.java`
- Create: `novelmate-infrastructure/src/main/java/com/myagent/novelmate/infrastructure/repository/CharacterAppearanceRepository.java`
- Create: `novelmate-infrastructure/src/main/java/com/myagent/novelmate/infrastructure/repository/InspirationLinkRepository.java`
- Create: `novelmate-infrastructure/src/main/java/com/myagent/novelmate/infrastructure/repository/ArtifactRecipeRepository.java`

- [ ] **Step 1: 创建 AI 分析相关 Repository**

```java
// AIAnalysisResultRepository.java
package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.analysis.AIAnalysisResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AIAnalysisResultRepository extends JpaRepository<AIAnalysisResult, Long> {
    List<AIAnalysisResult> findByNovelIdOrderByCreatedAtDesc(Long novelId);
    List<AIAnalysisResult> findByNovelIdAndAnalysisTypeOrderByCreatedAtDesc(Long novelId, String analysisType);
    List<AIAnalysisResult> findByChapterIdOrderByCreatedAtDesc(Long chapterId);
}

// ChapterInstantAnalysisRepository.java
package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.analysis.ChapterInstantAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ChapterInstantAnalysisRepository extends JpaRepository<ChapterInstantAnalysis, Long> {
    Optional<ChapterInstantAnalysis> findByChapterId(Long chapterId);
    void deleteByChapterId(Long chapterId);
}

// CharacterArcAnalysisRepository.java
package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.analysis.CharacterArcAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CharacterArcAnalysisRepository extends JpaRepository<CharacterArcAnalysis, Long> {
    Optional<CharacterArcAnalysis> findByCharacterId(Long characterId);
    void deleteByCharacterId(Long characterId);
}
```

- [ ] **Step 2: 创建其他 Repository**

```java
// BackupRecordRepository.java
package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.backup.BackupRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BackupRecordRepository extends JpaRepository<BackupRecord, Long> {
    List<BackupRecord> findByUserIdOrderByCreatedAtDesc(Long userId);
}

// CharacterAppearanceRepository.java
package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.character.CharacterAppearance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CharacterAppearanceRepository extends JpaRepository<CharacterAppearance, Long> {
    List<CharacterAppearance> findByCharacterIdOrderByChapterId(Long characterId);
    List<CharacterAppearance> findByChapterId(Long chapterId);
    Optional<CharacterAppearance> findByCharacterIdAndChapterId(Long characterId, Long chapterId);
    void deleteByCharacterId(Long characterId);

    @Query("SELECT ca FROM CharacterAppearance ca WHERE ca.character.novel.id = :novelId ORDER BY ca.chapter.number")
    List<CharacterAppearance> findByNovelIdOrderByChapterNumber(Long novelId);
}

// InspirationLinkRepository.java
package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.inspiration.InspirationLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InspirationLinkRepository extends JpaRepository<InspirationLink, Long> {
    List<InspirationLink> findByInspirationId(Long inspirationId);
    List<InspirationLink> findByNovelId(Long novelId);
    void deleteByInspirationId(Long inspirationId);
}

// ArtifactRecipeRepository.java
package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.system.ArtifactRecipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ArtifactRecipeRepository extends JpaRepository<ArtifactRecipe, Long> {
    Optional<ArtifactRecipe> findByArtifactId(Long artifactId);
    void deleteByArtifactId(Long artifactId);
}
```

- [ ] **Step 3: 提交**

```bash
git add novelmate-infrastructure/src/main/java/com/myagent/novelmate/infrastructure/repository/
git commit -m "feat(infra): add repositories for new domain entities"
```

---

### Task 1.4: 创建数据库迁移脚本

**Files:**
- Create: `novelmate-infrastructure/src/main/resources/db/migration/V20260407__missing_features_tables.sql`

- [ ] **Step 1: 创建迁移 SQL**

```sql
-- V20260407__missing_features_tables.sql

-- AI 分析结果表
CREATE TABLE IF NOT EXISTS ai_analysis_results (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    novel_id BIGINT,
    chapter_id BIGINT,
    analysis_type VARCHAR(50) NOT NULL,
    input_json TEXT,
    result_json TEXT,
    model_name VARCHAR(100),
    tokens_used INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_aar_novel_id (novel_id),
    INDEX idx_aar_type (analysis_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI分析结果表';

-- 章节即时分析表
CREATE TABLE IF NOT EXISTS chapter_instant_analyses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    chapter_id BIGINT UNIQUE NOT NULL,
    plot_pace_score DECIMAL(5,2),
    emotional_intensity_score DECIMAL(5,2),
    pace_analysis TEXT,
    emotional_curve TEXT,
    suggestions TEXT,
    analyzed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    model_name VARCHAR(100),
    FOREIGN KEY (chapter_id) REFERENCES chapters(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='章节即时分析表';

-- 角色弧光分析表
CREATE TABLE IF NOT EXISTS character_arc_analyses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    character_id BIGINT NOT NULL,
    arc_type TEXT,
    initial_state TEXT,
    turning_points TEXT,
    final_state TEXT,
    growth_analysis TEXT,
    key_events TEXT,
    analyzed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (character_id) REFERENCES characters(id) ON DELETE CASCADE,
    INDEX idx_caa_character_id (character_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色弧光分析表';

-- 备份记录表
CREATE TABLE IF NOT EXISTS backup_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_size BIGINT,
    encrypted BOOLEAN DEFAULT TRUE,
    backup_type VARCHAR(20) DEFAULT 'FULL',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_br_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='备份记录表';

-- 角色出场记录表
CREATE TABLE IF NOT EXISTS character_appearances (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    character_id BIGINT NOT NULL,
    chapter_id BIGINT NOT NULL,
    appearance_type VARCHAR(20),
    plot_summary TEXT,
    appearance_count INT,
    key_actions TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (character_id) REFERENCES characters(id) ON DELETE CASCADE,
    FOREIGN KEY (chapter_id) REFERENCES chapters(id) ON DELETE CASCADE,
    UNIQUE KEY uk_ca_character_chapter (character_id, chapter_id),
    INDEX idx_ca_character_id (character_id),
    INDEX idx_ca_chapter_id (chapter_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色出场记录表';

-- 灵感关联表
CREATE TABLE IF NOT EXISTS inspiration_links (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    inspiration_id BIGINT NOT NULL,
    novel_id BIGINT,
    chapter_id BIGINT,
    link_type VARCHAR(20) DEFAULT 'MAIN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (inspiration_id) REFERENCES inspirations(id) ON DELETE CASCADE,
    FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE SET NULL,
    FOREIGN KEY (chapter_id) REFERENCES chapters(id) ON DELETE SET NULL,
    INDEX idx_il_inspiration_id (inspiration_id),
    INDEX idx_il_novel_id (novel_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='灵感关联表';

-- 法宝炼制配方表
CREATE TABLE IF NOT EXISTS artifact_recipes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    artifact_id BIGINT NOT NULL,
    novel_id BIGINT NOT NULL,
    method TEXT,
    materials TEXT,
    steps TEXT,
    required_days INT,
    success_rate INT,
    failure_consequence TEXT,
    prerequisites TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (artifact_id) REFERENCES artifacts(id) ON DELETE CASCADE,
    FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE,
    INDEX idx_ar_artifact_id (artifact_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='法宝炼制配方表';

-- 修改灵感表增加字段
ALTER TABLE inspirations
ADD COLUMN IF NOT EXISTS content TEXT,
ADD COLUMN IF NOT EXISTS inspiration_type VARCHAR(20),
ADD COLUMN IF NOT EXISTS tags VARCHAR(500),
ADD COLUMN IF NOT EXISTS novel_id BIGINT,
ADD COLUMN IF NOT EXISTS chapter_id BIGINT,
ADD COLUMN IF NOT EXISTS relevance_score DOUBLE;

-- 添加外键约束（如果不存在）
ALTER TABLE inspirations
ADD CONSTRAINT fk_inspirations_novel FOREIGN KEY IF NOT EXISTS (novel_id) REFERENCES novels(id) ON DELETE SET NULL,
ADD CONSTRAINT fk_inspirations_chapter FOREIGN KEY IF NOT EXISTS (chapter_id) REFERENCES chapters(id) ON DELETE SET NULL;
```

- [ ] **Step 2: 提交**

```bash
git add novelmate-infrastructure/src/main/resources/db/migration/V20260407__missing_features_tables.sql
git commit -m "feat(db): add migration script for missing features tables"
```

---

## Phase 2: P0 功能 - AI 分析服务

### Task 2.1: 创建 AI 分析 DTO

**Files:**
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/ForeshadowingAlertResponse.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/DetectForeshadowingRequest.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/InfoBoundaryViolationResponse.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/ValidateBehaviorRequest.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/ViolationDetail.java`

- [ ] **Step 1: 创建伏笔检测相关 DTO**

```java
// DetectForeshadowingRequest.java
package com.myagent.novelmate.application.dto.analysis;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record DetectForeshadowingRequest(
    @Min(1) @Max(20)
    Integer analyzeChapterCount
) {
    public DetectForeshadowingRequest {
        if (analyzeChapterCount == null) {
            analyzeChapterCount = 5;
        }
    }
}

// ForeshadowingAlertResponse.java
package com.myagent.novelmate.application.dto.analysis;

public record ForeshadowingAlertResponse(
    Long foreshadowingId,
    String foreshadowingName,
    String alertLevel,           // high, medium, low
    String reason,
    Integer suggestedChapter,
    String revealSuggestion,
    Integer chaptersSincePlanted
) {}

// ViolationDetail.java
package com.myagent.novelmate.application.dto.analysis;

public record ViolationDetail(
    String type,           // used_unknown, missed_known
    String infoType,
    String description,
    String suggestion
) {}

// InfoBoundaryViolationResponse.java
package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

public record InfoBoundaryViolationResponse(
    Long characterId,
    String characterName,
    List<ViolationDetail> violations,
    boolean hasViolation
) {}

// ValidateBehaviorRequest.java
package com.myagent.novelmate.application.dto.analysis;

public record ValidateBehaviorRequest(
    Long chapterId
) {}
```

- [ ] **Step 2: 提交**

```bash
git add novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/
git commit -m "feat(dto): add AI analysis DTOs for P0 features"
```

---

### Task 2.2: 创建 AIAnalysisService 核心

**Files:**
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/service/AIAnalysisService.java`

- [ ] **Step 1: 创建 AIAnalysisService 基础结构和伏笔检测方法**

```java
package com.myagent.novelmate.application.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.myagent.novelmate.application.dto.analysis.*;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.domain.analysis.AIAnalysisResult;
import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.foreshadowing.Foreshadowing;
import com.myagent.novelmate.domain.foreshadowing.ForeshadowingStatus;
import com.myagent.novelmate.domain.infoboundary.CharacterInfoBoundary;
import com.myagent.novelmate.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AIAnalysisService {

    private final LlmClient llmClient;
    private final ObjectMapper objectMapper;
    private final ForeshadowingRepository foreshadowingRepository;
    private final ChapterRepository chapterRepository;
    private final NovelRepository novelRepository;
    private final CharacterRepository characterRepository;
    private final InfoBoundaryRepository infoBoundaryRepository;
    private final AIAnalysisResultRepository analysisResultRepository;

    // ==================== P0: 伏笔检测 ====================

    @Transactional
    public List<ForeshadowingAlertResponse> detectUnrevealedForeshadowings(
            Long novelId,
            DetectForeshadowingRequest request) {

        // 1. 获取所有 PLANTED 状态的伏笔
        List<Foreshadowing> planted = foreshadowingRepository
                .findByNovelIdAndStatusOrderByCreatedAtDesc(novelId, ForeshadowingStatus.PLANTED);

        if (planted.isEmpty()) {
            return List.of();
        }

        // 2. 获取最新章节内容
        List<Chapter> recentChapters = chapterRepository
                .findTopNByNovelIdOrderByNumberDesc(novelId, request.analyzeChapterCount());

        // 3. 获取当前最大章节号
        Integer maxChapterNumber = chapterRepository.findMaxChapterNumberByNovelId(novelId);

        // 4. 构建 AI prompt 并调用
        String prompt = buildForeshadowingDetectionPrompt(planted, recentChapters, maxChapterNumber);
        String result = llmClient.generate(prompt, LlmClient.GenerationOptions.jsonOutput());

        // 5. 保存分析结果
        saveAnalysisResult(novelId, null, "FORESHADOWING_DETECT", prompt, result);

        // 6. 解析结果
        return parseForeshadowingAlerts(result, planted, maxChapterNumber);
    }

    private String buildForeshadowingDetectionPrompt(
            List<Foreshadowing> foreshadowings,
            List<Chapter> chapters,
            Integer currentChapterNumber) {

        StringBuilder prompt = new StringBuilder();
        prompt.append("请分析以下伏笔在当前情节发展中的揭示时机：\n\n");

        prompt.append("【已埋设伏笔列表】\n");
        for (Foreshadowing fw : foreshadowings) {
            prompt.append("- ID: ").append(fw.getId())
                    .append(", 名称: ").append(fw.getName())
                    .append(", 类型: ").append(fw.getForeshadowingType())
                    .append(", 重要程度: ").append(fw.getImportance());
            if (fw.getPlantedChapter() != null) {
                prompt.append(", 埋设章节: 第").append(fw.getPlantedChapter().getNumber()).append("章");
            }
            prompt.append(", 内容: ").append(fw.getContent()).append("\n");
        }

        prompt.append("\n【近期章节情节概要】\n");
        for (Chapter ch : chapters) {
            String summary = summarizeChapter(ch.getContent(), 300);
            prompt.append("第").append(ch.getNumber()).append("章《")
                    .append(ch.getTitle()).append("》：")
                    .append(summary).append("\n");
        }

        prompt.append("\n当前最新章节：第").append(currentChapterNumber).append("章\n");

        prompt.append("\n【分析要求】\n");
        prompt.append("请判断每个伏笔：\n");
        prompt.append("1. 是否已经超过合理揭示时间（距离埋设超过10章且未出现揭示迹象）\n");
        prompt.append("2. 当前情节是否适合揭示\n");
        prompt.append("3. 建议的揭示方式\n\n");

        prompt.append("【输出格式】JSON数组\n");
        prompt.append("[{\"id\": 伏笔ID, \"alertLevel\": \"high/medium/low\", ");
        prompt.append("\"reason\": \"原因\", \"suggestedChapter\": 建议章节号, ");
        prompt.append("\"revealSuggestion\": \"揭示方式建议\"}]\n");

        return prompt.toString();
    }

    private List<ForeshadowingAlertResponse> parseForeshadowingAlerts(
            String result,
            List<Foreshadowing> foreshadowings,
            Integer currentChapterNumber) {

        try {
            String json = extractJson(result);
            JsonNode array = objectMapper.readTree(json);

            Map<Long, Foreshadowing> fwMap = foreshadowings.stream()
                    .collect(Collectors.toMap(Foreshadowing::getId, f -> f));

            List<ForeshadowingAlertResponse> alerts = new ArrayList<>();

            for (JsonNode item : array) {
                Long id = item.get("id").asLong();
                Foreshadowing fw = fwMap.get(id);
                if (fw == null) continue;

                int chaptersSincePlanted = currentChapterNumber;
                if (fw.getPlantedChapter() != null) {
                    chaptersSincePlanted = currentChapterNumber - fw.getPlantedChapter().getNumber();
                }

                alerts.add(new ForeshadowingAlertResponse(
                        id,
                        fw.getName(),
                        item.get("alertLevel").asText(),
                        item.get("reason").asText(),
                        item.has("suggestedChapter") ? item.get("suggestedChapter").asInt() : null,
                        item.get("revealSuggestion").asText(),
                        chaptersSincePlanted
                ));
            }

            return alerts;

        } catch (Exception e) {
            log.error("Failed to parse foreshadowing alerts: {}", e.getMessage());
            return List.of();
        }
    }

    // ==================== P0: 信息边界校验 ====================

    @Transactional
    public List<InfoBoundaryViolationResponse> validateCharacterBehavior(
            Long novelId,
            ValidateBehaviorRequest request) {

        // 1. 获取章节内容
        Chapter chapter = chapterRepository.findById(request.chapterId())
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + request.chapterId()));

        // 2. 获取章节中出现角色的信息边界
        List<Character> characters = characterRepository.findByNovelId(novelId);
        Map<Long, List<CharacterInfoBoundary>> boundaries = new HashMap<>();

        for (Character c : characters) {
            List<CharacterInfoBoundary> bounds = infoBoundaryRepository.findByCharacterIdOrderByCreatedAtDesc(c.getId());
            if (!bounds.isEmpty()) {
                boundaries.put(c.getId(), bounds);
            }
        }

        if (boundaries.isEmpty()) {
            return characters.stream()
                    .map(c -> new InfoBoundaryViolationResponse(c.getId(), c.getName(), List.of(), false))
                    .toList();
        }

        // 3. 构建 prompt 并调用 AI
        String prompt = buildBehaviorValidationPrompt(chapter, boundaries, characters);
        String result = llmClient.generate(prompt, LlmClient.GenerationOptions.jsonOutput());

        // 4. 保存分析结果
        saveAnalysisResult(novelId, request.chapterId(), "BEHAVIOR_VALIDATE", prompt, result);

        // 5. 解析违规列表
        return parseBehaviorViolations(result, characters);
    }

    private String buildBehaviorValidationPrompt(
            Chapter chapter,
            Map<Long, List<CharacterInfoBoundary>> boundaries,
            List<Character> characters) {

        StringBuilder prompt = new StringBuilder();
        prompt.append("请分析以下章节内容中，角色行为是否符合其信息认知边界：\n\n");

        String content = chapter.getContent();
        prompt.append("【章节内容】\n");
        prompt.append(content != null && content.length() > 2000 ? content.substring(0, 2000) : content);
        prompt.append("\n\n");

        prompt.append("【角色信息边界设定】\n");
        Map<Long, Character> charMap = characters.stream()
                .collect(Collectors.toMap(Character::getId, c -> c));

        for (Map.Entry<Long, List<CharacterInfoBoundary>> entry : boundaries.entrySet()) {
            Character character = charMap.get(entry.getKey());
            if (character == null) continue;

            prompt.append("角色：").append(character.getName()).append("\n");
            for (CharacterInfoBoundary b : entry.getValue()) {
                prompt.append("  - ").append(b.getInfoType())
                        .append(": ").append(b.getInfoContent())
                        .append(" [状态: ").append(b.getInfoStatus()).append("]\n");
            }
        }

        prompt.append("\n【分析要求】\n");
        prompt.append("检查每个角色在章节中的行为、决策、对话是否：\n");
        prompt.append("1. 使用了其「未知」信息（违规）\n");
        prompt.append("2. 未使用其「已知」信息但本应使用（遗漏）\n");
        prompt.append("3. 行为合理符合信息边界（正常）\n\n");

        prompt.append("【输出格式】JSON数组\n");
        prompt.append("[{\"characterId\": ID, \"characterName\": \"姓名\", ");
        prompt.append("\"violations\": [{\"type\": \"used_unknown/missed_known\", ");
        prompt.append("\"infoType\": \"信息类型\", \"description\": \"具体描述\", ");
        prompt.append("\"suggestion\": \"修改建议\"}]}]\n");

        return prompt.toString();
    }

    private List<InfoBoundaryViolationResponse> parseBehaviorViolations(
            String result,
            List<Character> characters) {

        try {
            String json = extractJson(result);
            JsonNode array = objectMapper.readTree(json);

            Map<Long, String> charNameMap = characters.stream()
                    .collect(Collectors.toMap(Character::getId, Character::getName));

            List<InfoBoundaryViolationResponse> responses = new ArrayList<>();

            for (JsonNode item : array) {
                Long characterId = item.get("characterId").asLong();
                String characterName = item.get("characterName").asText();

                List<ViolationDetail> violations = new ArrayList<>();
                JsonNode violationsNode = item.get("violations");
                if (violationsNode != null && violationsNode.isArray()) {
                    for (JsonNode v : violationsNode) {
                        violations.add(new ViolationDetail(
                                v.get("type").asText(),
                                v.get("infoType").asText(),
                                v.get("description").asText(),
                                v.get("suggestion").asText()
                        ));
                    }
                }

                responses.add(new InfoBoundaryViolationResponse(
                        characterId,
                        characterName,
                        violations,
                        !violations.isEmpty()
                ));
            }

            return responses;

        } catch (Exception e) {
            log.error("Failed to parse behavior violations: {}", e.getMessage());
            return characters.stream()
                    .map(c -> new InfoBoundaryViolationResponse(c.getId(), c.getName(), List.of(), false))
                    .toList();
        }
    }

    // ==================== 辅助方法 ====================

    private String summarizeChapter(String content, int maxLength) {
        if (content == null || content.isEmpty()) return "无内容";
        return content.length() > maxLength ? content.substring(0, maxLength) + "..." : content;
    }

    private String extractJson(String result) {
        int start = result.indexOf('{');
        int end = result.lastIndexOf('}');
        int arrayStart = result.indexOf('[');
        int arrayEnd = result.lastIndexOf(']');

        if (arrayStart >= 0 && arrayEnd > arrayStart) {
            return result.substring(arrayStart, arrayEnd + 1);
        }
        if (start >= 0 && end > start) {
            return result.substring(start, end + 1);
        }
        return result;
    }

    private void saveAnalysisResult(Long novelId, Long chapterId, String type, String input, String result) {
        AIAnalysisResult analysis = AIAnalysisResult.builder()
                .novelId(novelId)
                .chapterId(chapterId)
                .analysisType(type)
                .inputJson(input.length() > 5000 ? input.substring(0, 5000) : input)
                .resultJson(result)
                .modelName(llmClient.getModelName())
                .tokensUsed(llmClient.estimateTokens(input + result))
                .build();
        analysisResultRepository.save(analysis);
    }
}
```

- [ ] **Step 2: 提交**

```bash
git add novelmate-application/src/main/java/com/myagent/novelmate/application/service/AIAnalysisService.java
git commit -m "feat(service): add AIAnalysisService with P0 foreshadowing detection and behavior validation"
```

---

### Task 2.3: 创建 AIAnalysisController

**Files:**
- Create: `novelmate-interfaces/src/main/java/com/myagent/novelmate/interfaces/controller/AIAnalysisController.java`

- [ ] **Step 1: 创建控制器**

```java
package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.analysis.*;
import com.myagent.novelmate.application.service.AIAnalysisService;
import com.myagent.novelmate.infrastructure.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "AI分析", description = "AI分析相关接口")
@RestController
@RequestMapping("/api/v1/novels/{novelId}/ai")
@RequiredArgsConstructor
public class AIAnalysisController {

    private final AIAnalysisService aiAnalysisService;

    // ==================== P0: 伏笔检测 ====================

    @Operation(summary = "AI检测未揭示伏笔", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/detect-foreshadowing")
    public ResponseEntity<List<ForeshadowingAlertResponse>> detectForeshadowing(
            @PathVariable Long novelId,
            @Valid @RequestBody DetectForeshadowingRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<ForeshadowingAlertResponse> alerts = aiAnalysisService.detectUnrevealedForeshadowings(novelId, request);
        return ResponseEntity.ok(alerts);
    }

    // ==================== P0: 信息边界校验 ====================

    @Operation(summary = "AI校验角色行为信息边界", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/validate-behavior")
    public ResponseEntity<List<InfoBoundaryViolationResponse>> validateBehavior(
            @PathVariable Long novelId,
            @Valid @RequestBody ValidateBehaviorRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<InfoBoundaryViolationResponse> violations = aiAnalysisService.validateCharacterBehavior(novelId, request);
        return ResponseEntity.ok(violations);
    }
}
```

- [ ] **Step 2: 提交**

```bash
git add novelmate-interfaces/src/main/java/com/myagent/novelmate/interfaces/controller/AIAnalysisController.java
git commit -m "feat(controller): add AIAnalysisController with P0 endpoints"
```

---

## Phase 3: P1 功能 - AI 生成增强

### Task 3.1: 增强强度调节（FR-033）

**Files:**
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/ai/EnhancementLevel.java`
- Modify: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/ai/EnhancementRequest.java`
- Modify: `novelmate-application/src/main/java/com/myagent/novelmate/application/service/AIGenerationService.java`

- [ ] **Step 1: 创建 EnhancementLevel 枚举**

```java
package com.myagent.novelmate.application.dto.ai;

import lombok.Getter;

@Getter
public enum EnhancementLevel {
    LOW(0.3, 1, 1, "低强度 - 适度参考，保持原创性为主"),
    MEDIUM(0.6, 3, 2, "中等强度 - 平衡融合，兼顾参考与原创"),
    HIGH(0.9, 5, 3, "高强度 - 深度融入，使生成内容与参考高度结合");

    private final double fusionRate;
    private final int knowledgeRefCount;
    private final int marketRefCount;
    private final String description;

    EnhancementLevel(double fusionRate, int knowledgeRefCount, int marketRefCount, String description) {
        this.fusionRate = fusionRate;
        this.knowledgeRefCount = knowledgeRefCount;
        this.marketRefCount = marketRefCount;
        this.description = description;
    }
}
```

- [ ] **Step 2: 修改 EnhancementRequest**

```java
// 在现有 EnhancementRequest.java 中添加 level 字段
package com.myagent.novelmate.application.dto.ai;

import java.util.List;

public record EnhancementRequest(
    String content,
    Integer targetWordCount,
    List<String> enhancementType,
    EnhancementLevel level  // 新增：强度级别
) {
    public EnhancementRequest {
        if (level == null) {
            level = EnhancementLevel.MEDIUM;
        }
    }
}
```

- [ ] **Step 3: 修改 AIGenerationService.buildEnhancePrompt 方法**

```java
// 在 AIGenerationService.java 中修改 buildEnhancePrompt 方法
private String buildEnhancePrompt(Chapter chapter, EnhancementRequest request) {
    String content = chapter.getContent() != null ? chapter.getContent() : "";
    String context = content.length() > 1000 ? content.substring(content.length() - 1000) : content;

    EnhancementLevel level = request.level() != null ? request.level() : EnhancementLevel.MEDIUM;

    StringBuilder prompt = new StringBuilder();
    prompt.append("请进行智能增强续写（强度：").append(level.name()).append("）：\n\n");

    prompt.append("【当前章节内容】\n").append(context).append("\n\n");
    prompt.append("【融合要求】\n");
    prompt.append("参考信息融合度：").append((int)(level.getFusionRate() * 100)).append("%\n");
    prompt.append(level.getDescription()).append("\n\n");

    if (request.enhancementType().contains("knowledge") || request.enhancementType().contains("both")) {
        prompt.append("【知识库参考】\n");
        prompt.append("(此处应整合世界观设定、角色关系等知识库内容)\n");
        prompt.append("建议引用数：").append(level.getKnowledgeRefCount()).append("条\n\n");
    }

    if (request.enhancementType().contains("market") || request.enhancementType().contains("both")) {
        prompt.append("【市场趋势参考】\n");
        prompt.append("(此处应整合热门题材、读者偏好等市场数据)\n");
        prompt.append("建议引用数：").append(level.getMarketRefCount()).append("条\n\n");
    }

    prompt.append("【续写要求】\n");
    prompt.append("1. 融合上述增强信息\n");
    prompt.append("2. 保持内容连贯性\n");
    prompt.append("3. 符合小说整体风格\n");
    prompt.append("4. 目标字数约").append(request.targetWordCount()).append("字\n\n");
    prompt.append("请开始续写：");

    return prompt.toString();
}
```

- [ ] **Step 4: 提交**

```bash
git add novelmate-application/src/main/java/com/myagent/novelmate/application/dto/ai/EnhancementLevel.java
git add novelmate-application/src/main/java/com/myagent/novelmate/application/dto/ai/EnhancementRequest.java
git add novelmate-application/src/main/java/com/myagent/novelmate/application/service/AIGenerationService.java
git commit -m "feat(ai): add enhancement level adjustment for intelligent continuation"
```

---

### Task 3.2: 参考作品自动匹配（FR-038）

**Files:**
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/ai/ReferenceWorkMatchResponse.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/ai/StyleMatchResult.java`
- Modify: `novelmate-application/src/main/java/com/myagent/novelmate/application/service/AIGenerationService.java`

- [ ] **Step 1: 创建匹配响应 DTO**

```java
// StyleMatchResult.java
package com.myagent.novelmate.application.dto.ai;

public record StyleMatchResult(
    Long workId,
    String title,
    String author,
    String genre,
    double matchScore,
    String matchReason
) {}

// ReferenceWorkMatchResponse.java
package com.myagent.novelmate.application.dto.ai;

import java.util.List;

public record ReferenceWorkMatchResponse(
    ReferenceWorkResponse bestMatch,
    List<ReferenceWorkResponse> alternatives,
    String styleAnalysis
) {}
```

- [ ] **Step 2: 在 AIGenerationService 中添加自动匹配方法**

```java
// 在 AIGenerationService.java 中添加

@Transactional
public ReferenceWorkMatchResponse autoMatchReferenceWork(Long novelId, Long chapterId) {
    Chapter chapter = chapterRepository.findById(chapterId)
            .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

    // 获取用户所有参考作品 + 公开参考作品
    Long userId = chapter.getNovel().getUser().getId();
    List<ReferenceWork> candidates = referenceWorkRepository
            .findByUserIdOrIsPublicOrderByCreatedAtDesc(userId);

    if (candidates.isEmpty()) {
        return new ReferenceWorkMatchResponse(null, List.of(), "无可用参考作品");
    }

    // 提取当前内容风格特征
    String styleFeatures = extractStyleFeatures(chapter);

    // 匹配最佳参考作品
    String prompt = buildReferenceMatchPrompt(styleFeatures, candidates);
    String result = llmClient.generate(prompt, GenerationOptions.jsonOutput());

    return parseMatchResult(result, candidates);
}

private String extractStyleFeatures(Chapter chapter) {
    String content = chapter.getContent();
    if (content == null || content.isEmpty()) return "无内容";

    String prompt = "请分析以下小说段落的风格特征：\n\n" +
            truncateContent(content, 1500) + "\n\n" +
            "请从以下维度分析：\n" +
            "1. 叙事风格（第一人称/第三人称，全知/限知视角）\n" +
            "2. 语言风格（古风/现代/口语化/书面化）\n" +
            "3. 节奏特点（快节奏/慢节奏，对话多/描写多）\n" +
            "4. 情感基调（轻松/沉重，幽默/严肃）\n\n" +
            "输出JSON格式：{\"narrativeStyle\": \"\", \"languageStyle\": \"\", \"paceStyle\": \"\", \"emotionalTone\": \"\", \"summary\": \"\"}";

    return llmClient.generate(prompt, GenerationOptions.jsonOutput());
}

private String buildReferenceMatchPrompt(String styleFeatures, List<ReferenceWork> candidates) {
    StringBuilder prompt = new StringBuilder();
    prompt.append("请根据当前内容的风格特征，匹配最合适的参考作品：\n\n");

    prompt.append("【当前内容风格特征】\n");
    prompt.append(styleFeatures).append("\n\n");

    prompt.append("【候选参考作品】\n");
    for (int i = 0; i < candidates.size(); i++) {
        ReferenceWork w = candidates.get(i);
        prompt.append((i + 1)).append(". ID: ").append(w.getId())
                .append(", 标题: ").append(w.getTitle())
                .append("（").append(w.getGenre() != null ? w.getGenre() : "未分类").append("）\n");
        if (w.getStyleTags() != null) {
            prompt.append("   风格：").append(w.getStyleTags()).append("\n");
        }
        if (w.getSampleText() != null && !w.getSampleText().isEmpty()) {
            prompt.append("   样例：").append(truncateContent(w.getSampleText(), 100)).append("\n");
        }
    }

    prompt.append("\n【输出格式】JSON\n");
    prompt.append("{\n");
    prompt.append("  \"bestMatchIndex\": 最佳匹配序号(1开始的索引),\n");
    prompt.append("  \"matchReason\": \"匹配原因\",\n");
    prompt.append("  \"styleAnalysis\": \"风格匹配分析\",\n");
    prompt.append("  \"alternatives\": [{\"index\": 序号, \"reason\": \"推荐原因\"}]\n");
    prompt.append("}\n");

    return prompt.toString();
}

private ReferenceWorkMatchResponse parseMatchResult(String result, List<ReferenceWork> candidates) {
    try {
        String json = extractJson(result);
        JsonNode data = objectMapper.readTree(json);

        int bestIndex = data.get("bestMatchIndex").asInt() - 1;
        ReferenceWork bestWork = bestIndex >= 0 && bestIndex < candidates.size()
                ? candidates.get(bestIndex) : null;

        ReferenceWorkResponse bestMatch = bestWork != null
                ? ReferenceWorkResponse.fromEntity(bestWork) : null;

        List<ReferenceWorkResponse> alternatives = new ArrayList<>();
        JsonNode altNode = data.get("alternatives");
        if (altNode != null && altNode.isArray()) {
            for (JsonNode alt : altNode) {
                int idx = alt.get("index").asInt() - 1;
                if (idx >= 0 && idx < candidates.size() && idx != bestIndex) {
                    alternatives.add(ReferenceWorkResponse.fromEntity(candidates.get(idx)));
                }
            }
        }

        String styleAnalysis = data.has("styleAnalysis")
                ? data.get("styleAnalysis").asText() : "";

        return new ReferenceWorkMatchResponse(bestMatch, alternatives, styleAnalysis);

    } catch (Exception e) {
        log.error("Failed to parse match result: {}", e.getMessage());
        // 返回第一个作为默认
        return new ReferenceWorkMatchResponse(
                candidates.isEmpty() ? null : ReferenceWorkResponse.fromEntity(candidates.get(0)),
                List.of(),
                "解析失败，返回默认推荐"
        );
    }
}

private String truncateContent(String content, int maxLength) {
    if (content == null) return "";
    return content.length() > maxLength ? content.substring(0, maxLength) : content;
}
```

- [ ] **Step 3: 在 AIController 中添加端点**

```java
// 在现有的 AI 相关 Controller 中添加（如果有单独的 AIController，或在 AIGenerationService 相关 Controller 中）

@Operation(summary = "自动匹配参考作品", security = @SecurityRequirement(name = "bearerAuth"))
@PostMapping("/novels/{novelId}/match-reference")
public ResponseEntity<ReferenceWorkMatchResponse> autoMatchReference(
        @PathVariable Long novelId,
        @RequestParam Long chapterId,
        @AuthenticationPrincipal UserPrincipal principal) {
    ReferenceWorkMatchResponse match = aiGenerationService.autoMatchReferenceWork(novelId, chapterId);
    return ResponseEntity.ok(match);
}
```

- [ ] **Step 4: 提交**

```bash
git add novelmate-application/src/main/java/com/myagent/novelmate/application/dto/ai/ReferenceWorkMatchResponse.java
git add novelmate-application/src/main/java/com/myagent/novelmate/application/dto/ai/StyleMatchResult.java
git add novelmate-application/src/main/java/com/myagent/novelmate/application/service/AIGenerationService.java
git commit -m "feat(ai): add automatic reference work matching for style imitation"
```

---

---

## Phase 4: P1 功能 - 角色管理增强

### Task 4.1: AI 提取角色信息（FR-049）

**Files:**
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/ExtractedCharacterResponse.java`
- Modify: `novelmate-application/src/main/java/com/myagent/novelmate/application/service/AIAnalysisService.java`

- [ ] **Step 1: 创建提取响应 DTO**

```java
// ExtractedCharacterResponse.java
package com.myagent.novelmate.application.dto.analysis;

public record ExtractedCharacterResponse(
    String name,
    Integer age,
    String gender,           // MALE, FEMALE, UNKNOWN
    String identity,
    String personality,
    String appearance,
    String background,
    String evidence          // 提取依据（原文片段）
) {}
```

- [ ] **Step 2: 在 AIAnalysisService 中添加提取方法**

```java
// 在 AIAnalysisService.java 中添加

@Transactional
public List<ExtractedCharacterResponse> extractCharactersFromChapter(Long novelId, Long chapterId) {
    Chapter chapter = chapterRepository.findById(chapterId)
            .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

    List<Character> existingCharacters = characterRepository.findByNovelId(novelId);

    String prompt = buildCharacterExtractionPrompt(chapter, existingCharacters);
    String result = llmClient.generate(prompt, LlmClient.GenerationOptions.jsonOutput());

    saveAnalysisResult(novelId, chapterId, "CHARACTER_EXTRACT", prompt, result);

    return parseExtractedCharacters(result);
}

private String buildCharacterExtractionPrompt(Chapter chapter, List<Character> existing) {
    StringBuilder prompt = new StringBuilder();
    prompt.append("请从以下章节内容中提取角色信息：\n\n");

    prompt.append("【章节内容】\n");
    String content = chapter.getContent();
    prompt.append(content != null && content.length() > 3000 ? content.substring(0, 3000) : content);

    prompt.append("\n\n【已存在角色】\n");
    for (Character c : existing) {
        prompt.append("- ").append(c.getName())
                .append("（").append(c.getIdentity() != null ? c.getIdentity() : "未知身份").append("）\n");
    }

    prompt.append("\n【提取要求】\n");
    prompt.append("1. 提取出现的主要角色（有台词或重要行为）\n");
    prompt.append("2. 跳过已存在角色，只提取新角色\n");
    prompt.append("3. 尽可能提取：姓名、年龄、性别、身份、性格特点、外貌特征、背景信息\n\n");

    prompt.append("【输出格式】JSON数组\n");
    prompt.append("[{\"name\": \"姓名\", \"age\": 年龄, \"gender\": \"MALE/FEMALE/UNKNOWN\", ");
    prompt.append("\"identity\": \"身份\", \"personality\": \"性格\", ");
    prompt.append("\"appearance\": \"外貌\", \"background\": \"背景\", ");
    prompt.append("\"evidence\": \"提取依据（原文片段）\"}]\n");

    return prompt.toString();
}

private List<ExtractedCharacterResponse> parseExtractedCharacters(String result) {
    try {
        String json = extractJson(result);
        JsonNode array = objectMapper.readTree(json);

        List<ExtractedCharacterResponse> characters = new ArrayList<>();
        for (JsonNode item : array) {
            characters.add(new ExtractedCharacterResponse(
                    item.get("name").asText(),
                    item.has("age") && !item.get("age").isNull() ? item.get("age").asInt() : null,
                    item.has("gender") ? item.get("gender").asText() : "UNKNOWN",
                    item.has("identity") ? item.get("identity").asText() : null,
                    item.has("personality") ? item.get("personality").asText() : null,
                    item.has("appearance") ? item.get("appearance").asText() : null,
                    item.has("background") ? item.get("background").asText() : null,
                    item.has("evidence") ? item.get("evidence").asText() : null
            ));
        }
        return characters;

    } catch (Exception e) {
        log.error("Failed to parse extracted characters: {}", e.getMessage());
        return List.of();
    }
}
```

- [ ] **Step 3: 在 AIAnalysisController 中添加端点**

```java
@Operation(summary = "AI从章节提取角色信息", security = @SecurityRequirement(name = "bearerAuth"))
@PostMapping("/characters/extract")
public ResponseEntity<List<ExtractedCharacterResponse>> extractCharacters(
        @PathVariable Long novelId,
        @RequestParam Long chapterId,
        @AuthenticationPrincipal UserPrincipal principal) {
    List<ExtractedCharacterResponse> characters = aiAnalysisService.extractCharactersFromChapter(novelId, chapterId);
    return ResponseEntity.ok(characters);
}
```

- [ ] **Step 4: 提交**

```bash
git add novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/ExtractedCharacterResponse.java
git add novelmate-application/src/main/java/com/myagent/novelmate/application/service/AIAnalysisService.java
git add novelmate-interfaces/src/main/java/com/myagent/novelmate/interfaces/controller/AIAnalysisController.java
git commit -m "feat(ai): add AI character extraction from chapter"
```

---

### Task 4.2: 角色出场记录（FR-050）

**Files:**
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/character/AppearanceCreateRequest.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/character/CharacterAppearanceResponse.java`
- Modify: `novelmate-application/src/main/java/com/myagent/novelmate/application/service/CharacterService.java`

- [ ] **Step 1: 创建出场记录 DTO**

```java
// AppearanceCreateRequest.java
package com.myagent.novelmate.application.dto.character;

public record AppearanceCreateRequest(
    Long chapterId,
    String appearanceType,    // MAIN, SUPPORTING, MENTIONED
    String plotSummary,
    Integer appearanceCount,
    String keyActions
) {}

// CharacterAppearanceResponse.java
package com.myagent.novelmate.application.dto.character;

import com.myagent.novelmate.domain.character.CharacterAppearance;
import java.time.Instant;

public record CharacterAppearanceResponse(
    Long id,
    Long characterId,
    Long chapterId,
    Integer chapterNumber,
    String chapterTitle,
    String appearanceType,
    String plotSummary,
    Integer appearanceCount,
    String keyActions,
    Instant createdAt
) {
    public static CharacterAppearanceResponse fromEntity(CharacterAppearance ca) {
        return new CharacterAppearanceResponse(
                ca.getId(),
                ca.getCharacter().getId(),
                ca.getChapter().getId(),
                ca.getChapter().getNumber(),
                ca.getChapter().getTitle(),
                ca.getAppearanceType(),
                ca.getPlotSummary(),
                ca.getAppearanceCount(),
                ca.getKeyActions(),
                ca.getCreatedAt()
        );
    }
}
```

- [ ] **Step 2: 在 CharacterService 中添加出场记录方法**

```java
// 在 CharacterService.java 中添加

private final CharacterAppearanceRepository appearanceRepository;

@Transactional(readOnly = true)
public List<CharacterAppearanceResponse> getCharacterAppearances(Long userId, Long characterId) {
    validateCharacterOwnership(characterId, userId);
    return appearanceRepository.findByCharacterIdOrderByChapterId(characterId)
            .stream()
            .map(CharacterAppearanceResponse::fromEntity)
            .toList();
}

public CharacterAppearanceResponse recordAppearance(Long userId, Long characterId, AppearanceCreateRequest request) {
    Character character = validateCharacterOwnership(characterId, userId);

    Chapter chapter = chapterRepository.findById(request.chapterId())
            .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + request.chapterId()));

    // 检查是否已存在
    Optional<CharacterAppearance> existing = appearanceRepository.findByCharacterIdAndChapterId(characterId, request.chapterId());
    if (existing.isPresent()) {
        // 更新现有记录
        CharacterAppearance ca = existing.get();
        if (request.appearanceType() != null) ca.setAppearanceType(request.appearanceType());
        if (request.plotSummary() != null) ca.setPlotSummary(request.plotSummary());
        if (request.appearanceCount() != null) ca.setAppearanceCount(request.appearanceCount());
        if (request.keyActions() != null) ca.setKeyActions(request.keyActions());
        return CharacterAppearanceResponse.fromEntity(appearanceRepository.save(ca));
    }

    CharacterAppearance appearance = CharacterAppearance.builder()
            .character(character)
            .chapter(chapter)
            .appearanceType(request.appearanceType() != null ? request.appearanceType() : "SUPPORTING")
            .plotSummary(request.plotSummary())
            .appearanceCount(request.appearanceCount())
            .keyActions(request.keyActions())
            .build();

    CharacterAppearance saved = appearanceRepository.save(appearance);
    log.info("Character appearance recorded: {} in chapter {}", characterId, request.chapterId());

    return CharacterAppearanceResponse.fromEntity(saved);
}

public void removeAppearance(Long userId, Long appearanceId) {
    CharacterAppearance appearance = appearanceRepository.findById(appearanceId)
            .orElseThrow(() -> new ResourceNotFoundException("出场记录不存在: " + appearanceId));

    if (!appearance.getCharacter().getNovel().getUser().getId().equals(userId)) {
        throw new UnauthorizedAccessException("无权删除该记录");
    }

    appearanceRepository.delete(appearance);
}
```

- [ ] **Step 3: 提交**

```bash
git add novelmate-application/src/main/java/com/myagent/novelmate/application/dto/character/AppearanceCreateRequest.java
git add novelmate-application/src/main/java/com/myagent/novelmate/application/dto/character/CharacterAppearanceResponse.java
git add novelmate-application/src/main/java/com/myagent/novelmate/application/service/CharacterService.java
git commit -m "feat(character): add character appearance tracking"
```

---

## Phase 5: P1 功能 - 大纲与体系设定

### Task 5.1: AI 大纲建议（FR-056）与优化（FR-057）

**Files:**
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/OutlineSuggestionRequest.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/OutlineSuggestionResponse.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/OutlineOptimizeRequest.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/OutlineOptimizationResponse.java`
- Modify: `novelmate-application/src/main/java/com/myagent/novelmate/application/service/AIAnalysisService.java`

- [ ] **Step 1: 创建大纲 DTO**

```java
// OutlineSuggestionRequest.java
package com.myagent.novelmate.application.dto.analysis;

public record OutlineSuggestionRequest(
    String outlineType,       // 单卷大纲, 全书大纲
    Integer estimatedVolumes, // 预计卷数
    String stylePreference    // 风格偏好
) {}

// OutlineSuggestionResponse.java
package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

public record OutlineSuggestionResponse(
    List<VolumeSuggestion> volumes,
    String mainArc,
    String suggestions
) {
    public record VolumeSuggestion(
        String title,
        String summary,
        List<ChapterSuggestion> chapters
    ) {}

    public record ChapterSuggestion(
        Integer number,
        String title,
        String summary,
        String keyPlot
    ) {}
}

// OutlineOptimizeRequest.java
package com.myagent.novelmate.application.dto.analysis;

public record OutlineOptimizeRequest(
    String focusArea  // 节奏, 冲突, 角色, 情节密度
) {}

// OutlineOptimizationResponse.java
package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

public record OutlineOptimizationResponse(
    List<OutlineIssue> issues,
    List<OutlineImprovement> improvements,
    String overallSuggestion
) {
    public record OutlineIssue(
        String type,
        String location,
        String description,
        String severity
    ) {}

    public record OutlineImprovement(
        String location,
        String current,
        String suggested,
        String reason
    ) {}
}
```

- [ ] **Step 2: 在 AIAnalysisService 中添加大纲方法**

```java
// 在 AIAnalysisService.java 中添加

@Transactional
public OutlineSuggestionResponse generateOutlineSuggestion(Long novelId, OutlineSuggestionRequest request) {
    Novel novel = novelRepository.findById(novelId)
            .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

    List<Character> characters = characterRepository.findByNovelId(novelId);
    List<WorldElement> worldElements = worldElementRepository.findByNovelId(novelId);

    String prompt = buildOutlineSuggestionPrompt(novel, characters, worldElements, request);
    String result = llmClient.generate(prompt, LlmClient.GenerationOptions.jsonOutput());

    saveAnalysisResult(novelId, null, "OUTLINE_SUGGEST", prompt, result);

    return parseOutlineSuggestion(result);
}

@Transactional
public OutlineOptimizationResponse optimizeOutline(Long novelId, OutlineOptimizeRequest request) {
    List<Outline> outlines = outlineRepository.findByNovelId(novelId);
    List<Chapter> chapters = chapterRepository.findByNovelIdOrderByNumber(novelId);

    if (outlines.isEmpty()) {
        throw new ResourceNotFoundException("该小说暂无大纲");
    }

    String prompt = buildOutlineOptimizationPrompt(outlines, chapters, request);
    String result = llmClient.generate(prompt, LlmClient.GenerationOptions.jsonOutput());

    saveAnalysisResult(novelId, null, "OUTLINE_OPTIMIZE", prompt, result);

    return parseOutlineOptimization(result);
}

private String buildOutlineSuggestionPrompt(Novel novel, List<Character> characters, List<WorldElement> worldElements, OutlineSuggestionRequest request) {
    StringBuilder prompt = new StringBuilder();
    prompt.append("请为以下小说生成大纲框架建议：\n\n");

    prompt.append("【小说信息】\n");
    prompt.append("标题：").append(novel.getTitle()).append("\n");
    prompt.append("类型：").append(novel.getGenre() != null ? novel.getGenre() : "未分类").append("\n");
    prompt.append("简介：").append(novel.getSummary() != null ? novel.getSummary() : "无").append("\n");
    prompt.append("目标字数：").append(novel.getTargetWordCount() != null ? novel.getTargetWordCount() : "未设定").append("\n\n");

    if (!characters.isEmpty()) {
        prompt.append("【主要角色】\n");
        for (Character c : characters.stream().limit(5).toList()) {
            prompt.append("- ").append(c.getName())
                    .append("（").append(c.getIdentity() != null ? c.getIdentity() : "未知身份").append("）\n");
        }
        prompt.append("\n");
    }

    if (!worldElements.isEmpty()) {
        prompt.append("【世界观要素】\n");
        for (WorldElement e : worldElements.stream().limit(5).toList()) {
            prompt.append("- ").append(e.getName()).append("\n");
        }
        prompt.append("\n");
    }

    prompt.append("【生成要求】\n");
    prompt.append("大纲类型：").append(request.outlineType() != null ? request.outlineType() : "全书大纲").append("\n");
    prompt.append("预计卷数：").append(request.estimatedVolumes() != null ? request.estimatedVolumes() : 3).append("\n");
    prompt.append("风格偏好：").append(request.stylePreference() != null ? request.stylePreference() : "标准网文节奏").append("\n\n");

    prompt.append("【输出格式】JSON\n");
    prompt.append("{\n");
    prompt.append("  \"volumes\": [{\"title\": \"卷名\", \"summary\": \"卷概要\", ");
    prompt.append("\"chapters\": [{\"number\": 1, \"title\": \"章节名\", \"summary\": \"章节概要\", \"keyPlot\": \"关键情节\"}]}],\n");
    prompt.append("  \"mainArc\": \"主线剧情描述\",\n");
    prompt.append("  \"suggestions\": \"整体建议\"\n");
    prompt.append("}\n");

    return prompt.toString();
}

private String buildOutlineOptimizationPrompt(List<Outline> outlines, List<Chapter> chapters, OutlineOptimizeRequest request) {
    StringBuilder prompt = new StringBuilder();
    prompt.append("请分析以下大纲并提供优化建议：\n\n");

    prompt.append("【当前大纲结构】\n");
    for (Outline o : outlines) {
        prompt.append("- ").append(o.getTitle())
                .append("（").append(o.getOutlineType()).append("）")
                .append(": ").append(o.getSummary()).append("\n");
    }

    if (!chapters.isEmpty()) {
        prompt.append("\n【已写章节】\n");
        for (Chapter c : chapters.stream().limit(10).toList()) {
            prompt.append("第").append(c.getNumber()).append("章《").append(c.getTitle()).append("》\n");
        }
    }

    prompt.append("\n【优化重点】\n");
    prompt.append(request.focusArea() != null ? request.focusArea() : "全面优化").append("\n\n");

    prompt.append("【输出格式】JSON\n");
    prompt.append("{\n");
    prompt.append("  \"issues\": [{\"type\": \"问题类型\", \"location\": \"位置\", \"description\": \"描述\", \"severity\": \"high/medium/low\"}],\n");
    prompt.append("  \"improvements\": [{\"location\": \"位置\", \"current\": \"当前状态\", \"suggested\": \"建议修改\", \"reason\": \"原因\"}],\n");
    prompt.append("  \"overallSuggestion\": \"整体优化建议\"\n");
    prompt.append("}\n");

    return prompt.toString();
}

// 解析方法省略，参考前面的解析模式
```

- [ ] **Step 3: 在 AIAnalysisController 中添加端点**

```java
@Operation(summary = "AI生成大纲建议", security = @SecurityRequirement(name = "bearerAuth"))
@PostMapping("/outline/suggest")
public ResponseEntity<OutlineSuggestionResponse> suggestOutline(
        @PathVariable Long novelId,
        @Valid @RequestBody OutlineSuggestionRequest request,
        @AuthenticationPrincipal UserPrincipal principal) {
    OutlineSuggestionResponse suggestion = aiAnalysisService.generateOutlineSuggestion(novelId, request);
    return ResponseEntity.ok(suggestion);
}

@Operation(summary = "AI优化大纲", security = @SecurityRequirement(name = "bearerAuth"))
@PostMapping("/outline/optimize")
public ResponseEntity<OutlineOptimizationResponse> optimizeOutline(
        @PathVariable Long novelId,
        @Valid @RequestBody OutlineOptimizeRequest request,
        @AuthenticationPrincipal UserPrincipal principal) {
    OutlineOptimizationResponse optimization = aiAnalysisService.optimizeOutline(novelId, request);
    return ResponseEntity.ok(optimization);
}
```

- [ ] **Step 4: 提交**

```bash
git add novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/OutlineSuggestion*.java
git add novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/OutlineOptimiz*.java
git add novelmate-application/src/main/java/com/myagent/novelmate/application/service/AIAnalysisService.java
git add novelmate-interfaces/src/main/java/com/myagent/novelmate/interfaces/controller/AIAnalysisController.java
git commit -m "feat(ai): add outline suggestion and optimization"
```

---

### Task 5.2: AI 战斗场景与突破场景（FR-083, FR-093）

**Files:**
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/BattleSceneRequest.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/BattleSceneResponse.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/BreakthroughSceneRequest.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/BreakthroughSceneResponse.java`
- Modify: `novelmate-application/src/main/java/com/myagent/novelmate/application/service/AIAnalysisService.java`

- [ ] **Step 1: 创建场景 DTO**

```java
// BattleSceneRequest.java
package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

public record BattleSceneRequest(
    List<Long> participantIds,  // 参战角色ID
    String sceneType,           // 单挑, 群战, 战争
    String context,             // 战斗背景
    String intensity,           // low, medium, high
    Integer targetWordCount
) {}

// BattleSceneResponse.java
package com.myagent.novelmate.application.dto.analysis;

import java.time.Instant;
import java.util.List;

public record BattleSceneResponse(
    Long id,
    String generatedContent,
    List<String> participantNames,
    String sceneType,
    String modelName,
    Integer tokensUsed,
    Instant createdAt
) {}

// BreakthroughSceneRequest.java
package com.myagent.novelmate.application.dto.analysis;

public record BreakthroughSceneRequest(
    Long characterId,
    String fromRealm,           // 当前境界
    String toRealm,             // 目标境界
    String breakthroughType,    // 顿悟, 冲关, 渡劫
    String context,
    Integer targetWordCount
) {}

// BreakthroughSceneResponse.java
package com.myagent.novelmate.application.dto.analysis;

import java.time.Instant;

public record BreakthroughSceneResponse(
    Long id,
    String generatedContent,
    String characterName,
    String fromRealm,
    String toRealm,
    String breakthroughType,
    String modelName,
    Integer tokensUsed,
    Instant createdAt
) {}
```

- [ ] **Step 2: 在 AIAnalysisService 中添加场景生成方法**

```java
// 在 AIAnalysisService.java 中添加

@Transactional
public BattleSceneResponse generateBattleScene(Long novelId, BattleSceneRequest request) {
    // 获取战斗体系设定
    List<Character> participants = request.participantIds().stream()
            .map(id -> characterRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + id)))
            .toList();

    String prompt = buildBattleScenePrompt(novelId, participants, request);
    String result = llmClient.generate(prompt);

    AIAnalysisResult analysis = saveAnalysisResult(novelId, null, "BATTLE_SCENE", prompt, result);

    return new BattleSceneResponse(
            analysis.getId(),
            result,
            participants.stream().map(Character::getName).toList(),
            request.sceneType(),
            llmClient.getModelName(),
            llmClient.estimateTokens(prompt + result),
            analysis.getCreatedAt()
    );
}

@Transactional
public BreakthroughSceneResponse generateBreakthroughScene(Long novelId, BreakthroughSceneRequest request) {
    Character character = characterRepository.findById(request.characterId())
            .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + request.characterId()));

    String prompt = buildBreakthroughScenePrompt(novelId, character, request);
    String result = llmClient.generate(prompt);

    AIAnalysisResult analysis = saveAnalysisResult(novelId, null, "BREAKTHROUGH_SCENE", prompt, result);

    return new BreakthroughSceneResponse(
            analysis.getId(),
            result,
            character.getName(),
            request.fromRealm(),
            request.toRealm(),
            request.breakthroughType(),
            llmClient.getModelName(),
            llmClient.estimateTokens(prompt + result),
            analysis.getCreatedAt()
    );
}

private String buildBattleScenePrompt(Long novelId, List<Character> participants, BattleSceneRequest request) {
    StringBuilder prompt = new StringBuilder();
    prompt.append("请根据战斗体系设定，生成一场精彩的战斗场景：\n\n");

    prompt.append("【参战角色】\n");
    for (Character c : participants) {
        prompt.append("- ").append(c.getName())
                .append("（").append(c.getIdentity() != null ? c.getIdentity() : "未知身份").append("）\n");
    }

    prompt.append("\n【战斗设定】\n");
    prompt.append("场景类型：").append(request.sceneType() != null ? request.sceneType() : "单挑").append("\n");
    prompt.append("战斗强度：").append(request.intensity() != null ? request.intensity() : "medium").append("\n");
    prompt.append("战斗背景：").append(request.context() != null ? request.context() : "无特殊背景").append("\n");
    prompt.append("目标字数：").append(request.targetWordCount() != null ? request.targetWordCount() : 800).append("\n\n");

    prompt.append("【生成要求】\n");
    prompt.append("1. 战斗过程要符合角色能力设定\n");
    prompt.append("2. 战斗描写要有层次感：起因、交锋、高潮、结果\n");
    prompt.append("3. 融入战斗体系的技能和数值规则\n");
    prompt.append("4. 场面要生动，让读者有代入感\n\n");

    prompt.append("请开始描写战斗场景：");

    return prompt.toString();
}

private String buildBreakthroughScenePrompt(Long novelId, Character character, BreakthroughSceneRequest request) {
    StringBuilder prompt = new StringBuilder();
    prompt.append("请根据修炼体系设定，生成一个角色境界突破的场景：\n\n");

    prompt.append("【角色信息】\n");
    prompt.append("姓名：").append(character.getName()).append("\n");
    prompt.append("身份：").append(character.getIdentity() != null ? character.getIdentity() : "未知").append("\n\n");

    prompt.append("【突破设定】\n");
    prompt.append("当前境界：").append(request.fromRealm() != null ? request.fromRealm() : "未知").append("\n");
    prompt.append("目标境界：").append(request.toRealm() != null ? request.toRealm() : "未知").append("\n");
    prompt.append("突破类型：").append(request.breakthroughType() != null ? request.breakthroughType() : "冲关").append("\n");
    prompt.append("背景：").append(request.context() != null ? request.context() : "无特殊背景").append("\n");
    prompt.append("目标字数：").append(request.targetWordCount() != null ? request.targetWordCount() : 1000).append("\n\n");

    prompt.append("【生成要求】\n");
    prompt.append("1. 突破过程要有紧张感和仪式感\n");
    prompt.append("2. 描写境界变化带来的力量提升感受\n");
    prompt.append("3. 符合修炼体系的设定规则\n");
    prompt.append("4. 场景要生动，有画面感\n\n");

    prompt.append("请开始描写突破场景：");

    return prompt.toString();
}
```

- [ ] **Step 3: 在 AIAnalysisController 中添加端点**

```java
@Operation(summary = "AI生成战斗场景", security = @SecurityRequirement(name = "bearerAuth"))
@PostMapping("/battle-scene")
public ResponseEntity<BattleSceneResponse> generateBattleScene(
        @PathVariable Long novelId,
        @Valid @RequestBody BattleSceneRequest request,
        @AuthenticationPrincipal UserPrincipal principal) {
    BattleSceneResponse response = aiAnalysisService.generateBattleScene(novelId, request);
    return ResponseEntity.ok(response);
}

@Operation(summary = "AI生成突破场景", security = @SecurityRequirement(name = "bearerAuth"))
@PostMapping("/breakthrough-scene")
public ResponseEntity<BreakthroughSceneResponse> generateBreakthroughScene(
        @PathVariable Long novelId,
        @Valid @RequestBody BreakthroughSceneRequest request,
        @AuthenticationPrincipal UserPrincipal principal) {
    BreakthroughSceneResponse response = aiAnalysisService.generateBreakthroughScene(novelId, request);
    return ResponseEntity.ok(response);
}
```

- [ ] **Step 4: 提交**

```bash
git add novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/BattleScene*.java
git add novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/BreakthroughScene*.java
git add novelmate-application/src/main/java/com/myagent/novelmate/application/service/AIAnalysisService.java
git add novelmate-interfaces/src/main/java/com/myagent/novelmate/interfaces/controller/AIAnalysisController.java
git commit -m "feat(ai): add battle and breakthrough scene generation"
```

---

## Phase 6: P1 功能 - 情节工具增强

### Task 6.1: AI 检测冲突点、揭示建议、利益分析（FR-171, FR-179, FR-199）

**Files:**
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/ConflictDetectionResponse.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/ForeshadowingRevealSuggestionResponse.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/InterestAnalysisResponse.java`
- Modify: `novelmate-application/src/main/java/com/myagent/novelmate/application/service/AIAnalysisService.java`

- [ ] **Step 1: 创建响应 DTO**

```java
// ConflictDetectionResponse.java
package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

public record ConflictDetectionResponse(
    List<ConflictItem> conflicts,
    String analysisSummary
) {
    public record ConflictItem(
        String conflictName,
        String conflictType,      // PERSON_VS_PERSON, PERSON_VS_ENV, PERSON_VS_SELF, PERSON_VS_SOCIETY
        String description,
        List<String> participants,
        String intensity,         // low, medium, high
        String potentialDevelopment
    ) {}
}

// ForeshadowingRevealSuggestionResponse.java
package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

public record ForeshadowingRevealSuggestionResponse(
    Long foreshadowingId,
    String foreshadowingName,
    String currentStatus,
    List<RevealOption> revealOptions,
    String bestTiming,
    String detailedSuggestion
) {
    public record RevealOption(
        String method,
        String description,
        Integer suggestedChapter,
        String pros
    ) {}
}

// InterestAnalysisResponse.java
package com.myagent.novelmate.application.dto.analysis;

import java.util.List;

public record InterestAnalysisResponse(
    Long characterId,
    String characterName,
    List<InterestAlignment> alignments,
    String overallAnalysis,
    boolean hasIssue
) {
    public record InterestAlignment(
        String interestType,
        String characterGoal,
        String observedBehavior,
        String alignmentStatus,  // aligned, misaligned, neutral
        String suggestion
    ) {}
}
```

- [ ] **Step 2: 在 AIAnalysisService 中添加方法（实现逻辑类似前面的模式）**

- [ ] **Step 3: 在 AIAnalysisController 中添加端点**

```java
@Operation(summary = "AI检测章节潜在冲突点", security = @SecurityRequirement(name = "bearerAuth"))
@PostMapping("/detect-conflict")
public ResponseEntity<ConflictDetectionResponse> detectConflict(
        @PathVariable Long novelId,
        @RequestParam Long chapterId,
        @AuthenticationPrincipal UserPrincipal principal) {
    ConflictDetectionResponse response = aiAnalysisService.detectPotentialConflicts(novelId, chapterId);
    return ResponseEntity.ok(response);
}

@Operation(summary = "AI建议伏笔揭示方式", security = @SecurityRequirement(name = "bearerAuth"))
@PostMapping("/foreshadowings/{foreshadowingId}/reveal-suggestion")
public ResponseEntity<ForeshadowingRevealSuggestionResponse> suggestReveal(
        @PathVariable Long novelId,
        @PathVariable Long foreshadowingId,
        @AuthenticationPrincipal UserPrincipal principal) {
    ForeshadowingRevealSuggestionResponse response = aiAnalysisService.suggestForeshadowingReveal(novelId, foreshadowingId);
    return ResponseEntity.ok(response);
}

@Operation(summary = "AI分析角色利益诉求", security = @SecurityRequirement(name = "bearerAuth"))
@PostMapping("/analyze-interest")
public ResponseEntity<List<InterestAnalysisResponse>> analyzeInterest(
        @PathVariable Long novelId,
        @RequestParam Long chapterId,
        @AuthenticationPrincipal UserPrincipal principal) {
    List<InterestAnalysisResponse> response = aiAnalysisService.analyzeCharacterInterestAlignment(novelId, chapterId);
    return ResponseEntity.ok(response);
}
```

- [ ] **Step 4: 提交**

```bash
git add novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/ConflictDetectionResponse.java
git add novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/ForeshadowingRevealSuggestionResponse.java
git add novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/InterestAnalysisResponse.java
git add novelmate-application/src/main/java/com/myagent/novelmate/application/service/AIAnalysisService.java
git add novelmate-interfaces/src/main/java/com/myagent/novelmate/interfaces/controller/AIAnalysisController.java
git commit -m "feat(ai): add conflict detection, reveal suggestion and interest analysis"
```

---

## Phase 7: P1 功能 - 章节即时分析与备份加密

### Task 7.1: 章节即时分析（FR-073）

**Files:**
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/ChapterInstantAnalysisResponse.java`
- Modify: `novelmate-application/src/main/java/com/myagent/novelmate/application/service/AIAnalysisService.java`

- [ ] **Step 1: 创建响应 DTO**

```java
// ChapterInstantAnalysisResponse.java
package com.myagent.novelmate.application.dto.analysis;

import com.myagent.novelmate.domain.analysis.ChapterInstantAnalysis;
import java.math.BigDecimal;
import java.time.Instant;

public record ChapterInstantAnalysisResponse(
    Long chapterId,
    BigDecimal plotPaceScore,
    BigDecimal emotionalIntensityScore,
    String paceAnalysis,
    String emotionalCurve,
    String suggestions,
    String modelName,
    Instant analyzedAt
) {
    public static ChapterInstantAnalysisResponse fromEntity(ChapterInstantAnalysis a) {
        return new ChapterInstantAnalysisResponse(
                a.getChapter().getId(),
                a.getPlotPaceScore(),
                a.getEmotionalIntensityScore(),
                a.getPaceAnalysis(),
                a.getEmotionalCurve(),
                a.getSuggestions(),
                a.getModelName(),
                a.getAnalyzedAt()
        );
    }
}
```

- [ ] **Step 2: 在 AIAnalysisService 中添加方法**

- [ ] **Step 3: 提交**

```bash
git commit -m "feat(ai): add chapter instant analysis"
```

---

### Task 7.2: 备份文件加密（FR-162）

**Files:**
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/user/BackupResponse.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/user/UserDataExport.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/service/BackupService.java`
- Create: `novelmate-interfaces/src/main/java/com/myagent/novelmate/interfaces/controller/BackupController.java`

- [ ] **Step 1: 创建备份 DTO**

```java
// BackupResponse.java
package com.myagent.novelmate.application.dto.user;

import java.time.Instant;

public record BackupResponse(
    String fileName,
    Long fileSize,
    Boolean encrypted,
    Instant createdAt,
    String downloadUrl
) {}

// UserDataExport.java
package com.myagent.novelmate.application.dto.user;

import java.util.List;

public record UserDataExport(
    Long userId,
    String username,
    List<NovelExport> novels,
    List<CharacterExport> characters,
    List<SettingExport> settings,
    String exportedAt
) {
    public record NovelExport(Long id, String title, String genre, List<ChapterExport> chapters) {}
    public record ChapterExport(Long id, Integer number, String title, String content) {}
    public record CharacterExport(Long id, String name, String identity, String novelId) {}
    public record SettingExport(String key, String value) {}
}
```

- [ ] **Step 2: 创建 BackupService**

```java
package com.myagent.novelmate.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.myagent.novelmate.application.dto.user.*;
import com.myagent.novelmate.domain.backup.BackupRecord;
import com.myagent.novelmate.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.spec.KeySpec;
import java.time.Instant;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class BackupService {

    private final BackupRecordRepository backupRecordRepository;
    private final NovelRepository novelRepository;
    private final ChapterRepository chapterRepository;
    private final CharacterRepository characterRepository;
    private final ObjectMapper objectMapper;

    @Value("${backup.encryption.key:default-encryption-key}")
    private String encryptionKey;

    @Value("${backup.storage.path:./backups}")
    private String backupPath;

    private static final String ALGORITHM = "AES";
    private static final int KEY_LENGTH = 256;

    public BackupResponse createEncryptedBackup(Long userId, String password) throws Exception {
        // 1. 收集用户数据
        UserDataExport data = collectUserData(userId);

        // 2. 序列化为 JSON
        String json = objectMapper.writeValueAsString(data);

        // 3. 派生加密密钥
        SecretKey key = deriveKey(password, encryptionKey);

        // 4. AES-256 加密
        byte[] encrypted = encrypt(json.getBytes(StandardCharsets.UTF_8), key);

        // 5. 保存文件
        String fileName = "novelmate_backup_" + Instant.now().toEpochMilli() + ".nmbackup";
        Path filePath = Paths.get(backupPath, fileName);
        Files.createDirectories(filePath.getParent());
        Files.write(filePath, encrypted);

        // 6. 记录备份
        BackupRecord record = BackupRecord.builder()
                .userId(userId)
                .fileName(fileName)
                .fileSize((long) encrypted.length)
                .encrypted(true)
                .backupType("FULL")
                .build();
        backupRecordRepository.save(record);

        log.info("Encrypted backup created for user {}: {}", userId, fileName);

        return new BackupResponse(
                fileName,
                (long) encrypted.length,
                true,
                Instant.now(),
                "/api/v1/user/backup/download/" + fileName
        );
    }

    public UserDataExport restoreBackup(Long userId, MultipartFile file, String password) throws Exception {
        // 1. 读取加密文件
        byte[] encrypted = file.getBytes();

        // 2. 派生解密密钥
        SecretKey key = deriveKey(password, encryptionKey);

        // 3. 解密
        byte[] decrypted = decrypt(encrypted, key);

        // 4. 解析数据
        UserDataExport data = objectMapper.readValue(decrypted, UserDataExport.class);

        // 5. 恢复数据
        restoreUserData(userId, data);

        log.info("Backup restored for user {}", userId);

        return data;
    }

    private UserDataExport collectUserData(Long userId) {
        // 收集用户的小说、章节、角色等数据
        // 实现略，按实际数据结构收集
        return new UserDataExport(userId, "user", List.of(), List.of(), List.of(), Instant.now().toString());
    }

    private void restoreUserData(Long userId, UserDataExport data) {
        // 恢复用户数据
        // 实现略，按实际数据结构恢复
    }

    private SecretKey deriveKey(String password, String salt) throws Exception {
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(password.toCharArray(), salt.getBytes(StandardCharsets.UTF_8), 65536, KEY_LENGTH);
        return new SecretKeySpec(factory.generateSecret(spec).getEncoded(), ALGORITHM);
    }

    private byte[] encrypt(byte[] data, SecretKey key) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, key);
        return cipher.doFinal(data);
    }

    private byte[] decrypt(byte[] encrypted, SecretKey key) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, key);
        return cipher.doFinal(encrypted);
    }
}
```

- [ ] **Step 3: 创建 BackupController**

- [ ] **Step 4: 提交**

```bash
git commit -m "feat(backup): add encrypted backup and restore functionality"
```

---

## Phase 8: P2 功能

### Task 8.1: 角色头像上传（FR-046）

**Files:**
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/service/AvatarService.java`
- Create: `novelmate-interfaces/src/main/java/com/myagent/novelmate/interfaces/controller/AvatarController.java`

- [ ] **Step 1: 创建 AvatarService（使用 MinIO）**

- [ ] **Step 2: 创建 AvatarController**

- [ ] **Step 3: 提交**

```bash
git commit -m "feat(avatar): add character avatar upload with MinIO storage"
```

---

### Task 8.2: 世界观关系图谱（FR-060）

**Files:**
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/visualization/WorldRelationGraphResponse.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/visualization/GraphNode.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/visualization/GraphEdge.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/service/VisualizationService.java`

- [ ] **Step 1: 创建图谱 DTO 和服务**

- [ ] **Step 2: 提交**

```bash
git commit -m "feat(visualization): add world relation graph generation"
```

---

### Task 8.3: 灵感收集完整功能（FR-061~064）

**Files:**
- Modify: `novelmate-domain/src/main/java/com/myagent/novelmate/domain/inspiration/Inspiration.java`
- Modify: `novelmate-application/src/main/java/com/myagent/novelmate/application/service/InspirationService.java`

- [ ] **Step 1: 扩展 Inspiration 实体**

- [ ] **Step 2: 在 InspirationService 中添加完整功能**

- [ ] **Step 3: 提交**

```bash
git commit -m "feat(inspiration): add complete inspiration collection features"
```

---

### Task 8.4: 法宝炼制配方（FR-096）

**Files:**
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/system/ArtifactRecipeResponse.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/system/ArtifactRecipeCreateRequest.java`
- Modify: `novelmate-application/src/main/java/com/myagent/novelmate/application/service/ArtifactService.java`

- [ ] **Step 1: 创建配方 DTO**

- [ ] **Step 2: 在 ArtifactService 中添加配方管理**

- [ ] **Step 3: 提交**

```bash
git commit -m "feat(artifact): add artifact recipe management with AI generation"
```

---

### Task 8.5: EPUB/DOCX 导入（FR-108, FR-109）

**Files:**
- Modify: `novelmate-application/src/main/java/com/myagent/novelmate/application/service/ImportService.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/parser/EpubParser.java`
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/parser/DocxParser.java`

- [ ] **Step 1: 添加 Maven 依赖**

```xml
<!-- pom.xml -->
<dependency>
    <groupId>org.apache.poi</groupId>
    <artifactId>poi-ooxml</artifactId>
    <version>5.2.5</version>
</dependency>
```

- [ ] **Step 2: 创建解析器**

- [ ] **Step 3: 在 ImportService 中添加导入方法**

- [ ] **Step 4: 提交**

```bash
git commit -m "feat(import): add EPUB and DOCX import support"
```

---

### Task 8.6: 角色弧光分析（FR-115）

**Files:**
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/analysis/CharacterArcAnalysisResponse.java`
- Modify: `novelmate-application/src/main/java/com/myagent/novelmate/application/service/AIAnalysisService.java`

- [ ] **Step 1: 创建弧光分析 DTO**

- [ ] **Step 2: 在 AIAnalysisService 中添加方法**

- [ ] **Step 3: 提交**

```bash
git commit -m "feat(ai): add character arc analysis"
```

---

### Task 8.7: 日历热力图（FR-151）

**Files:**
- Create: `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/user/CalendarHeatmapResponse.java`
- Modify: `novelmate-interfaces/src/main/java/com/myagent/novelmate/interfaces/controller/UserController.java`

- [ ] **Step 1: 创建热力图 DTO**

- [ ] **Step 2: 在 UserController 中添加端点**

- [ ] **Step 3: 提交**

```bash
git commit -m "feat(user): add calendar heatmap for writing activity"
```

---

## Phase 9: 前端适配（可选）

### Task 9.1: 前端 API 调用更新

**Files:**
- Modify: `novelmate-frontend/src/api/ai.ts`
- Modify: `novelmate-frontend/src/api/character.ts`
- Modify: `novelmate-frontend/src/api/user.ts`

- [ ] **Step 1: 添加新 API 调用方法**

- [ ] **Step 2: 提交**

```bash
git commit -m "feat(frontend): add API calls for new features"
```

---

## 检查清单

### 规格覆盖确认

| 需求ID | 功能 | 任务编号 |
|--------|------|---------|
| FR-178 | AI检测未揭示伏笔 | Task 2.2 |
| FR-193 | AI信息边界校验 | Task 2.2 |
| FR-049 | AI提取角色信息 | Task 4.1 |
| FR-050 | 角色出场记录 | Task 4.2 |
| FR-056 | AI生成大纲建议 | Task 5.1 |
| FR-057 | AI优化大纲 | Task 5.1 |
| FR-083 | AI战斗场景 | Task 5.2 |
| FR-093 | AI突破场景 | Task 5.2 |
| FR-101 | AI遵循天道规则 | Task 5.2 |
| FR-033 | 增强强度调节 | Task 3.1 |
| FR-038 | 参考作品自动匹配 | Task 3.2 |
| FR-171 | AI检测冲突点 | Task 6.1 |
| FR-179 | AI揭示建议 | Task 6.1 |
| FR-199 | AI利益分析 | Task 6.1 |
| FR-073 | 章节即时分析 | Task 7.1 |
| FR-162 | 备份加密 | Task 7.2 |
| FR-046 | 角色头像上传 | Task 8.1 |
| FR-060 | 世界观关系图谱 | Task 8.2 |
| FR-061~064 | 灵感收集完整功能 | Task 8.3 |
| FR-096 | 法宝炼制配方 | Task 8.4 |
| FR-108 | EPUB导入 | Task 8.5 |
| FR-109 | DOCX导入 | Task 8.5 |
| FR-115 | 角色弧光分析 | Task 8.6 |
| FR-151 | 日历热力图 | Task 8.7 |

---

*计划版本 1.0 - 2026-04-07*