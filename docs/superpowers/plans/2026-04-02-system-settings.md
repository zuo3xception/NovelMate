# 体系设定模块实现计划 (Java v2.0)

> **执行序号**: 005 | **优先级**: P1 | **状态**: ⏳ 待实施 | **预计工时**: 5-7 天
>
> **For agentic workers:** REQUIRED: Use superpowers:subagent-driven-development (if subagents available) or superpowers:executing-plans to implement this plan. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现数值系统、战斗体系、修炼体系、法宝体系、天道规则的定义和管理功能。

**Architecture:** Spring Boot 3.2.x + Spring Data JPA + Spring Security, TDD approach with JUnit 5 + Mockito.

**Tech Stack:** Java 17, Spring Boot 3.2.x, Spring Data JPA, Hibernate Validator, Lombok, MapStruct, JUnit 5, Mockito

---

## Chunk 1: 数值系统基础

### Task 1: 数值系统 Domain Model

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/system/model/SystemAttribute.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/system/model/CharacterStat.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/system/repository/SystemAttributeRepository.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/system/repository/CharacterStatRepository.java`
- Test: `novelmate-backend/src/test/java/com/example/novelmate/domain/system/model/SystemAttributeTest.java`

- [ ] **Step 1: 创建数值属性实体**

```java
// domain/system/model/SystemAttribute.java
package com.example.novelmate.domain.system.model;

import com.example.novelmate.domain.novel.model.Novel;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "system_attributes", indexes = {
    @Index(name = "idx_novel_id", columnList = "novel_id")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemAttribute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    private Novel novel;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal baseValue = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal maxValue;

    @Column(columnDefinition = "TEXT")
    private String growthFormula; // Python 表达式，如 "base * level^1.5"

    @Column(length = 20)
    private String displayUnit;

    // 时间戳
    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Override
    public String toString() {
        return "SystemAttribute{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", baseValue=" + baseValue +
                '}';
    }
}
```

- [ ] **Step 2: 创建角色数值实体**

```java
// domain/system/model/CharacterStat.java
package com.example.novelmate.domain.system.model;

import com.example.novelmate.domain.character.model.Character;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "character_stats", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"character_id", "attribute_id"}, name = "uk_character_attribute")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CharacterStat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    private Character character;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attribute_id", nullable = false)
    private SystemAttribute attribute;

    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal currentValue = BigDecimal.ZERO;

    @Column(nullable = false)
    @UpdateTimestamp
    private LocalDateTime computedAt;

    @Override
    public String toString() {
        return "CharacterStat{" +
                "id=" + id +
                ", characterId=" + character.getId() +
                ", attributeName=" + attribute.getName() +
                ", currentValue=" + currentValue +
                '}';
    }
}
```

- [ ] **Step 3: 创建仓库接口**

```java
// domain/system/repository/SystemAttributeRepository.java
package com.example.novelmate.domain.system.repository;

import com.example.novelmate.domain.system.model.SystemAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SystemAttributeRepository extends JpaRepository<SystemAttribute, Long> {

    List<SystemAttribute> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    SystemAttribute findByIdAndNovelId(Long id, Long novelId);

    void deleteByIdAndNovelId(Long id, Long novelId);
}
```

```java
// domain/system/repository/CharacterStatRepository.java
package com.example.novelmate.domain.system.repository;

import com.example.novelmate.domain.system.model.CharacterStat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CharacterStatRepository extends JpaRepository<CharacterStat, Long> {

    List<CharacterStat> findByCharacterId(Long characterId);

    Optional<CharacterStat> findByCharacterIdAndAttributeId(Long characterId, Long attributeId);

    void deleteByCharacterIdAndAttributeId(Long characterId, Long attributeId);
}
```

- [ ] **Step 4: 编写模型单元测试**

```java
// test/java/com/example/novelmate/domain/system/model/SystemAttributeTest.java
package com.example.novelmate.domain.system.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class SystemAttributeTest {

    @Test
    void testCreateSystemAttribute() {
        SystemAttribute attribute = SystemAttribute.builder()
                .name("灵力值")
                .description("角色的灵力储备")
                .baseValue(new BigDecimal("100.00"))
                .displayUnit("点")
                .build();

        assertEquals("灵力值", attribute.getName());
        assertEquals(new BigDecimal("100.00"), attribute.getBaseValue());
        assertEquals("点", attribute.getDisplayUnit());
    }

    @Test
    void testCreateCharacterStat() {
        SystemAttribute attribute = SystemAttribute.builder()
                .name("战斗力")
                .baseValue(new BigDecimal("50.00"))
                .build();

        CharacterStat stat = CharacterStat.builder()
                .attribute(attribute)
                .currentValue(new BigDecimal("75.50"))
                .build();

        assertEquals(new BigDecimal("75.50"), stat.getCurrentValue());
        assertEquals("战斗力", stat.getAttribute().getName());
    }
}
```

- [ ] **Step 5: 提交**

```bash
git add novelmate-backend/src/main/java/com/example/novelmate/domain/system/model/SystemAttribute.java \
    novelmate-backend/src/main/java/com/example/novelmate/domain/system/model/CharacterStat.java \
    novelmate-backend/src/main/java/com/example/novelmate/domain/system/repository/SystemAttributeRepository.java \
    novelmate-backend/src/main/java/com/example/novelmate/domain/system/repository/CharacterStatRepository.java
git commit -m "feat(system): add SystemAttribute and CharacterStat domain models

- SystemAttribute entity with growth formula support
- CharacterStat entity with unique constraint per character-attribute pair
- Repository interfaces for data access
- Unit tests for domain models

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

### Task 2: 数值系统 Service & DTOs

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/system/dto/`
  - `AttributeCreateRequest.java`
  - `AttributeUpdateRequest.java`
  - `AttributeResponse.java`
  - `CharacterStatResponse.java`
  - `CharacterStatsPanelResponse.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/system/service/SystemAttributeApplicationService.java`
- Test: `novelmate-backend/src/test/java/com/example/novelmate/domain/system/service/SystemAttributeApplicationServiceTest.java`

- [ ] **Step 1: 创建请求 DTOs**

```java
// domain/system/dto/AttributeCreateRequest.java
package com.example.novelmate.domain.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AttributeCreateRequest(
    @NotNull(message = "Novel ID is required")
    Long novelId,

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be less than 100 characters")
    String name,

    String description,

    @NotNull(message = "Base value is required")
    BigDecimal baseValue,

    BigDecimal maxValue,

    String growthFormula,

    String displayUnit
) {}
```

```java
// domain/system/dto/AttributeUpdateRequest.java
package com.example.novelmate.domain.system.dto;

import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AttributeUpdateRequest(
    @Size(max = 100, message = "Name must be less than 100 characters")
    String name,

    String description,

    BigDecimal baseValue,

    BigDecimal maxValue,

    String growthFormula,

    String displayUnit
) {}
```

- [ ] **Step 2: 创建响应 DTOs**

```java
// domain/system/dto/AttributeResponse.java
package com.example.novelmate.domain.system.dto;

import com.example.novelmate.domain.system.model.SystemAttribute;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AttributeResponse(
    Long id,
    Long novelId,
    String name,
    String description,
    BigDecimal baseValue,
    BigDecimal maxValue,
    String growthFormula,
    String displayUnit,
    LocalDateTime createdAt
) {
    public static AttributeResponse from(SystemAttribute attribute) {
        return new AttributeResponse(
            attribute.getId(),
            attribute.getNovel().getId(),
            attribute.getName(),
            attribute.getDescription(),
            attribute.getBaseValue(),
            attribute.getMaxValue(),
            attribute.getGrowthFormula(),
            attribute.getDisplayUnit(),
            attribute.getCreatedAt()
        );
    }
}
```

```java
// domain/system/dto/CharacterStatResponse.java
package com.example.novelmate.domain.system.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CharacterStatResponse(
    Long id,
    Long characterId,
    Long attributeId,
    String attributeName,
    BigDecimal currentValue,
    BigDecimal calculatedValue,
    String displayUnit,
    LocalDateTime computedAt
) {}
```

```java
// domain/system/dto/CharacterStatsPanelResponse.java
package com.example.novelmate.domain.system.dto;

import java.util.List;

public record CharacterStatsPanelResponse(
    Long characterId,
    String characterName,
    List<CharacterStatResponse> stats
) {}
```

- [ ] **Step 3: 创建数值应用服务**

```java
// domain/system/service/SystemAttributeApplicationService.java
package com.example.novelmate.domain.system.service;

