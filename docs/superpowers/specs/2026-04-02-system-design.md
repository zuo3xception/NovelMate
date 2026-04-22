---
title: 体系设定模块设计
date: 2026-04-02
version: 2.0
status: approved
---

# 体系设定模块设计文档

## 1. 模块概述

### 1.1 模块目标
实现数值系统、战斗体系、修炼体系、升级体系、法宝体系、天道规则的定义和管理功能，支持 AI 生成时遵循体系设定。

### 1.2 对应用户故事
| ID | 用户故事 | 优先级 |
|----|----------|--------|
| US-029 | 作为作者，我想要定义小说的数值系统（如灵力值、战斗力、修为等），以便量化角色能力 | 高 |
| US-030 | 作为作者，我想要定义数值属性的计算规则和成长公式，以便保持战力体系一致 | 高 |
| US-031 | 作为作者，我想要查看角色的当前数值属性（基于体系设定），以便了解角色实力 | 中 |
| US-032 | 作为作者，我想要创建战斗体系，定义技能类型、伤害规则、战斗流程，以便设计合理的战斗场景 | 高 |
| US-033 | 作为作者，我想要定义技能库，包括技能名称、等级、效果、消耗等，以便角色使用统一的技能体系 | 中 |
| US-034 | 作为作者，我想要 AI 根据战斗体系生成战斗场景描述，以便快速创作战斗情节 | 中 |
| US-035 | 作为作者，我想要创建升级体系，定义等级划分、升级条件、属性成长，以便角色成长有迹可循 | 高 |
| US-036 | 作为作者，我想要创建修炼体系，定义境界划分、突破条件、修炼方法，以便构建仙侠/玄幻类小说的核心设定 | 高 |
| US-037 | 作为作者，我想要定义每个境界的特征和能力差异，以便区分不同境界角色的实力 | 中 |
| US-038 | 作为作者，我想要 AI 根据修炼体系自动生成突破场景描述，以便快速创作修炼情节 | 中 |
| US-039 | 作为作者，我想要创建法宝体系，定义法宝等级、属性、炼制方法，以便统一法宝相关设定 | 中 |
| US-040 | 作为作者，我想要管理法宝库，包括法宝名称、等级、效果、归属等，以便追踪法宝信息 | 中 |
| US-041 | 作为作者，我想要定义天道规则，包括世界法则、因果规则、禁忌等，以便设定世界的底层逻辑 | 中 |
| US-042 | 作为作者，我想要让 AI 在生成内容时遵循我定义的天道规则，以便保持设定一致性 | 中 |
| US-043 | 作为作者，我想要校验章节内容是否符合数值系统和体系设定，以便发现战力崩坏问题 | 高 |
| US-044 | 作为作者，我想要查看角色的完整属性面板（数值 + 境界 + 技能 + 法宝），以便全面了解角色 | 中 |

### 1.3 对应功能需求
- **数值系统**: FR-074 ~ FR-078
- **战斗体系**: FR-079 ~ FR-083
- **升级体系**: FR-084 ~ FR-087
- **修炼体系**: FR-088 ~ FR-093
- **法宝体系**: FR-094 ~ FR-097
- **天道规则**: FR-098 ~ FR-101
- **体系校验**: FR-102 ~ FR-106

---

## 2. API 设计

### 2.1 数值系统 API

```
POST   /api/novels/{novel_id}/system/attributes          - 创建数值属性
GET    /api/novels/{novel_id}/system/attributes          - 获取数值属性列表
PUT    /api/system/attributes/{id}                       - 更新数值属性
DELETE /api/system/attributes/{id}                       - 删除数值属性
POST   /api/system/attributes/{id}/calculate             - 计算角色数值
GET    /api/novels/{novel_id}/characters/{id}/stats      - 获取角色数值面板
```

### 2.2 战斗体系 API

```
POST   /api/novels/{novel_id}/system/combat              - 创建战斗体系
GET    /api/novels/{novel_id}/system/combat              - 获取战斗体系
POST   /api/novels/{novel_id}/system/skills              - 创建技能
GET    /api/novels/{novel_id}/system/skills              - 获取技能列表
PUT    /api/system/skills/{id}                           - 更新技能
DELETE /api/system/skills/{id}                           - 删除技能
POST   /api/characters/{id}/skills                       - 为角色分配技能
GET    /api/characters/{id}/skills                       - 获取角色技能
```

### 2.3 修炼体系 API

```
POST   /api/novels/{novel_id}/system/cultivation         - 创建修炼体系
GET    /api/novels/{novel_id}/system/cultivation         - 获取修炼体系
POST   /api/novels/{novel_id}/system/realms              - 创建境界
GET    /api/novels/{novel_id}/system/realms              - 获取境界列表
PUT    /api/system/realms/{id}                           - 更新境界
DELETE /api/system/realms/{id}                           - 删除境界
POST   /api/characters/{id}/cultivation/breakthrough     - 角色突破
GET    /api/characters/{id}/cultivation                  - 获取角色修炼信息
```

### 2.4 法宝体系 API

```
POST   /api/novels/{novel_id}/system/treasures           - 创建法宝体系
GET    /api/novels/{novel_id}/system/treasures           - 获取法宝列表
POST   /api/novels/{novel_id}/system/treasures           - 创建法宝
PUT    /api/system/treasures/{id}                        - 更新法宝
DELETE /api/system/treasures/{id}                        - 删除法宝
POST   /api/characters/{id}/treasures                    - 为角色分配法宝
GET    /api/characters/{id}/treasures                    - 获取角色法宝
```

### 2.5 天道规则 API

```
POST   /api/novels/{novel_id}/system/rules               - 创建天道规则
GET    /api/novels/{novel_id}/system/rules               - 获取天道规则列表
PUT    /api/system/rules/{id}                            - 更新天道规则
DELETE /api/system/rules/{id}                            - 删除天道规则
POST   /api/novels/{novel_id}/system/rules/validate      - 校验章节是否符合规则
```

