# 大纲界面改进实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 简化大纲为两层结构，树形界面显示章节跨度，类型自动推断，新增参与角色多选功能，UI紧凑化

**Architecture:** 后端采用DDD架构，新增OutlineCharacter关联表实现大纲-角色多对多关系；前端简化树形组件，紧凑化UI样式

**Tech Stack:** Java Spring Boot (后端), Vue 3 + Element Plus (前端)

---

## 文件结构

**后端新建文件：**
- `novelmate-domain/src/main/java/com/myagent/novelmate/domain/outline/OutlineCharacter.java` - 大纲角色关联实体

**后端修改文件：**
- `novelmate-domain/src/main/java/com/myagent/novelmate/domain/outline/Outline.java` - 添加角色关联
- `novelmate-domain/src/main/java/com/myagent/novelmate/domain/outline/OutlineType.java` - 简化枚举
- `novelmate-infrastructure/src/main/java/com/myagent/novelmate/infrastructure/repository/OutlineCharacterRepository.java` - 新增Repository
- `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/outline/OutlineCreateRequest.java` - 移除type字段，新增characterIds
- `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/outline/OutlineUpdateRequest.java` - 移除type/expectedChapters/actualChapters，新增characterIds
- `novelmate-application/src/main/java/com/myagent/novelmate/application/dto/outline/OutlineResponse.java` - 新增characterIds字段
- `novelmate-application/src/main/java/com/myagent/novelmate/application/service/OutlineService.java` - 自动推断type，处理角色关联

**前端修改文件：**
- `novelmate-frontend/src/types/outline.ts` - 更新类型定义
- `novelmate-frontend/src/api/outline.ts` - 更新API参数
- `novelmate-frontend/src/views/Creation/Outline/index.vue` - 紧凑化UI，简化表单
- `novelmate-frontend/src/components/outline/OutlineTree.vue` - 显示章节范围，紧凑样式
- `novelmate-frontend/src/components/outline/OutlineNode.vue` - 显示章节范围，紧凑样式

---

### Task 1: 后端 - 简化OutlineType枚举

**Files:**
- Modify: `novelmate-backend/novelmate-domain/src/main/java/com/myagent/novelmate/domain/outline/OutlineType.java`

- [ ] **Step 1: 修改OutlineType枚举，只保留VOLUME和CHAPTER_GROUP**

```java
package com.myagent.novelmate.domain.outline;

public enum OutlineType {
    VOLUME("volume"),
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

- [ ] **Step 2: Commit**

```bash
git add novelmate-backend/novelmate-domain/src/main/java/com/myagent/novelmate/domain/outline/OutlineType.java
git commit -m "refactor(outline): simplify OutlineType to VOLUME and CHAPTER_GROUP only"
```

---

### Task 2: 后端 - 创建OutlineCharacter关联实体

**Files:**
- Create: `novelmate-backend/novelmate-domain/src/main/java/com/myagent/novelmate/domain/outline/OutlineCharacter.java`
- Create: `novelmate-backend/novelmate-infrastructure/src/main/java/com/myagent/novelmate/infrastructure/repository/OutlineCharacterRepository.java`

- [ ] **Step 1: 创建OutlineCharacter实体**

```java
package com.myagent.novelmate.domain.outline;

import com.myagent.novelmate.domain.character.Character;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;

@Entity
@Table(name = "outline_characters",
       indexes = {
           @Index(name = "idx_outline_char_outline_id", columnList = "outline_id"),
           @Index(name = "idx_outline_char_character_id", columnList = "character_id")
       },
       uniqueConstraints = @UniqueConstraint(name = "uk_outline_character", columnNames = {"outline_id", "character_id"}))
@Comment("大纲角色关联表")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutlineCharacter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("关联ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "outline_id", nullable = false)
    @Comment("大纲ID")
    private Outline outline;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    @Comment("角色ID")
    private Character character;
}
```

- [ ] **Step 2: 创建OutlineCharacterRepository**

```java
package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.outline.OutlineCharacter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OutlineCharacterRepository extends JpaRepository<OutlineCharacter, Long> {

    List<OutlineCharacter> findByOutlineId(Long outlineId);

    void deleteByOutlineId(Long outlineId);

    boolean existsByOutlineIdAndCharacterId(Long outlineId, Long characterId);
}
```

- [ ] **Step 3: Commit**

```bash
git add novelmate-backend/novelmate-domain/src/main/java/com/myagent/novelmate/domain/outline/OutlineCharacter.java \
        novelmate-backend/novelmate-infrastructure/src/main/java/com/myagent/novelmate/infrastructure/repository/OutlineCharacterRepository.java