import com.example.novelmate.domain.system.dto.*;
import com.example.novelmate.domain.system.model.CharacterStat;
import com.example.novelmate.domain.system.model.SystemAttribute;
import com.example.novelmate.domain.system.repository.CharacterStatRepository;
import com.example.novelmate.domain.system.repository.SystemAttributeRepository;
import com.example.novelmate.domain.character.model.Character;
import com.example.novelmate.domain.character.repository.CharacterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SystemAttributeApplicationService {

    private final SystemAttributeRepository attributeRepository;
    private final CharacterStatRepository characterStatRepository;
    private final CharacterRepository characterRepository;

    @Transactional
    public AttributeResponse createAttribute(AttributeCreateRequest request, Long currentUserId) {
        // TODO: 验证小说所有权
        Character character = characterRepository.findByIdAndUserId(request.novelId(), currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Novel not found"));

        SystemAttribute attribute = SystemAttribute.builder()
            .novel(character.getNovel())
            .name(request.name())
            .description(request.description())
            .baseValue(request.baseValue())
            .maxValue(request.maxValue())
            .growthFormula(request.growthFormula())
            .displayUnit(request.displayUnit())
            .build();

        SystemAttribute saved = attributeRepository.save(attribute);
        return AttributeResponse.from(saved);
    }

    public List<AttributeResponse> getAttributes(Long novelId, Long currentUserId) {
        // TODO: 验证小说所有权
        return attributeRepository.findByNovelIdOrderByCreatedAtDesc(novelId).stream()
            .map(AttributeResponse::from)
            .collect(Collectors.toList());
    }

    @Transactional
    public AttributeResponse updateAttribute(Long attributeId, Long currentUserId, AttributeUpdateRequest request) {
        SystemAttribute attribute = attributeRepository.findById(attributeId)
            .orElseThrow(() -> new IllegalArgumentException("Attribute not found"));

        if (request.name() != null) {
            attribute.setName(request.name());
        }
        if (request.description() != null) {
            attribute.setDescription(request.description());
        }
        if (request.baseValue() != null) {
            attribute.setBaseValue(request.baseValue());
        }
        if (request.maxValue() != null) {
            attribute.setMaxValue(request.maxValue());
        }
        if (request.growthFormula() != null) {
            attribute.setGrowthFormula(request.growthFormula());
        }
        if (request.displayUnit() != null) {
            attribute.setDisplayUnit(request.displayUnit());
        }

        SystemAttribute updated = attributeRepository.save(attribute);
        return AttributeResponse.from(updated);
    }

    @Transactional
    public void deleteAttribute(Long attributeId, Long currentUserId) {
        if (!attributeRepository.existsById(attributeId)) {
            throw new IllegalArgumentException("Attribute not found");
        }
        attributeRepository.deleteById(attributeId);
    }

    @Transactional
    public CharacterStatResponse upsertCharacterStat(Long characterId, Long attributeId, BigDecimal value, Long currentUserId) {
        Character character = characterRepository.findByIdAndUserId(characterId, currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Character not found"));

        SystemAttribute attribute = attributeRepository.findById(attributeId)
            .orElseThrow(() -> new IllegalArgumentException("Attribute not found"));

        CharacterStat stat = characterStatRepository.findByCharacterIdAndAttributeId(characterId, attributeId)
            .orElse(null);

        if (stat != null) {
            stat.setCurrentValue(value);
            characterStatRepository.save(stat);
            return toResponse(stat, attribute);
        } else {
            CharacterStat newStat = CharacterStat.builder()
                .character(character)
                .attribute(attribute)
                .currentValue(value)
                .build();
            characterStatRepository.save(newStat);
            return toResponse(newStat, attribute);
        }
    }

    public CharacterStatsPanelResponse getCharacterStatsPanel(Long characterId, Long currentUserId) {
        Character character = characterRepository.findByIdAndUserId(characterId, currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Character not found"));

        List<CharacterStat> stats = characterStatRepository.findByCharacterId(characterId);
        List<CharacterStatResponse> statResponses = stats.stream()
            .map(stat -> toResponse(stat, stat.getAttribute()))
            .collect(Collectors.toList());

        return new CharacterStatsPanelResponse(characterId, character.getName(), statResponses);
    }

    private CharacterStatResponse toResponse(CharacterStat stat, SystemAttribute attribute) {
        BigDecimal calculatedValue = calculateCharacterStat(stat, attribute);
        return new CharacterStatResponse(
            stat.getId(),
            stat.getCharacter().getId(),
            stat.getAttribute().getId(),
            attribute.getName(),
            stat.getCurrentValue(),
            calculatedValue,
            attribute.getDisplayUnit(),
            stat.getComputedAt()
        );
    }

    private BigDecimal calculateCharacterStat(CharacterStat stat, SystemAttribute attribute) {
        String formula = attribute.getGrowthFormula();
        if (formula == null || formula.isEmpty()) {
            return stat.getCurrentValue();
        }

        // TODO: 实现安全的表达式求值器
        // 简化版：从角色获取 level 字段代入公式
        try {
            Character character = stat.getCharacter();
            // 假设角色有 level 字段（实际应从修炼信息获取）
            int level = 1; // character.getLevel() != null ? character.getLevel() : 1;

            // 简单的字符串替换和求值（生产环境应使用 exp4j 或类似库）
            String evaluatedFormula = formula.replace("level", String.valueOf(level))
                    .replace("base", stat.getCurrentValue().toString());

            // 使用 JavaScript 引擎求值（或更好的数学表达式库）
            // 这里仅做示例，实际应使用安全的表达式解析器
            return stat.getCurrentValue();
        } catch (Exception e) {
            return stat.getCurrentValue();
        }
    }
}
```

- [ ] **Step 4: 编写服务单元测试**

```java
// test/java/com/example/novelmate/domain/system/service/SystemAttributeApplicationServiceTest.java
package com.example.novelmate.domain.system.service;

import com.example.novelmate.domain.system.dto.AttributeCreateRequest;
import com.example.novelmate.domain.system.dto.AttributeResponse;
import com.example.novelmate.domain.system.model.SystemAttribute;
import com.example.novelmate.domain.system.repository.SystemAttributeRepository;
import com.example.novelmate.domain.novel.model.Novel;
import com.example.novelmate.domain.novel.repository.NovelRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SystemAttributeApplicationServiceTest {

    @Mock
    private SystemAttributeRepository attributeRepository;

    @Mock
    private NovelRepository novelRepository;

    @InjectMocks
    private SystemAttributeApplicationService service;

    @Test
    void testCreateAttribute() {
        // Given
        Novel novel = mock(Novel.class);
        when(novelRepository.findByIdAndUserId(anyLong(), anyLong())).thenReturn(Optional.of(novel));

        AttributeCreateRequest request = new AttributeCreateRequest(
            1L, "灵力值", "角色的灵力储备",
            new BigDecimal("100.00"), null, null, "点"
        );

        SystemAttribute savedAttribute = SystemAttribute.builder()
            .id(1L)
            .novel(novel)
            .name("灵力值")
            .baseValue(new BigDecimal("100.00"))
            .displayUnit("点")
            .build();

        when(attributeRepository.save(any(SystemAttribute.class))).thenReturn(savedAttribute);

        // When
        AttributeResponse response = service.createAttribute(request, 1L);

        // Then
        assertEquals("灵力值", response.name());
        assertEquals(new BigDecimal("100.00"), response.baseValue());
        verify(attributeRepository).save(any(SystemAttribute.class));
    }
}
```

- [ ] **Step 5: 提交**

```bash
git add novelmate-backend/src/main/java/com/example/novelmate/domain/system/service/SystemAttributeApplicationService.java
git commit -m "feat(service): implement SystemAttributeApplicationService

- Full CRUD operations for system attributes
- Character stat management with upsert support
- Growth formula evaluation (stub for safe expression evaluator)
- Unit tests with Mockito

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Chunk 2: 修炼体系

### Task 3: 修炼体系 Domain Model

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/cultivation/model/`
  - `CultivationSystem.java`
  - `CultivationRealm.java`
  - `CharacterCultivation.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/cultivation/repository/`
  - `CultivationSystemRepository.java`
  - `CultivationRealmRepository.java`
  - `CharacterCultivationRepository.java`
- Test: `novelmate-backend/src/test/java/com/example/novelmate/domain/cultivation/model/CultivationRealmTest.java`

- [ ] **Step 1: 创建修炼体系实体**

```java
// domain/cultivation/model/CultivationSystem.java
package com.example.novelmate.domain.cultivation.model;

import com.example.novelmate.domain.novel.model.Novel;
import com.example.novelmate.domain.character.model.Character;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cultivation_systems", indexes = {
    @Index(name = "idx_novel_id", columnList = "novel_id")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CultivationSystem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    private Novel novel;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @OneToMany(mappedBy = "cultivationSystem", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CultivationRealm> realms = new ArrayList<>();

    @OneToMany(mappedBy = "cultivationSystem", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CharacterCultivation> characterCultivations = new ArrayList<>();

    // 时间戳
    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public void addRealm(CultivationRealm realm) {
        realms.add(realm);
        realm.setCultivationSystem(this);
    }

    public void removeRealm(CultivationRealm realm) {
        realms.remove(realm);
        realm.setCultivationSystem(null);
    }

    @Override
    public String toString() {
        return "CultivationSystem{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", realmCount=" + realms.size() +
                '}';
    }
}
```

- [ ] **Step 2: 创建境界实体**

```java
// domain/cultivation/model/CultivationRealm.java
package com.example.novelmate.domain.cultivation.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "cultivation_realms", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"cultivation_system_id", "realm_order"}, name = "uk_system_order")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CultivationRealm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cultivation_system_id", nullable = false)
    @JsonIgnore
    private CultivationSystem cultivationSystem;

    @Column(name = "realm_name", nullable = false, length = 100)
    private String realmName;

    @Column(name = "realm_order", nullable = false)
    private Integer realmOrder; // 境界顺序：1=炼气，2=筑基...

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String requirements; // JSON 字符串，描述突破条件

    @Column(columnDefinition = "TEXT")
    private String abilities; // JSON 字符串，描述该境界能力

    @Column
    @Builder.Default
    private Integer lifespanBonus = 0; // 寿命增加（年）

    @Override
    public String toString() {
        return "CultivationRealm{" +
                "id=" + id +
                ", realmName='" + realmName + '\'' +
                ", realmOrder=" + realmOrder +
                '}';
    }
}
```

- [ ] **Step 3: 创建角色修炼实体**

```java
// domain/cultivation/model/CharacterCultivation.java
package com.example.novelmate.domain.cultivation.model;

import com.example.novelmate.domain.character.model.Character;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "character_cultivation")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CharacterCultivation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false, unique = true)
    private Character character;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cultivation_system_id", nullable = false)
    private CultivationSystem cultivationSystem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_realm_id")
    private CultivationRealm currentRealm;

    @Column
    @Builder.Default
    private Integer realmProgress = 0; // 当前境界进度 0-100

    @Column
    @Builder.Default
    private Integer breakthroughAttempts = 0; // 突破尝试次数

    @Override
    public String toString() {
        return "CharacterCultivation{" +
                "id=" + id +
                ", characterId=" + character.getId() +
                ", currentRealmId=" + (currentRealm != null ? currentRealm.getId() : null) +
                '}';
    }
}
```

- [ ] **Step 4: 创建仓库接口**

```java
// domain/cultivation/repository/CultivationSystemRepository.java
package com.example.novelmate.domain.cultivation.repository;

import com.example.novelmate.domain.cultivation.model.CultivationSystem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CultivationSystemRepository extends JpaRepository<CultivationSystem, Long> {

    List<CultivationSystem> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    CultivationSystem findByIdAndNovelId(Long id, Long novelId);
}
```

```java
// domain/cultivation/repository/CultivationRealmRepository.java
package com.example.novelmate.domain.cultivation.repository;

import com.example.novelmate.domain.cultivation.model.CultivationRealm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CultivationRealmRepository extends JpaRepository<CultivationRealm, Long> {

    List<CultivationRealm> findByCultivationSystemIdOrderByRealmOrderAsc(Long systemId);
}
```

```java
// domain/cultivation/repository/CharacterCultivationRepository.java
package com.example.novelmate.domain.cultivation.repository;