### 2.6 体系校验 API

```
POST   /api/chapters/{id}/system/validate                - 校验章节体系一致性
GET    /api/novels/{novel_id}/system/consistency         - 获取小说体系一致性报告
GET    /api/characters/{id}/panel                        - 获取角色完整属性面板
```

---

## 3. 数据模型设计

### 3.1 MySQL 表结构

```sql
-- 数值属性表
CREATE TABLE system_attributes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    novel_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    base_value DECIMAL(10,2) DEFAULT 0,
    max_value DECIMAL(10,2),
    growth_formula TEXT,
    display_unit VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_novel_id (novel_id),
    FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE
);

-- 角色数值表
CREATE TABLE character_stats (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    character_id BIGINT NOT NULL,
    attribute_id BIGINT NOT NULL,
    current_value DECIMAL(10,2) DEFAULT 0,
    computed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_character_attribute (character_id, attribute_id),
    FOREIGN KEY (character_id) REFERENCES characters(id) ON DELETE CASCADE,
    FOREIGN KEY (attribute_id) REFERENCES system_attributes(id) ON DELETE CASCADE
);

-- 战斗体系表
CREATE TABLE combat_systems (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    novel_id BIGINT NOT NULL,
    combat_type ENUM('TURN_BASED', 'REAL_TIME', 'POWER_COMPARISON') NOT NULL,
    damage_formula TEXT,
    combat_flow JSON,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_novel_id (novel_id),
    FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE
);

-- 技能表
CREATE TABLE skills (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    novel_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    skill_type VARCHAR(50),
    skill_level INT DEFAULT 1,
    effect TEXT,
    consumption TEXT,
    cooldown INT,
    requirements TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_novel_id (novel_id),
    FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE
);

-- 角色技能表
CREATE TABLE character_skills (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    character_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    skill_level INT DEFAULT 1,
    proficiency DECIMAL(5,2) DEFAULT 0,
    learned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_character_skill (character_id, skill_id),
    FOREIGN KEY (character_id) REFERENCES characters(id) ON DELETE CASCADE,
    FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE
);

-- 修炼体系表
CREATE TABLE cultivation_systems (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    novel_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_novel_id (novel_id),
    FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE
);

-- 境界表
CREATE TABLE cultivation_realms (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    cultivation_system_id BIGINT NOT NULL,
    realm_name VARCHAR(100) NOT NULL,
    realm_order INT NOT NULL,
    description TEXT,
    requirements TEXT,
    abilities TEXT,
    lifespan_bonus INT DEFAULT 0,
    UNIQUE KEY uk_system_order (cultivation_system_id, realm_order),
    FOREIGN KEY (cultivation_system_id) REFERENCES cultivation_systems(id) ON DELETE CASCADE
);

-- 角色修炼表
CREATE TABLE character_cultivation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    character_id BIGINT NOT NULL,
    cultivation_system_id BIGINT NOT NULL,
    current_realm_id BIGINT,
    realm_progress DECIMAL(5,2) DEFAULT 0,
    breakthrough_attempts INT DEFAULT 0,
    UNIQUE KEY uk_character_cultivation (character_id),
    FOREIGN KEY (character_id) REFERENCES characters(id) ON DELETE CASCADE,
    FOREIGN KEY (cultivation_system_id) REFERENCES cultivation_systems(id) ON DELETE CASCADE,
    FOREIGN KEY (current_realm_id) REFERENCES cultivation_realms(id) ON DELETE SET NULL
);

-- 法宝体系表
CREATE TABLE treasure_systems (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    novel_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    grade_system JSON,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_novel_id (novel_id),
    FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE
);

-- 法宝表
CREATE TABLE magical_treasures (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    novel_id BIGINT NOT NULL,
    treasure_system_id BIGINT,
    name VARCHAR(100) NOT NULL,
    grade VARCHAR(50),
    treasure_type VARCHAR(50),
    effects TEXT,
    requirements TEXT,
    owner_character_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_novel_id (novel_id),
    INDEX idx_owner (owner_character_id),
    FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE,
    FOREIGN KEY (treasure_system_id) REFERENCES treasure_systems(id) ON DELETE SET NULL,
    FOREIGN KEY (owner_character_id) REFERENCES characters(id) ON DELETE SET NULL
);

-- 天道规则表
CREATE TABLE world_rules (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    novel_id BIGINT NOT NULL,
    rule_name VARCHAR(100) NOT NULL,
    rule_type VARCHAR(50),
    description TEXT,
    constraints JSON,
    violation_consequences TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_novel_id (novel_id),
    FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE
);
```

---

## 4. 服务层设计

### 4.1 实体类设计