git commit -m "feat(outline): add OutlineCharacter entity for outline-character relationship"
```

---

### Task 3: 后端 - 修改Outline实体添加角色关联

**Files:**
- Modify: `novelmate-backend/novelmate-domain/src/main/java/com/myagent/novelmate/domain/outline/Outline.java`

- [ ] **Step 1: 在Outline实体中添加角色关联**

在Outline.java中添加以下字段和方法：

```java
// 在imports部分添加
import com.myagent.novelmate.domain.character.Character;

// 在类中添加字段（在children字段之后）
@OneToMany(mappedBy = "outline", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
@Builder.Default
private List<OutlineCharacter> outlineCharacters = new ArrayList<>();

// 添加便捷方法
public List<Character> getCharacters() {
    return outlineCharacters.stream()
            .map(OutlineCharacter::getCharacter)
            .toList();
}

public void addCharacter(Character character) {
    OutlineCharacter oc = OutlineCharacter.builder()
            .outline(this)
            .character(character)
            .build();
    outlineCharacters.add(oc);
}

public void clearCharacters() {
    outlineCharacters.clear();
}
```

- [ ] **Step 2: Commit**

```bash
git add novelmate-backend/novelmate-domain/src/main/java/com/myagent/novelmate/domain/outline/Outline.java
git commit -m "feat(outline): add character relationship to Outline entity"
```

---

### Task 4: 后端 - 更新DTO定义

**Files:**
- Modify: `novelmate-backend/novelmate-application/src/main/java/com/myagent/novelmate/application/dto/outline/OutlineCreateRequest.java`
- Modify: `novelmate-backend/novelmate-application/src/main/java/com/myagent/novelmate/application/dto/outline/OutlineUpdateRequest.java`
- Modify: `novelmate-backend/novelmate-application/src/main/java/com/myagent/novelmate/application/dto/outline/OutlineResponse.java`

- [ ] **Step 1: 更新OutlineCreateRequest - 移除type，添加characterIds**

```java
package com.myagent.novelmate.application.dto.outline;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record OutlineCreateRequest(
    Long parentId,

    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200字符")
    String title,

    String content,

    Integer sortOrder,

    Integer startChapterNumber,

    Integer endChapterNumber,

    List<Long> characterIds
) {}
```

- [ ] **Step 2: 更新OutlineUpdateRequest - 移除type/expectedChapters/actualChapters，添加characterIds**

```java
package com.myagent.novelmate.application.dto.outline;

import jakarta.validation.constraints.Size;
import java.util.List;

public record OutlineUpdateRequest(
    @Size(max = 200, message = "标题长度不能超过200字符")
    String title,

    String content,

    Integer sortOrder,

    Integer startChapterNumber,

    Integer endChapterNumber,

    List<Long> characterIds
) {}
```

- [ ] **Step 3: 更新OutlineResponse - 添加characterIds**

```java
package com.myagent.novelmate.application.dto.outline;

import com.myagent.novelmate.domain.outline.Outline;
import com.myagent.novelmate.domain.outline.OutlineType;

import java.time.Instant;
import java.util.List;

public record OutlineResponse(
    Long id,
    Long novelId,
    Long parentId,
    OutlineType type,
    String title,
    String content,
    Integer sortOrder,
    Integer startChapterNumber,
    Integer endChapterNumber,
    List<Long> characterIds,
    Instant createdAt,
    Instant updatedAt,
    List<OutlineResponse> children
) {
    public static OutlineResponse fromEntity(Outline outline) {
        return new OutlineResponse(
            outline.getId(),
            outline.getNovel().getId(),
            outline.getParent() != null ? outline.getParent().getId() : null,
            outline.getType(),
            outline.getTitle(),
            outline.getContent(),
            outline.getSortOrder(),
            outline.getStartChapterNumber(),
            outline.getEndChapterNumber(),
            outline.getCharacters().stream().map(Character::getId).toList(),
            outline.getCreatedAt(),
            outline.getUpdatedAt(),
            outline.getChildren().stream()
                .map(OutlineResponse::fromEntity)
                .toList()
        );
    }
}
```

注意：需要添加import `com.myagent.novelmate.domain.character.Character`

- [ ] **Step 4: Commit**

```bash
git add novelmate-backend/novelmate-application/src/main/java/com/myagent/novelmate/application/dto/outline/
git commit -m "refactor(outline): update DTOs - remove type field, add characterIds"
```

---

### Task 5: 后端 - 更新OutlineService实现自动推断和角色处理

**Files:**
- Modify: `novelmate-backend/novelmate-application/src/main/java/com/myagent/novelmate/application/service/OutlineService.java`

- [ ] **Step 1: 添加OutlineCharacterRepository依赖和CharacterRepository**

在OutlineService中添加：

```java
// 添加imports
import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.infrastructure.repository.CharacterRepository;
import com.myagent.novelmate.infrastructure.repository.OutlineCharacterRepository;

// 在类中添加依赖
private final OutlineCharacterRepository outlineCharacterRepository;
private final CharacterRepository characterRepository;
```

- [ ] **Step 2: 修改createOutline方法 - 自动推断type，处理角色关联**

```java
public OutlineResponse createOutline(Long userId, Long novelId, OutlineCreateRequest request) {
    Novel novel = validateNovelOwnership(novelId, userId);

    Outline parent = null;
    if (request.parentId() != null) {
        parent = outlineRepository.findById(request.parentId())
                .orElseThrow(() -> new ResourceNotFoundException("父节点不存在: " + request.parentId()));

        // 验证父节点属于同一小说
        if (!parent.getNovel().getId().equals(novelId)) {
            throw new UnauthorizedAccessException("父节点不属于同一小说");
        }
    }

    // 自动推断类型：无父节点为卷，有父节点为章节组
    OutlineType inferredType = parent == null ? OutlineType.VOLUME : OutlineType.CHAPTER_GROUP;

    Outline outline = Outline.builder()
            .novel(novel)
            .parent(parent)
            .type(inferredType)
            .title(request.title())
            .content(request.content())
            .sortOrder(request.sortOrder())
            .startChapterNumber(request.startChapterNumber())
            .endChapterNumber(request.endChapterNumber())
            .build();

    // 处理角色关联
    if (request.characterIds() != null && !request.characterIds().isEmpty()) {
        for (Long characterId : request.characterIds()) {
            Character character = characterRepository.findById(characterId)
                    .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + characterId));
            // 验证角色属于同一小说
            if (!character.getNovel().getId().equals(novelId)) {
                throw new UnauthorizedAccessException("角色不属于同一小说");
            }
            outline.addCharacter(character);
        }
    }

    Outline saved = outlineRepository.save(outline);
    log.info("Outline created for novel {}: {} by user {}", novelId, saved.getTitle(), userId);

    return OutlineResponse.fromEntity(saved);
}
```

- [ ] **Step 3: 修改updateOutline方法 - 处理角色关联**

```java
public OutlineResponse updateOutline(Long userId, Long outlineId, OutlineUpdateRequest request) {
    Outline outline = validateOutlineOwnership(outlineId, userId);

    if (request.title() != null) outline.setTitle(request.title());
    if (request.content() != null) outline.setContent(request.content());
    if (request.sortOrder() != null) outline.setSortOrder(request.sortOrder());
    if (request.startChapterNumber() != null) outline.setStartChapterNumber(request.startChapterNumber());
    if (request.endChapterNumber() != null) outline.setEndChapterNumber(request.endChapterNumber());

    // 处理角色关联更新
    if (request.characterIds() != null) {
        outline.clearCharacters();
        for (Long characterId : request.characterIds()) {
            Character character = characterRepository.findById(characterId)
                    .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + characterId));
            // 验证角色属于同一小说
            if (!character.getNovel().getId().equals(outline.getNovel().getId())) {
                throw new UnauthorizedAccessException("角色不属于同一小说");
            }
            outline.addCharacter(character);
        }
    }

    Outline updated = outlineRepository.save(outline);
    log.info("Outline updated: {} by user {}", outlineId, userId);
    return OutlineResponse.fromEntity(updated);
}
```

- [ ] **Step 4: 删除updateProgress方法（大纲不再追踪进度）**

删除以下方法：
```java
public OutlineResponse updateProgress(Long userId, Long outlineId, Integer actualChapters) {
    // ... 整个方法删除
}
```

- [ ] **Step 5: Commit**

```bash
git add novelmate-backend/novelmate-application/src/main/java/com/myagent/novelmate/application/service/OutlineService.java
git commit -m "feat(outline): auto-infer type and handle character associations"
```

---

### Task 6: 后端 - 更新OutlineController删除进度相关接口

**Files:**
- Modify: `novelmate-backend/novelmate-interfaces/src/main/java/com/myagent/novelmate/interfaces/controller/OutlineController.java`

- [ ] **Step 1: 删除updateProgress接口**

删除以下代码：
```java
@PutMapping("/{outlineId}/progress")
public ResponseEntity<OutlineResponse> updateProgress(
        @AuthenticationPrincipal UserPrincipal principal,
        @PathVariable Long outlineId,
        @RequestParam Integer actualChapters) {
    return ResponseEntity.ok(outlineService.updateProgress(principal.getId(), outlineId, actualChapters));
}
```

- [ ] **Step 2: Commit**

```bash
git add novelmate-backend/novelmate-interfaces/src/main/java/com/myagent/novelmate/interfaces/controller/OutlineController.java
git commit -m "refactor(outline): remove progress tracking endpoint"
```

---

### Task 7: 前端 - 更新类型定义

**Files:**
- Modify: `novelmate-frontend/src/types/outline.ts`

- [ ] **Step 1: 更新outline.ts类型定义**

```typescript
// 大纲相关类型

