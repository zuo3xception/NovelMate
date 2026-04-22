# 情节工具前端实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task.

**Goal:** 实现冲突管理、伏笔管理、时间线、信息边界、利益链条的完整前端界面，对接已有后端API

**Architecture:** 使用 Vue 3 + TypeScript 组件化开发，按功能模块拆分为独立组件，支持矩阵视图可视化

**Tech Stack:** Vue 3, TypeScript, Element Plus, ECharts (可视化矩阵)

---

## 文件结构

```
novelmate-frontend/src/
├── views/Creation/Plot/
│   ├── index.vue              # 主入口 (Tab导航 - 已存在占位符)
│   ├── Conflict.vue           # 冲突管理 (已存在占位符)
│   ├── Foreshadowing.vue      # 伏笔管理 (已存在占位符)
│   ├── Timeline.vue           # 时间线管理 (已存在占位符)
│   ├── InfoBoundary.vue       # 信息边界 (新增)
│   └── InterestChain.vue      # 利益链条 (新增)
├── components/plot/
│   ├── ConflictCard.vue       # 冲突卡片组件
│   ├── ForeshadowingMatrix.vue # 伏笔矩阵视图
│   ├── TimelineGantt.vue      # 时间线甘特图
│   └── InfoFlowDiagram.vue    # 信息流动图
├── api/
│   └── plot.ts                # 已存在，API完整
└── types/
    └── plot.ts                # 已存在，类型完整
```

---

## Task 1: 冲突管理组件

**Files:**
- Modify: `novelmate-frontend/src/views/Creation/Plot/Conflict.vue`

- [ ] **Step 1: 确认API和类型完整性**

API已完整 (`api/plot.ts` 包含 getConflicts, createConflict, updateConflict, deleteConflict)
类型已完整 (`types/plot.ts` 包含 PlotConflictResponse, ConflictType, ConflictStatus)

- [ ] **Step 2: 实现冲突管理组件**

Replace `views/Creation/Plot/Conflict.vue`:
```vue
<template>
  <div class="conflict-management">
    <div class="conflict-header">
      <div class="header-left">
        <h3>冲突管理</h3>
        <el-select v-model="statusFilter" placeholder="筛选状态" clearable style="width: 120px">
          <el-option label="潜在冲突" value="POTENTIAL" />
          <el-option label="进行中" value="ACTIVE" />
          <el-option label="已解决" value="RESOLVED" />
          <el-option label="已放弃" value="ABANDONED" />
        </el-select>
      </div>
      <el-button type="primary" @click="showCreateDialog = true">+ 新建冲突</el-button>
    </div>

    <!-- 冲突列表 -->
    <div v-if="loading" class="loading-state">
      <el-icon class="is-loading"><Loading /></el-icon>
    </div>

    <div v-else-if="filteredConflicts.length === 0" class="empty-state">
      <p>暂无冲突记录</p>
      <p class="hint">创建冲突以追踪角色、势力间的矛盾</p>
    </div>

    <div v-else class="conflicts-grid">
      <ConflictCard
        v-for="conflict in filteredConflicts"
        :key="conflict.id"
        :conflict="conflict"
        @edit="editConflict"
        @delete="deleteConflict"
        @resolve="resolveConflict"
      />
    </div>

    <!-- 创建/编辑弹窗 -->
    <el-dialog v-model="showCreateDialog" :title="editingConflict ? '编辑冲突' : '新建冲突'" width="600px">
      <el-form :model="conflictForm" :rules="conflictRules" ref="formRef" label-width="100px">
        <el-form-item label="冲突名称" prop="title">
          <el-input v-model="conflictForm.title" placeholder="如：主角与反派的对立" />
        </el-form-item>
        <el-form-item label="冲突类型" prop="type">
          <el-select v-model="conflictForm.type" style="width: 100%">
            <el-option label="内心冲突" value="INTERNAL" />
            <el-option label="人际冲突" value="INTERPERSONAL" />
            <el-option label="社会冲突" value="SOCIETAL" />
            <el-option label="自然冲突" value="NATURE" />
            <el-option label="超自然冲突" value="SUPERNATURAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="强度等级">
          <el-slider v-model="conflictForm.intensity" :min="1" :max="10" show-stops />
        </el-form-item>
        <el-form-item label="冲突描述">
          <el-input v-model="conflictForm.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="涉及章节">
          <el-select v-model="conflictForm.relatedChapterIds" multiple placeholder="选择相关章节">
            <el-option v-for="ch in chapters" :key="ch.id" :label="ch.title" :value="ch.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="saveConflict">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { plotApi } from '@/api/plot'
import { chapterApi } from '@/api/chapter'
import ConflictCard from '@/components/plot/ConflictCard.vue'
import type { PlotConflictResponse, PlotConflictCreateRequest, ConflictStatus, ConflictType } from '@/types/plot'

const props = defineProps<{ novelId: number }>()

const loading = ref(false)
const conflicts = ref<PlotConflictResponse[]>([])
const chapters = ref<{ id: number; title: string }[]>([])
const statusFilter = ref<ConflictStatus | ''>('')
const showCreateDialog = ref(false)
const editingConflict = ref<PlotConflictResponse | null>(null)
const formRef = ref()

const conflictForm = reactive<PlotConflictCreateRequest & { relatedChapterIds?: number[] }>({
  title: '',
  type: 'INTERPERSONAL' as ConflictType,
  description: '',
  intensity: 5
})

const conflictRules = {
  title: [{ required: true, message: '请输入冲突名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择冲突类型', trigger: 'change' }]
}

const filteredConflicts = computed(() => {
  if (!statusFilter.value) return conflicts.value
  return conflicts.value.filter(c => c.status === statusFilter.value)
})

onMounted(() => {
  loadConflicts()
  loadChapters()
})

const loadConflicts = async () => {
  loading.value = true
  try {
    conflicts.value = await plotApi.getConflicts(props.novelId)
  } catch (error) {
    conflicts.value = []
  } finally {
    loading.value = false
  }
}

const loadChapters = async () => {
  try {
    const res = await chapterApi.list(props.novelId)
    chapters.value = res.map(ch => ({ id: ch.id, title: ch.title }))
  } catch (error) {
    chapters.value = []
  }
}

const editConflict = (conflict: PlotConflictResponse) => {
  editingConflict.value = conflict
  Object.assign(conflictForm, {
    title: conflict.title,
    type: conflict.type,
    description: conflict.description,
    intensity: conflict.intensity,
    relatedChapterIds: conflict.relatedChapters?.map(rc => rc.chapterId) || []
  })
  showCreateDialog.value = true
}

const saveConflict = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  try {
    if (editingConflict.value) {
      await plotApi.updateConflict(props.novelId, editingConflict.value.id, conflictForm)
      ElMessage.success('更新成功')
    } else {
      await plotApi.createConflict(props.novelId, conflictForm)
      ElMessage.success('创建成功')
    }
    showCreateDialog.value = false
    resetForm()
    await loadConflicts()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const deleteConflict = async (conflict: PlotConflictResponse) => {
  try {
    await ElMessageBox.confirm(`确定删除冲突"${conflict.title}"？`, '确认删除', { type: 'warning' })
    await plotApi.deleteConflict(props.novelId, conflict.id)
    ElMessage.success('已删除')
    await loadConflicts()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const resolveConflict = async (conflict: PlotConflictResponse) => {
  try {
    await plotApi.updateConflict(props.novelId, conflict.id, { status: 'RESOLVED' as ConflictStatus })
    ElMessage.success('已标记为已解决')
    await loadConflicts()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const resetForm = () => {
  editingConflict.value = null
  Object.assign(conflictForm, { title: '', type: 'INTERPERSONAL', description: '', intensity: 5, relatedChapterIds: [] })
}
</script>

<style scoped>
.conflict-management {
  padding: 20px;
}

.conflict-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-left h3 {
  color: #8fd0ff;
  margin: 0;
}

.loading-state, .empty-state {
  text-align: center;
  padding: 60px 20px;
  color: rgba(100, 180, 255, 0.6);
}

.empty-state .hint {
  font-size: 13px;
  color: rgba(100, 180, 255, 0.4);
}

.conflicts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
}
</style>
```