```java
/**
 * 数值属性实体
 */
@Entity
@Table(name = "system_attributes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemAttribute {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long novelId;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal baseValue = BigDecimal.ZERO;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal maxValue;
    
    @Column(columnDefinition = "TEXT")
    private String growthFormula;
    
    @Column(length = 20)
    private String displayUnit;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}

/**
 * 角色数值实体
 */
@Entity
@Table(name = "character_stats")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CharacterStat {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long characterId;
    
    @Column(nullable = false)
    private Long attributeId;
    
    @Column(precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal currentValue = BigDecimal.ZERO;
    
    @CreationTimestamp
    private LocalDateTime computedAt;
}

/**
 * 战斗体系实体
 */
@Entity
@Table(name = "combat_systems")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CombatSystem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long novelId;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CombatType combatType;
    
    @Column(columnDefinition = "TEXT")
    private String damageFormula;
    
    @Column(columnDefinition = "JSON")
    private String combatFlow;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}

public enum CombatType {
    TURN_BASED,     // 回合制
    REAL_TIME,      // 实时制
    POWER_COMPARISON // 战力对比
}

/**
 * 技能实体
 */
@Entity
@Table(name = "skills")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Skill {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long novelId;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(length = 50)
    private String skillType;
    
    @Builder.Default
    private Integer skillLevel = 1;
    
    @Column(columnDefinition = "TEXT")
    private String effect;
    
    @Column(columnDefinition = "TEXT")
    private String consumption;
    
    private Integer cooldown;
    
    @Column(columnDefinition = "TEXT")
    private String requirements;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}

/**
 * 角色技能实体
 */
@Entity
@Table(name = "character_skills")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CharacterSkill {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long characterId;
    
    @Column(nullable = false)
    private Long skillId;
    
    @Builder.Default
    private Integer skillLevel = 1;
    
    @Column(precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal proficiency = BigDecimal.ZERO;
    
    @CreationTimestamp
    private LocalDateTime learnedAt;
}

/**
 * 修炼体系实体
 */
@Entity
@Table(name = "cultivation_systems")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CultivationSystem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long novelId;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}

/**
 * 境界实体
 */
@Entity
@Table(name = "cultivation_realms")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CultivationRealm {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long cultivationSystemId;
    
    @Column(nullable = false, length = 100)
    private String realmName;
    
    @Column(nullable = false)
    private Integer realmOrder;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(columnDefinition = "TEXT")
    private String requirements;
    
    @Column(columnDefinition = "TEXT")
    private String abilities;
    
    @Builder.Default
    private Integer lifespanBonus = 0;
}

/**
 * 角色修炼实体
 */
@Entity
@Table(name = "character_cultivation")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CharacterCultivation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long characterId;
    
    @Column(nullable = false)
    private Long cultivationSystemId;
    
    private Long currentRealmId;
    
    @Column(precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal realmProgress = BigDecimal.ZERO;
    
    @Builder.Default
    private Integer breakthroughAttempts = 0;
}

/**
 * 法宝体系实体
 */
@Entity
@Table(name = "treasure_systems")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TreasureSystem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long novelId;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(columnDefinition = "JSON")
    private String gradeSystem;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}

/**
 * 法宝实体
 */
@Entity
@Table(name = "magical_treasures")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MagicalTreasure {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long novelId;
    
    private Long treasureSystemId;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(length = 50)
    private String grade;
    
    @Column(length = 50)
    private String treasureType;
    
    @Column(columnDefinition = "TEXT")
    private String effects;
    
    @Column(columnDefinition = "TEXT")
    private String requirements;
    
    private Long ownerCharacterId;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}

/**
 * 天道规则实体
 */
@Entity
@Table(name = "world_rules")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorldRule {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long novelId;
    
    @Column(nullable = false, length = 100)
    private String ruleName;
    
    @Column(length = 50)
    private String ruleType;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(columnDefinition = "JSON")
    private String constraints;
    
    @Column(columnDefinition = "TEXT")
    private String violationConsequences;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
```

### 4.2 SystemApplicationService