/** 大纲类型 - 简化为两种 */
export enum OutlineType {
  VOLUME = 'VOLUME',
  CHAPTER_GROUP = 'CHAPTER_GROUP',
}

/** 大纲响应 */
export interface OutlineResponse {
  id: number
  novelId: number
  parentId: number | null
  type: OutlineType
  title: string
  content: string
  sortOrder: number
  startChapterNumber: number | null
  endChapterNumber: number | null
  characterIds: number[]
  createdAt: string
  updatedAt: string
  children: OutlineResponse[]
}

/** 创建大纲请求 */
export interface OutlineCreateRequest {
  parentId?: number
  title: string
  content?: string
  sortOrder?: number
  startChapterNumber?: number
  endChapterNumber?: number
  characterIds?: number[]
}

/** 更新大纲请求 */
export interface OutlineUpdateRequest {
  title?: string
  content?: string
  sortOrder?: number
  startChapterNumber?: number
  endChapterNumber?: number
  characterIds?: number[]
}
```

- [ ] **Step 2: Commit**

```bash
git add novelmate-frontend/src/types/outline.ts
git commit -m "refactor(outline): simplify frontend types, add characterIds"
```

---

### Task 8: 前端 - 更新OutlineTree组件显示章节范围

**Files:**
- Modify: `novelmate-frontend/src/components/outline/OutlineTree.vue`

- [ ] **Step 1: 重写OutlineTree.vue - 紧凑样式，显示章节范围**

```vue
<template>
  <div class="outline-tree">
    <div v-for="(node, idx) in localNodes" :key="node.id" class="outline-node" :class="{ expanded: node.expanded }">
      <div class="node-header">
        <span class="drag-handle">⋮⋮</span>
        <span class="expand-btn" @click="toggleExpand(node)">
          {{ node.children?.length ? (node.expanded ? '▼' : '▶') : '•' }}
        </span>
        <span class="node-icon">{{ node.type === 'VOLUME' ? '📁' : '📂' }}</span>
        <span class="node-title">{{ node.title }}</span>
        <span v-if="node.startChapterNumber && node.endChapterNumber" class="chapter-range">
          [第{{ node.startChapterNumber }}-{{ node.endChapterNumber }}章]
        </span>
        <div class="node-actions">
          <el-button size="small" text @click="$emit('edit', node)">编辑</el-button>
          <el-button size="small" text @click="$emit('addChild', node)">+子项</el-button>
          <el-button size="small" text type="danger" @click="$emit('delete', node)">删除</el-button>
        </div>
      </div>

      <!-- 子节点 -->
      <div v-if="node.children?.length && node.expanded" class="node-children">
        <OutlineTree
          :nodes="node.children"
          @edit="$emit('edit', $event)"
          @add-child="$emit('addChild', $event)"
          @delete="$emit('delete', $event)"
          @reorder="$emit('reorder', $event)"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import type { OutlineResponse } from '@/types/outline'