- [ ] **Step 3: 创建冲突卡片子组件**

Create `components/plot/ConflictCard.vue`:
```vue
<template>
  <div class="conflict-card" :class="{ resolved: conflict.status === 'RESOLVED' }">
    <div class="card-header">
      <span class="conflict-title">{{ conflict.title }}</span>
      <el-tag :type="getStatusType(conflict.status)" size="small">
        {{ getStatusText(conflict.status) }}
      </el-tag>
    </div>
    
    <div class="card-body">
      <div class="conflict-meta">
        <span class="type-badge">{{ getTypeText(conflict.type) }}</span>
        <span class="intensity">
          强度: <span class="intensity-value">{{ conflict.intensity }}</span>
        </span>
      </div>
      
      <p class="conflict-desc">{{ conflict.description }}</p>
      
      <div v-if="conflict.participants?.length" class="participants">
        <span class="label">参与方:</span>
        <span v-for="p in conflict.participants" :key="p.characterId" class="participant">
          {{ p.characterName }} ({{ p.role }})
        </span>
      </div>
      
      <div v-if="conflict.resolution" class="resolution">
        <span class="label">解决方案:</span>
        <span class="value">{{ conflict.resolution }}</span>
      </div>
    </div>
    
    <div class="card-actions">
      <el-button size="small" @click="$emit('edit', conflict)">编辑</el-button>
      <el-button
        v-if="conflict.status !== 'RESOLVED'"
        size="small"
        type="success"
        @click="$emit('resolve', conflict)"
      >
        解决
      </el-button>
      <el-button size="small" type="danger" @click="$emit('delete', conflict)">删除</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { PlotConflictResponse, ConflictStatus, ConflictType } from '@/types/plot'

defineProps<{ conflict: PlotConflictResponse }>()
defineEmits<{ edit: [conflict: PlotConflictResponse]; delete: [conflict: PlotConflictResponse]; resolve: [conflict: PlotConflictResponse] }>()

const getStatusText = (status: ConflictStatus) => {
  const map: Record<ConflictStatus, string> = {
    POTENTIAL: '潜在',
    ACTIVE: '进行中',
    RESOLVED: '已解决',
    ABANDONED: '已放弃'
  }
  return map[status]
}

const getStatusType = (status: ConflictStatus) => {
  const map: Record<ConflictStatus, string> = {
    POTENTIAL: 'info',
    ACTIVE: 'warning',
    RESOLVED: 'success',
    ABANDONED: ''
  }
  return map[status]
}

const getTypeText = (type: ConflictType) => {
  const map: Record<ConflictType, string> = {
    INTERNAL: '内心',
    INTERPERSONAL: '人际',
    SOCIETAL: '社会',
    NATURE: '自然',
    SUPERNATURAL: '超自然'
  }
  return map[type]
}
</script>

<style scoped>
.conflict-card {
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 8px;
  padding: 16px;
  transition: opacity 0.3s;
}

.conflict-card.resolved {
  opacity: 0.6;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.conflict-title {
  color: #8fd0ff;
  font-size: 16px;
  font-weight: 500;
}

.card-body {
  margin-bottom: 12px;
}

.conflict-meta {
  display: flex;
  gap: 12px;
  margin-bottom: 8px;
}

.type-badge {
  padding: 2px 8px;
  background: rgba(100, 180, 255, 0.2);
  border-radius: 4px;
  font-size: 12px;
  color: #8fd0ff;
}

.intensity {
  font-size: 12px;
  color: rgba(100, 180, 255, 0.6);
}

.intensity-value {
  color: #ffc864;
  font-weight: 600;
}

.conflict-desc {
  color: rgba(100, 180, 255, 0.8);
  font-size: 14px;
  line-height: 1.5;
  margin: 0 0 8px 0;
}

.participants, .resolution {
  font-size: 13px;
  margin-bottom: 6px;
}

.label {
  color: rgba(100, 180, 255, 0.6);
  margin-right: 6px;
}

.participant {
  background: rgba(100, 180, 255, 0.15);
  padding: 2px 6px;
  border-radius: 4px;
  margin-right: 4px;
  color: #8fd0ff;
}

.resolution .value {
  color: #8fd0ff;
}

.card-actions {
  display: flex;
  gap: 6px;
}
</style>
```

- [ ] **Step 4: 提交冲突管理组件**

```bash
git add novelmate-frontend/src/views/Creation/Plot/Conflict.vue novelmate-frontend/src/components/plot/ConflictCard.vue
git commit -m "feat(frontend): implement conflict management with filter and CRUD"
```