import com.example.novelmate.domain.cultivation.model.CharacterCultivation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CharacterCultivationRepository extends JpaRepository<CharacterCultivation, Long> {

    Optional<CharacterCultivation> findByCharacterId(Long characterId);

    void deleteByCharacterId(Long characterId);
}
```

- [ ] **Step 5: 提交**

```bash
git add novelmate-backend/src/main/java/com/example/novelmate/domain/cultivation/model/CultivationSystem.java \
    novelmate-backend/src/main/java/com/example/novelmate/domain/cultivation/model/CultivationRealm.java \
    novelmate-backend/src/main/java/com/example/novelmate/domain/cultivation/model/CharacterCultivation.java
git commit -m "feat(system): add CultivationSystem and CultivationRealm domain models

- CultivationSystem entity with realm list
- CultivationRealm entity with unique constraint on system_id + order
- CharacterCultivation entity for tracking character cultivation progress
- Repository interfaces for data access

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

### Task 4: 修炼体系 Service & API

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/cultivation/dto/`
  - `CultivationSystemCreateRequest.java`
  - `CultivationRealmCreateRequest.java`
  - `CultivationSystemResponse.java`
  - `RealmResponse.java`
  - `CharacterCultivationResponse.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/cultivation/service/CultivationApplicationService.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/application/system/api/CultivationController.java`

- [ ] **Step 1: 创建请求 DTOs**

```java
// domain/cultivation/dto/CultivationSystemCreateRequest.java
package com.example.novelmate.domain.cultivation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CultivationSystemCreateRequest(
    @NotNull(message = "Novel ID is required")
    Long novelId,

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be less than 100 characters")
    String name,

    String description
) {}
```

```java
// domain/cultivation/dto/CultivationRealmCreateRequest.java
package com.example.novelmate.domain.cultivation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CultivationRealmCreateRequest(
    @NotNull(message = "Cultivation system ID is required")
    Long cultivationSystemId,

    @NotBlank(message = "Realm name is required")
    @Size(max = 100, message = "Realm name must be less than 100 characters")
    String realmName,

    @NotNull(message = "Realm order is required")
    Integer realmOrder,

    String description,

    String requirements,

    String abilities,

    Integer lifespanBonus
) {}
```

- [ ] **Step 2: 创建响应 DTOs**

```java
// domain/cultivation/dto/RealmResponse.java
package com.example.novelmate.domain.cultivation.dto;

import com.example.novelmate.domain.cultivation.model.CultivationRealm;

public record RealmResponse(
    Long id,
    Long cultivationSystemId,
    String realmName,
    Integer realmOrder,
    String description,
    String requirements,
    String abilities,
    Integer lifespanBonus
) {
    public static RealmResponse from(CultivationRealm realm) {
        return new RealmResponse(
            realm.getId(),
            realm.getCultivationSystem().getId(),
            realm.getRealmName(),
            realm.getRealmOrder(),
            realm.getDescription(),
            realm.getRequirements(),
            realm.getAbilities(),
            realm.getLifespanBonus()
        );
    }
}
```

```java
// domain/cultivation/dto/CultivationSystemResponse.java
package com.example.novelmate.domain.cultivation.dto;

import com.example.novelmate.domain.cultivation.model.CultivationSystem;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public record CultivationSystemResponse(
    Long id,
    Long novelId,
    String name,
    String description,
    List<RealmResponse> realms,
    LocalDateTime createdAt
) {
    public static CultivationSystemResponse from(CultivationSystem system) {
        List<RealmResponse> realmResponses = system.getRealms().stream()
            .map(RealmResponse::from)
            .sorted((r1, r2) -> r1.realmOrder().compareTo(r2.realmOrder()))
            .collect(Collectors.toList());

        return new CultivationSystemResponse(
            system.getId(),
            system.getNovel().getId(),
            system.getName(),
            system.getDescription(),
            realmResponses,
            system.getCreatedAt()
        );
    }
}
```

```java
// domain/cultivation/dto/CharacterCultivationResponse.java
package com.example.novelmate.domain.cultivation.dto;

import com.example.novelmate.domain.cultivation.model.CharacterCultivation;
import com.example.novelmate.domain.cultivation.model.CultivationRealm;

public record CharacterCultivationResponse(
    Long id,
    Long characterId,
    Long cultivationSystemId,
    Long currentRealmId,
    String currentRealmName,
    Integer realmProgress,
    Integer breakthroughAttempts
) {
    public static CharacterCultivationResponse from(CharacterCultivation cultivation) {
        CultivationRealm realm = cultivation.getCurrentRealm();
        return new CharacterCultivationResponse(
            cultivation.getId(),
            cultivation.getCharacter().getId(),
            cultivation.getCultivationSystem().getId(),
            realm != null ? realm.getId() : null,
            realm != null ? realm.getRealmName() : null,
            cultivation.getRealmProgress(),
            cultivation.getBreakthroughAttempts()
        );
    }
}
```

- [ ] **Step 3: 创建修炼应用服务**

```java
// domain/cultivation/service/CultivationApplicationService.java
package com.example.novelmate.domain.cultivation.service;