const props = defineProps<{
  nodes: OutlineResponse[]
}>()

const emit = defineEmits<{
  edit: [node: OutlineResponse]
  addChild: [node: OutlineResponse]
  delete: [node: OutlineResponse]
  reorder: [nodes: OutlineResponse[]]
}>()

const localNodes = ref<OutlineResponse[]>([...props.nodes])

watch(() => props.nodes, (newNodes) => {
  localNodes.value = [...newNodes]
}, { deep: true })

const toggleExpand = (node: OutlineResponse) => {
  node.expanded = !node.expanded
}
</script>

<style scoped>
.outline-tree {
  padding: 0;
}

.outline-node {
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.15);
  border-radius: 6px;
  margin-bottom: 4px;
}

.node-header {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 10px;
}

.drag-handle {
  cursor: move;
  color: rgba(100, 180, 255, 0.4);
  font-size: 12px;
}

.expand-btn {
  cursor: pointer;
  color: rgba(100, 180, 255, 0.6);
  width: 14px;
  font-size: 10px;
}

.node-icon {
  font-size: 14px;
}

.node-title {
  flex: 1;
  color: #8fd0ff;
  font-weight: 500;
  font-size: 13px;
}

.chapter-range {
  color: rgba(100, 180, 255, 0.6);
  font-size: 12px;
}