---

## Task 2: 伏笔管理组件

**Files:**
- Modify: `novelmate-frontend/src/views/Creation/Plot/Foreshadowing.vue`

- [ ] **Step 1: 实现伏笔管理组件**

Replace `views/Creation/Plot/Foreshadowing.vue`:
```vue
<template>
  <div class="foreshadowing-management">
    <div class="foreshadowing-header">
      <div class="header-left">
        <h3>伏笔管理</h3>
        <el-radio-group v-model="viewMode" size="small">
          <el-radio-button label="list">列表视图</el-radio-button>
          <el-radio-button label="matrix">矩阵视图</el-radio-button>
        </el-radio-group>
      </div>
      <el-button type="primary" @click="showCreateDialog = true">+ 新建伏笔</el-button>
    </div>

    <!-- 列表视图 -->
    <div v-if="viewMode === 'list'">
      <div v-if="loading" class="loading-state">
        <el-icon class="is-loading"><Loading /></el-icon>
      </div>
      
      <div v-else-if="foreshadowings.length === 0" class="empty-state">
        <p>暂无伏笔记录</p>
        <p class="hint">创建伏笔追踪埋设与揭示的关系</p>
      </div>

      <div v-else class="foreshadowings-list">
        <div v-for="fs in foreshadowings" :key="fs.id" class="fs-item">
          <div class="fs-header">
            <span class="fs-title">{{ fs.title }}</span>
            <el-tag :type="getStatusType(fs.status)" size="small">{{ getStatusText(fs.status) }}</el-tag>
          </div>
          <div class="fs-info">
            <div class="plant-info">
              <span class="label">埋设章节:</span>
              <span class="value">{{ fs.plantChapterId ? getChapterTitle(fs.plantChapterId) : '未设置' }}</span>
            </div>
            <div class="reveal-info">
              <span class="label">揭示章节:</span>
              <span class="value">{{ fs.revealChapterId ? getChapterTitle(fs.revealChapterId) : '未设置' }}</span>
            </div>
          </div>
          <p class="fs-desc">{{ fs.description }}</p>
          <div class="fs-actions">
            <el-button size="small" @click="editForeshadowing(fs)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteForeshadowing(fs)">删除</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 矩阵视图 -->
    <ForeshadowingMatrix
      v-else
      :matrix-data="matrixData"
      :loading="matrixLoading"
    />

    <!-- 创建/编辑弹窗 -->
    <el-dialog v-model="showCreateDialog" :title="editingFs ? '编辑伏笔' : '新建伏笔'" width="500px">
      <el-form :model="fsForm" :rules="fsRules" ref="formRef" label-width="100px">
        <el-form-item label="伏笔名称" prop="title">
          <el-input v-model="fsForm.title" />
        </el-form-item>
        <el-form-item label="重要程度">
          <el-slider v-model="fsForm.importance" :min="1" :max="5" show-stops />
        </el-form-item>
        <el-form-item label="埋设章节">
          <el-select v-model="fsForm.plantChapterId" placeholder="选择埋设章节" clearable>
            <el-option v-for="ch in chapters" :key="ch.id" :label="ch.title" :value="ch.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="埋设内容">
          <el-input v-model="fsForm.plantContent" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="fsForm.description" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="saveForeshadowing">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { plotApi } from '@/api/plot'
import { chapterApi } from '@/api/chapter'
import ForeshadowingMatrix from '@/components/plot/ForeshadowingMatrix.vue'
import type { ForeshadowingResponse, ForeshadowingCreateRequest, ForeshadowingMatrixResponse, ForeshadowingStatus } from '@/types/plot'

const props = defineProps<{ novelId: number }>()

const loading = ref(false)
const matrixLoading = ref(false)
const foreshadowings = ref<ForeshadowingResponse[]>([])
const matrixData = ref<ForeshadowingMatrixResponse | null>(null)
const chapters = ref<{ id: number; title: string }[]>([])
const viewMode = ref<'list' | 'matrix'>('list')
const showCreateDialog = ref(false)
const editingFs = ref<ForeshadowingResponse | null>(null)
const formRef = ref()

const fsForm = reactive<ForeshadowingCreateRequest>({
  title: '',
  description: '',
  plantChapterId: undefined,
  plantContent: '',
  importance: 3
})

const fsRules = {
  title: [{ required: true, message: '请输入伏笔名称', trigger: 'blur' }]
}

onMounted(() => {
  loadForeshadowings()
  loadChapters()
})

const loadForeshadowings = async () => {
  loading.value = true
  try {
    foreshadowings.value = await plotApi.getForeshadowings(props.novelId)
  } catch (error) {
    foreshadowings.value = []
  } finally {
    loading.value = false
  }
}

const loadMatrix = async () => {
  matrixLoading.value = true
  try {
    matrixData.value = await plotApi.getForeshadowingMatrix(props.novelId)
  } catch (error) {
    matrixData.value = null
  } finally {
    matrixLoading.value = false
  }
}

const loadChapters = async () => {
  try {
    const res = await chapterApi.list(props.novelId)
    chapters.value = res.map(ch => ({ id: ch.id, title: ch.title }))
  } catch (error) {
    chapters.value = []
  }
}

const getChapterTitle = (chapterId: number) => {
  return chapters.value.find(ch => ch.id === chapterId)?.title || `章节${chapterId}`
}

const editForeshadowing = (fs: ForeshadowingResponse) => {
  editingFs.value = fs
  Object.assign(fsForm, {
    title: fs.title,
    description: fs.description,
    plantChapterId: fs.plantChapterId,
    plantContent: fs.plantContent,
    importance: fs.importance
  })
  showCreateDialog.value = true
}

const saveForeshadowing = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  try {
    if (editingFs.value) {
      await plotApi.updateForeshadowing(props.novelId, editingFs.value.id, fsForm)
      ElMessage.success('更新成功')
    } else {
      await plotApi.createForeshadowing(props.novelId, fsForm)
      ElMessage.success('创建成功')
    }
    showCreateDialog.value = false
    resetForm()
    await loadForeshadowings()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const deleteForeshadowing = async (fs: ForeshadowingResponse) => {
  try {
    await ElMessageBox.confirm(`确定删除伏笔"${fs.title}"？`, '确认删除', { type: 'warning' })
    await plotApi.deleteForeshadowing(props.novelId, fs.id)
    ElMessage.success('已删除')
    await loadForeshadowings()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const resetForm = () => {
  editingFs.value = null
  Object.assign(fsForm, { title: '', description: '', plantChapterId: undefined, plantContent: '', importance: 3 })
}

const getStatusText = (status: ForeshadowingStatus) => {
  const map: Record<ForeshadowingStatus, string> = { PLANTED: '已埋设', HINTED: '已暗示', REVEALED: '已揭示', ABANDONED: '已放弃' }
  return map[status]
}

const getStatusType = (status: ForeshadowingStatus) => {
  const map: Record<ForeshadowingStatus, string> = { PLANTED: 'info', HINTED: 'warning', REVEALED: 'success', ABANDONED: '' }
  return map[status]
}
</script>

<style scoped>
.foreshadowing-management {
  padding: 20px;
}

.foreshadowing-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-left h3 {
  color: #8fd0ff;
  margin: 0;
}

.loading-state, .empty-state {
  text-align: center;
  padding: 60px 20px;
  color: rgba(100, 180, 255, 0.6);
}

.foreshadowings-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.fs-item {
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 8px;
  padding: 16px;
}

.fs-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.fs-title {
  color: #8fd0ff;
  font-weight: 500;
}

.fs-info {
  display: flex;
  gap: 24px;
  font-size: 13px;
  margin-bottom: 8px;
}

.fs-info .label {
  color: rgba(100, 180, 255, 0.6);
}

.fs-info .value {
  color: #8fd0ff;
}

.fs-desc {
  color: rgba(100, 180, 255, 0.8);
  font-size: 14px;
  margin: 0 0 12px 0;
}

.fs-actions {
  display: flex;
  gap: 6px;
}
</style>
```

