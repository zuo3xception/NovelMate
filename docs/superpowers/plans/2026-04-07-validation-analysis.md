# 校验分析集成计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task.

**Goal:** 为章节编辑器添加校验和横向对比功能，实现即时分析和一致性检查

**Architecture:** 扩展章节编辑器，添加侧边栏校验面板；实现章节对比视图

**Tech Stack:** Vue 3, TypeScript, Element Plus

---

## 文件结构

```
novelmate-frontend/src/
├── views/Creation/
│   └── ChapterEditor.vue      # 修改：添加校验入口
├── views/Analysis/
│   └── NovelAnalysis.vue      # 修改：扩展分析页面
├── components/validation/
│   ├── ValidationPanel.vue    # 新增：校验面板
│   ├── ConsistencyCheck.vue   # 新增：一致性检查
│   └── ChapterComparison.vue  # 新增：章节对比
├── api/analysis.ts            # 修改：扩展分析API
└── types/analysis.ts          # 确认：类型完整性
```

---

## Task 1: 校验面板组件

**Files:**
- Create: `novelmate-frontend/src/components/validation/ValidationPanel.vue`

- [ ] **Step 1: 创建校验面板组件**

Create `components/validation/ValidationPanel.vue`:
```vue
<template>
  <div class="validation-panel">
    <div class="panel-header">
      <h4>内容校验</h4>
      <el-button type="primary" size="small" :loading="validating" @click="runValidation">
        {{ validating ? '校验中...' : '开始校验' }}
      </el-button>
    </div>

    <div v-if="!issues.length && !validating" class="panel-hint">
      <p>校验章节内容的一致性和合理性</p>
      <ul>
        <li>角色设定一致性</li>
        <li>时间线合理性</li>
        <li>世界观规则遵守</li>
        <li>前后文连贯性</li>
      </ul>
    </div>

    <div v-if="validating" class="validating-state">
      <el-icon class="is-loading"><Loading /></el-icon>
      <p>正在分析章节内容...</p>
    </div>

    <div v-if="issues.length" class="issues-list">
      <div class="issues-summary">
        <span class="error-count">{{ errorCount }} 个错误</span>
        <span class="warning-count">{{ warningCount }} 个警告</span>
      </div>

      <div v-for="issue in issues" :key="issue.id" class="issue-item" :class="issue.severity">
        <div class="issue-header">
          <el-tag :type="getSeverityType(issue.severity)" size="small">
            {{ getSeverityText(issue.severity) }}
          </el-tag>
          <span class="issue-type">{{ issue.type }}</span>
        </div>
        <p class="issue-message">{{ issue.message }}</p>
        <div v-if="issue.location" class="issue-location">
          位置: 第{{ issue.location.line }}行
        </div>
        <div v-if="issue.suggestion" class="issue-suggestion">
          建议: {{ issue.suggestion }}
        </div>
      </div>
    </div>

    <div v-if="issues.length === 0 && validated" class="success-state">
      <el-icon size="32" color="#67c23a"><CircleCheckFilled /></el-icon>
      <p>校验通过，未发现问题</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading, CircleCheckFilled } from '@element-plus/icons-vue'
import { analysisApi } from '@/api/analysis'

interface ValidationIssue {
  id: number
  severity: 'error' | 'warning' | 'info'
  type: string
  message: string
  location?: { line: number; column?: number }
  suggestion?: string
}

const props = defineProps<{
  novelId: number
  chapterId: number
  content: string
}>()

const validating = ref(false)
const validated = ref(false)
const issues = ref<ValidationIssue[]>([])

const errorCount = computed(() => issues.value.filter(i => i.severity === 'error').length)
const warningCount = computed(() => issues.value.filter(i => i.severity === 'warning').length)

const runValidation = async () => {
  validating.value = true
  try {
    const result = await analysisApi.validateChapter(props.novelId, props.chapterId)
    issues.value = result.issues || []
    validated.value = true
    if (issues.value.length === 0) {
      ElMessage.success('校验通过')
    } else {
      ElMessage.warning(`发现 ${issues.value.length} 个问题`)
    }
  } catch (error) {
    ElMessage.error('校验失败')
  } finally {
    validating.value = false
  }
}

const getSeverityText = (severity: string) => {
  const map: Record<string, string> = { error: '错误', warning: '警告', info: '提示' }
  return map[severity] || severity
}

const getSeverityType = (severity: string) => {
  const map: Record<string, string> = { error: 'danger', warning: 'warning', info: 'info' }
  return map[severity] || ''
}
</script>

<style scoped>
.validation-panel {
  padding: 16px;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.panel-header h4 {
  color: #8fd0ff;
  margin: 0;
}

.panel-hint {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
}

.panel-hint ul {
  padding-left: 16px;
  margin-top: 8px;
}

.validating-state, .success-state {
  text-align: center;
  padding: 40px 0;
  color: rgba(100, 180, 255, 0.6);
}

.issues-summary {
  margin-bottom: 12px;
  font-size: 13px;
}

.error-count {
  color: #f56c6c;
  margin-right: 12px;
}

.warning-count {
  color: #e6a23c;
}

.issues-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.issue-item {
  background: rgba(100, 180, 255, 0.08);
  border-radius: 8px;
  padding: 12px;
  border-left: 3px solid;
}

.issue-item.error {
  border-left-color: #f56c6c;
}

.issue-item.warning {
  border-left-color: #e6a23c;
}

.issue-item.info {
  border-left-color: #409eff;
}

.issue-header {
  display: flex;
  gap: 8px;
  align-items: center;
  margin-bottom: 6px;
}

.issue-type {
  color: rgba(100, 180, 255, 0.8);
  font-size: 13px;
}

.issue-message {
  color: #8fd0ff;
  margin: 0 0 6px 0;
  font-size: 14px;
}

.issue-location, .issue-suggestion {
  font-size: 12px;
  color: rgba(100, 180, 255, 0.6);
  margin-top: 4px;
}

.issue-suggestion {
  color: rgba(103, 194, 58, 0.8);
}
</style>
```