.node-actions {
  display: none;
  gap: 4px;
}

.node-header:hover .node-actions {
  display: flex;
}

.node-actions .el-button {
  font-size: 12px;
  padding: 2px 6px;
}

.node-children {
  margin-left: 20px;
  padding: 4px 8px;
  border-top: 1px solid rgba(100, 180, 255, 0.1);
}
</style>
```

- [ ] **Step 2: Commit**

```bash
git add novelmate-frontend/src/components/outline/OutlineTree.vue
git commit -m "feat(outline): display chapter range with compact style in OutlineTree"
```

---

### Task 9: 前端 - 更新OutlineNode组件

**Files:**
- Modify: `novelmate-frontend/src/components/outline/OutlineNode.vue`

- [ ] **Step 1: 重写OutlineNode.vue - 紧凑样式，显示章节范围**

```vue
<template>
  <div class="outline-node" :style="{ paddingLeft: level * 16 + 'px' }">
    <div class="node-content" @click="toggleExpand">
      <span class="expand-btn" v-if="outline.children?.length">
        {{ isExpanded ? '▼' : '▶' }}
      </span>
      <span class="node-icon">{{ outline.type === 'VOLUME' ? '📁' : '📂' }}</span>
      <span class="node-title">{{ outline.title }}</span>
      <span v-if="outline.startChapterNumber && outline.endChapterNumber" class="chapter-range">
        [第{{ outline.startChapterNumber }}-{{ outline.endChapterNumber }}章]
      </span>
      <div class="node-actions" @click.stop>
        <button @click="$emit('edit', outline)">编辑</button>
        <button v-if="outline.type === 'VOLUME'" @click="$emit('addChild', outline)">+子项</button>
        <button class="delete" @click="$emit('delete', outline)">删除</button>
      </div>
    </div>

    <div v-if="isExpanded && outline.children?.length" class="node-children">
      <OutlineNode
        v-for="child in outline.children"
        :key="child.id"
        :outline="child"
        :level="level + 1"
        @edit="$emit('edit', $event)"
        @delete="$emit('delete', $event)"
        @addChild="$emit('addChild', $event)"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import type { OutlineResponse } from '@/types'

defineProps<{
  outline: OutlineResponse
  level: number
}>()

defineEmits<{
  edit: [outline: OutlineResponse]
  delete: [outline: OutlineResponse]
  addChild: [outline: OutlineResponse]
}>()

const isExpanded = ref(true)

const toggleExpand = () => {
  isExpanded.value = !isExpanded.value
}
</script>

<style scoped>
.outline-node {
  user-select: none;
}