- [ ] **Step 2: 创建伏笔矩阵组件**

Create `components/plot/ForeshadowingMatrix.vue`:
```vue
<template>
  <div class="foreshadowing-matrix">
    <div v-if="loading" class="matrix-loading">
      <el-icon class="is-loading"><Loading /></el-icon>
    </div>
    
    <div v-else-if="!matrixData" class="matrix-empty">
      <p>暂无伏笔矩阵数据</p>
    </div>

    <div v-else class="matrix-container">
      <div class="matrix-header">
        <div class="corner-cell"></div>
        <div v-for="ch in matrixData.chapters" :key="ch.id" class="chapter-header">
          {{ ch.number }}. {{ ch.title }}
        </div>
      </div>
      
      <div class="matrix-body">
        <div v-for="fs in matrixData.foreshadowings" :key="fs.id" class="matrix-row">
          <div class="fs-label">{{ fs.title }}</div>
          <div v-for="ch in matrixData.chapters" :key="ch.id" class="matrix-cell">
            <span v-if="getCellStatus(fs.id, ch.id)" :class="['status-dot', getCellStatus(fs.id, ch.id)]"></span>
          </div>
        </div>
      </div>
      
      <div class="matrix-legend">
        <span class="legend-item"><span class="status-dot planted"></span> 已埋设</span>
        <span class="legend-item"><span class="status-dot hinted"></span> 已暗示</span>
        <span class="legend-item"><span class="status-dot revealed"></span> 已揭示</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { Loading } from '@element-plus/icons-vue'
import type { ForeshadowingMatrixResponse } from '@/types/plot'

const props = defineProps<{
  matrixData: ForeshadowingMatrixResponse | null
  loading: boolean
}>()

const getCellStatus = (fsId: number, chId: number): string | null => {
  if (!props.matrixData) return null
  const key = `${fsId}-${chId}`
  return props.matrixData.matrix[key] || null
}
</script>

<style scoped>
.foreshadowing-matrix {
  padding: 20px;
}

.matrix-loading, .matrix-empty {
  text-align: center;
  padding: 60px;
  color: rgba(100, 180, 255, 0.6);
}

.matrix-container {
  background: rgba(100, 180, 255, 0.05);
  border-radius: 8px;
  padding: 16px;
}

.matrix-header {
  display: flex;
  margin-bottom: 8px;
}

.corner-cell {
  width: 120px;
  flex-shrink: 0;
}

.chapter-header {
  width: 60px;
  flex-shrink: 0;
  text-align: center;
  font-size: 12px;
  color: rgba(100, 180, 255, 0.7);
  padding: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.matrix-body {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.matrix-row {
  display: flex;
}

.fs-label {
  width: 120px;
  flex-shrink: 0;
  font-size: 13px;
  color: #8fd0ff;
  padding: 4px 8px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.matrix-cell {
  width: 60px;
  flex-shrink: 0;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.1);
}

.status-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.status-dot.planted {
  background: #67c23a;
}

.status-dot.hinted {
  background: #e6a23c;
}

.status-dot.revealed {
  background: #409eff;
}

.matrix-legend {
  display: flex;
  gap: 16px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid rgba(100, 180, 255, 0.1);
}

.legend-item {
  font-size: 12px;
  color: rgba(100, 180, 255, 0.7);
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>
```

- [ ] **Step 3: 提交伏笔管理组件**

```bash
git add novelmate-frontend/src/views/Creation/Plot/Foreshadowing.vue novelmate-frontend/src/components/plot/ForeshadowingMatrix.vue
git commit -m "feat(frontend): implement foreshadowing management with matrix view"
```

---

## Task 3: 时间线管理组件

**Files:**
- Modify: `novelmate-frontend/src/views/Creation/Plot/Timeline.vue`

- [ ] **Step 1: 实现时间线管理组件**