```java
@Service
@RequiredArgsConstructor
@Transactional
public class SystemApplicationService {

    private final SystemService systemService;
    private final AttributeRepository attributeRepository;
    private final CombatSystemRepository combatSystemRepository;
    private final SkillRepository skillRepository;
    private final CultivationSystemRepository cultivationSystemRepository;
    private final TreasureSystemRepository treasureSystemRepository;
    private final WorldRuleRepository worldRuleRepository;

    // ==================== 数值系统 ====================

    /**
     * 创建数值属性
     */
    public SystemAttribute createAttribute(Long novelId, AttributeCreateRequest request) {
        return systemService.createAttribute(novelId, request);
    }

    /**
     * 获取数值属性列表
     */
    @Transactional(readOnly = true)
    public List<SystemAttributeResponse> getAttributes(Long novelId) {
        return attributeRepository.findByNovelIdOrderByCreatedAtDesc(novelId)
                .stream()
                .map(SystemAttributeResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 更新数值属性
     */
    public SystemAttribute updateAttribute(Long attributeId, AttributeUpdateRequest request) {
        return systemService.updateAttribute(attributeId, request);
    }

    /**
     * 删除数值属性
     */
    public void deleteAttribute(Long attributeId) {
        systemService.deleteAttribute(attributeId);
    }

    /**
     * 计算角色数值
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateCharacterStat(Long characterId, Long attributeId) {
        return systemService.calculateCharacterStat(characterId, attributeId);
    }

    /**
     * 获取角色数值面板
     */
    @Transactional(readOnly = true)
    public CharacterStatsPanelResponse getCharacterStatsPanel(Long characterId) {
        return systemService.getCharacterStatsPanel(characterId);
    }

    // ==================== 战斗体系 ====================

    /**
     * 创建战斗体系
     */
    public CombatSystem createCombatSystem(Long novelId, CombatSystemCreateRequest request) {
        return systemService.createCombatSystem(novelId, request);
    }

    /**
     * 获取战斗体系
     */
    @Transactional(readOnly = true)
    public CombatSystemResponse getCombatSystem(Long novelId) {
        return combatSystemRepository.findByNovelId(novelId)
                .map(CombatSystemResponse::fromEntity)
                .orElse(null);
    }

    /**
     * 创建技能
     */
    public Skill createSkill(Long novelId, SkillCreateRequest request) {
        return systemService.createSkill(novelId, request);
    }

    /**
     * 获取技能列表
     */
    @Transactional(readOnly = true)
    public List<SkillResponse> getSkills(Long novelId) {
        return skillRepository.findByNovelIdOrderByCreatedAtDesc(novelId)
                .stream()
                .map(SkillResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 更新技能
     */
    public Skill updateSkill(Long skillId, SkillUpdateRequest request) {
        return systemService.updateSkill(skillId, request);
    }

    /**
     * 删除技能
     */
    public void deleteSkill(Long skillId) {
        systemService.deleteSkill(skillId);
    }

    /**
     * 为角色分配技能
     */
    public CharacterSkill assignSkillToCharacter(Long characterId, Long skillId) {
        return systemService.assignSkillToCharacter(characterId, skillId);
    }

    /**
     * 获取角色技能
     */
    @Transactional(readOnly = true)
    public List<CharacterSkillResponse> getCharacterSkills(Long characterId) {
        return systemService.getCharacterSkills(characterId);
    }

    /**
     * 生成战斗场景
     */
    public String generateCombatScene(Long novelId, List<Long> participantCharacterIds) {
        return systemService.generateCombatScene(novelId, participantCharacterIds);
    }

    // ==================== 修炼体系 ====================

    /**
     * 创建修炼体系
     */
    public CultivationSystem createCultivationSystem(Long novelId, CultivationSystemCreateRequest request) {
        return systemService.createCultivationSystem(novelId, request);
    }

    /**
     * 获取修炼体系
     */
    @Transactional(readOnly = true)
    public CultivationSystemResponse getCultivationSystem(Long novelId) {
        return cultivationSystemRepository.findByNovelId(novelId)
                .map(CultivationSystemResponse::fromEntity)
                .orElse(null);
    }

    /**
     * 创建境界
     */
    public CultivationRealm createRealm(Long systemId, RealmCreateRequest request) {
        return systemService.createRealm(systemId, request);
    }

    /**
     * 获取境界列表
     */
    @Transactional(readOnly = true)
    public List<CultivationRealmResponse> getRealms(Long systemId) {
        return cultivationRealmRepository.findByCultivationSystemIdOrderByRealmOrder(systemId)
                .stream()
                .map(CultivationRealmResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 更新境界
     */
    public CultivationRealm updateRealm(Long realmId, RealmUpdateRequest request) {
        return systemService.updateRealm(realmId, request);
    }

    /**
     * 删除境界
     */
    public void deleteRealm(Long realmId) {
        systemService.deleteRealm(realmId);
    }

    /**
     * 尝试突破
     */
    public BreakthroughResult attemptBreakthrough(Long characterId) {
        return systemService.attemptBreakthrough(characterId);
    }

    /**
     * 获取角色修炼信息
     */
    @Transactional(readOnly = true)
    public CharacterCultivationResponse getCharacterCultivation(Long characterId) {
        return systemService.getCharacterCultivation(characterId);
    }

    /**
     * 生成突破场景
     */
    public String generateBreakthroughScene(Long characterId, Long targetRealmId) {
        return systemService.generateBreakthroughScene(characterId, targetRealmId);
    }

    // ==================== 法宝体系 ====================

    /**
     * 创建法宝体系
     */
    public TreasureSystem createTreasureSystem(Long novelId, TreasureSystemCreateRequest request) {
        return systemService.createTreasureSystem(novelId, request);
    }

    /**
     * 获取法宝列表
     */
    @Transactional(readOnly = true)
    public List<MagicalTreasureResponse> getTreasures(Long novelId) {
        return treasureRepository.findByNovelIdOrderByCreatedAtDesc(novelId)
                .stream()
                .map(MagicalTreasureResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 创建法宝
     */
    public MagicalTreasure createTreasure(Long novelId, TreasureCreateRequest request) {
        return systemService.createTreasure(novelId, request);
    }

    /**
     * 更新法宝
     */
    public MagicalTreasure updateTreasure(Long treasureId, TreasureUpdateRequest request) {
        return systemService.updateTreasure(treasureId, request);
    }

    /**
     * 删除法宝
     */
    public void deleteTreasure(Long treasureId) {
        systemService.deleteTreasure(treasureId);
    }

    /**
     * 为角色分配法宝
     */
    public void assignTreasureToCharacter(Long characterId, Long treasureId) {
        systemService.assignTreasureToCharacter(characterId, treasureId);
    }

    /**
     * 获取角色法宝
     */
    @Transactional(readOnly = true)
    public List<MagicalTreasureResponse> getCharacterTreasures(Long characterId) {
        return treasureRepository.findByOwnerCharacterIdOrderByCreatedAtDesc(characterId)
                .stream()
                .map(MagicalTreasureResponse::fromEntity)
                .collect(Collectors.toList());
    }

    // ==================== 天道规则 ====================

    /**
     * 创建天道规则
     */
    public WorldRule createWorldRule(Long novelId, WorldRuleCreateRequest request) {
        return systemService.createWorldRule(novelId, request);
    }

    /**
     * 获取天道规则列表
     */
    @Transactional(readOnly = true)
    public List<WorldRuleResponse> getWorldRules(Long novelId) {
        return worldRuleRepository.findByNovelIdOrderByCreatedAtDesc(novelId)
                .stream()
                .map(WorldRuleResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 更新天道规则
     */
    public WorldRule updateWorldRule(Long ruleId, WorldRuleUpdateRequest request) {
        return systemService.updateWorldRule(ruleId, request);
    }

    /**
     * 删除天道规则
     */
    public void deleteWorldRule(Long ruleId) {
        systemService.deleteWorldRule(ruleId);
    }

    /**
     * 校验章节是否符合规则
     */
    public RuleValidationReport validateChapterAgainstRules(Long chapterId) {
        return systemService.validateChapterAgainstRules(chapterId);
    }

    // ==================== 体系校验 ====================

    /**
     * 校验章节体系一致性
     */
    public SystemConsistencyReport validateChapterConsistency(Long chapterId) {
        return systemService.validateChapterConsistency(chapterId);
    }

    /**
     * 获取小说体系一致性报告
     */
    @Transactional(readOnly = true)
    public SystemConsistencyReport getNovelConsistency(Long novelId) {
        return systemService.getNovelConsistency(novelId);
    }

    /**
     * 获取角色完整属性面板
     */
    @Transactional(readOnly = true)
    public FullCharacterPanelResponse getCharacterFullPanel(Long characterId) {
        return systemService.getCharacterFullPanel(characterId);
    }
}
```

### 4.3 核心服务类

