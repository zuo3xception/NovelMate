---
name: 大纲界面改进设计
description: 简化大纲层级结构，树形显示章节跨度，优化表单字段
type: project
---

# 大纲界面改进设计

## 问题背景

现有大纲功能存在以下问题：
1. **类型选择不直观**：用户需手动选择 VOLUME/CHAPTER_GROUP/CHAPTER_OUTLINE，不理解为何这样设计
2. **关联章节ID与章节范围重叠**：表单中有"关联章节ID"字段，与 `startChapterNumber`/`endChapterNumber` 功能重复
3. **章节跨度未显示**：树形界面只显示"X章"预期章节数，用户希望一眼看到"第1-10章"这样的跨度信息

## 设计目标

简化大纲为两层结构，类型自动推断，树形界面直观展示章节范围。

## 设计方案

### 1. 层级结构简化

**改进前**（三层，手动选择类型）：
- 卷 (VOLUME)
- 章节组 (CHAPTER_GROUP)
- 章节大纲 (CHAPTER_OUTLINE)

**改进后**（两层，类型自动推断）：
| 层级 | 说明 | 创建位置 | 类型自动推断规则 |
|------|------|----------|------------------|
| 卷 | 大的故事阶段 | 根节点 | `parentId = null` → VOLUME |
| 章节组 | 按内容划分的阶段 | 在卷下创建 | `parentId != null` → CHAPTER_GROUP |

用户操作：
- 点击"添加大纲" → 创建卷（根节点）
- 在卷上点击"添加子节点" → 创建章节组
- 不再需要手动选择类型

### 2. 树形界面展示

**展示内容**：
```
📁 第一卷：崛起 [第1-100章]
   ├─ 📂 初入江湖 [第1-10章]
   ├─ 📂 遇到师父 [第11-25章]
   └─ 📂 修炼成长 [第26-50章]
```

每个节点显示：
- 层级图标（卷用 📁，章节组用 📂）
- 标题
- 章节范围 `[第X-Y章]`（如有）

不显示：
- 参与角色（只在编辑时可见）
- 进度信息（大纲只用于规划）
- 类型标签（由层级位置暗示）

### 3. 表单字段

**创建/编辑节点的表单字段**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| 标题 | 文本输入 | 是 | 节点名称 |
| 章节范围 | 数字输入（起始~结束） | 否 | 如"第1章 ~ 第10章" |
| 内容概要 | 多行文本 | 否 | 这部分的故事内容描述 |
| 参与角色 | 多选下拉 | 否 | 从小说角色列表中选择 |

**删除的字段**：
- ❌ 类型选择 → 自动推断
- ❌ 关联章节ID → 与章节范围重叠
- ❌ 预期章节数 → 由章节范围计算得出（endChapterNumber - startChapterNumber + 1）

### 4. 数据模型调整

**OutlineType 枚举简化**：
```typescript
export enum OutlineType {
  VOLUME = 'VOLUME',        // 卷
  CHAPTER_GROUP = 'CHAPTER_GROUP',  // 章节组
}
// 删除 CHAPTER_OUTLINE
```

**新增字段**：
```typescript
export interface OutlineResponse {
  // ... 现有字段保留
  characterIds: number[]  // 参与角色ID列表（新增）
}
```

**创建/更新请求调整**：
```typescript
export interface OutlineCreateRequest {
  parentId?: number       // 有值则为章节组，无值则为卷
  title: string           // 必填
  startChapterNumber?: number
  endChapterNumber?: number
  content?: string        // 内容概要
  characterIds?: number[] // 参与角色ID列表
  // 删除：type, expectedChapters, chapterId
}

export interface OutlineUpdateRequest {
  title?: string
  startChapterNumber?: number
  endChapterNumber?: number
  content?: string
  characterIds?: number[]
  // 删除：type, expectedChapters, actualChapters, chapterId
}
```

### 5. 后端API调整

**创建大纲时自动推断类型**：
```python
def create_outline(novel_id: int, data: OutlineCreate):
    # 自动推断类型
    if data.parent_id is None:
        data.type = OutlineType.VOLUME
    else:
        data.type = OutlineType.CHAPTER_GROUP
    # 不接受用户传入的 type 字段
```

### 6. UI紧凑化设计

参考小说编辑界面（ChapterEditor.vue / NovelDetail.vue）的紧凑风格，调整大纲界面样式：

**布局紧凑化**：
- 主面板 padding: `20px` → `12px`（与编辑界面一致）
- 工具栏按钮 padding: `10px 20px` → `8px 16px`
- 字体大小: `14px` → `13px`（标签页、按钮等）
- 树形节点间距: `margin-bottom: 8px` → `4px`
- 空状态区域: `padding: 60px 20px` → `40px 20px`

**树形节点紧凑化**：
```
原设计：
.node-header { padding: 12px; gap: 8px; }
.node-actions button { padding: 4px 10px; }

紧凑设计：
.node-header { padding: 8px 10px; gap: 6px; }
.node-actions button { padding: 4px 8px; font-size: 12px; }
```

**工作区布局**（参考 NovelDetail.vue 的 chapter-workspace）：
- 左侧树形导航固定宽度: `320px`
- 右侧编辑面板自适应
- 分栏间无 gap，仅用边框分隔
- 面板背景使用 `rgba(18, 30, 50, 0.5)` 保持一致性

### 7. 组件改造

**OutlineTree.vue**：
- 显示章节范围 `[第X-Y章]`
- 使用不同图标区分卷/章节组（📁/📂）
- 移除类型标签显示
- 应用紧凑样式

**OutlineNode.vue**：
- 节点行紧凑化：padding 8px、间距 4px
- 操作按钮悬停显示，字体 12px
- 章节范围紧凑显示：`[第1-10章]`（而非 `预期10章`）

**index.vue（大纲主页面）**：
- 整体布局紧凑化（padding 12px）
- 工具栏按钮小巧（padding 8px 16px）
- 表单移除类型选择、关联章节ID、预期章节字段
- 新增参与角色多选组件（使用 Element Plus 的 el-select multiple）
- 创建时不传 type，由后端自动推断
- 弹窗按钮: `padding: 8px 20px`（与编辑界面一致）

## 用户场景

用户规划一部玄幻小说：
1. 点击"添加大纲" → 创建"第一卷：崛起"，设置范围第1-100章
2. 在卷下点击"添加子节点" → 创建"初入江湖"，设置范围第1-10章，选择角色"李逍遥"
3. 继续创建其他章节组，一眼看到整卷的结构分布

## Why

用户反馈类型选择和关联章节ID设计不直观，影响使用体验。简化为两层结构、自动推断类型，让用户专注于内容规划而非理解系统设计。

## How to apply

实施时需同步修改前端组件、类型定义、后端模型和API逻辑。详见实施计划。