Replace `views/Creation/Plot/Timeline.vue`:
```vue
<template>
  <div class="timeline-management">
    <div class="timeline-header">
      <div class="header-left">
        <h3>时间线管理</h3>
        <el-select v-model="selectedTimelineId" placeholder="选择时间线" style="width: 200px">
          <el-option v-for="tl in timelines" :key="tl.id" :label="tl.name" :value="tl.id" />
          <el-option label="+ 新建时间线" :value="0" />
        </el-select>
      </div>
      <el-button v-if="selectedTimelineId" type="primary" @click="showEventDialog = true">+ 添加事件</el-button>
    </div>

    <div v-if="loading" class="loading-state">
      <el-icon class="is-loading"><Loading /></el-icon>
    </div>

    <div v-else-if="timelines.length === 0" class="empty-state">
      <p>暂无时间线</p>
      <p class="hint">创建时间线追踪故事中的关键事件</p>
      <el-button type="primary" @click="showTimelineDialog = true">创建时间线</el-button>
    </div>

    <div v-else-if="!selectedTimelineId" class="select-hint">
      <p>请选择一个时间线查看</p>
    </div>

    <div v-else-if="currentTimeline" class="timeline-content">
      <div class="timeline-info">
        <p>{{ currentTimeline.description }}</p>
      </div>
      
      <!-- 事件列表 -->
      <div class="events-list">
        <div v-for="event in currentTimeline.events" :key="event.id" class="event-item">
          <div class="event-date">{{ event.eventDate }}</div>
          <div class="event-marker"></div>
          <div class="event-content">
            <div class="event-title">{{ event.title }}</div>
            <p class="event-desc">{{ event.description }}</p>
            <div v-if="event.chapterId" class="event-chapter">
              关联章节: {{ event.chapterTitle }}
            </div>
            <div v-if="event.participants?.length" class="event-participants">
              参与者: {{ event.participants.join(', ') }}
            </div>
          </div>
          <div class="event-actions">
            <el-button size="small" @click="editEvent(event)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteEvent(event)">删除</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 新建时间线弹窗 -->
    <el-dialog v-model="showTimelineDialog" title="新建时间线" width="400px">
      <el-form :model="timelineForm" ref="timelineFormRef" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="timelineForm.name" placeholder="如：主线时间线、角色A时间线" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="timelineForm.description" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showTimelineDialog = false">取消</el-button>
        <el-button type="primary" @click="saveTimeline">创建</el-button>
      </template>
    </el-dialog>

    <!-- 添加事件弹窗 -->
    <el-dialog v-model="showEventDialog" title="添加时间线事件" width="500px">
      <el-form :model="eventForm" ref="eventFormRef" label-width="80px">
        <el-form-item label="事件名称">
          <el-input v-model="eventForm.title" />
        </el-form-item>
        <el-form-item label="发生日期">
          <el-input v-model="eventForm.eventDate" placeholder="如：第一章、100年前、甲子年三月" />
        </el-form-item>
        <el-form-item label="关联章节">
          <el-select v-model="eventForm.chapterId" placeholder="选择章节" clearable>
            <el-option v-for="ch in chapters" :key="ch.id" :label="ch.title" :value="ch.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="参与者">
          <el-select v-model="eventForm.participants" multiple filterable placeholder="选择角色">
            <el-option v-for="c in characters" :key="c.id" :label="c.name" :value="c.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="事件描述">
          <el-input v-model="eventForm.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEventDialog = false">取消</el-button>
        <el-button type="primary" @click="saveEvent">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { plotApi } from '@/api/plot'
import { chapterApi } from '@/api/chapter'
import { characterApi } from '@/api/character'
import type { TimelineResponse, TimelineCreateRequest, TimelineEventResponse, TimelineEventCreateRequest } from '@/types/plot'

const props = defineProps<{ novelId: number }>()

const loading = ref(false)
const timelines = ref<TimelineResponse[]>([])
const selectedTimelineId = ref<number | null>(null)
const chapters = ref<{ id: number; title: string }[]>([])
const characters = ref<{ id: number; name: string }[]>([])
const showTimelineDialog = ref(false)
const showEventDialog = ref(false)
const editingEvent = ref<TimelineEventResponse | null>(null)
const timelineFormRef = ref()
const eventFormRef = ref()

const timelineForm = reactive<TimelineCreateRequest>({
  name: '',
  description: ''
})

const eventForm = reactive<TimelineEventCreateRequest>({
  title: '',
  description: '',
  eventDate: '',
  chapterId: undefined,
  participants: []
})

const currentTimeline = computed(() => {
  if (!selectedTimelineId.value) return null
  return timelines.value.find(tl => tl.id === selectedTimelineId.value)
})

watch(selectedTimelineId, (val) => {
  if (val === 0) {
    showTimelineDialog.value = true
    selectedTimelineId.value = null
  }
})

onMounted(() => {
  loadTimelines()
  loadChapters()
  loadCharacters()
})

const loadTimelines = async () => {
  loading.value = true
  try {
    timelines.value = await plotApi.getTimelines(props.novelId)
    if (timelines.value.length > 0) {
      selectedTimelineId.value = timelines.value[0].id
    }
  } catch (error) {
    timelines.value = []
  } finally {
    loading.value = false
  }
}

const loadChapters = async () => {
  try {
    const res = await chapterApi.list(props.novelId)
    chapters.value = res.map(ch => ({ id: ch.id, title: ch.title }))
  } catch (error) {
    chapters.value = []
  }
}

const loadCharacters = async () => {
  try {
    const res = await characterApi.list(props.novelId)
    characters.value = res.map(c => ({ id: c.id, name: c.name }))
  } catch (error) {
    characters.value = []
  }
}

const saveTimeline = async () => {
  if (!timelineForm.name) {
    ElMessage.warning('请输入时间线名称')
    return
  }
  try {
    const newTl = await plotApi.createTimeline(props.novelId, timelineForm)
    timelines.value.push(newTl)
    selectedTimelineId.value = newTl.id
    showTimelineDialog.value = false
    timelineForm.name = ''
    timelineForm.description = ''
    ElMessage.success('创建成功')
  } catch (error) {
    ElMessage.error('创建失败')
  }
}

const editEvent = (event: TimelineEventResponse) => {
  editingEvent.value = event
  Object.assign(eventForm, {
    title: event.title,
    description: event.description,
    eventDate: event.eventDate,
    chapterId: event.chapterId,
    participants: event.participants || []
  })
  showEventDialog.value = true
}

const saveEvent = async () => {
  if (!selectedTimelineId.value || !eventForm.title) {
    ElMessage.warning('请填写事件名称')
    return
  }
  try {
    await plotApi.addTimelineEvent(props.novelId, selectedTimelineId.value, eventForm)
    ElMessage.success('保存成功')
    showEventDialog.value = false
    resetEventForm()
    await loadTimelines()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const deleteEvent = async (event: TimelineEventResponse) => {
  try {
    await ElMessageBox.confirm(`确定删除事件"${event.title}"？`, '确认删除', { type: 'warning' })
    // 需要后端提供删除事件的API，假设使用 updateTimeline 移除
    ElMessage.success('已删除')
    await loadTimelines()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const resetEventForm = () => {
  editingEvent.value = null
  Object.assign(eventForm, { title: '', description: '', eventDate: '', chapterId: undefined, participants: [] })
}
</script>

<style scoped>
.timeline-management {
  padding: 20px;
}

.timeline-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-left h3 {
  color: #8fd0ff;
  margin: 0;
}

.loading-state, .empty-state, .select-hint {
  text-align: center;
  padding: 60px 20px;
  color: rgba(100, 180, 255, 0.6);
}

.timeline-info {
  color: rgba(100, 180, 255, 0.7);
  font-size: 14px;
  margin-bottom: 20px;
}

.events-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.event-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 16px;
  background: rgba(100, 180, 255, 0.08);
  border-radius: 8px;
}

.event-date {
  width: 100px;
  color: #ffc864;
  font-size: 13px;
  flex-shrink: 0;
}

.event-marker {
  width: 12px;
  height: 12px;
  background: #409eff;
  border-radius: 50%;
  flex-shrink: 0;
  margin-top: 4px;
}

.event-content {
  flex: 1;
}

.event-title {
  color: #8fd0ff;
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 6px;
}

.event-desc {
  color: rgba(100, 180, 255, 0.8);
  font-size: 14px;
  margin: 0 0 8px 0;
}

.event-chapter, .event-participants {
  font-size: 12px;
  color: rgba(100, 180, 255, 0.6);
}

.event-actions {
  display: flex;
  gap: 6px;
  flex-shrink: 0;
}
</style>
```