```java
@Service
@RequiredArgsConstructor
public class SystemService {

    private final AttributeRepository attributeRepository;
    private final CharacterStatRepository characterStatRepository;
    private final CombatSystemRepository combatSystemRepository;
    private final SkillRepository skillRepository;
    private final CharacterSkillRepository characterSkillRepository;
    private final CultivationSystemRepository cultivationSystemRepository;
    private final CultivationRealmRepository cultivationRealmRepository;
    private final CharacterCultivationRepository characterCultivationRepository;
    private final TreasureRepository treasureRepository;
    private final WorldRuleRepository worldRuleRepository;
    private final ChapterRepository chapterRepository;
    private final LlmAdapter llmAdapter;

    // ==================== 数值系统 ====================

    @Transactional
    public SystemAttribute createAttribute(Long novelId, AttributeCreateRequest request) {
        SystemAttribute attribute = SystemAttribute.builder()
                .novelId(novelId)
                .name(request.getName())
                .description(request.getDescription())
                .baseValue(request.getBaseValue())
                .maxValue(request.getMaxValue())
                .growthFormula(request.getGrowthFormula())
                .displayUnit(request.getDisplayUnit())
                .build();
        return attributeRepository.save(attribute);
    }

    public SystemAttribute updateAttribute(Long attributeId, AttributeUpdateRequest request) {
        SystemAttribute attribute = attributeRepository.findById(attributeId)
                .orElseThrow(() -> new ResourceNotFoundException("Attribute not found"));
        
        attribute.setName(request.getName());
        attribute.setDescription(request.getDescription());
        attribute.setBaseValue(request.getBaseValue());
        attribute.setMaxValue(request.getMaxValue());
        attribute.setGrowthFormula(request.getGrowthFormula());
        attribute.setDisplayUnit(request.getDisplayUnit());
        
        return attributeRepository.save(attribute);
    }

    public void deleteAttribute(Long attributeId) {
        attributeRepository.deleteById(attributeId);
    }

    @Transactional(readOnly = true)
    public BigDecimal calculateCharacterStat(Long characterId, Long attributeId) {
        SystemAttribute attribute = attributeRepository.findById(attributeId)
                .orElseThrow(() -> new ResourceNotFoundException("Attribute not found"));
        
        // 根据成长公式计算
        return evaluateGrowthFormula(attribute.getGrowthFormula(), characterId);
    }

    @Transactional(readOnly = true)
    public CharacterStatsPanelResponse getCharacterStatsPanel(Long characterId) {
        List<CharacterStat> stats = characterStatRepository.findByCharacterId(characterId);
        List<SystemAttribute> attributes = attributeRepository.findAllById(
                stats.stream().map(CharacterStat::getAttributeId).collect(Collectors.toList()));
        
        return CharacterStatsPanelResponse.builder()
                .characterId(characterId)
                .stats(stats.stream()
                        .map(stat -> {
                            SystemAttribute attr = attributes.stream()
                                    .filter(a -> a.getId().equals(stat.getAttributeId()))
                                    .findFirst()
                                    .orElse(null);
                            return StatValueResponse.builder()
                                    .attributeId(stat.getAttributeId())
                                    .attributeName(attr != null ? attr.getName() : "Unknown")
                                    .currentValue(stat.getCurrentValue())
                                    .displayUnit(attr != null ? attr.getDisplayUnit() : null)
                                    .build();
                        })
                        .collect(Collectors.toList()))
                .build();
    }

    private BigDecimal evaluateGrowthFormula(String formula, Long characterId) {
        // TODO: 实现成长公式解析和计算
        // 可以使用表达式引擎如 Spring Expression Language (SpEL)
        return BigDecimal.ZERO;
    }

    // ==================== 战斗体系 ====================

    @Transactional
    public CombatSystem createCombatSystem(Long novelId, CombatSystemCreateRequest request) {
        CombatSystem combatSystem = CombatSystem.builder()
                .novelId(novelId)
                .combatType(request.getCombatType())
                .damageFormula(request.getDamageFormula())
                .combatFlow(request.getCombatFlow())
                .description(request.getDescription())
                .build();
        return combatSystemRepository.save(combatSystem);
    }

    @Transactional
    public Skill createSkill(Long novelId, SkillCreateRequest request) {
        Skill skill = Skill.builder()
                .novelId(novelId)
                .name(request.getName())
                .skillType(request.getSkillType())
                .skillLevel(request.getSkillLevel())
                .effect(request.getEffect())
                .consumption(request.getConsumption())
                .cooldown(request.getCooldown())
                .requirements(request.getRequirements())
                .build();
        return skillRepository.save(skill);
    }

    public Skill updateSkill(Long skillId, SkillUpdateRequest request) {
        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));
        
        skill.setName(request.getName());
        skill.setSkillType(request.getSkillType());
        skill.setSkillLevel(request.getSkillLevel());
        skill.setEffect(request.getEffect());
        skill.setConsumption(request.getConsumption());
        skill.setCooldown(request.getCooldown());
        skill.setRequirements(request.getRequirements());
        
        return skillRepository.save(skill);
    }

    public void deleteSkill(Long skillId) {
        skillRepository.deleteById(skillId);
    }

    @Transactional
    public CharacterSkill assignSkillToCharacter(Long characterId, Long skillId) {
        // 检查是否已存在
        Optional<CharacterSkill> existing = characterSkillRepository
                .findByCharacterIdAndSkillId(characterId, skillId);
        
        if (existing.isPresent()) {
            throw new DuplicateResourceException("Character already has this skill");
        }
        
        CharacterSkill characterSkill = CharacterSkill.builder()
                .characterId(characterId)
                .skillId(skillId)
                .build();
        return characterSkillRepository.save(characterSkill);
    }

    @Transactional(readOnly = true)
    public List<CharacterSkillResponse> getCharacterSkills(Long characterId) {
        return characterSkillRepository.findByCharacterIdOrderByLearnedAtDesc(characterId)
                .stream()
                .map(CharacterSkillResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public String generateCombatScene(Long novelId, List<Long> participantCharacterIds) {
        CombatSystem combatSystem = combatSystemRepository.findByNovelId(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("Combat system not found"));
        
        // 获取参战角色信息
        // 获取技能信息
        // 构建 Prompt
        String prompt = buildCombatScenePrompt(combatSystem, participantCharacterIds);
        
        return llmAdapter.generate(prompt, GenerationOptions.builder()
                .temperature(0.7)
                .maxTokens(1000)
                .build());
    }

    private String buildCombatScenePrompt(CombatSystem combat, List<Long> characterIds) {
        // 构建战斗场景 Prompt
        return String.format("""
            请根据以下战斗体系设定生成战斗场景：
            
            战斗类型：%s
            伤害公式：%s
            战斗流程：%s
            
            参战角色 ID: %s
            
            请生成一段符合上述设定的战斗场景描述。
            """, 
            combat.getCombatType(),
            combat.getDamageFormula(),
            combat.getCombatFlow(),
            characterIds);
    }

    // ==================== 修炼体系 ====================

    @Transactional
    public CultivationSystem createCultivationSystem(Long novelId, CultivationSystemCreateRequest request) {
        CultivationSystem system = CultivationSystem.builder()
                .novelId(novelId)
                .name(request.getName())
                .description(request.getDescription())
                .build();
        return cultivationSystemRepository.save(system);
    }

    @Transactional
    public CultivationRealm createRealm(Long systemId, RealmCreateRequest request) {
        CultivationRealm realm = CultivationRealm.builder()
                .cultivationSystemId(systemId)
                .realmName(request.getRealmName())
                .realmOrder(request.getRealmOrder())
                .description(request.getDescription())
                .requirements(request.getRequirements())
                .abilities(request.getAbilities())
                .lifespanBonus(request.getLifespanBonus())
                .build();
        return cultivationRealmRepository.save(realm);
    }

    public CultivationRealm updateRealm(Long realmId, RealmUpdateRequest request) {
        CultivationRealm realm = cultivationRealmRepository.findById(realmId)
                .orElseThrow(() -> new ResourceNotFoundException("Realm not found"));
        
        realm.setRealmName(request.getRealmName());
        realm.setDescription(request.getDescription());
        realm.setRequirements(request.getRequirements());
        realm.setAbilities(request.getAbilities());
        realm.setLifespanBonus(request.getLifespanBonus());
        
        return cultivationRealmRepository.save(realm);
    }

    public void deleteRealm(Long realmId) {
        cultivationRealmRepository.deleteById(realmId);
    }

    @Transactional
    public BreakthroughResult attemptBreakthrough(Long characterId) {
        CharacterCultivation cultivation = characterCultivationRepository.findByCharacterId(characterId)
                .orElseThrow(() -> new ResourceNotFoundException("Character cultivation not found"));
        
        // 获取当前境界
        CultivationRealm currentRealm = cultivationRealmRepository.findById(cultivation.getCurrentRealmId())
                .orElse(null);
        
        // 获取下一个境界
        CultivationRealm nextRealm = cultivationRealmRepository
                .findByCultivationSystemIdAndRealmOrderGreaterThanOrderByRealmOrder(
                        cultivation.getCultivationSystemId(), 
                        currentRealm != null ? currentRealm.getRealmOrder() : 0)
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No higher realm available"));
        
        // 增加突破尝试次数
        cultivation.setBreakthroughAttempts(cultivation.getBreakthroughAttempts() + 1);
        characterCultivationRepository.save(cultivation);
        
        // 判断是否突破成功（基于概率或条件）
        boolean success = evaluateBreakthroughSuccess(cultivation, nextRealm);
        
        if (success) {
            cultivation.setCurrentRealmId(nextRealm.getId());
            cultivation.setRealmProgress(BigDecimal.ZERO);
            characterCultivationRepository.save(cultivation);
        }
        
        return BreakthroughResult.builder()
                .characterId(characterId)
                .success(success)
                .currentRealmId(cultivation.getCurrentRealmId())
                .attemptCount(cultivation.getBreakthroughAttempts())
                .build();
    }

    private boolean evaluateBreakthroughSuccess(CharacterCultivation cultivation, CultivationRealm targetRealm) {
        // TODO: 实现突破成功率计算逻辑
        // 可以基于修为进度、尝试次数、随机因素等
        return true;
    }

    @Transactional(readOnly = true)
    public CharacterCultivationResponse getCharacterCultivation(Long characterId) {
        return characterCultivationRepository.findByCharacterId(characterId)
                .map(CharacterCultivationResponse::fromEntity)
                .orElse(null);
    }

    @Transactional
    public String generateBreakthroughScene(Long characterId, Long targetRealmId) {
        CharacterCultivation cultivation = characterCultivationRepository.findByCharacterId(characterId)
                .orElseThrow(() -> new ResourceNotFoundException("Character cultivation not found"));
        
        CultivationRealm targetRealm = cultivationRealmRepository.findById(targetRealmId)
                .orElseThrow(() -> new ResourceNotFoundException("Target realm not found"));
        
        // 构建突破场景 Prompt
        String prompt = String.format("""
            请根据以下修炼体系设定生成突破场景：
            
            角色当前境界：%s
            目标境界：%s
            境界要求：%s
            境界能力：%s
            
            请生成一段符合上述设定的突破场景描述。
            """,
            cultivation.getCurrentRealmId(),
            targetRealm.getRealmName(),
            targetRealm.getRequirements(),
            targetRealm.getAbilities());
        
        return llmAdapter.generate(prompt, GenerationOptions.builder()
                .temperature(0.7)
                .maxTokens(800)
                .build());
    }

    // ==================== 法宝体系 ====================

    @Transactional
    public TreasureSystem createTreasureSystem(Long novelId, TreasureSystemCreateRequest request) {
        TreasureSystem system = TreasureSystem.builder()
                .novelId(novelId)
                .name(request.getName())
                .gradeSystem(request.getGradeSystem())
                .description(request.getDescription())
                .build();
        return treasureSystemRepository.save(system);
    }

    @Transactional
    public MagicalTreasure createTreasure(Long novelId, TreasureCreateRequest request) {
        MagicalTreasure treasure = MagicalTreasure.builder()
                .novelId(novelId)
                .treasureSystemId(request.getTreasureSystemId())
                .name(request.getName())
                .grade(request.getGrade())
                .treasureType(request.getTreasureType())
                .effects(request.getEffects())
                .requirements(request.getRequirements())
                .build();
        return treasureRepository.save(treasure);
    }

    public MagicalTreasure updateTreasure(Long treasureId, TreasureUpdateRequest request) {
        MagicalTreasure treasure = treasureRepository.findById(treasureId)
                .orElseThrow(() -> new ResourceNotFoundException("Treasure not found"));
        
        treasure.setName(request.getName());
        treasure.setGrade(request.getGrade());
        treasure.setTreasureType(request.getTreasureType());
        treasure.setEffects(request.getEffects());
        treasure.setRequirements(request.getRequirements());
        
        return treasureRepository.save(treasure);
    }

    public void deleteTreasure(Long treasureId) {
        treasureRepository.deleteById(treasureId);
    }

    @Transactional
    public void assignTreasureToCharacter(Long characterId, Long treasureId) {
        MagicalTreasure treasure = treasureRepository.findById(treasureId)
                .orElseThrow(() -> new ResourceNotFoundException("Treasure not found"));
        
        treasure.setOwnerCharacterId(characterId);
        treasureRepository.save(treasure);
    }

    // ==================== 天道规则 ====================

    @Transactional
    public WorldRule createWorldRule(Long novelId, WorldRuleCreateRequest request) {
        WorldRule rule = WorldRule.builder()
                .novelId(novelId)
                .ruleName(request.getRuleName())
                .ruleType(request.getRuleType())
                .description(request.getDescription())
                .constraints(request.getConstraints())
                .violationConsequences(request.getViolationConsequences())
                .build();
        return worldRuleRepository.save(rule);
    }

    public WorldRule updateWorldRule(Long ruleId, WorldRuleUpdateRequest request) {
        WorldRule rule = worldRuleRepository.findById(ruleId)
                .orElseThrow(() -> new ResourceNotFoundException("Rule not found"));
        
        rule.setRuleName(request.getRuleName());
        rule.setRuleType(request.getRuleType());
        rule.setDescription(request.getDescription());
        rule.setConstraints(request.getConstraints());
        rule.setViolationConsequences(request.getViolationConsequences());
        
        return worldRuleRepository.save(rule);
    }

    public void deleteWorldRule(Long ruleId) {
        worldRuleRepository.deleteById(ruleId);
    }

    @Transactional(readOnly = true)
    public RuleValidationReport validateChapterAgainstRules(Long chapterId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("Chapter not found"));
        
        List<WorldRule> rules = worldRuleRepository.findByNovelId(chapter.getNovelId());
        
        // 使用 LLM 校验章节内容是否符合规则
        String prompt = buildRuleValidationPrompt(chapter.getContent(), rules);
        
        String result = llmAdapter.generate(prompt, GenerationOptions.builder()
                .temperature(0.3)
                .responseFormat("json")
                .build());
        
        return parseValidationReport(result);
    }

    private String buildRuleValidationPrompt(String chapterContent, List<WorldRule> rules) {
        StringBuilder rulesText = new StringBuilder();
        for (WorldRule rule : rules) {
            rulesText.append("- ").append(rule.getRuleName()).append(": ")
                     .append(rule.getDescription()).append("\n");
        }
        
        return String.format("""
            请校验以下章节内容是否符合世界规则设定：
            
            世界规则：
            %s
            
            章节内容：
            %s
            
            请以 JSON 格式返回校验结果，包括是否违反规则、违反的规则列表、详细说明。
            """, rulesText.toString(), chapterContent);
    }

    private RuleValidationReport parseValidationReport(String json) {
        // TODO: 解析 JSON 格式的校验报告
        return RuleValidationReport.builder().build();
    }

    // ==================== 体系校验 ====================

    @Transactional(readOnly = true)
    public SystemConsistencyReport validateChapterConsistency(Long chapterId) {
        // 综合校验数值、战斗、修炼、法宝、规则等各方面
        return SystemConsistencyReport.builder().build();
    }

    @Transactional(readOnly = true)
    public SystemConsistencyReport getNovelConsistency(Long novelId) {
        return SystemConsistencyReport.builder().build();
    }

    @Transactional(readOnly = true)
    public FullCharacterPanelResponse getCharacterFullPanel(Long characterId) {
        // 获取角色数值
        CharacterStatsPanelResponse stats = getCharacterStatsPanel(characterId);
        // 获取角色修炼
        CharacterCultivationResponse cultivation = getCharacterCultivation(characterId);
        // 获取角色技能
        List<CharacterSkillResponse> skills = getCharacterSkills(characterId);
        // 获取角色法宝
        List<MagicalTreasureResponse> treasures = getCharacterTreasures(characterId);
        
        return FullCharacterPanelResponse.builder()
                .characterId(characterId)
                .stats(stats)
                .cultivation(cultivation)
                .skills(skills)
                .treasures(treasures)
                .build();
    }
}
```