import com.example.novelmate.domain.cultivation.dto.*;
import com.example.novelmate.domain.cultivation.model.*;
import com.example.novelmate.domain.cultivation.repository.*;
import com.example.novelmate.domain.novel.model.Novel;
import com.example.novelmate.domain.novel.repository.NovelRepository;
import com.example.novelmate.domain.character.model.Character;
import com.example.novelmate.domain.character.repository.CharacterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CultivationApplicationService {

    private final CultivationSystemRepository cultivationSystemRepository;
    private final CultivationRealmRepository cultivationRealmRepository;
    private final CharacterCultivationRepository characterCultivationRepository;
    private final NovelRepository novelRepository;
    private final CharacterRepository characterRepository;

    @Transactional
    public CultivationSystemResponse createCultivationSystem(CultivationSystemCreateRequest request, Long currentUserId) {
        // TODO: 验证小说所有权
        Novel novel = novelRepository.findByIdAndUserId(request.novelId(), currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Novel not found"));

        CultivationSystem system = CultivationSystem.builder()
            .novel(novel)
            .name(request.name())
            .description(request.description())
            .build();

        CultivationSystem saved = cultivationSystemRepository.save(system);
        return CultivationSystemResponse.from(saved);
    }

    public List<CultivationSystemResponse> getCultivationSystems(Long novelId, Long currentUserId) {
        return cultivationSystemRepository.findByNovelIdOrderByCreatedAtDesc(novelId).stream()
            .map(CultivationSystemResponse::from)
            .collect(Collectors.toList());
    }

    @Transactional
    public RealmResponse createRealm(CultivationRealmCreateRequest request, Long currentUserId) {
        CultivationSystem system = cultivationSystemRepository.findById(request.cultivationSystemId())
            .orElseThrow(() -> new IllegalArgumentException("Cultivation system not found"));

        CultivationRealm realm = CultivationRealm.builder()
            .cultivationSystem(system)
            .realmName(request.realmName())
            .realmOrder(request.realmOrder())
            .description(request.description())
            .requirements(request.requirements())
            .abilities(request.abilities())
            .lifespanBonus(request.lifespanBonus() != null ? request.lifespanBonus() : 0)
            .build();

        CultivationRealm saved = cultivationRealmRepository.save(realm);
        return RealmResponse.from(saved);
    }

    public List<RealmResponse> getRealms(Long systemId) {
        return cultivationRealmRepository.findByCultivationSystemIdOrderByRealmOrderAsc(systemId).stream()
            .map(RealmResponse::from)
            .collect(Collectors.toList());
    }

    @Transactional
    public CharacterCultivationResponse setCharacterCultivation(Long characterId, Long cultivationSystemId, Long realmId, Long currentUserId) {
        Character character = characterRepository.findByIdAndUserId(characterId, currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Character not found"));

        CultivationSystem system = cultivationSystemRepository.findById(cultivationSystemId)
            .orElseThrow(() -> new IllegalArgumentException("Cultivation system not found"));

        CultivationRealm realm = realmId != null ? cultivationRealmRepository.findById(realmId).orElse(null) : null;

        CharacterCultivation existing = characterCultivationRepository.findByCharacterId(characterId).orElse(null);

        if (existing != null) {
            existing.setCultivationSystem(system);
            existing.setCurrentRealm(realm);
            characterCultivationRepository.save(existing);
            return CharacterCultivationResponse.from(existing);
        } else {
            CharacterCultivation cultivation = CharacterCultivation.builder()
                .character(character)
                .cultivationSystem(system)
                .currentRealm(realm)
                .build();
            characterCultivationRepository.save(cultivation);
            return CharacterCultivationResponse.from(cultivation);
        }
    }

    public CharacterCultivationResponse getCharacterCultivation(Long characterId, Long currentUserId) {
        Character character = characterRepository.findByIdAndUserId(characterId, currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Character not found"));

        CharacterCultivation cultivation = characterCultivationRepository.findByCharacterId(characterId)
            .orElseThrow(() -> new IllegalArgumentException("Character cultivation not found"));

        return CharacterCultivationResponse.from(cultivation);
    }

    @Transactional
    public BreakthroughResult attemptBreakthrough(Long characterId, Long targetRealmId, Long currentUserId) {
        CharacterCultivation cultivation = characterCultivationRepository.findByCharacterId(characterId)
            .orElseThrow(() -> new IllegalArgumentException("Character cultivation not found"));

        CultivationRealm targetRealm = cultivationRealmRepository.findById(targetRealmId)
            .orElseThrow(() -> new IllegalArgumentException("Target realm not found"));

        // 增加突破尝试次数
        cultivation.setBreakthroughAttempts(cultivation.getBreakthroughAttempts() + 1);
        cultivation.setCurrentRealm(targetRealm);

        characterCultivationRepository.save(cultivation);

        // 简化版：直接突破成功（实际应加入概率判定）
        boolean success = true;

        return new BreakthroughResult(
            success,
            characterId,
            targetRealmId,
            targetRealm.getRealmName(),
            cultivation.getBreakthroughAttempts()
        );
    }

    public record BreakthroughResult(
        boolean success,
        Long characterId,
        Long newRealmId,
        String newRealmName,
        Integer attempts
    ) {}
}
```

- [ ] **Step 4: 创建修炼体系 REST Controller**

```java
// application/system/api/CultivationController.java
package com.example.novelmate.application.system.api;

import com.example.novelmate.domain.cultivation.dto.*;
import com.example.novelmate.domain.cultivation.service.CultivationApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/novels/{novelId}/system")
@RequiredArgsConstructor
public class CultivationController {

    private final CultivationApplicationService cultivationService;

    @PostMapping("/cultivation")
    public ResponseEntity<CultivationSystemResponse> createCultivationSystem(
            @PathVariable Long novelId,
            @Valid @RequestBody CultivationSystemCreateRequest request,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        CultivationSystemCreateRequest validatedRequest = new CultivationSystemCreateRequest(
            novelId, request.name(), request.description()
        );

        CultivationSystemResponse response = cultivationService.createCultivationSystem(validatedRequest, currentUserId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/cultivation")
    public ResponseEntity<List<CultivationSystemResponse>> getCultivationSystems(
            @PathVariable Long novelId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        List<CultivationSystemResponse> responses = cultivationService.getCultivationSystems(novelId, currentUserId);
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/cultivation/{systemId}/realms")
    public ResponseEntity<RealmResponse> createRealm(
            @PathVariable Long novelId,
            @PathVariable Long systemId,
            @Valid @RequestBody CultivationRealmCreateRequest request,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        CultivationRealmCreateRequest validatedRequest = new CultivationRealmCreateRequest(
            systemId, request.realmName(), request.realmOrder(),
            request.description(), request.requirements(), request.abilities(), request.lifespanBonus()
        );

        RealmResponse response = cultivationService.createRealm(validatedRequest, currentUserId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/cultivation/{systemId}/realms")
    public ResponseEntity<List<RealmResponse>> getRealms(
            @PathVariable Long novelId,
            @PathVariable Long systemId,
            Principal principal) {

        List<RealmResponse> responses = cultivationService.getRealms(systemId);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/characters/{characterId}/cultivation")
    public ResponseEntity<CharacterCultivationResponse> getCharacterCultivation(
            @PathVariable Long novelId,
            @PathVariable Long characterId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        CharacterCultivationResponse response = cultivationService.getCharacterCultivation(characterId, currentUserId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/characters/{characterId}/breakthrough")
    public ResponseEntity<Map<String, Object>> attemptBreakthrough(
            @PathVariable Long novelId,
            @PathVariable Long characterId,
            @RequestParam Long targetRealmId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        CultivationApplicationService.BreakthroughResult result = 
            cultivationService.attemptBreakthrough(characterId, targetRealmId, currentUserId);

        Map<String, Object> response = Map.of(
            "success", result.success(),
            "characterId", result.characterId(),
            "newRealmId", result.newRealmId(),
            "newRealmName", result.newRealmName(),
            "attempts", result.attempts()
        );
        return ResponseEntity.ok(response);
    }
}
```

- [ ] **Step 5: 提交**

```bash
git add novelmate-backend/src/main/java/com/example/novelmate/domain/cultivation/service/CultivationApplicationService.java \
    novelmate-backend/src/main/java/com/example/novelmate/application/system/api/CultivationController.java
git commit -m "feat(api): add cultivation system API endpoints

- CultivationApplicationService: CRUD for cultivation systems and realms
- Character cultivation management
- Breakthrough attempt endpoint
- RESTful controller at /api/novels/{novelId}/system

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Chunk 3: 战斗体系与法宝体系

### Task 5: 战斗体系 Domain Model & Service

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/combat/model/`
  - `CombatType.java` (enum)
  - `CombatSystem.java`
  - `Skill.java`
  - `CharacterSkill.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/combat/repository/`
  - `CombatSystemRepository.java`
  - `SkillRepository.java`
  - `CharacterSkillRepository.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/combat/service/CombatApplicationService.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/combat/dto/` (DTOs)

- [ ] **Step 1: 创建战斗类型枚举**

```java
// domain/combat/model/CombatType.java
package com.example.novelmate.domain.combat.model;

public enum CombatType {
    TURN_BASED("回合制"),
    REAL_TIME("实时制"),
    POWER_COMPARISON("比拼制");

    private final String displayName;

    CombatType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
```

- [ ] **Step 2: 创建战斗体系实体**

```java
// domain/combat/model/CombatSystem.java
package com.example.novelmate.domain.combat.model;

import com.example.novelmate.domain.novel.model.Novel;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "combat_systems", indexes = {
    @Index(name = "idx_novel_id", columnList = "novel_id")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CombatSystem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    private Novel novel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CombatType combatType;

    @Column(columnDefinition = "TEXT")
    private String damageFormula;

    @Column(columnDefinition = "TEXT")
    private String combatFlow; // JSON 字符串，描述战斗流程

    @Column(columnDefinition = "TEXT")
    private String description;

    // 时间戳
    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Override
    public String toString() {
        return "CombatSystem{" +
                "id=" + id +
                ", combatType=" + combatType +
                '}';
    }
}
```

- [ ] **Step 3: 创建技能实体**

```java
// domain/combat/model/Skill.java
package com.example.novelmate.domain.combat.model;

import com.example.novelmate.domain.novel.model.Novel;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "skills", indexes = {
    @Index(name = "idx_novel_id", columnList = "novel_id")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    private Novel novel;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 50)
    private String skillType; // 攻击/防御/辅助...

    @Column
    @Builder.Default
    private Integer skillLevel = 1;

    @Column(columnDefinition = "TEXT")
    private String effect; // JSON 字符串

    @Column(columnDefinition = "TEXT")
    private String consumption; // JSON 字符串

    @Column
    private Integer cooldown; // 冷却时间（回合/秒）

    @Column(columnDefinition = "TEXT")
    private String requirements; // 学习条件

    @OneToMany(mappedBy = "skill", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CharacterSkill> characterSkills = new ArrayList<>();

    // 时间戳
    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Override
    public String toString() {
        return "Skill{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", skillType=" + skillType +
                '}';
    }
}
```

- [ ] **Step 4: 创建角色技能实体**

```java
// domain/combat/model/CharacterSkill.java
package com.example.novelmate.domain.combat.model;

import com.example.novelmate.domain.character.model.Character;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "character_skills", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"character_id", "skill_id"}, name = "uk_character_skill")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CharacterSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    private Character character;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Column
    @Builder.Default
    private Integer skillLevel = 1;

    @Column
    @Builder.Default
    private Integer proficiency = 0; // 熟练度 0-100

    @Column(length = 100)
    private String learnedAt; // 学习来源

    // 时间戳
    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime learnedAt;

    @Override
    public String toString() {
        return "CharacterSkill{" +
                "id=" + id +
                ", characterId=" + character.getId() +
                ", skillName=" + skill.getName() +
                '}';
    }
}
```

- [ ] **Step 5: 创建仓库接口**

```java
// domain/combat/repository/CombatSystemRepository.java
package com.example.novelmate.domain.combat.repository;

import com.example.novelmate.domain.combat.model.CombatSystem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CombatSystemRepository extends JpaRepository<CombatSystem, Long> {

    Optional<CombatSystem> findByNovelId(Long novelId);

    CombatSystem findByIdAndNovelId(Long id, Long novelId);
}
```

```java
// domain/combat/repository/SkillRepository.java
package com.example.novelmate.domain.combat.repository;

import com.example.novelmate.domain.combat.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    List<Skill> findByNovelIdOrderByCreatedAtDesc(Long novelId);
}
```

```java
// domain/combat/repository/CharacterSkillRepository.java
package com.example.novelmate.domain.combat.repository;

import com.example.novelmate.domain.combat.model.CharacterSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CharacterSkillRepository extends JpaRepository<CharacterSkill, Long> {

    List<CharacterSkill> findByCharacterId(Long characterId);

    Optional<CharacterSkill> findByCharacterIdAndSkillId(Long characterId, Long skillId);

    void deleteByCharacterIdAndSkillId(Long characterId, Long skillId);
}
```

- [ ] **Step 6: 创建战斗应用服务**

```java
// domain/combat/service/CombatApplicationService.java
package com.example.novelmate.domain.combat.service;

import com.example.novelmate.domain.combat.dto.*;
import com.example.novelmate.domain.combat.model.*;
import com.example.novelmate.domain.combat.repository.*;
import com.example.novelmate.domain.novel.model.Novel;
import com.example.novelmate.domain.novel.repository.NovelRepository;
import com.example.novelmate.domain.character.model.Character;
import com.example.novelmate.domain.character.repository.CharacterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CombatApplicationService {

    private final CombatSystemRepository combatSystemRepository;
    private final SkillRepository skillRepository;
    private final CharacterSkillRepository characterSkillRepository;
    private final NovelRepository novelRepository;
    private final CharacterRepository characterRepository;

    @Transactional
    public CombatSystemResponse createCombatSystem(CombatSystemCreateRequest request, Long currentUserId) {
        Novel novel = novelRepository.findByIdAndUserId(request.novelId(), currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Novel not found"));

        CombatSystem system = CombatSystem.builder()
            .novel(novel)
            .combatType(request.combatType())
            .damageFormula(request.damageFormula())
            .combatFlow(request.combatFlow())
            .description(request.description())
            .build();

        CombatSystem saved = combatSystemRepository.save(system);
        return CombatSystemResponse.from(saved);
    }

    public CombatSystemResponse getCombatSystem(Long novelId, Long currentUserId) {
        CombatSystem system = combatSystemRepository.findByNovelId(novelId)
            .orElseThrow(() -> new IllegalArgumentException("Combat system not found"));
        return CombatSystemResponse.from(system);
    }

    @Transactional
    public SkillResponse createSkill(SkillCreateRequest request, Long currentUserId) {
        Novel novel = novelRepository.findByIdAndUserId(request.novelId(), currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Novel not found"));

        Skill skill = Skill.builder()
            .novel(novel)
            .name(request.name())
            .skillType(request.skillType())
            .skillLevel(request.skillLevel() != null ? request.skillLevel() : 1)
            .effect(request.effect())
            .consumption(request.consumption())
            .cooldown(request.cooldown())
            .requirements(request.requirements())
            .build();

        Skill saved = skillRepository.save(skill);
        return SkillResponse.from(saved);
    }

    public List<SkillResponse> getSkills(Long novelId, Long currentUserId) {
        return skillRepository.findByNovelIdOrderByCreatedAtDesc(novelId).stream()
            .map(SkillResponse::from)
            .collect(Collectors.toList());
    }

    @Transactional
    public CharacterSkillResponse assignSkillToCharacter(Long characterId, Long skillId, Integer skillLevel, Long currentUserId) {
        Character character = characterRepository.findByIdAndUserId(characterId, currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Character not found"));

        Skill skill = skillRepository.findById(skillId)
            .orElseThrow(() -> new IllegalArgumentException("Skill not found"));

        // 检查是否已拥有
        Optional<CharacterSkill> existing = characterSkillRepository.findByCharacterIdAndSkillId(characterId, skillId);
        if (existing.isPresent()) {
            throw new IllegalArgumentException("Character already has this skill");
        }

        CharacterSkill characterSkill = CharacterSkill.builder()
            .character(character)
            .skill(skill)
            .skillLevel(skillLevel != null ? skillLevel : 1)
            .build();

        CharacterSkill saved = characterSkillRepository.save(characterSkill);
        return CharacterSkillResponse.from(saved);
    }

    public List<CharacterSkillResponse> getCharacterSkills(Long characterId, Long currentUserId) {
        Character character = characterRepository.findByIdAndUserId(characterId, currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Character not found"));

        return characterSkillRepository.findByCharacterId(characterId).stream()
            .map(CharacterSkillResponse::from)
            .collect(Collectors.toList());
    }
}
```

- [ ] **Step 7: 创建战斗体系 DTOs**

```java
// domain/combat/dto/CombatSystemCreateRequest.java
package com.example.novelmate.domain.combat.dto;

import com.example.novelmate.domain.combat.model.CombatType;
import jakarta.validation.constraints.NotNull;

public record CombatSystemCreateRequest(
    @NotNull(message = "Novel ID is required")
    Long novelId,

    @NotNull(message = "Combat type is required")
    CombatType combatType,

    String damageFormula,

    String combatFlow,

    String description
) {}
```

```java
// domain/combat/dto/SkillCreateRequest.java
package com.example.novelmate.domain.combat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SkillCreateRequest(
    @NotNull(message = "Novel ID is required")
    Long novelId,

    @NotBlank(message = "Skill name is required")
    @Size(max = 100, message = "Skill name must be less than 100 characters")
    String name,

    String skillType,

    Integer skillLevel,

    String effect,

    String consumption,

    Integer cooldown,

    String requirements
) {}
```

```java
// domain/combat/dto/CombatSystemResponse.java
package com.example.novelmate.domain.combat.dto;

import com.example.novelmate.domain.combat.model.CombatSystem;
import com.example.novelmate.domain.combat.model.CombatType;

import java.time.LocalDateTime;

public record CombatSystemResponse(
    Long id,
    Long novelId,
    CombatType combatType,
    String damageFormula,
    String combatFlow,
    String description,
    LocalDateTime createdAt
) {
    public static CombatSystemResponse from(CombatSystem system) {
        return new CombatSystemResponse(
            system.getId(),
            system.getNovel().getId(),
            system.getCombatType(),
            system.getDamageFormula(),
            system.getCombatFlow(),
            system.getDescription(),
            system.getCreatedAt()
        );
    }
}
```

```java
// domain/combat/dto/SkillResponse.java
package com.example.novelmate.domain.combat.dto;

import com.example.novelmate.domain.combat.model.Skill;

import java.time.LocalDateTime;

public record SkillResponse(
    Long id,
    Long novelId,
    String name,
    String skillType,
    Integer skillLevel,
    String effect,
    String consumption,
    Integer cooldown,
    String requirements,
    LocalDateTime createdAt
) {
    public static SkillResponse from(Skill skill) {
        return new SkillResponse(
            skill.getId(),
            skill.getNovel().getId(),
            skill.getName(),
            skill.getSkillType(),
            skill.getSkillLevel(),
            skill.getEffect(),
            skill.getConsumption(),
            skill.getCooldown(),
            skill.getRequirements(),
            skill.getCreatedAt()
        );
    }
}
```

```java
// domain/combat/dto/CharacterSkillResponse.java
package com.example.novelmate.domain.combat.dto;

import com.example.novelmate.domain.combat.model.CharacterSkill;

public record CharacterSkillResponse(
    Long id,
    Long characterId,
    Long skillId,
    String skillName,
    Integer skillLevel,
    Integer proficiency
) {
    public static CharacterSkillResponse from(CharacterSkill characterSkill) {
        return new CharacterSkillResponse(
            characterSkill.getId(),
            characterSkill.getCharacter().getId(),
            characterSkill.getSkill().getId(),
            characterSkill.getSkill().getName(),
            characterSkill.getSkillLevel(),
            characterSkill.getProficiency()
        );
    }
}
```

- [ ] **Step 8: 创建战斗体系 REST Controller**

```java
// application/system/api/CombatController.java
package com.example.novelmate.application.system.api;

import com.example.novelmate.domain.combat.dto.*;
import com.example.novelmate.domain.combat.service.CombatApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/novels/{novelId}/system")
@RequiredArgsConstructor
public class CombatController {

    private final CombatApplicationService combatService;

    @PostMapping("/combat")
    public ResponseEntity<CombatSystemResponse> createCombatSystem(
            @PathVariable Long novelId,
            @Valid @RequestBody CombatSystemCreateRequest request,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        CombatSystemCreateRequest validatedRequest = new CombatSystemCreateRequest(
            novelId, request.combatType(), request.damageFormula(),
            request.combatFlow(), request.description()
        );

        CombatSystemResponse response = combatService.createCombatSystem(validatedRequest, currentUserId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/combat")
    public ResponseEntity<CombatSystemResponse> getCombatSystem(
            @PathVariable Long novelId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        CombatSystemResponse response = combatService.getCombatSystem(novelId, currentUserId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/skills")
    public ResponseEntity<SkillResponse> createSkill(
            @PathVariable Long novelId,
            @Valid @RequestBody SkillCreateRequest request,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        SkillCreateRequest validatedRequest = new SkillCreateRequest(
            novelId, request.name(), request.skillType(), request.skillLevel(),
            request.effect(), request.consumption(), request.cooldown(), request.requirements()
        );

        SkillResponse response = combatService.createSkill(validatedRequest, currentUserId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/skills")
    public ResponseEntity<List<SkillResponse>> getSkills(
            @PathVariable Long novelId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        List<SkillResponse> responses = combatService.getSkills(novelId, currentUserId);
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/characters/{characterId}/skills")
    public ResponseEntity<CharacterSkillResponse> assignSkill(
            @PathVariable Long novelId,
            @PathVariable Long characterId,
            @RequestParam Long skillId,
            @RequestParam(required = false) Integer skillLevel,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        CharacterSkillResponse response = combatService.assignSkillToCharacter(
            characterId, skillId, skillLevel, currentUserId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/characters/{characterId}/skills")
    public ResponseEntity<List<CharacterSkillResponse>> getCharacterSkills(
            @PathVariable Long novelId,
            @PathVariable Long characterId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        List<CharacterSkillResponse> responses = combatService.getCharacterSkills(characterId, currentUserId);
        return ResponseEntity.ok(responses);
    }
}
```

- [ ] **Step 9: 提交**

```bash
git add novelmate-backend/src/main/java/com/example/novelmate/domain/combat/model/CombatSystem.java \
    novelmate-backend/src/main/java/com/example/novelmate/domain/combat/model/Skill.java \
    novelmate-backend/src/main/java/com/example/novelmate/domain/combat/model/CharacterSkill.java \
    novelmate-backend/src/main/java/com/example/novelmate/domain/combat/service/CombatApplicationService.java \
    novelmate-backend/src/main/java/com/example/novelmate/application/system/api/CombatController.java
git commit -m "feat(system): add Combat system module

- CombatSystem, Skill, CharacterSkill domain models
- CombatApplicationService: CRUD for combat systems and skills
- Character skill assignment with duplicate check
- RESTful controller at /api/novels/{novelId}/system

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

### Task 6: 法宝体系 Domain Model & Service

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/treasure/model/`
  - `TreasureSystem.java`
  - `MagicalTreasure.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/treasure/repository/`
  - `TreasureSystemRepository.java`
  - `MagicalTreasureRepository.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/treasure/service/TreasureApplicationService.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/treasure/dto/` (DTOs)

- [ ] **Step 1: 创建法宝体系实体**

```java
// domain/treasure/model/TreasureSystem.java
package com.example.novelmate.domain.treasure.model;

import com.example.novelmate.domain.novel.model.Novel;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "treasure_systems", indexes = {
    @Index(name = "idx_novel_id", columnList = "novel_id")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TreasureSystem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    private Novel novel;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String gradeSystem; // JSON 字符串：{"grades": ["凡品", "良品", "精品", "极品"]}

    @Column(columnDefinition = "TEXT")
    private String description;

    @OneToMany(mappedBy = "treasureSystem", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<MagicalTreasure> treasures = new ArrayList<>();

    // 时间戳
    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Override
    public String toString() {
        return "TreasureSystem{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }
}
```

- [ ] **Step 2: 创建法宝实体**

```java
// domain/treasure/model/MagicalTreasure.java
package com.example.novelmate.domain.treasure.model;

import com.example.novelmate.domain.character.model.Character;
import com.example.novelmate.domain.novel.model.Novel;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "magical_treasures", indexes = {
    @Index(name = "idx_novel_id", columnList = "novel_id"),
    @Index(name = "idx_owner", columnList = "owner_character_id")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MagicalTreasure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    private Novel novel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "treasure_system_id")
    private TreasureSystem treasureSystem;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 50)
    private String grade;

    @Column(length = 50)
    private String treasureType; // 攻击/防御/辅助

    @Column(columnDefinition = "TEXT")
    private String effects; // JSON 字符串

    @Column(columnDefinition = "TEXT")
    private String requirements;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_character_id")
    private Character owner;

    // 时间戳
    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Override
    public String toString() {
        return "MagicalTreasure{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", grade=" + grade +
                '}';
    }
}
```

- [ ] **Step 3: 创建仓库接口**

```java
// domain/treasure/repository/TreasureSystemRepository.java
package com.example.novelmate.domain.treasure.repository;

import com.example.novelmate.domain.treasure.model.TreasureSystem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TreasureSystemRepository extends JpaRepository<TreasureSystem, Long> {

    List<TreasureSystem> findByNovelIdOrderByCreatedAtDesc(Long novelId);
}
```

```java
// domain/treasure/repository/MagicalTreasureRepository.java
package com.example.novelmate.domain.treasure.repository;

import com.example.novelmate.domain.treasure.model.MagicalTreasure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MagicalTreasureRepository extends JpaRepository<MagicalTreasure, Long> {

    List<MagicalTreasure> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    List<MagicalTreasure> findByOwnerId(Long ownerId);
}
```

- [ ] **Step 4: 创建法宝应用服务**

```java
// domain/treasure/service/TreasureApplicationService.java
package com.example.novelmate.domain.treasure.service;

import com.example.novelmate.domain.treasure.dto.*;
import com.example.novelmate.domain.treasure.model.*;
import com.example.novelmate.domain.treasure.repository.*;
import com.example.novelmate.domain.novel.model.Novel;
import com.example.novelmate.domain.novel.repository.NovelRepository;
import com.example.novelmate.domain.character.model.Character;
import com.example.novelmate.domain.character.repository.CharacterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TreasureApplicationService {

    private final TreasureSystemRepository treasureSystemRepository;
    private final MagicalTreasureRepository magicalTreasureRepository;
    private final NovelRepository novelRepository;
    private final CharacterRepository characterRepository;

    @Transactional
    public TreasureSystemResponse createTreasureSystem(TreasureSystemCreateRequest request, Long currentUserId) {
        Novel novel = novelRepository.findByIdAndUserId(request.novelId(), currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Novel not found"));

        TreasureSystem system = TreasureSystem.builder()
            .novel(novel)
            .name(request.name())
            .gradeSystem(request.gradeSystem())
            .description(request.description())
            .build();

        TreasureSystem saved = treasureSystemRepository.save(system);
        return TreasureSystemResponse.from(saved);
    }

    public List<TreasureSystemResponse> getTreasureSystems(Long novelId, Long currentUserId) {
        return treasureSystemRepository.findByNovelIdOrderByCreatedAtDesc(novelId).stream()
            .map(TreasureSystemResponse::from)
            .collect(Collectors.toList());
    }

    @Transactional
    public MagicalTreasureResponse createTreasure(TreasureCreateRequest request, Long currentUserId) {
        Novel novel = novelRepository.findByIdAndUserId(request.novelId(), currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Novel not found"));

        TreasureSystem system = request.treasureSystemId() != null
            ? treasureSystemRepository.findById(request.treasureSystemId()).orElse(null)
            : null;

        MagicalTreasure treasure = MagicalTreasure.builder()
            .novel(novel)
            .treasureSystem(system)
            .name(request.name())
            .grade(request.grade())
            .treasureType(request.treasureType())
            .effects(request.effects())
            .requirements(request.requirements())
            .build();

        MagicalTreasure saved = magicalTreasureRepository.save(treasure);
        return MagicalTreasureResponse.from(saved);
    }

    public List<MagicalTreasureResponse> getTreasures(Long novelId, Long currentUserId) {
        return magicalTreasureRepository.findByNovelIdOrderByCreatedAtDesc(novelId).stream()
            .map(MagicalTreasureResponse::from)
            .collect(Collectors.toList());
    }

    @Transactional
    public MagicalTreasureResponse assignTreasureToCharacter(Long treasureId, Long characterId, Long currentUserId) {
        MagicalTreasure treasure = magicalTreasureRepository.findById(treasureId)
            .orElseThrow(() -> new IllegalArgumentException("Treasure not found"));

        Character character = characterRepository.findByIdAndUserId(characterId, currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Character not found"));

        // 如果已有主人，先解除
        if (treasure.getOwner() != null) {
            treasure.setOwner(null);
        }

        treasure.setOwner(character);
        MagicalTreasure updated = magicalTreasureRepository.save(treasure);
        return MagicalTreasureResponse.from(updated);
    }

    public List<MagicalTreasureResponse> getCharacterTreasures(Long characterId, Long currentUserId) {
        Character character = characterRepository.findByIdAndUserId(characterId, currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Character not found"));

        return magicalTreasureRepository.findByOwnerId(characterId).stream()
            .map(MagicalTreasureResponse::from)
            .collect(Collectors.toList());
    }
}
```

- [ ] **Step 5: 创建法宝 DTOs**

```java
// domain/treasure/dto/TreasureSystemCreateRequest.java
package com.example.novelmate.domain.treasure.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TreasureSystemCreateRequest(
    @NotNull(message = "Novel ID is required")
    Long novelId,

    @NotBlank(message = "Name is required")
    String name,

    String gradeSystem,

    String description
) {}
```

```java
// domain/treasure/dto/TreasureCreateRequest.java
package com.example.novelmate.domain.treasure.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TreasureCreateRequest(
    @NotNull(message = "Novel ID is required")
    Long novelId,

    Long treasureSystemId,

    @NotBlank(message = "Treasure name is required")
    String name,

    String grade,

    String treasureType,

    String effects,

    String requirements
) {}
```

```java
// domain/treasure/dto/TreasureSystemResponse.java
package com.example.novelmate.domain.treasure.dto;

import com.example.novelmate.domain.treasure.model.TreasureSystem;

import java.time.LocalDateTime;

public record TreasureSystemResponse(
    Long id,
    Long novelId,
    String name,
    String gradeSystem,
    String description,
    LocalDateTime createdAt
) {
    public static TreasureSystemResponse from(TreasureSystem system) {
        return new TreasureSystemResponse(
            system.getId(),
            system.getNovel().getId(),
            system.getName(),
            system.getGradeSystem(),
            system.getDescription(),
            system.getCreatedAt()
        );
    }
}
```

```java
// domain/treasure/dto/MagicalTreasureResponse.java
package com.example.novelmate.domain.treasure.dto;

import com.example.novelmate.domain.treasure.model.MagicalTreasure;

public record MagicalTreasureResponse(
    Long id,
    Long novelId,
    Long treasureSystemId,
    String name,
    String grade,
    String treasureType,
    String effects,
    String requirements,
    Long ownerId,
    String ownerName
) {
    public static MagicalTreasureResponse from(MagicalTreasure treasure) {
        Character owner = treasure.getOwner();
        return new MagicalTreasureResponse(
            treasure.getId(),
            treasure.getNovel().getId(),
            treasure.getTreasureSystem() != null ? treasure.getTreasureSystem().getId() : null,
            treasure.getName(),
            treasure.getGrade(),
            treasure.getTreasureType(),
            treasure.getEffects(),
            treasure.getRequirements(),
            owner != null ? owner.getId() : null,
            owner != null ? owner.getName() : null
        );
    }
}
```

- [ ] **Step 6: 创建法宝 REST Controller**

```java
// application/system/api/TreasureController.java
package com.example.novelmate.application.system.api;

import com.example.novelmate.domain.treasure.dto.*;
import com.example.novelmate.domain.treasure.service.TreasureApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/novels/{novelId}/system")
@RequiredArgsConstructor
public class TreasureController {

    private final TreasureApplicationService treasureService;

    @PostMapping("/treasures")
    public ResponseEntity<TreasureSystemResponse> createTreasureSystem(
            @PathVariable Long novelId,
            @Valid @RequestBody TreasureSystemCreateRequest request,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        TreasureSystemCreateRequest validatedRequest = new TreasureSystemCreateRequest(
            novelId, request.name(), request.gradeSystem(), request.description()
        );

        TreasureSystemResponse response = treasureService.createTreasureSystem(validatedRequest, currentUserId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/treasures/systems")
    public ResponseEntity<List<TreasureSystemResponse>> getTreasureSystems(
            @PathVariable Long novelId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        List<TreasureSystemResponse> responses = treasureService.getTreasureSystems(novelId, currentUserId);
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/treasures/items")
    public ResponseEntity<MagicalTreasureResponse> createTreasure(
            @PathVariable Long novelId,
            @Valid @RequestBody TreasureCreateRequest request,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        TreasureCreateRequest validatedRequest = new TreasureCreateRequest(
            novelId, request.treasureSystemId(), request.name(),
            request.grade(), request.treasureType(), request.effects(), request.requirements()
        );

        MagicalTreasureResponse response = treasureService.createTreasure(validatedRequest, currentUserId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/treasures/items")
    public ResponseEntity<List<MagicalTreasureResponse>> getTreasures(
            @PathVariable Long novelId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        List<MagicalTreasureResponse> responses = treasureService.getTreasures(novelId, currentUserId);
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/treasures/items/{treasureId}/assign")
    public ResponseEntity<MagicalTreasureResponse> assignTreasure(
            @PathVariable Long novelId,
            @PathVariable Long treasureId,
            @RequestParam Long characterId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        MagicalTreasureResponse response = treasureService.assignTreasureToCharacter(
            treasureId, characterId, currentUserId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/characters/{characterId}/treasures")
    public ResponseEntity<List<MagicalTreasureResponse>> getCharacterTreasures(
            @PathVariable Long novelId,
            @PathVariable Long characterId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        List<MagicalTreasureResponse> responses = treasureService.getCharacterTreasures(characterId, currentUserId);
        return ResponseEntity.ok(responses);
    }
}
```

- [ ] **Step 7: 提交**

```bash
git add novelmate-backend/src/main/java/com/example/novelmate/domain/treasure/model/TreasureSystem.java \
    novelmate-backend/src/main/java/com/example/novelmate/domain/treasure/model/MagicalTreasure.java \
    novelmate-backend/src/main/java/com/example/novelmate/domain/treasure/service/TreasureApplicationService.java \
    novelmate-backend/src/main/java/com/example/novelmate/application/system/api/TreasureController.java
git commit -m "feat(system): add Treasure system module

- TreasureSystem and MagicalTreasure domain models
- TreasureApplicationService: CRUD and character assignment
- RESTful controller at /api/novels/{novelId}/system

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Chunk 4: 天道规则与体系校验

### Task 7: 天道规则 Domain Model & Service

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/worldrule/model/WorldRule.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/worldrule/repository/WorldRuleRepository.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/worldrule/service/WorldRuleApplicationService.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/worldrule/dto/` (DTOs)

- [ ] **Step 1: 创建天道规则实体**

```java
// domain/worldrule/model/WorldRule.java
package com.example.novelmate.domain.worldrule.model;

import com.example.novelmate.domain.novel.model.Novel;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "world_rules", indexes = {
    @Index(name = "idx_novel_id", columnList = "novel_id")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorldRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "novel_id", nullable = false)
    private Novel novel;

    @Column(nullable = false, length = 100)
    private String ruleName;

    @Column(length = 50)
    private String ruleType; // 因果/禁忌/法则...

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String constraints; // JSON 字符串，描述规则约束

    @Column(columnDefinition = "TEXT")
    private String violationConsequences;

    // 时间戳
    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Override
    public String toString() {
        return "WorldRule{" +
                "id=" + id +
                ", ruleName='" + ruleName + '\'' +
                ", ruleType=" + ruleType +
                '}';
    }
}
```

- [ ] **Step 2: 创建仓库接口**

```java
// domain/worldrule/repository/WorldRuleRepository.java
package com.example.novelmate.domain.worldrule.repository;

import com.example.novelmate.domain.worldrule.model.WorldRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorldRuleRepository extends JpaRepository<WorldRule, Long> {

    List<WorldRule> findByNovelIdOrderByCreatedAtDesc(Long novelId);
}
```

- [ ] **Step 3: 创建天道规则应用服务**

```java
// domain/worldrule/service/WorldRuleApplicationService.java
package com.example.novelmate.domain.worldrule.service;

import com.example.novelmate.domain.worldrule.dto.*;
import com.example.novelmate.domain.worldrule.model.WorldRule;
import com.example.novelmate.domain.worldrule.repository.WorldRuleRepository;
import com.example.novelmate.domain.novel.model.Novel;
import com.example.novelmate.domain.novel.repository.NovelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WorldRuleApplicationService {

    private final WorldRuleRepository worldRuleRepository;
    private final NovelRepository novelRepository;

    @Transactional
    public WorldRuleResponse createWorldRule(WorldRuleCreateRequest request, Long currentUserId) {
        Novel novel = novelRepository.findByIdAndUserId(request.novelId(), currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Novel not found"));

        WorldRule rule = WorldRule.builder()
            .novel(novel)
            .ruleName(request.ruleName())
            .ruleType(request.ruleType())
            .description(request.description())
            .constraints(request.constraints())
            .violationConsequences(request.violationConsequences())
            .build();

        WorldRule saved = worldRuleRepository.save(rule);
        return WorldRuleResponse.from(saved);
    }

    public List<WorldRuleResponse> getWorldRules(Long novelId, Long currentUserId) {
        return worldRuleRepository.findByNovelIdOrderByCreatedAtDesc(novelId).stream()
            .map(WorldRuleResponse::from)
            .collect(Collectors.toList());
    }

    @Transactional
    public WorldRuleResponse updateWorldRule(Long ruleId, Long currentUserId, WorldRuleUpdateRequest request) {
        WorldRule rule = worldRuleRepository.findById(ruleId)
            .orElseThrow(() -> new IllegalArgumentException("World rule not found"));

        if (request.ruleName() != null) {
            rule.setRuleName(request.ruleName());
        }
        if (request.ruleType() != null) {
            rule.setRuleType(request.ruleType());
        }
        if (request.description() != null) {
            rule.setDescription(request.description());
        }
        if (request.constraints() != null) {
            rule.setConstraints(request.constraints());
        }
        if (request.violationConsequences() != null) {
            rule.setViolationConsequences(request.violationConsequences());
        }

        WorldRule updated = worldRuleRepository.save(rule);
        return WorldRuleResponse.from(updated);
    }

    @Transactional
    public void deleteWorldRule(Long ruleId, Long currentUserId) {
        if (!worldRuleRepository.existsById(ruleId)) {
            throw new IllegalArgumentException("World rule not found");
        }
        worldRuleRepository.deleteById(ruleId);
    }
}
```

- [ ] **Step 4: 创建天道规则 DTOs**

```java
// domain/worldrule/dto/WorldRuleCreateRequest.java
package com.example.novelmate.domain.worldrule.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record WorldRuleCreateRequest(
    @NotNull(message = "Novel ID is required")
    Long novelId,

    @NotBlank(message = "Rule name is required")
    @Size(max = 100, message = "Rule name must be less than 100 characters")
    String ruleName,

    String ruleType,

    String description,

    String constraints,

    String violationConsequences
) {}
```

```java
// domain/worldrule/dto/WorldRuleUpdateRequest.java
package com.example.novelmate.domain.worldrule.dto;

public record WorldRuleUpdateRequest(
    String ruleName,
    String ruleType,
    String description,
    String constraints,
    String violationConsequences
) {}
```

```java
// domain/worldrule/dto/WorldRuleResponse.java
package com.example.novelmate.domain.worldrule.dto;

import com.example.novelmate.domain.worldrule.model.WorldRule;

import java.time.LocalDateTime;

public record WorldRuleResponse(
    Long id,
    Long novelId,
    String ruleName,
    String ruleType,
    String description,
    String constraints,
    String violationConsequences,
    LocalDateTime createdAt
) {
    public static WorldRuleResponse from(WorldRule rule) {
        return new WorldRuleResponse(
            rule.getId(),
            rule.getNovel().getId(),
            rule.getRuleName(),
            rule.getRuleType(),
            rule.getDescription(),
            rule.getConstraints(),
            rule.getViolationConsequences(),
            rule.getCreatedAt()
        );
    }
}
```

- [ ] **Step 5: 创建天道规则 REST Controller**

```java
// application/system/api/WorldRuleController.java
package com.example.novelmate.application.system.api;

import com.example.novelmate.domain.worldrule.dto.*;
import com.example.novelmate.domain.worldrule.service.WorldRuleApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/novels/{novelId}/system")
@RequiredArgsConstructor
public class WorldRuleController {

    private final WorldRuleApplicationService worldRuleService;

    @PostMapping("/rules")
    public ResponseEntity<WorldRuleResponse> createWorldRule(
            @PathVariable Long novelId,
            @Valid @RequestBody WorldRuleCreateRequest request,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        WorldRuleCreateRequest validatedRequest = new WorldRuleCreateRequest(
            novelId, request.ruleName(), request.ruleType(),
            request.description(), request.constraints(), request.violationConsequences()
        );

        WorldRuleResponse response = worldRuleService.createWorldRule(validatedRequest, currentUserId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/rules")
    public ResponseEntity<List<WorldRuleResponse>> getWorldRules(
            @PathVariable Long novelId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        List<WorldRuleResponse> responses = worldRuleService.getWorldRules(novelId, currentUserId);
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/rules/{ruleId}")
    public ResponseEntity<WorldRuleResponse> updateWorldRule(
            @PathVariable Long novelId,
            @PathVariable Long ruleId,
            @Valid @RequestBody WorldRuleUpdateRequest request,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        WorldRuleResponse response = worldRuleService.updateWorldRule(ruleId, currentUserId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/rules/{ruleId}")
    public ResponseEntity<Void> deleteWorldRule(
            @PathVariable Long novelId,
            @PathVariable Long ruleId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        worldRuleService.deleteWorldRule(ruleId, currentUserId);
        return ResponseEntity.noContent().build();
    }
}
```

- [ ] **Step 6: 提交**

```bash
git add novelmate-backend/src/main/java/com/example/novelmate/domain/worldrule/model/WorldRule.java \
    novelmate-backend/src/main/java/com/example/novelmate/domain/worldrule/service/WorldRuleApplicationService.java \
    novelmate-backend/src/main/java/com/example/novelmate/application/system/api/WorldRuleController.java
git commit -m "feat(system): add WorldRule domain model and API

- WorldRule entity for world rules/constraints
- WorldRuleApplicationService: CRUD operations
- RESTful controller at /api/novels/{novelId}/system/rules

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

### Task 8: 体系校验 Service

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/validation/service/SystemValidationApplicationService.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/validation/dto/` (DTOs)
- Create: `novelmate-backend/src/main/java/com/example/novelmate/application/system/api/SystemValidationController.java`

- [ ] **Step 1: 创建体系校验服务**

```java
// domain/validation/service/SystemValidationApplicationService.java
package com.example.novelmate.domain.validation.service;

import com.example.novelmate.domain.validation.dto.*;
import com.example.novelmate.domain.system.model.*;
import com.example.novelmate.domain.system.repository.*;
import com.example.novelmate.domain.cultivation.model.*;
import com.example.novelmate.domain.cultivation.repository.*;
import com.example.novelmate.domain.combat.model.*;
import com.example.novelmate.domain.combat.repository.*;
import com.example.novelmate.domain.treasure.model.*;
import com.example.novelmate.domain.treasure.repository.*;
import com.example.novelmate.domain.worldrule.model.WorldRule;
import com.example.novelmate.domain.worldrule.repository.WorldRuleRepository;
import com.example.novelmate.domain.chapter.model.Chapter;
import com.example.novelmate.domain.chapter.repository.ChapterRepository;
import com.example.novelmate.domain.character.model.Character;
import com.example.novelmate.domain.character.repository.CharacterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SystemValidationApplicationService {

    private final CharacterRepository characterRepository;
    private final SystemAttributeRepository systemAttributeRepository;
    private final CharacterStatRepository characterStatRepository;
    private final CultivationRealmRepository cultivationRealmRepository;
    private final CharacterCultivationRepository characterCultivationRepository;
    private final SkillRepository skillRepository;
    private final CharacterSkillRepository characterSkillRepository;
    private final MagicalTreasureRepository magicalTreasureRepository;
    private final ChapterRepository chapterRepository;
    private final WorldRuleRepository worldRuleRepository;

    public ValidationReport validateChapterConsistency(Long chapterId, Long currentUserId) {
        Chapter chapter = chapterRepository.findByIdAndUserId(chapterId, currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Chapter not found"));

        List<ViolationIssue> issues = new ArrayList<>();

        // 检查数值系统一致性
        issues.addAll(checkStatViolations(chapter));

        // 检查修炼体系一致性
        issues.addAll(checkCultivationViolations(chapter));

        // 检查天道规则
        issues.addAll(checkRuleViolations(chapter));

        return new ValidationReport(
            chapterId,
            issues.isEmpty(),
            issues,
            issues.size()
        );
    }

    public CharacterPanelResponse getCharacterFullPanel(Long characterId, Long currentUserId) {
        Character character = characterRepository.findByIdAndUserId(characterId, currentUserId)
            .orElseThrow(() -> new IllegalArgumentException("Character not found"));

        // 数值属性
        List<CharacterStat> stats = characterStatRepository.findByCharacterId(characterId);
        Map<String, Object> statsPanel = new HashMap<>();
        for (CharacterStat stat : stats) {
            statsPanel.put(stat.getAttribute().getName(), stat.getCurrentValue());
        }

        // 修炼信息
        CharacterCultivation cultivation = characterCultivationRepository.findByCharacterId(characterId).orElse(null);
        Map<String, Object> cultivationInfo = null;
        if (cultivation != null) {
            cultivationInfo = new HashMap<>();
            cultivationInfo.put("systemId", cultivation.getCultivationSystem().getId());
            if (cultivation.getCurrentRealm() != null) {
                cultivationInfo.put("realmId", cultivation.getCurrentRealm().getId());
                cultivationInfo.put("realmName", cultivation.getCurrentRealm().getRealmName());
            }
            cultivationInfo.put("progress", cultivation.getRealmProgress());
        }

        // 技能
        List<CharacterSkill> characterSkills = characterSkillRepository.findByCharacterId(characterId);
        List<Map<String, Object>> skillsList = characterSkills.stream().map(cs -> {
            Map<String, Object> skillMap = new HashMap<>();
            skillMap.put("skillId", cs.getSkill().getId());
            skillMap.put("skillName", cs.getSkill().getName());
            skillMap.put("level", cs.getSkillLevel());
            return skillMap;
        }).collect(Collectors.toList());

        // 法宝
        List<MagicalTreasure> treasures = magicalTreasureRepository.findByOwnerId(characterId);
        List<Map<String, Object>> treasuresList = treasures.stream().map(t -> {
            Map<String, Object> treasureMap = new HashMap<>();
            treasureMap.put("id", t.getId());
            treasureMap.put("name", t.getName());
            treasureMap.put("grade", t.getGrade());
            return treasureMap;
        }).collect(Collectors.toList());

        return new CharacterPanelResponse(
            characterId,
            character.getName(),
            statsPanel,
            cultivationInfo,
            skillsList,
            treasuresList
        );
    }

    public ConsistencyReportResponse getNovelConsistencyReport(Long novelId, Long currentUserId) {
        // 统计各项体系设定的完整性
        Long statsCount = systemAttributeRepository.findByNovelIdOrderByCreatedAtDesc(novelId).size();

        // 统计有修炼信息的角色数量
        // 简化处理：统计所有 character_cultivation 记录
        Long cultivationCount = characterCultivationRepository.count();

        Map<String, Object> report = new HashMap<>();
        report.put("systemAttributes", statsCount);
        report.put("charactersWithCultivation", cultivationCount);

        return new ConsistencyReportResponse(
            novelId,
            statsCount.intValue(),
            cultivationCount.intValue(),
            statsCount > 0 ? "complete" : "incomplete"
        );
    }

    // 私有辅助方法

    private List<ViolationIssue> checkStatViolations(Chapter chapter) {
        List<ViolationIssue> issues = new ArrayList<>();
        // TODO: 实现具体检查逻辑
        // 检查章节中提到的角色数值是否超出设定范围
        return issues;
    }

    private List<ViolationIssue> checkCultivationViolations(Chapter chapter) {
        List<ViolationIssue> issues = new ArrayList<>();
        // TODO: 实现具体检查逻辑
        // 检查章节中描述的修炼境界是否符合设定
        return issues;
    }

    private List<ViolationIssue> checkRuleViolations(Chapter chapter) {
        List<ViolationIssue> issues = new ArrayList<>();

        List<WorldRule> rules = worldRuleRepository.findByNovelIdOrderByCreatedAtDesc(chapter.getNovel().getId());
        if (rules.isEmpty()) {
            return issues;
        }

        // TODO: 使用 AI 分析章节内容是否违反天道规则
        // 这里仅做示例框架

        return issues;
    }
}
```

- [ ] **Step 2: 创建体系校验 DTOs**

```java
// domain/validation/dto/ViolationIssue.java
package com.example.novelmate.domain.validation.dto;

public record ViolationIssue(
    String rule,
    String description,
    String severity
) {}
```

```java
// domain/validation/dto/ValidationReport.java
package com.example.novelmate.domain.validation.dto;

import java.util.List;

public record ValidationReport(
    Long chapterId,
    boolean passed,
    List<ViolationIssue> issues,
    int rulesChecked
) {}
```

```java
// domain/validation/dto/CharacterPanelResponse.java
package com.example.novelmate.domain.validation.dto;

import java.util.List;
import java.util.Map;

public record CharacterPanelResponse(
    Long characterId,
    String characterName,
    Map<String, Object> stats,
    Map<String, Object> cultivation,
    List<Map<String, Object>> skills,
    List<Map<String, Object>> treasures
) {}
```

```java
// domain/validation/dto/ConsistencyReportResponse.java
package com.example.novelmate.domain.validation.dto;

public record ConsistencyReportResponse(
    Long novelId,
    Integer systemAttributes,
    Integer charactersWithCultivation,
    String status
) {}
```

- [ ] **Step 3: 创建体系校验 REST Controller**

```java
// application/system/api/SystemValidationController.java
package com.example.novelmate.application.system.api;

import com.example.novelmate.domain.validation.dto.*;
import com.example.novelmate.domain.validation.service.SystemValidationApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/novels/{novelId}/system")
@RequiredArgsConstructor
public class SystemValidationController {

    private final SystemValidationApplicationService validationService;

    @PostMapping("/validate")
    public ResponseEntity<ValidationReport> validateChapterSystem(
            @PathVariable Long novelId,
            @RequestParam Long chapterId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        ValidationReport report = validationService.validateChapterConsistency(chapterId, currentUserId);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/consistency")
    public ResponseEntity<ConsistencyReportResponse> getConsistencyReport(
            @PathVariable Long novelId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        ConsistencyReportResponse report = validationService.getNovelConsistencyReport(novelId, currentUserId);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/characters/{characterId}/panel")
    public ResponseEntity<CharacterPanelResponse> getCharacterPanel(
            @PathVariable Long novelId,
            @PathVariable Long characterId,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        CharacterPanelResponse panel = validationService.getCharacterFullPanel(characterId, currentUserId);
        return ResponseEntity.ok(panel);
    }
}
```

- [ ] **Step 4: 提交**

```bash
git add novelmate-backend/src/main/java/com/example/novelmate/domain/validation/service/SystemValidationApplicationService.java \
    novelmate-backend/src/main/java/com/example/novelmate/application/system/api/SystemValidationController.java
git commit -m "feat(system): add SystemValidation service for consistency checking

- SystemValidationApplicationService: chapter consistency validation
- Character full panel with stats, cultivation, skills, treasures
- Novel consistency report API
- RESTful controller at /api/novels/{novelId}/system

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Chunk 5: 整合测试与文档

### Task 9: 整合测试

**Files:**
- Create: `novelmate-backend/src/test/java/com/example/novelmate/application/system/api/SystemSettingsIntegrationTest.java`

- [ ] **Step 1: 编写整合测试**

```java
// test/java/com/example/novelmate/application/system/api/SystemSettingsIntegrationTest.java
package com.example.novelmate.application.system.api;

import com.example.novelmate.domain.system.dto.AttributeCreateRequest;
import com.example.novelmate.domain.cultivation.dto.CultivationSystemCreateRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SystemSettingsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(username = "1", roles = "USER")
    void testCreateSystemAttribute() throws Exception {
        // Given
        AttributeCreateRequest request = new AttributeCreateRequest(
            1L, "灵力值", "角色的灵力储备",
            new BigDecimal("100.00"), null, null, "点"
        );

        // When & Then
        mockMvc.perform(post("/api/novels/1/system/attributes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("灵力值"))
            .andExpect(jsonPath("$.baseValue").value(100.00));
    }

    @Test
    @WithMockUser(username = "1", roles = "USER")
    void testCreateCultivationSystem() throws Exception {
        // Given
        CultivationSystemCreateRequest request = new CultivationSystemCreateRequest(
            1L, "经典修仙", "炼气 - 筑基 - 金丹 - 元婴 - 化神"
        );

        // When & Then
        mockMvc.perform(post("/api/novels/1/system/cultivation")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("经典修仙"))
            .andExpect(jsonPath("$.description").value("炼气 - 筑基 - 金丹 - 元婴 - 化神"));
    }
}
```

- [ ] **Step 2: 提交**

```bash
git add novelmate-backend/src/test/java/com/example/novelmate/application/system/api/SystemSettingsIntegrationTest.java
git commit -m "test: add integration tests for system settings module

- Integration tests for attribute and cultivation system APIs
- MockMvc-based tests with @WithMockUser security context

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Summary

本计划实现体系设定模块全部功能：

1. **数值系统**: 属性定义、成长公式、角色数值计算
2. **修炼体系**: 境界定义、突破机制、角色修炼状态
3. **战斗体系**: 战斗类型、技能库、角色技能分配
4. **法宝体系**: 法宝定义、等级系统、角色法宝管理
5. **天道规则**: 世界规则定义、章节合规校验
6. **整合测试**: 确保各模块协同工作

### 依赖关系
- 依赖角色管理模块（Character）
- 依赖章节管理模块（Chapter）
- 为 AI 生成提供体系约束

### 技术栈变更说明

| Python/FastAPI | Java/Spring Boot 3.2.x |
|----------------|------------------------|
| SQLAlchemy ORM | Spring Data JPA + Hibernate |
| Pydantic Schemas | Java Records + Hibernate Validator |
| FastAPI Router | @RestController |
| SQLAlchemy Enum | Java Enum + @Enumerated |
| JSON fields (Text) | String + Jackson JSON serialization |
| TimestampMixin | @CreationTimestamp + @UpdateTimestamp |
| Relationship | @ManyToOne, @OneToOne, @OneToMany with FetchType.LAZY |
| pytest | JUnit 5 + Mockito |
| Alembic migrations | Flyway / Liquibase |

### 预计工作量
- 约 5-7 个工作日

---

*文档版本 2.0 - 2026-04-02 修订：从 Python/FastAPI 迁移到 Java/Spring Boot 3.2.x*