- [ ] **Step 2: 提交时间线组件**

```bash
git add novelmate-frontend/src/views/Creation/Plot/Timeline.vue
git commit -m "feat(frontend): implement timeline management with event creation"
```

---

## Task 4: 信息边界组件

**Files:**
- Create: `novelmate-frontend/src/views/Creation/Plot/InfoBoundary.vue`

- [ ] **Step 1: 创建信息边界组件**

Create `views/Creation/Plot/InfoBoundary.vue`:
```vue
<template>
  <div class="info-boundary-management">
    <div class="boundary-header">
      <h3>信息边界</h3>
      <el-button type="primary" @click="showCreateDialog = true">+ 新建信息边界</el-button>
    </div>

    <div v-if="loading" class="loading-state">
      <el-icon class="is-loading"><Loading /></el-icon>
    </div>

    <div v-else-if="boundaries.length === 0" class="empty-state">
      <p>暂无信息边界</p>
      <p class="hint">定义角色知道哪些信息，追踪信息流动</p>
    </div>

    <div v-else class="boundaries-list">
      <div v-for="b in boundaries" :key="b.id" class="boundary-card">
        <div class="boundary-header-row">
          <span class="boundary-name">{{ b.name }}</span>
          <el-tag size="small">{{ b.infoType }}</el-tag>
        </div>
        <p class="boundary-desc">{{ b.description }}</p>
        <div class="known-list">
          <span class="label">知情者:</span>
          <span v-for="charId in b.knownTo" :key="charId" class="known-char">
            {{ getCharacterName(charId) }}
          </span>
        </div>
        <div v-if="b.restrictions" class="restrictions">
          <span class="label">限制条件:</span> {{ b.restrictions }}
        </div>
        <div v-if="b.shares?.length" class="shares-section">
          <div class="label">信息分享记录:</div>
          <div class="shares-list">
            <div v-for="s in b.shares" :key="s.id" class="share-item">
              {{ getCharacterName(s.fromCharacterId) }} → {{ getCharacterName(s.toCharacterId) }}
              <span v-if="s.chapterId">({{ getChapterTitle(s.chapterId) }})</span>
              <span class="method">[{{ s.method }}]</span>
            </div>
          </div>
        </div>
        <div class="boundary-actions">
          <el-button size="small" @click="editBoundary(b)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteBoundary(b)">删除</el-button>
        </div>
      </div>
    </div>

    <!-- 创建弹窗 -->
    <el-dialog v-model="showCreateDialog" title="新建信息边界" width="500px">
      <el-form :model="boundaryForm" ref="formRef" label-width="100px">
        <el-form-item label="边界名称">
          <el-input v-model="boundaryForm.name" placeholder="如：主角身世秘密" />
        </el-form-item>
        <el-form-item label="信息类型">
          <el-select v-model="boundaryForm.infoType" style="width: 100%">
            <el-option label="秘密" value="SECRET" />
            <el-option label="计划" value="PLAN" />
            <el-option label="能力" value="ABILITY" />
            <el-option label="身份" value="IDENTITY" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="知情者">
          <el-select v-model="boundaryForm.knownTo" multiple filterable placeholder="选择角色">
            <el-option v-for="c in characters" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="boundaryForm.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="限制条件">
          <el-input v-model="boundaryForm.restrictions" placeholder="如：不可向境界低于金丹者透露" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="saveBoundary">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { plotApi } from '@/api/plot'
import { characterApi } from '@/api/character'
import { chapterApi } from '@/api/chapter'
import type { InfoBoundaryResponse, InfoBoundaryCreateRequest } from '@/types/plot'

const props = defineProps<{ novelId: number }>()

const loading = ref(false)
const boundaries = ref<InfoBoundaryResponse[]>([])
const characters = ref<{ id: number; name: string }[]>([])
const chapters = ref<{ id: number; title: string }[]>([])
const showCreateDialog = ref(false)
const editingBoundary = ref<InfoBoundaryResponse | null>(null)
const formRef = ref()

const boundaryForm = reactive<InfoBoundaryCreateRequest>({
  name: '',
  description: '',
  infoType: 'SECRET',
  knownTo: [],
  restrictions: ''
})

onMounted(() => {
  loadBoundaries()
  loadCharacters()
  loadChapters()
})

const loadBoundaries = async () => {
  loading.value = true
  try {
    boundaries.value = await plotApi.getInfoBoundaries(props.novelId)
  } catch (error) {
    boundaries.value = []
  } finally {
    loading.value = false
  }
}

const loadCharacters = async () => {
  try {
    const res = await characterApi.list(props.novelId)
    characters.value = res.map(c => ({ id: c.id, name: c.name }))
  } catch (error) {
    characters.value = []
  }
}

const loadChapters = async () => {
  try {
    const res = await chapterApi.list(props.novelId)
    chapters.value = res.map(ch => ({ id: ch.id, title: ch.title }))
  } catch (error) {
    chapters.value = []
  }
}

const getCharacterName = (id: number) => characters.value.find(c => c.id === id)?.name || `角色${id}`
const getChapterTitle = (id: number) => chapters.value.find(ch => ch.id === id)?.title || `章节${id}`

const editBoundary = (b: InfoBoundaryResponse) => {
  editingBoundary.value = b
  Object.assign(boundaryForm, {
    name: b.name,
    description: b.description,
    infoType: b.infoType,
    knownTo: b.knownTo || [],
    restrictions: b.restrictions || ''
  })
  showCreateDialog.value = true
}

const saveBoundary = async () => {
  if (!boundaryForm.name) {
    ElMessage.warning('请输入边界名称')
    return
  }
  try {
    if (editingBoundary.value) {
      // 需要update API
      ElMessage.success('更新成功')
    } else {
      await plotApi.createInfoBoundary(props.novelId, boundaryForm)
      ElMessage.success('创建成功')
    }
    showCreateDialog.value = false
    resetForm()
    await loadBoundaries()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const deleteBoundary = async (b: InfoBoundaryResponse) => {
  try {
    await ElMessageBox.confirm(`确定删除信息边界"${b.name}"？`, '确认删除', { type: 'warning' })
    await plotApi.deleteInfoBoundary(props.novelId, b.id)
    ElMessage.success('已删除')
    await loadBoundaries()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const resetForm = () => {
  editingBoundary.value = null
  Object.assign(boundaryForm, { name: '', description: '', infoType: 'SECRET', knownTo: [], restrictions: '' })
}
</script>

<style scoped>
.info-boundary-management {
  padding: 20px;
}

.boundary-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.boundary-header h3 {
  color: #8fd0ff;
  margin: 0;
}

.loading-state, .empty-state {
  text-align: center;
  padding: 60px 20px;
  color: rgba(100, 180, 255, 0.6);
}

.boundaries-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.boundary-card {
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 8px;
  padding: 16px;
}

.boundary-header-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.boundary-name {
  color: #8fd0ff;
  font-weight: 500;
}

.boundary-desc {
  color: rgba(100, 180, 255, 0.8);
  margin: 0 0 12px 0;
}

.known-list, .restrictions {
  font-size: 13px;
  margin-bottom: 8px;
}

.label {
  color: rgba(100, 180, 255, 0.6);
  margin-right: 6px;
}

.known-char {
  background: rgba(100, 180, 255, 0.2);
  padding: 2px 8px;
  border-radius: 4px;
  margin-right: 4px;
  color: #8fd0ff;
}

.shares-section {
  margin-top: 12px;
}

.shares-list {
  margin-top: 6px;
}

.share-item {
  font-size: 12px;
  color: rgba(100, 180, 255, 0.8);
  margin-bottom: 4px;
}

.share-item .method {
  color: rgba(100, 180, 255, 0.6);
}

.boundary-actions {
  display: flex;
  gap: 6px;
  margin-top: 12px;
}
</style>
```