- [ ] **Step 2: 提交校验面板组件**

```bash
git add novelmate-frontend/src/components/validation/ValidationPanel.vue
git commit -m "feat(frontend): add chapter validation panel component"
```

---

## Task 2: 一致性检查组件

**Files:**
- Create: `novelmate-frontend/src/components/validation/ConsistencyCheck.vue`

- [ ] **Step 1: 创建一致性检查组件**

Create `components/validation/ConsistencyCheck.vue`:
```vue
<template>
  <div class="consistency-check">
    <div class="check-header">
      <h4>一致性检查</h4>
      <el-button size="small" :loading="checking" @click="runCheck">检查</el-button>
    </div>

    <div v-if="checking" class="checking-state">
      <el-icon class="is-loading"><Loading /></el-icon>
      <p>正在检查一致性...</p>
    </div>

    <div v-else-if="result" class="check-result">
      <div class="result-summary">
        <div class="summary-item">
          <span class="count" :class="{ good: result.characterConsistency >= 90 }">
            {{ result.characterConsistency }}%
          </span>
          <span class="label">角色一致性</span>
        </div>
        <div class="summary-item">
          <span class="count" :class="{ good: result.timelineConsistency >= 90 }">
            {{ result.timelineConsistency }}%
          </span>
          <span class="label">时间线一致性</span>
        </div>
        <div class="summary-item">
          <span class="count" :class="{ good: result.worldConsistency >= 90 }">
            {{ result.worldConsistency }}%
          </span>
          <span class="label">世界观一致性</span>
        </div>
      </div>

      <div v-if="result.inconsistencies?.length" class="inconsistencies">
        <h5>发现的不一致</h5>
        <div v-for="(inc, idx) in result.inconsistencies" :key="idx" class="inc-item">
          <div class="inc-type">{{ inc.type }}</div>
          <p class="inc-desc">{{ inc.description }}</p>
          <div class="inc-chapters">
            章节: {{ inc.chapter1 }} vs {{ inc.chapter2 }}
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { analysisApi } from '@/api/analysis'

interface ConsistencyResult {
  characterConsistency: number
  timelineConsistency: number
  worldConsistency: number
  inconsistencies: { type: string; description: string; chapter1: string; chapter2: string }[]
}

const props = defineProps<{ novelId: number }>()

const checking = ref(false)
const result = ref<ConsistencyResult | null>(null)

const runCheck = async () => {
  checking.value = true
  try {
    result.value = await analysisApi.checkConsistency(props.novelId)
    ElMessage.success('检查完成')
  } catch (error) {
    ElMessage.error('检查失败')
  } finally {
    checking.value = false
  }
}
</script>

<style scoped>
.consistency-check {
  padding: 16px;
}

.check-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.check-header h4 {
  color: #8fd0ff;
  margin: 0;
}

.checking-state {
  text-align: center;
  padding: 40px;
  color: rgba(100, 180, 255, 0.6);
}

.result-summary {
  display: flex;
  justify-content: space-around;
  margin-bottom: 20px;
}

.summary-item {
  text-align: center;
}

.summary-item .count {
  display: block;
  font-size: 24px;
  font-weight: bold;
  color: #e6a23c;
}

.summary-item .count.good {
  color: #67c23a;
}

.summary-item .label {
  font-size: 12px;
  color: rgba(100, 180, 255, 0.6);
}

.inconsistencies h5 {
  color: #8fd0ff;
  margin: 0 0 12px 0;
}

.inc-item {
  background: rgba(245, 108, 108, 0.1);
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 8px;
}

.inc-type {
  color: #f56c6c;
  font-size: 12px;
  margin-bottom: 4px;
}

.inc-desc {
  color: #8fd0ff;
  margin: 0 0 6px 0;
}

.inc-chapters {
  font-size: 11px;
  color: rgba(100, 180, 255, 0.5);
}
</style>
```