### 4.5 DTO 设计

```java
/**
 * 数值属性创建请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttributeCreateRequest {
    
    @NotBlank(message = "属性名称不能为空")
    private String name;
    
    private String description;
    
    @DecimalMin(value = "0", message = "基础值不能为负数")
    private BigDecimal baseValue;
    
    @DecimalMin(value = "0", message = "最大值不能为负数")
    private BigDecimal maxValue;
    
    private String growthFormula;
    
    private String displayUnit;
}

/**
 * 数值属性更新请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttributeUpdateRequest {
    private String name;
    private String description;
    private BigDecimal baseValue;
    private BigDecimal maxValue;
    private String growthFormula;
    private String displayUnit;
}

/**
 * 数值属性响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemAttributeResponse {
    private Long id;
    private Long novelId;
    private String name;
    private String description;
    private BigDecimal baseValue;
    private BigDecimal maxValue;
    private String growthFormula;
    private String displayUnit;
    private LocalDateTime createdAt;
    
    public static SystemAttributeResponse fromEntity(SystemAttribute attribute) {
        return SystemAttributeResponse.builder()
                .id(attribute.getId())
                .novelId(attribute.getNovelId())
                .name(attribute.getName())
                .description(attribute.getDescription())
                .baseValue(attribute.getBaseValue())
                .maxValue(attribute.getMaxValue())
                .growthFormula(attribute.getGrowthFormula())
                .displayUnit(attribute.getDisplayUnit())
                .createdAt(attribute.getCreatedAt())
                .build();
    }
}

/**
 * 角色数值面板响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CharacterStatsPanelResponse {
    private Long characterId;
    private List<StatValueResponse> stats;
}

@Data
@Builder
public class StatValueResponse {
    private Long attributeId;
    private String attributeName;
    private BigDecimal currentValue;
    private String displayUnit;
}

// ... 其他 DTO（战斗体系、技能、修炼体系、法宝、天道规则等）类似设计
```