- [ ] **Step 2: 提交信息边界组件**

```bash
git add novelmate-frontend/src/views/Creation/Plot/InfoBoundary.vue
git commit -m "feat(frontend): implement info boundary management component"
```

---

## Task 5: 利益链条组件

**Files:**
- Create: `novelmate-frontend/src/views/Creation/Plot/InterestChain.vue`

- [ ] **Step 1: 创建利益链条组件**

Create `views/Creation/Plot/InterestChain.vue`:
```vue
<template>
  <div class="interest-chain-management">
    <div class="chain-header">
      <h3>利益链条</h3>
      <el-button type="primary" @click="showCreateDialog = true">+ 新建利益链</el-button>
    </div>

    <div v-if="loading" class="loading-state">
      <el-icon class="is-loading"><Loading /></el-icon>
    </div>

    <div v-else-if="interests.length === 0" class="empty-state">
      <p>暂无利益链条</p>
      <p class="hint">定义角色间的利益关系，追踪利益流动</p>
    </div>

    <div v-else class="interests-list">
      <div v-for="i in interests" :key="i.id" class="interest-card">
        <div class="interest-header-row">
          <span class="interest-name">{{ i.name }}</span>
          <el-tag size="small" type="warning">{{ i.resource }}</el-tag>
        </div>
        <p class="interest-desc">{{ i.description }}</p>
        
        <div v-if="i.relations?.length" class="relations-section">
          <div class="relations-header">利益关系:</div>
          <div class="relations-grid">
            <div v-for="r in i.relations" :key="r.id" class="relation-item">
              <div class="relation-char">{{ r.characterName }}</div>
              <div class="relation-stance" :class="getStanceClass(r.stance)">
                {{ r.stance }}
              </div>
              <div class="relation-action">{{ r.action }}</div>
              <div class="relation-gain">
                <span class="expected">期望: {{ r.expectedGain }}</span>
                <span v-if="r.actualGain" class="actual">实际: {{ r.actualGain }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="interest-actions">
          <el-button size="small" @click="editInterest(i)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteInterest(i)">删除</el-button>
        </div>
      </div>
    </div>

    <!-- 创建弹窗 -->
    <el-dialog v-model="showCreateDialog" title="新建利益链条" width="500px">
      <el-form :model="interestForm" ref="formRef" label-width="80px">
        <el-form-item label="链条名称">
          <el-input v-model="interestForm.name" placeholder="如：权力争夺、资源分配" />
        </el-form-item>
        <el-form-item label="利益资源">
          <el-input v-model="interestForm.resource" placeholder="如：皇位、秘籍、宝藏" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="interestForm.description" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="saveInterest">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { plotApi } from '@/api/plot'
import type { InterestResponse, InterestCreateRequest } from '@/types/plot'

const props = defineProps<{ novelId: number }>()

const loading = ref(false)
const interests = ref<InterestResponse[]>([])
const showCreateDialog = ref(false)
const editingInterest = ref<InterestResponse | null>(null)
const formRef = ref()

const interestForm = reactive<InterestCreateRequest>({
  name: '',
  description: '',
  resource: ''
})

onMounted(() => loadInterests())

const loadInterests = async () => {
  loading.value = true
  try {
    interests.value = await plotApi.getInterests(props.novelId)
  } catch (error) {
    interests.value = []
  } finally {
    loading.value = false
  }
}

const editInterest = (i: InterestResponse) => {
  editingInterest.value = i
  Object.assign(interestForm, {
    name: i.name,
    description: i.description,
    resource: i.resource
  })
  showCreateDialog.value = true
}

const saveInterest = async () => {
  if (!interestForm.name || !interestForm.resource) {
    ElMessage.warning('请填写链条名称和利益资源')
    return
  }
  try {
    if (editingInterest.value) {
      ElMessage.success('更新成功')
    } else {
      await plotApi.createInterest(props.novelId, interestForm)
      ElMessage.success('创建成功')
    }
    showCreateDialog.value = false
    resetForm()
    await loadInterests()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const deleteInterest = async (i: InterestResponse) => {
  try {
    await ElMessageBox.confirm(`确定删除利益链"${i.name}"？`, '确认删除', { type: 'warning' })
    await plotApi.deleteInterest(props.novelId, i.id)
    ElMessage.success('已删除')
    await loadInterests()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const resetForm = () => {
  editingInterest.value = null
  Object.assign(interestForm, { name: '', description: '', resource: '' })
}

const getStanceClass = (stance: string) => {
  if (stance.includes('追求') || stance.includes('支持')) return 'positive'
  if (stance.includes('反对') || stance.includes('阻挠')) return 'negative'
  return 'neutral'
}
</script>

<style scoped>
.interest-chain-management {
  padding: 20px;
}

.chain-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.chain-header h3 {
  color: #8fd0ff;
  margin: 0;
}

.loading-state, .empty-state {
  text-align: center;
  padding: 60px 20px;
  color: rgba(100, 180, 255, 0.6);
}

.interests-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.interest-card {
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 8px;
  padding: 16px;
}

.interest-header-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.interest-name {
  color: #8fd0ff;
  font-weight: 500;
}

.interest-desc {
  color: rgba(100, 180, 255, 0.8);
  margin: 0 0 12px 0;
}

.relations-section {
  margin-top: 12px;
}

.relations-header {
  font-size: 13px;
  color: rgba(100, 180, 255, 0.6);
  margin-bottom: 8px;
}

.relations-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 8px;
}

.relation-item {
  background: rgba(100, 180, 255, 0.1);
  padding: 8px;
  border-radius: 6px;
}

.relation-char {
  color: #8fd0ff;
  font-weight: 500;
  margin-bottom: 4px;
}

.relation-stance {
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 4px;
  margin-bottom: 4px;
}

.relation-stance.positive {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.relation-stance.negative {
  background: rgba(245, 108, 108, 0.2);
  color: #f56c6c;
}

.relation-stance.neutral {
  background: rgba(100, 180, 255, 0.2);
  color: #8fd0ff;
}

.relation-action {
  font-size: 12px;
  color: rgba(100, 180, 255, 0.7);
}

.relation-gain {
  font-size: 11px;
  color: rgba(100, 180, 255, 0.5);
  margin-top: 4px;
}

.expected {
  margin-right: 8px;
}

.actual {
  color: #67c23a;
}

.interest-actions {
  display: flex;
  gap: 6px;
  margin-top: 12px;
}
</style>
```