- [ ] **Step 2: 提交一致性检查组件**

```bash
git add novelmate-frontend/src/components/validation/ConsistencyCheck.vue
git commit -m "feat(frontend): add consistency check component for novels"
```

---

## Task 3: 章节对比组件

**Files:**
- Create: `novelmate-frontend/src/components/validation/ChapterComparison.vue`

- [ ] **Step 1: 创建章节对比组件**

Create `components/validation/ChapterComparison.vue`:
```vue
<template>
  <div class="chapter-comparison">
    <div class="comparison-header">
      <h4>章节对比</h4>
    </div>

    <div class="selection-row">
      <el-select v-model="chapter1Id" placeholder="选择章节1" style="width: 45%">
        <el-option v-for="ch in chapters" :key="ch.id" :label="ch.title" :value="ch.id" />
      </el-select>
      <span class="vs">VS</span>
      <el-select v-model="chapter2Id" placeholder="选择章节2" style="width: 45%">
        <el-option v-for="ch in chapters" :key="ch.id" :label="ch.title" :value="ch.id" />
      </el-select>
    </div>

    <el-button type="primary" :disabled="!chapter1Id || !chapter2Id" :loading="comparing" @click="runComparison" style="width: 100%; margin-top: 12px">
      {{ comparing ? '对比中...' : '开始对比' }}
    </el-button>

    <div v-if="result" class="comparison-result">
      <div class="similarity-score">
        相似度: <span :class="{ high: result.similarity > 80, low: result.similarity < 30 }">{{ result.similarity }}%</span>
      </div>

      <div class="result-sections">
        <div class="section">
          <h5>相同内容</h5>
          <div class="content-box same">
            <div v-for="(item, idx) in result.sameParts" :key="idx" class="content-item">
              {{ item }}
            </div>
          </div>
        </div>

        <div class="section">
          <h5>差异内容</h5>
          <div class="diff-view">
            <div v-for="(diff, idx) in result.differences" :key="idx" class="diff-item">
              <div class="diff-ch1">
                <span class="label">章节1:</span>
                <span :class="diff.type">{{ diff.text1 }}</span>
              </div>
              <div class="diff-ch2">
                <span class="label">章节2:</span>
                <span :class="diff.type">{{ diff.text2 }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { analysisApi } from '@/api/analysis'

interface ComparisonResult {
  similarity: number
  sameParts: string[]
  differences: { type: string; text1: string; text2: string }[]
}

const props = defineProps<{
  novelId: number
  chapters: { id: number; title: string }[]
}>()

const chapter1Id = ref<number | null>(null)
const chapter2Id = ref<number | null>(null)
const comparing = ref(false)
const result = ref<ComparisonResult | null>(null)

const runComparison = async () => {
  if (!chapter1Id.value || !chapter2Id.value) return

  comparing.value = true
  try {
    result.value = await analysisApi.compareChapters(props.novelId, chapter1Id.value, chapter2Id.value)
  } catch (error) {
    ElMessage.error('对比失败')
  } finally {
    comparing.value = false
  }
}
</script>

<style scoped>
.chapter-comparison {
  padding: 16px;
}

.comparison-header h4 {
  color: #8fd0ff;
  margin: 0 0 16px 0;
}

.selection-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.vs {
  color: rgba(100, 180, 255, 0.6);
  font-weight: bold;
}

.comparison-result {
  margin-top: 20px;
}

.similarity-score {
  text-align: center;
  padding: 16px;
  background: rgba(100, 180, 255, 0.1);
  border-radius: 8px;
  margin-bottom: 16px;
  color: #8fd0ff;
  font-size: 18px;
}

.similarity-score span {
  font-weight: bold;
}

.similarity-score span.high {
  color: #f56c6c;
}

.similarity-score span.low {
  color: #67c23a;
}

.result-sections {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.section h5 {
  color: #8fd0ff;
  margin: 0 0 8px 0;
}

.content-box {
  background: rgba(100, 180, 255, 0.05);
  border-radius: 8px;
  padding: 12px;
  max-height: 200px;
  overflow-y: auto;
}

.content-item {
  color: rgba(100, 180, 255, 0.8);
  font-size: 13px;
  padding: 6px 0;
  border-bottom: 1px solid rgba(100, 180, 255, 0.1);
}

.diff-item {
  background: rgba(100, 180, 255, 0.05);
  padding: 8px;
  margin-bottom: 8px;
  border-radius: 4px;
}

.diff-ch1, .diff-ch2 {
  font-size: 13px;
  color: rgba(100, 180, 255, 0.8);
}

.diff-ch1 .label, .diff-ch2 .label {
  color: rgba(100, 180, 255, 0.5);
  margin-right: 8px;
}
</style>
```