### 4.6 Repository 设计

```java
/**
 * 数值属性 Repository
 */
public interface AttributeRepository extends JpaRepository<SystemAttribute, Long> {
    List<SystemAttribute> findByNovelIdOrderByCreatedAtDesc(Long novelId);
    
    void deleteByNovelId(Long novelId);
}

/**
 * 角色数值 Repository
 */
public interface CharacterStatRepository extends JpaRepository<CharacterStat, Long> {
    List<CharacterStat> findByCharacterId(Long characterId);
    
    Optional<CharacterStat> findByCharacterIdAndAttributeId(Long characterId, Long attributeId);
    
    void deleteByCharacterId(Long characterId);
}

/**
 * 战斗体系 Repository
 */
public interface CombatSystemRepository extends JpaRepository<CombatSystem, Long> {
    Optional<CombatSystem> findByNovelId(Long novelId);
    
    void deleteByNovelId(Long novelId);
}

/**
 * 技能 Repository
 */
public interface SkillRepository extends JpaRepository<Skill, Long> {
    List<Skill> findByNovelIdOrderByCreatedAtDesc(Long novelId);
    
    void deleteByNovelId(Long novelId);
}

/**
 * 角色技能 Repository
 */
public interface CharacterSkillRepository extends JpaRepository<CharacterSkill, Long> {
    List<CharacterSkill> findByCharacterIdOrderByLearnedAtDesc(Long characterId);
    
    Optional<CharacterSkill> findByCharacterIdAndSkillId(Long characterId, Long skillId);
    
    void deleteByCharacterId(Long characterId);
}

/**
 * 修炼体系 Repository
 */
public interface CultivationSystemRepository extends JpaRepository<CultivationSystem, Long> {
    Optional<CultivationSystem> findByNovelId(Long novelId);
    
    void deleteByNovelId(Long novelId);
}

/**
 * 境界 Repository
 */
public interface CultivationRealmRepository extends JpaRepository<CultivationRealm, Long> {
    List<CultivationRealm> findByCultivationSystemIdOrderByRealmOrder(Long systemId);
    
    List<CultivationRealm> findByCultivationSystemIdAndRealmOrderGreaterThanOrderByRealmOrder(
            Long systemId, Integer minOrder);
    
    void deleteByCultivationSystemId(Long systemId);
}

/**
 * 角色修炼 Repository
 */
public interface CharacterCultivationRepository extends JpaRepository<CharacterCultivation, Long> {
    Optional<CharacterCultivation> findByCharacterId(Long characterId);
    
    void deleteByCharacterId(Long characterId);
}

/**
 * 法宝 Repository
 */
public interface TreasureRepository extends JpaRepository<MagicalTreasure, Long> {
    List<MagicalTreasure> findByNovelIdOrderByCreatedAtDesc(Long novelId);
    
    List<MagicalTreasure> findByOwnerCharacterIdOrderByCreatedAtDesc(Long characterId);
    
    void deleteByNovelId(Long novelId);
}

/**
 * 法宝体系 Repository
 */
public interface TreasureSystemRepository extends JpaRepository<TreasureSystem, Long> {
    Optional<TreasureSystem> findByNovelId(Long novelId);
    
    void deleteByNovelId(Long novelId);
}

/**
 * 天道规则 Repository
 */
public interface WorldRuleRepository extends JpaRepository<WorldRule, Long> {
    List<WorldRule> findByNovelIdOrderByCreatedAtDesc(Long novelId);
    
    void deleteByNovelId(Long novelId);
}
```