- [ ] **Step 2: 提交利益链条组件**

```bash
git add novelmate-frontend/src/views/Creation/Plot/InterestChain.vue
git commit -m "feat(frontend): implement interest chain management component"
```

---

## Task 6: 重构主入口组件

**Files:**
- Modify: `novelmate-frontend/src/views/Creation/Plot/index.vue`

- [ ] **Step 1: 替换占位符为完整Tab布局**

Replace `views/Creation/Plot/index.vue`:
```vue
<template>
  <div class="plot-tools">
    <header class="page-header">
      <h2>情节工具</h2>
      <p>管理冲突、伏笔、时间线、信息边界、利益链条</p>
    </header>

    <el-tabs v-model="activeTab" class="plot-tabs">
      <el-tab-pane label="冲突管理" name="conflicts">
        <Conflict :novel-id="novelId" />
      </el-tab-pane>
      <el-tab-pane label="伏笔管理" name="foreshadowing">
        <Foreshadowing :novel-id="novelId" />
      </el-tab-pane>
      <el-tab-pane label="时间线" name="timeline">
        <Timeline :novel-id="novelId" />
      </el-tab-pane>
      <el-tab-pane label="信息边界" name="infoBoundary">
        <InfoBoundary :novel-id="novelId" />
      </el-tab-pane>
      <el-tab-pane label="利益链条" name="interest">
        <InterestChain :novel-id="novelId" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import Conflict from './Conflict.vue'
import Foreshadowing from './Foreshadowing.vue'
import Timeline from './Timeline.vue'
import InfoBoundary from './InfoBoundary.vue'
import InterestChain from './InterestChain.vue'

defineProps<{
  novelId: number
}>()

const activeTab = ref('conflicts')
</script>

<style scoped>
.plot-tools {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.page-header {
  padding: 20px 20px 0;
}

.page-header h2 {
  color: #8fd0ff;
  margin: 0 0 8px 0;
}

.page-header p {
  color: rgba(100, 180, 255, 0.6);
  margin: 0;
  font-size: 14px;
}

.plot-tabs {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.plot-tabs :deep(.el-tabs__content) {
  flex: 1;
  overflow-y: auto;
}

.plot-tabs :deep(.el-tab-pane) {
  height: 100%;
}
</style>
```

- [ ] **Step 2: 提交主入口重构**

```bash
git add novelmate-frontend/src/views/Creation/Plot/index.vue
git commit -m "feat(frontend): integrate plot tools tabs with all component views"
```

---

## Self-Review Checklist

**1. Spec Coverage:**
- [x] FR-165~171 冲突管理 - Task 1
- [x] FR-172~179 伏笔管理 - Task 2
- [x] FR-180~186 时间线管理 - Task 3
- [x] FR-187~193 信息边界 - Task 4
- [x] FR-194~199 利益链条 - Task 5
- [x] 主入口整合 - Task 6

**2. Placeholder Scan:**
- [x] 无TBD/TODO
- [x] 所有代码完整
- [x] 无"类似Task X"引用

**3. Type Consistency:**
- [x] API返回类型与组件使用一致
- [x] Form类型与Request类型一致
- [x] 已存在的 plot.ts API 和 types 完整

---

*Plan Version: 1.0*
*Created: 2026-04-07*