- [ ] **Step 2: 提交章节对比组件**

```bash
git add novelmate-frontend/src/components/validation/ChapterComparison.vue
git commit -m "feat(frontend): add chapter comparison component"
```

---

## Task 4: 扩展分析API

**Files:**
- Modify: `novelmate-frontend/src/api/analysis.ts`

- [ ] **Step 1: 添加校验和对比API**

在 `api/analysis.ts` 添加:
```typescript
// ==================== 章节校验 ====================

/** 校验章节内容 */
validateChapter: (novelId: number, chapterId: number) =>
  request.post(`/analysis/novels/${novelId}/chapters/${chapterId}/validate`),

/** 一致性检查 */
checkConsistency: (novelId: number) =>
  request.get(`/analysis/novels/${novelId}/consistency`),

/** 章节对比 */
compareChapters: (novelId: number, chapter1Id: number, chapter2Id: number) =>
  request.post(`/analysis/novels/${novelId}/chapters/compare`, null, {
    params: { chapter1Id, chapter2Id }
  }),

/** 横向对比 */
horizontalComparison: (novelId: number, targetChapterIds: number[]) =>
  request.post(`/analysis/novels/${novelId}/chapters/horizontal-compare`, { targetChapterIds }),
```

- [ ] **Step 2: 提交API扩展**

```bash
git add novelmate-frontend/src/api/analysis.ts
git commit -m "feat(frontend): add validation and comparison APIs"
```

---

## Task 5: 集成到章节编辑器

**Files:**
- Modify: `novelmate-frontend/src/views/Creation/ChapterEditor.vue`

- [ ] **Step 1: 添加校验入口**

在章节编辑器的AI侧边栏添加校验Tab:
```vue
<div class="ai-tabs">
  <!-- 现有tabs... -->
  <button :class="{ active: aiMode === 'validate' }" @click="aiMode = 'validate'">校验</button>
</div>

<!-- 校验面板 -->
<div v-if="aiMode === 'validate'" class="ai-panel">
  <ValidationPanel
    :novel-id="novelId"
    :chapter-id="Number(chapterId)"
    :content="chapterContent"
  />
</div>
```

- [ ] **Step 2: 提交编辑器扩展**

```bash
git add novelmate-frontend/src/views/Creation/ChapterEditor.vue
git commit -m "feat(frontend): integrate validation panel into chapter editor"
```

---

## Task 6: 集成到分析页面

**Files:**
- Modify: `novelmate-frontend/src/views/Analysis/NovelAnalysis.vue`

- [ ] **Step 1: 添加校验和对比入口**

在分析页面添加新Tab:
```vue
<el-tabs v-model="activeTab">
  <!-- 现有tabs -->
  <el-tab-pane label="一致性检查" name="consistency">
    <ConsistencyCheck :novel-id="novelId" />
  </el-tab-pane>
  <el-tab-pane label="章节对比" name="comparison">
    <ChapterComparison :novel-id="novelId" :chapters="chapters" />
  </el-tab-pane>
</el-tabs>
```

- [ ] **Step 2: 提交分析页面扩展**

```bash
git add novelmate-frontend/src/views/Analysis/NovelAnalysis.vue
git commit -m "feat(frontend): integrate consistency check and chapter comparison into analysis page"
```

---

## Self-Review Checklist

**1. Spec Coverage:**
- [x] FR-065~068 章节校验 - Task 1, Task 5
- [x] FR-069~072 横向对比 - Task 3, Task 6
- [x] FR-073 即时分析 - Task 1 (集成到编辑器)

**2. Placeholder Scan:**
- [x] 无TBD/TODO
- [x] 所有代码完整

**3. Type Consistency:**
- [x] API返回类型与组件使用一致
- [x] Props类型定义正确

---

*Plan Version: 1.0*
*Created: 2026-04-07*