---

## 5. 错误处理

### 5.1 业务错误

| 异常类型 | HTTP 状态码 | 错误码 | 说明 |
|----------|-----------|--------|------|
| ResourceNotFoundException | 404 | RESOURCE_NOT_FOUND | 资源不存在 |
| DuplicateResourceException | 409 | DUPLICATE_RESOURCE | 资源已存在 |
| InvalidFormulaException | 400 | INVALID_FORMULA | 公式格式错误 |
| BreakthroughFailedException | 400 | BREAKTHROUGH_FAILED | 突破失败 |
| SystemConsistencyException | 400 | CONSISTENCY_ERROR | 体系不一致 |

---

## 6. 验收标准

### 6.1 功能验收
- [ ] 可创建、编辑、删除数值属性
- [ ] 角色数值可自动计算
- [ ] 可创建战斗体系和技能库
- [ ] 可创建修炼体系和境界
- [ ] 角色可进行突破
- [ ] 可创建法宝并分配给角色
- [ ] 可创建天道规则
- [ ] 可校验章节是否符合体系设定
- [ ] 可查看角色完整属性面板

### 6.2 性能验收
- [ ] 角色数值计算 < 500ms
- [ ] 体系校验响应 < 5 秒
- [ ] 属性面板加载 < 1 秒

### 6.3 安全验收
- [ ] JWT 认证正常
- [ ] 只能访问自己小说的体系设定