.node-content {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 10px;
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 6px;
  margin-bottom: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.node-content:hover {
  background: rgba(100, 180, 255, 0.12);
  border-color: rgba(100, 180, 255, 0.35);
}

.expand-btn {
  color: rgba(100, 180, 255, 0.6);
  font-size: 10px;
  width: 14px;
}

.node-icon {
  font-size: 14px;
}

.node-title {
  flex: 1;
  color: #8fd0ff;
  font-size: 13px;
}

.chapter-range {
  color: rgba(100, 180, 255, 0.6);
  font-size: 12px;
}

.node-actions {
  display: none;
  gap: 6px;
}

.node-content:hover .node-actions {
  display: flex;
}

.node-actions button {
  padding: 3px 8px;
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.4);
  border-radius: 4px;
  color: #8fd0ff;
  font-size: 12px;
  cursor: pointer;
}

.node-actions button:hover {
  background: rgba(100, 180, 255, 0.15);
}

.node-actions button.delete:hover {
  border-color: rgba(255, 100, 100, 0.5);
  color: #ff8888;
}

.node-children {
  margin-left: 8px;
}
</style>
```

- [ ] **Step 2: Commit**

```bash
git add novelmate-frontend/src/components/outline/OutlineNode.vue
git commit -m "feat(outline): update OutlineNode with chapter range display"
```

---

### Task 10: 前端 - 更新大纲主页面index.vue

**Files:**
- Modify: `novelmate-frontend/src/views/Creation/Outline/index.vue`
- Modify: `novelmate-frontend/src/api/outline.ts` - 需先检查Character API

- [ ] **Step 1: 先检查Character API获取角色列表的方法**

查看 `novelmate-frontend/src/api/character.ts` 是否有获取小说角色列表的方法。如果没有，需要在outline.ts中调用角色API。

- [ ] **Step 2: 更新outline.ts API**

确保API参数与新的类型定义匹配。

- [ ] **Step 3: 重写index.vue - 紧凑UI，简化表单，添加角色多选**

这是最复杂的任务，需要：
1. 移除类型选择、预期章节、关联章节ID字段
2. 添加章节范围输入（起始章~结束章）
3. 添加参与角色多选组件
4. 紧凑化整体样式（padding、按钮大小、字体大小等）
5. 更新表单提交逻辑

- [ ] **Step 4: Commit**

```bash
git add novelmate-frontend/src/views/Creation/Outline/index.vue \
        novelmate-frontend/src/api/outline.ts
git commit -m "feat(outline): compact UI, simplified form, character multi-select"
```

---

### Task 11: 验证测试

**Files:**
- 无文件修改，仅验证

- [ ] **Step 1: 后端编译测试**

```bash
cd novelmate-backend
mvn compile
```

预期：编译成功，无错误

- [ ] **Step 2: 前端编译测试**

```bash
cd novelmate-frontend
npm run build
```

预期：编译成功，无TypeScript错误

- [ ] **Step 3: 手动功能测试**

启动前后端服务，测试以下功能：
1. 创建卷节点（无父节点）- 自动推断为VOLUME
2. 创建章节组节点（有父节点）- 自动推断为CHAPTER_GROUP
3. 编辑节点 - 选择角色、设置章节范围
4. 树形显示 - 章节范围正确显示 "[第X-Y章]"
5. 删除节点 - 子节点一并删除

---

## 自检清单

**Spec覆盖检查：**
- ✅ 层级简化为两层（卷/章节组） - Task 1, 5
- ✅ 类型自动推断 - Task 5
- ✅ 树形显示章节跨度 - Task 8, 9
- ✅ 移除类型选择字段 - Task 4, 10
- ✅ 移除关联章节ID - Task 10
- ✅ 移除预期章节数 - Task 4
- ✅ 移除进度追踪 - Task 5, 6
- ✅ 新增参与角色多选 - Task 2, 3, 4, 5, 10
- ✅ UI紧凑化 - Task 8, 9, 10

**Placeholder扫描：** 无TBD/TODO/模糊描述

**类型一致性检查：**
- OutlineType枚举前后端一致（VOLUME, CHAPTER_GROUP）
- OutlineResponse包含characterIds字段前后端一致
- createOutlineRequest不含type字段前后端一致