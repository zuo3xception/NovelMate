# 体系设定前端实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task.

**Goal:** 实现数值系统、修炼体系、法宝体系、天道规则的完整前端界面，对接已有后端API

**Architecture:** 使用 Vue 3 + TypeScript 组件化开发，按子体系拆分为独立组件，统一管理状态

**Tech Stack:** Vue 3, TypeScript, Element Plus, ECharts (可视化)

---

## 文件结构

```
novelmate-frontend/src/
├── views/Creation/System/
│   ├── index.vue              # 主入口 (Tab导航)
│   ├── NumericalSystem.vue    # 数值系统
│   ├── CultivationSystem.vue  # 修炼体系
│   ├── ArtifactSystem.vue     # 法宝体系
│   ├── WorldRules.vue         # 天道规则
│   └── CharacterPanel.vue     # 角色属性面板
├── components/system/
│   ├── AttributeForm.vue      # 属性表单
│   ├── RealmTree.vue          # 境界树
│   ├── SkillSelector.vue      # 技能选择器
│   └── RuleEditor.vue         # 规则编辑器
├── api/
│   └── system.ts              # 已存在，需扩展
└── types/
    └── system.ts              # 已存在，需确认完整性
```

---

## Task 1: 数值系统组件

**Files:**
- Create: `novelmate-frontend/src/views/Creation/System/NumericalSystem.vue`
- Modify: `novelmate-frontend/src/api/system.ts` (确认API完整性)
- Modify: `novelmate-frontend/src/types/system.ts`

- [ ] **Step 1: 确认类型定义完整**

检查 `types/system.ts` 包含:
```typescript
// 确保存在以下类型
export interface SystemAttributeResponse {
  id: number
  novelId: number
  name: string
  type: 'NUMBER' | 'PERCENTAGE' | 'CALCULATED'
  baseValue: number
  maxValue: number
  growthFormula?: string
  description?: string
  createdAt: string
}

export interface SystemAttributeCreateRequest {
  name: string
  type: 'NUMBER' | 'PERCENTAGE' | 'CALCULATED'
  baseValue: number
  maxValue: number
  growthFormula?: string
  description?: string
}
```

- [ ] **Step 2: 确认API方法完整**

检查 `api/system.ts` 包含:
```typescript
export const systemApi = {
  // 数值属性
  listAttributes: (novelId: number) => 
    request.get<SystemAttributeResponse[]>(`/api/novels/${novelId}/system/attributes`),
  
  createAttribute: (novelId: number, data: SystemAttributeCreateRequest) =>
    request.post<SystemAttributeResponse>(`/api/novels/${novelId}/system/attributes`, data),
  
  updateAttribute: (attributeId: number, data: SystemAttributeUpdateRequest) =>
    request.put<SystemAttributeResponse>(`/api/novels/${novelId}/system/attributes/${attributeId}`, data),
  
  deleteAttribute: (attributeId: number) =>
    request.delete(`/api/novels/${novelId}/system/attributes/${attributeId}`),
}
```

- [ ] **Step 3: 创建数值系统组件**

Create `views/Creation/System/NumericalSystem.vue`:
```vue
<template>
  <div class="numerical-system">
    <div class="system-header">
      <h3>数值系统</h3>
      <el-button type="primary" @click="showCreateDialog = true">+ 新建属性</el-button>
    </div>

    <!-- 属性列表 -->
    <div v-if="loading" class="loading-state">
      <el-icon class="is-loading"><Loading /></el-icon>
    </div>
    
    <div v-else-if="attributes.length === 0" class="empty-state">
      <p>暂无数值属性</p>
      <p class="hint">定义角色的基础数值，如灵力值、战斗力、生命值等</p>
    </div>

    <div v-else class="attributes-grid">
      <div v-for="attr in attributes" :key="attr.id" class="attribute-card">
        <div class="attr-header">
          <span class="attr-name">{{ attr.name }}</span>
          <el-tag :type="getTypeTag(attr.type)">{{ getTypeText(attr.type) }}</el-tag>
        </div>
        <div class="attr-values">
          <div class="value-row">
            <span class="label">基础值:</span>
            <span class="value">{{ attr.baseValue }}</span>
          </div>
          <div class="value-row">
            <span class="label">上限:</span>
            <span class="value">{{ attr.maxValue }}</span>
          </div>
          <div v-if="attr.growthFormula" class="value-row">
            <span class="label">成长公式:</span>
            <code class="formula">{{ attr.growthFormula }}</code>
          </div>
        </div>
        <div class="attr-actions">
          <el-button size="small" @click="editAttribute(attr)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteAttribute(attr)">删除</el-button>
        </div>
      </div>
    </div>

    <!-- 创建/编辑弹窗 -->
    <el-dialog v-model="showCreateDialog" :title="editingAttr ? '编辑属性' : '新建属性'" width="500px">
      <el-form :model="attrForm" :rules="attrRules" ref="formRef" label-width="100px">
        <el-form-item label="属性名称" prop="name">
          <el-input v-model="attrForm.name" placeholder="如：灵力值、战斗力" />
        </el-form-item>
        <el-form-item label="属性类型" prop="type">
          <el-select v-model="attrForm.type" style="width: 100%">
            <el-option label="数值型" value="NUMBER" />
            <el-option label="百分比型" value="PERCENTAGE" />
            <el-option label="计算型" value="CALCULATED" />
          </el-select>
        </el-form-item>
        <el-form-item label="基础值" prop="baseValue">
          <el-input-number v-model="attrForm.baseValue" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="上限值" prop="maxValue">
          <el-input-number v-model="attrForm.maxValue" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item v-if="attrForm.type === 'CALCULATED'" label="成长公式">
          <el-input v-model="attrForm.growthFormula" placeholder="如：base * level * 1.5" />
          <div class="formula-help">可用变量: base(基础值), level(等级), 其他属性名</div>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="attrForm.description" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="saveAttribute">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { systemApi } from '@/api/system'
import type { SystemAttributeResponse, SystemAttributeCreateRequest } from '@/types/system'

const props = defineProps<{ novelId: number }>()

const loading = ref(false)
const attributes = ref<SystemAttributeResponse[]>([])
const showCreateDialog = ref(false)
const editingAttr = ref<SystemAttributeResponse | null>(null)
const formRef = ref()

const attrForm = reactive<SystemAttributeCreateRequest>({
  name: '',
  type: 'NUMBER',
  baseValue: 0,
  maxValue: 100,
  growthFormula: '',
  description: ''
})

const attrRules = {
  name: [{ required: true, message: '请输入属性名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择属性类型', trigger: 'change' }],
  baseValue: [{ required: true, message: '请输入基础值', trigger: 'blur' }],
  maxValue: [{ required: true, message: '请输入上限值', trigger: 'blur' }]
}

onMounted(() => loadAttributes())

const loadAttributes = async () => {
  loading.value = true
  try {
    attributes.value = await systemApi.listAttributes(props.novelId)
  } catch (error) {
    attributes.value = []
  } finally {
    loading.value = false
  }
}

const editAttribute = (attr: SystemAttributeResponse) => {
  editingAttr.value = attr
  Object.assign(attrForm, {
    name: attr.name,
    type: attr.type,
    baseValue: attr.baseValue,
    maxValue: attr.maxValue,
    growthFormula: attr.growthFormula || '',
    description: attr.description || ''
  })
  showCreateDialog.value = true
}

const saveAttribute = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  try {
    if (editingAttr.value) {
      await systemApi.updateAttribute(editingAttr.value.id, attrForm)
      ElMessage.success('更新成功')
    } else {
      await systemApi.createAttribute(props.novelId, attrForm)
      ElMessage.success('创建成功')
    }
    showCreateDialog.value = false
    resetForm()
    await loadAttributes()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const deleteAttribute = async (attr: SystemAttributeResponse) => {
  try {
    await ElMessageBox.confirm(`确定删除属性"${attr.name}"？`, '确认删除', { type: 'warning' })
    await systemApi.deleteAttribute(attr.id)
    ElMessage.success('已删除')
    await loadAttributes()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const resetForm = () => {
  editingAttr.value = null
  Object.assign(attrForm, {
    name: '',
    type: 'NUMBER',
    baseValue: 0,
    maxValue: 100,
    growthFormula: '',
    description: ''
  })
}

const getTypeText = (type: string) => {
  const map: Record<string, string> = {
    NUMBER: '数值型',
    PERCENTAGE: '百分比',
    CALCULATED: '计算型'
  }
  return map[type] || type
}

const getTypeTag = (type: string) => {
  const map: Record<string, string> = {
    NUMBER: '',
    PERCENTAGE: 'success',
    CALCULATED: 'warning'
  }
  return map[type] || ''
}
</script>

<style scoped>
.numerical-system {
  padding: 20px;
}

.system-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.system-header h3 {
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

.attributes-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.attribute-card {
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 8px;
  padding: 16px;
}

.attr-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.attr-name {
  color: #8fd0ff;
  font-size: 16px;
  font-weight: 500;
}

.attr-values {
  margin-bottom: 12px;
}

.value-row {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  margin-bottom: 6px;
}

.value-row .label {
  color: rgba(100, 180, 255, 0.6);
}

.value-row .value {
  color: #8fd0ff;
}

.value-row .formula {
  background: rgba(100, 180, 255, 0.15);
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 12px;
}

.attr-actions {
  display: flex;
  gap: 8px;
}

.formula-help {
  font-size: 12px;
  color: rgba(100, 180, 255, 0.5);
  margin-top: 4px;
}
</style>
```

- [ ] **Step 4: 提交数值系统组件**

```bash
cd E:/workspace-trea/novel-mate
git add novelmate-frontend/src/views/Creation/System/NumericalSystem.vue
git commit -m "feat(frontend): add numerical system component for attribute management"
```

---

## Task 2: 修炼体系组件

**Files:**
- Create: `novelmate-frontend/src/views/Creation/System/CultivationSystem.vue`
- Check: `novelmate-frontend/src/api/system.ts` - cultivation API

- [ ] **Step 1: 确认修炼体系API**

确保 `api/system.ts` 包含修炼相关API:
```typescript
// 修炼体系
listCultivationSystems: (novelId: number) =>
  request.get<CultivationSystemResponse[]>(`/api/novels/${novelId}/system/cultivation`),

createCultivationSystem: (novelId: number, data: CultivationSystemCreateRequest) =>
  request.post<CultivationSystemResponse>(`/api/novels/${novelId}/system/cultivation`, data),

listRealms: (systemId: number) =>
  request.get<CultivationRealmResponse[]>(`/api/novels/{novelId}/system/cultivation/${systemId}/realms`),

createRealm: (systemId: number, data: CultivationRealmCreateRequest) =>
  request.post<CultivationRealmResponse>(`/api/novels/{novelId}/system/cultivation/${systemId}/realms`, data),
```

- [ ] **Step 2: 创建修炼体系组件**

Create `views/Creation/System/CultivationSystem.vue`:
```vue
<template>
  <div class="cultivation-system">
    <div class="system-header">
      <h3>修炼体系</h3>
      <el-button type="primary" @click="showSystemDialog = true">+ 新建修炼体系</el-button>
    </div>

    <!-- 体系列表 -->
    <div v-if="loading" class="loading-state">
      <el-icon class="is-loading"><Loading /></el-icon>
    </div>

    <div v-else-if="systems.length === 0" class="empty-state">
      <p>暂无修炼体系</p>
      <p class="hint">创建修炼境界系统，如：练气、筑基、金丹、元婴等</p>
    </div>

    <div v-else class="systems-list">
      <div v-for="system in systems" :key="system.id" class="system-card">
        <div class="system-title">
          <h4>{{ system.name }}</h4>
          <div class="system-actions">
            <el-button size="small" @click="manageRealms(system)">管理境界</el-button>
            <el-button size="small" type="danger" @click="deleteSystem(system)">删除</el-button>
          </div>
        </div>
        <p class="system-desc">{{ system.description }}</p>
        <div v-if="system.realms?.length" class="realms-preview">
          <span class="realm-tag" v-for="realm in system.realms.slice(0, 5)" :key="realm.id">
            {{ realm.name }}
          </span>
          <span v-if="system.realms.length > 5" class="more">
            +{{ system.realms.length - 5 }}更多
          </span>
        </div>
      </div>
    </div>

    <!-- 新建体系弹窗 -->
    <el-dialog v-model="showSystemDialog" title="新建修炼体系" width="500px">
      <el-form :model="systemForm" :rules="systemRules" ref="systemFormRef" label-width="100px">
        <el-form-item label="体系名称" prop="name">
          <el-input v-model="systemForm.name" placeholder="如：修仙体系、武道体系" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="systemForm.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showSystemDialog = false">取消</el-button>
        <el-button type="primary" @click="saveSystem">创建</el-button>
      </template>
    </el-dialog>

    <!-- 境界管理弹窗 -->
    <el-dialog v-model="showRealmsDialog" title="境界管理" width="700px">
      <div v-if="currentSystem" class="realms-manager">
        <div class="realm-actions">
          <el-button type="primary" size="small" @click="addRealm">+ 添加境界</el-button>
        </div>
        
        <div class="realms-tree">
          <div v-for="(realm, idx) in realms" :key="realm.id" class="realm-item">
            <div class="realm-order">{{ idx + 1 }}</div>
            <div class="realm-info">
              <el-input v-model="realm.name" placeholder="境界名称" size="small" />
              <el-input v-model="realm.level" placeholder="等级" size="small" type="number" style="width: 80px" />
            </div>
            <div class="realm-details">
              <el-input v-model="realm.characteristics" placeholder="境界特征" size="small" />
            </div>
            <div class="realm-actions-row">
              <el-button size="small" @click="saveRealm(realm)">保存</el-button>
              <el-button size="small" type="danger" @click="deleteRealm(realm)">删除</el-button>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { systemApi } from '@/api/system'
import type { CultivationSystemResponse, CultivationRealmResponse } from '@/types/system'

const props = defineProps<{ novelId: number }>()

const loading = ref(false)
const systems = ref<CultivationSystemResponse[]>([])
const realms = ref<CultivationRealmResponse[]>([])
const showSystemDialog = ref(false)
const showRealmsDialog = ref(false)
const currentSystem = ref<CultivationSystemResponse | null>(null)
const systemFormRef = ref()

const systemForm = reactive({
  name: '',
  description: ''
})

const systemRules = {
  name: [{ required: true, message: '请输入体系名称', trigger: 'blur' }]
}

onMounted(() => loadSystems())

const loadSystems = async () => {
  loading.value = true
  try {
    systems.value = await systemApi.listCultivationSystems(props.novelId)
  } catch (error) {
    systems.value = []
  } finally {
    loading.value = false
  }
}

const saveSystem = async () => {
  const valid = await systemFormRef.value?.validate().catch(() => false)
  if (!valid) return

  try {
    await systemApi.createCultivationSystem(props.novelId, systemForm)
    ElMessage.success('创建成功')
    showSystemDialog.value = false
    resetSystemForm()
    await loadSystems()
  } catch (error) {
    ElMessage.error('创建失败')
  }
}

const deleteSystem = async (system: CultivationSystemResponse) => {
  try {
    await ElMessageBox.confirm(`确定删除修炼体系"${system.name}"？`, '确认删除', { type: 'warning' })
    await systemApi.deleteCultivationSystem(system.id)
    ElMessage.success('已删除')
    await loadSystems()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const manageRealms = async (system: CultivationSystemResponse) => {
  currentSystem.value = system
  try {
    realms.value = await systemApi.listRealms(system.id)
  } catch (error) {
    realms.value = []
  }
  showRealmsDialog.value = true
}

const addRealm = () => {
  realms.value.push({
    id: 0,
    systemId: currentSystem.value!.id,
    name: '',
    level: realms.value.length + 1,
    characteristics: '',
    abilityRange: '',
    breakthroughConditions: ''
  } as CultivationRealmResponse)
}

const saveRealm = async (realm: CultivationRealmResponse) => {
  try {
    if (realm.id) {
      await systemApi.updateRealm(realm.id, realm)
    } else {
      const newRealm = await systemApi.createRealm(currentSystem.value!.id, realm)
      realm.id = newRealm.id
    }
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const deleteRealm = async (realm: CultivationRealmResponse) => {
  if (!realm.id) {
    realms.value = realms.value.filter(r => r !== realm)
    return
  }
  try {
    await systemApi.deleteRealm(realm.id)
    realms.value = realms.value.filter(r => r.id !== realm.id)
    ElMessage.success('已删除')
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

const resetSystemForm = () => {
  systemForm.name = ''
  systemForm.description = ''
}
</script>

<style scoped>
.cultivation-system {
  padding: 20px;
}

.system-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.system-header h3 {
  color: #8fd0ff;
  margin: 0;
}

.loading-state, .empty-state {
  text-align: center;
  padding: 60px 20px;
  color: rgba(100, 180, 255, 0.6);
}

.systems-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.system-card {
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 8px;
  padding: 16px;
}

.system-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.system-title h4 {
  color: #8fd0ff;
  margin: 0;
}

.system-desc {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
  margin: 0 0 12px 0;
}

.realms-preview {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.realm-tag {
  padding: 4px 10px;
  background: rgba(100, 180, 255, 0.15);
  border-radius: 4px;
  font-size: 12px;
  color: #8fd0ff;
}

.more {
  color: rgba(100, 180, 255, 0.5);
  font-size: 12px;
}

/* 境界管理 */
.realms-manager {
  min-height: 200px;
}

.realm-actions {
  margin-bottom: 16px;
}

.realm-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(100, 180, 255, 0.05);
  border-radius: 6px;
  margin-bottom: 8px;
}

.realm-order {
  width: 24px;
  height: 24px;
  background: rgba(100, 180, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #8fd0ff;
  font-size: 12px;
  font-weight: 600;
}

.realm-info {
  display: flex;
  gap: 8px;
}

.realm-details {
  flex: 1;
}

.realm-actions-row {
  display: flex;
  gap: 6px;
}
</style>
```

- [ ] **Step 3: 提交修炼体系组件**

```bash
git add novelmate-frontend/src/views/Creation/System/CultivationSystem.vue
git commit -m "feat(frontend): add cultivation system component with realm management"
```

---

## Task 3: 法宝体系组件

**Files:**
- Create: `novelmate-frontend/src/views/Creation/System/ArtifactSystem.vue`

- [ ] **Step 1: 创建法宝体系组件**

Create `views/Creation/System/ArtifactSystem.vue`:
```vue
<template>
  <div class="artifact-system">
    <div class="system-header">
      <h3>法宝体系</h3>
      <el-button type="primary" @click="showCreateDialog = true">+ 新建法宝等级</el-button>
    </div>

    <!-- 法宝等级系统 -->
    <div v-if="loading" class="loading-state">
      <el-icon class="is-loading"><Loading /></el-icon>
    </div>

    <div v-else-if artifactSystems.length === 0" class="empty-state">
      <p>暂无法宝体系</p>
      <p class="hint">定义法宝等级，如：凡器、灵器、仙器、神器</p>
    </div>

    <div v-else class="artifact-levels">
      <div v-for="system in artifactSystems" :key="system.id" class="level-card">
        <div class="level-header">
          <span class="level-name">{{ system.name }}</span>
          <span class="level-rank">等级: {{ system.rank }}</span>
        </div>
        <p class="level-desc">{{ system.description }}</p>
        <div class="level-attrs">
          <span v-if="system.powerBonus">威力加成: {{ system.powerBonus }}</span>
          <span v-if="system.specialAbility">特性: {{ system.specialAbility }}</span>
        </div>
        <div class="level-actions">
          <el-button size="small" @click="editSystem(system)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteSystem(system)">删除</el-button>
        </div>
      </div>
    </div>

    <!-- 法宝库 -->
    <div class="artifacts-section">
      <div class="section-header">
        <h4>法宝库</h4>
        <el-button size="small" @click="showArtifactDialog = true">+ 添加法宝</el-button>
      </div>
      
      <el-table :data="artifacts" style="width: 100%" v-if="artifacts.length">
        <el-table-column prop="name" label="法宝名称" width="150" />
        <el-table-column prop="type" label="类型" width="100" />
        <el-table-column prop="level" label="等级" width="100" />
        <el-table-column prop="attributes" label="属性" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="editArtifact(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteArtifact(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div v-else class="empty-hint">暂无法宝，点击上方按钮添加</div>
    </div>

    <!-- 创建/编辑等级弹窗 -->
    <el-dialog v-model="showCreateDialog" :title="editingSystem ? '编辑法宝等级' : '新建法宝等级'" width="500px">
      <el-form :model="systemForm" label-width="100px">
        <el-form-item label="等级名称">
          <el-input v-model="systemForm.name" placeholder="如：灵器、仙器" />
        </el-form-item>
        <el-form-item label="等级数值">
          <el-input-number v-model="systemForm.rank" :min="1" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="systemForm.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="威力加成">
          <el-input v-model="systemForm.powerBonus" placeholder="如：+50%攻击力" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="saveSystem">保存</el-button>
      </template>
    </el-dialog>

    <!-- 法宝弹窗 -->
    <el-dialog v-model="showArtifactDialog" :title="editingArtifact ? '编辑法宝' : '添加法宝'" width="600px">
      <el-form :model="artifactForm" label-width="100px">
        <el-form-item label="法宝名称">
          <el-input v-model="artifactForm.name" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="artifactForm.type" style="width: 100%">
            <el-option label="武器" value="WEAPON" />
            <el-option label="防具" value="ARMOR" />
            <el-option label="饰品" value="ACCESSORY" />
            <el-option label="丹药" value="PILL" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="等级">
          <el-select v-model="artifactForm.levelId" style="width: 100%">
            <el-option v-for="s in artifactSystems" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="属性效果">
          <el-input v-model="artifactForm.attributes" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="artifactForm.description" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showArtifactDialog = false">取消</el-button>
        <el-button type="primary" @click="saveArtifact">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { systemApi } from '@/api/system'

const props = defineProps<{ novelId: number }>()

const loading = ref(false)
const artifactSystems = ref<any[]>([])
const artifacts = ref<any[]>([])
const showCreateDialog = ref(false)
const showArtifactDialog = ref(false)
const editingSystem = ref<any>(null)
const editingArtifact = ref<any>(null)

const systemForm = reactive({
  name: '',
  rank: 1,
  description: '',
  powerBonus: ''
})

const artifactForm = reactive({
  name: '',
  type: 'WEAPON',
  levelId: null as number | null,
  attributes: '',
  description: ''
})

onMounted(() => {
  loadArtifactSystems()
  loadArtifacts()
})

const loadArtifactSystems = async () => {
  loading.value = true
  try {
    artifactSystems.value = await systemApi.listArtifactSystems(props.novelId)
  } catch (error) {
    artifactSystems.value = []
  } finally {
    loading.value = false
  }
}

const loadArtifacts = async () => {
  try {
    artifacts.value = await systemApi.listArtifacts(props.novelId)
  } catch (error) {
    artifacts.value = []
  }
}

const saveSystem = async () => {
  try {
    if (editingSystem.value) {
      await systemApi.updateArtifactSystem(editingSystem.value.id, systemForm)
    } else {
      await systemApi.createArtifactSystem(props.novelId, systemForm)
    }
    ElMessage.success('保存成功')
    showCreateDialog.value = false
    resetSystemForm()
    await loadArtifactSystems()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const saveArtifact = async () => {
  try {
    if (editingArtifact.value) {
      await systemApi.updateArtifact(editingArtifact.value.id, artifactForm)
    } else {
      await systemApi.createArtifact(props.novelId, artifactForm)
    }
    ElMessage.success('保存成功')
    showArtifactDialog.value = false
    resetArtifactForm()
    await loadArtifacts()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const editSystem = (system: any) => {
  editingSystem.value = system
  Object.assign(systemForm, system)
  showCreateDialog.value = true
}

const editArtifact = (artifact: any) => {
  editingArtifact.value = artifact
  Object.assign(artifactForm, artifact)
  showArtifactDialog.value = true
}

const deleteSystem = async (system: any) => {
  try {
    await ElMessageBox.confirm(`确定删除等级"${system.name}"？`, '确认删除', { type: 'warning' })
    await systemApi.deleteArtifactSystem(system.id)
    ElMessage.success('已删除')
    await loadArtifactSystems()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const deleteArtifact = async (artifact: any) => {
  try {
    await ElMessageBox.confirm(`确定删除法宝"${artifact.name}"？`, '确认删除', { type: 'warning' })
    await systemApi.deleteArtifact(artifact.id)
    ElMessage.success('已删除')
    await loadArtifacts()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const resetSystemForm = () => {
  editingSystem.value = null
  Object.assign(systemForm, { name: '', rank: 1, description: '', powerBonus: '' })
}

const resetArtifactForm = () => {
  editingArtifact.value = null
  Object.assign(artifactForm, { name: '', type: 'WEAPON', levelId: null, attributes: '', description: '' })
}
</script>

<style scoped>
.artifact-system {
  padding: 20px;
}

.system-header, .section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.system-header h3, .section-header h4 {
  color: #8fd0ff;
  margin: 0;
}

.artifact-levels {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 12px;
  margin-bottom: 24px;
}

.level-card {
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 8px;
  padding: 14px;
}

.level-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.level-name {
  color: #8fd0ff;
  font-weight: 500;
}

.level-rank {
  color: rgba(100, 180, 255, 0.6);
  font-size: 12px;
}

.level-desc {
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
  margin: 0 0 8px 0;
}

.level-attrs {
  font-size: 12px;
  color: rgba(100, 180, 255, 0.6);
  margin-bottom: 8px;
}

.level-attrs span {
  display: block;
}

.level-actions {
  display: flex;
  gap: 6px;
}

.artifacts-section {
  background: rgba(100, 180, 255, 0.05);
  border-radius: 8px;
  padding: 16px;
}

.empty-hint {
  text-align: center;
  padding: 20px;
  color: rgba(100, 180, 255, 0.5);
  font-size: 13px;
}

.loading-state, .empty-state {
  text-align: center;
  padding: 40px;
  color: rgba(100, 180, 255, 0.6);
}
</style>
```

- [ ] **Step 2: 提交法宝体系组件**

```bash
git add novelmate-frontend/src/views/Creation/System/ArtifactSystem.vue
git commit -m "feat(frontend): add artifact system component with level and artifact management"
```

---

## Task 4: 天道规则组件

**Files:**
- Create: `novelmate-frontend/src/views/Creation/System/WorldRules.vue`

- [ ] **Step 1: 创建天道规则组件**

Create `views/Creation/System/WorldRules.vue`:
```vue
<template>
  <div class="world-rules">
    <div class="rules-header">
      <h3>天道规则</h3>
      <el-button type="primary" @click="showCreateDialog = true">+ 新建规则</el-button>
    </div>

    <div v-if="loading" class="loading-state">
      <el-icon class="is-loading"><Loading /></el-icon>
    </div>

    <div v-else-if="rules.length === 0" class="empty-state">
      <p>暂无天道规则</p>
      <p class="hint">定义世界的基本法则，如因果、轮回、天道意志等</p>
    </div>

    <div v-else class="rules-list">
      <div v-for="rule in rules" :key="rule.id" class="rule-card">
        <div class="rule-header">
          <span class="rule-name">{{ rule.name }}</span>
          <el-tag :type="getScopeType(rule.scope)">{{ getScopeText(rule.scope) }}</el-tag>
        </div>
        <p class="rule-desc">{{ rule.description }}</p>
        <div v-if="rule.constraints" class="rule-constraints">
          <span class="label">约束条件:</span>
          <span class="value">{{ rule.constraints }}</span>
        </div>
        <div v-if="rule.violationConsequence" class="rule-consequence">
          <span class="label">违反后果:</span>
          <span class="value warning">{{ rule.violationConsequence }}</span>
        </div>
        <div class="rule-actions">
          <el-button size="small" @click="editRule(rule)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteRule(rule)">删除</el-button>
        </div>
      </div>
    </div>

    <!-- 创建/编辑弹窗 -->
    <el-dialog v-model="showCreateDialog" :title="editingRule ? '编辑规则' : '新建规则'" width="600px">
      <el-form :model="ruleForm" :rules="ruleRules" ref="formRef" label-width="100px">
        <el-form-item label="规则名称" prop="name">
          <el-input v-model="ruleForm.name" placeholder="如：因果法则、轮回法则" />
        </el-form-item>
        <el-form-item label="适用范围" prop="scope">
          <el-select v-model="ruleForm.scope" style="width: 100%">
            <el-option label="全局规则" value="GLOBAL" />
            <el-option label="区域规则" value="REGIONAL" />
            <el-option label="特定势力" value="FACTION" />
            <el-option label="特定境界" value="REALM" />
          </el-select>
        </el-form-item>
        <el-form-item label="规则描述">
          <el-input v-model="ruleForm.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="约束条件">
          <el-input v-model="ruleForm.constraints" placeholder="规则的触发条件" />
        </el-form-item>
        <el-form-item label="违反后果">
          <el-input v-model="ruleForm.violationConsequence" placeholder="违反规则的后果" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="saveRule">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { systemApi } from '@/api/system'

const props = defineProps<{ novelId: number }>()

const loading = ref(false)
const rules = ref<any[]>([])
const showCreateDialog = ref(false)
const editingRule = ref<any>(null)
const formRef = ref()

const ruleForm = reactive({
  name: '',
  scope: 'GLOBAL',
  description: '',
  constraints: '',
  violationConsequence: ''
})

const ruleRules = {
  name: [{ required: true, message: '请输入规则名称', trigger: 'blur' }],
  scope: [{ required: true, message: '请选择适用范围', trigger: 'change' }]
}

onMounted(() => loadRules())

const loadRules = async () => {
  loading.value = true
  try {
    rules.value = await systemApi.listWorldRules(props.novelId)
  } catch (error) {
    rules.value = []
  } finally {
    loading.value = false
  }
}

const saveRule = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  try {
    if (editingRule.value) {
      await systemApi.updateWorldRule(editingRule.value.id, ruleForm)
    } else {
      await systemApi.createWorldRule(props.novelId, ruleForm)
    }
    ElMessage.success('保存成功')
    showCreateDialog.value = false
    resetForm()
    await loadRules()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const editRule = (rule: any) => {
  editingRule.value = rule
  Object.assign(ruleForm, {
    name: rule.name,
    scope: rule.scope,
    description: rule.description || '',
    constraints: rule.constraints || '',
    violationConsequence: rule.violationConsequence || ''
  })
  showCreateDialog.value = true
}

const deleteRule = async (rule: any) => {
  try {
    await ElMessageBox.confirm(`确定删除规则"${rule.name}"？`, '确认删除', { type: 'warning' })
    await systemApi.deleteWorldRule(rule.id)
    ElMessage.success('已删除')
    await loadRules()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const resetForm = () => {
  editingRule.value = null
  Object.assign(ruleForm, {
    name: '',
    scope: 'GLOBAL',
    description: '',
    constraints: '',
    violationConsequence: ''
  })
}

const getScopeText = (scope: string) => {
  const map: Record<string, string> = {
    GLOBAL: '全局',
    REGIONAL: '区域',
    FACTION: '势力',
    REALM: '境界'
  }
  return map[scope] || scope
}

const getScopeType = (scope: string) => {
  const map: Record<string, string> = {
    GLOBAL: 'danger',
    REGIONAL: 'warning',
    FACTION: 'success',
    REALM: 'info'
  }
  return map[scope] || ''
}
</script>

<style scoped>
.world-rules {
  padding: 20px;
}

.rules-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.rules-header h3 {
  color: #8fd0ff;
  margin: 0;
}

.loading-state, .empty-state {
  text-align: center;
  padding: 60px 20px;
  color: rgba(100, 180, 255, 0.6);
}

.rules-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.rule-card {
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 8px;
  padding: 16px;
}

.rule-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.rule-name {
  color: #8fd0ff;
  font-size: 16px;
  font-weight: 500;
}

.rule-desc {
  color: rgba(100, 180, 255, 0.8);
  font-size: 14px;
  margin: 0 0 12px 0;
  line-height: 1.6;
}

.rule-constraints, .rule-consequence {
  font-size: 13px;
  margin-bottom: 8px;
}

.rule-constraints .label, .rule-consequence .label {
  color: rgba(100, 180, 255, 0.6);
  margin-right: 8px;
}

.rule-constraints .value {
  color: rgba(100, 180, 255, 0.85);
}

.rule-consequence .value.warning {
  color: #ffc864;
}

.rule-actions {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}
</style>
```

- [ ] **Step 2: 提交天道规则组件**

```bash
git add novelmate-frontend/src/views/Creation/System/WorldRules.vue
git commit -m "feat(frontend): add world rules component for defining world laws"
```

---

## Task 5: 重构主入口组件

**Files:**
- Modify: `novelmate-frontend/src/views/Creation/System/index.vue`

- [ ] **Step 1: 替换占位符为完整Tab布局**

Replace entire content of `views/Creation/System/index.vue`:
```vue
<template>
  <div class="system-settings">
    <header class="page-header">
      <h2>体系设定</h2>
      <p>管理小说的数值、修炼、法宝、天道等体系设定</p>
    </header>

    <el-tabs v-model="activeTab" class="system-tabs">
      <el-tab-pane label="数值系统" name="numerical">
        <NumericalSystem :novel-id="novelId" />
      </el-tab-pane>
      <el-tab-pane label="修炼体系" name="cultivation">
        <CultivationSystem :novel-id="novelId" />
      </el-tab-pane>
      <el-tab-pane label="法宝体系" name="artifact">
        <ArtifactSystem :novel-id="novelId" />
      </el-tab-pane>
      <el-tab-pane label="天道规则" name="rules">
        <WorldRules :novel-id="novelId" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import NumericalSystem from './NumericalSystem.vue'
import CultivationSystem from './CultivationSystem.vue'
import ArtifactSystem from './ArtifactSystem.vue'
import WorldRules from './WorldRules.vue'

defineProps<{
  novelId: number
}>()

const activeTab = ref('numerical')
</script>

<style scoped>
.system-settings {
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

.system-tabs {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.system-tabs :deep(.el-tabs__content) {
  flex: 1;
  overflow-y: auto;
}

.system-tabs :deep(.el-tab-pane) {
  height: 100%;
}
</style>
```

- [ ] **Step 2: 提交主入口重构**

```bash
git add novelmate-frontend/src/views/Creation/System/index.vue
git commit -m "feat(frontend): integrate system settings tabs with full components"
```

---

## Task 6: 扩展API模块

**Files:**
- Modify: `novelmate-frontend/src/api/system.ts`

- [ ] **Step 1: 补全所有体系API方法**

Update `api/system.ts` with complete API coverage:
```typescript
import request from '@/utils/request'
import type {
  SystemAttributeResponse,
  SystemAttributeCreateRequest,
  SystemAttributeUpdateRequest,
  CultivationSystemResponse,
  CultivationSystemCreateRequest,
  CultivationRealmResponse,
  CultivationRealmCreateRequest,
  ArtifactSystemResponse,
  ArtifactSystemCreateRequest,
  ArtifactResponse,
  ArtifactCreateRequest,
  WorldRuleResponse,
  WorldRuleCreateRequest,
  WorldRuleUpdateRequest
} from '@/types/system'

export const systemApi = {
  // ==================== 数值属性 ====================
  listAttributes: (novelId: number) =>
    request.get<SystemAttributeResponse[]>(`/api/novels/${novelId}/system/attributes`),

  getAttribute: (attributeId: number) =>
    request.get<SystemAttributeResponse>(`/api/system/attributes/${attributeId}`),

  createAttribute: (novelId: number, data: SystemAttributeCreateRequest) =>
    request.post<SystemAttributeResponse>(`/api/novels/${novelId}/system/attributes`, data),

  updateAttribute: (attributeId: number, data: SystemAttributeUpdateRequest) =>
    request.put<SystemAttributeResponse>(`/api/system/attributes/${attributeId}`, data),

  deleteAttribute: (attributeId: number) =>
    request.delete(`/api/system/attributes/${attributeId}`),

  // ==================== 修炼体系 ====================
  listCultivationSystems: (novelId: number) =>
    request.get<CultivationSystemResponse[]>(`/api/novels/${novelId}/system/cultivation`),

  getCultivationSystem: (systemId: number) =>
    request.get<CultivationSystemResponse>(`/api/system/cultivation/${systemId}`),

  createCultivationSystem: (novelId: number, data: CultivationSystemCreateRequest) =>
    request.post<CultivationSystemResponse>(`/api/novels/${novelId}/system/cultivation`, data),

  updateCultivationSystem: (systemId: number, data: Partial<CultivationSystemCreateRequest>) =>
    request.put<CultivationSystemResponse>(`/api/system/cultivation/${systemId}`, data),

  deleteCultivationSystem: (systemId: number) =>
    request.delete(`/api/system/cultivation/${systemId}`),

  // 境界管理
  listRealms: (systemId: number) =>
    request.get<CultivationRealmResponse[]>(`/api/system/cultivation/${systemId}/realms`),

  createRealm: (systemId: number, data: CultivationRealmCreateRequest) =>
    request.post<CultivationRealmResponse>(`/api/system/cultivation/${systemId}/realms`, data),

  updateRealm: (realmId: number, data: Partial<CultivationRealmCreateRequest>) =>
    request.put<CultivationRealmResponse>(`/api/system/realms/${realmId}`, data),

  deleteRealm: (realmId: number) =>
    request.delete(`/api/system/realms/${realmId}`),

  // ==================== 法宝体系 ====================
  listArtifactSystems: (novelId: number) =>
    request.get<ArtifactSystemResponse[]>(`/api/novels/${novelId}/system/artifacts/systems`),

  createArtifactSystem: (novelId: number, data: ArtifactSystemCreateRequest) =>
    request.post<ArtifactSystemResponse>(`/api/novels/${novelId}/system/artifacts/systems`, data),

  updateArtifactSystem: (systemId: number, data: Partial<ArtifactSystemCreateRequest>) =>
    request.put<ArtifactSystemResponse>(`/api/system/artifacts/systems/${systemId}`, data),

  deleteArtifactSystem: (systemId: number) =>
    request.delete(`/api/system/artifacts/systems/${systemId}`),

  // 法宝管理
  listArtifacts: (novelId: number) =>
    request.get<ArtifactResponse[]>(`/api/novels/${novelId}/system/artifacts`),

  createArtifact: (novelId: number, data: ArtifactCreateRequest) =>
    request.post<ArtifactResponse>(`/api/novels/${novelId}/system/artifacts`, data),

  updateArtifact: (artifactId: number, data: Partial<ArtifactCreateRequest>) =>
    request.put<ArtifactResponse>(`/api/system/artifacts/${artifactId}`, data),

  deleteArtifact: (artifactId: number) =>
    request.delete(`/api/system/artifacts/${artifactId}`),

  // ==================== 天道规则 ====================
  listWorldRules: (novelId: number) =>
    request.get<WorldRuleResponse[]>(`/api/novels/${novelId}/system/rules`),

  getWorldRule: (ruleId: number) =>
    request.get<WorldRuleResponse>(`/api/system/rules/${ruleId}`),

  createWorldRule: (novelId: number, data: WorldRuleCreateRequest) =>
    request.post<WorldRuleResponse>(`/api/novels/${novelId}/system/rules`, data),

  updateWorldRule: (ruleId: number, data: WorldRuleUpdateRequest) =>
    request.put<WorldRuleResponse>(`/api/system/rules/${ruleId}`, data),

  deleteWorldRule: (ruleId: number) =>
    request.delete(`/api/system/rules/${ruleId}`),
}
```

- [ ] **Step 2: 提交API扩展**

```bash
git add novelmate-frontend/src/api/system.ts
git commit -m "feat(frontend): add complete system API methods for all subsystems"
```

---

## Task 7: 补充类型定义

**Files:**
- Modify: `novelmate-frontend/src/types/system.ts`

- [ ] **Step 1: 确保所有类型定义完整**

Update `types/system.ts`:
```typescript
// 数值属性
export interface SystemAttributeResponse {
  id: number
  novelId: number
  name: string
  type: 'NUMBER' | 'PERCENTAGE' | 'CALCULATED'
  baseValue: number
  maxValue: number
  growthFormula?: string
  description?: string
  createdAt: string
}

export interface SystemAttributeCreateRequest {
  name: string
  type: 'NUMBER' | 'PERCENTAGE' | 'CALCULATED'
  baseValue: number
  maxValue: number
  growthFormula?: string
  description?: string
}

export type SystemAttributeUpdateRequest = Partial<SystemAttributeCreateRequest>

// 修炼体系
export interface CultivationSystemResponse {
  id: number
  novelId: number
  name: string
  description?: string
  realms?: CultivationRealmResponse[]
  createdAt: string
}

export interface CultivationSystemCreateRequest {
  name: string
  description?: string
}

export interface CultivationRealmResponse {
  id: number
  systemId: number
  name: string
  level: number
  characteristics?: string
  abilityRange?: string
  breakthroughConditions?: string
  createdAt: string
}

export interface CultivationRealmCreateRequest {
  name: string
  level: number
  characteristics?: string
  abilityRange?: string
  breakthroughConditions?: string
}

// 法宝体系
export interface ArtifactSystemResponse {
  id: number
  novelId: number
  name: string
  rank: number
  description?: string
  powerBonus?: string
  specialAbility?: string
  createdAt: string
}

export interface ArtifactSystemCreateRequest {
  name: string
  rank: number
  description?: string
  powerBonus?: string
  specialAbility?: string
}

export interface ArtifactResponse {
  id: number
  novelId: number
  name: string
  type: 'WEAPON' | 'ARMOR' | 'ACCESSORY' | 'PILL' | 'OTHER'
  levelId?: number
  levelName?: string
  attributes?: string
  description?: string
  createdAt: string
}

export interface ArtifactCreateRequest {
  name: string
  type: 'WEAPON' | 'ARMOR' | 'ACCESSORY' | 'PILL' | 'OTHER'
  levelId?: number
  attributes?: string
  description?: string
}

// 天道规则
export interface WorldRuleResponse {
  id: number
  novelId: number
  name: string
  scope: 'GLOBAL' | 'REGIONAL' | 'FACTION' | 'REALM'
  description?: string
  constraints?: string
  violationConsequence?: string
  createdAt: string
}

export interface WorldRuleCreateRequest {
  name: string
  scope: 'GLOBAL' | 'REGIONAL' | 'FACTION' | 'REALM'
  description?: string
  constraints?: string
  violationConsequence?: string
}

export type WorldRuleUpdateRequest = Partial<WorldRuleCreateRequest>
```

- [ ] **Step 2: 提交类型定义**

```bash
git add novelmate-frontend/src/types/system.ts
git commit -m "feat(frontend): add complete type definitions for system module"
```

---

## Self-Review Checklist

**1. Spec Coverage:**
- [x] FR-074~078 数值系统 - Task 1
- [x] FR-088~093 修炼体系 - Task 2
- [x] FR-094~097 法宝体系 - Task 3
- [x] FR-098~101 天道规则 - Task 4
- [x] API完整性 - Task 6
- [x] 类型定义 - Task 7

**2. Placeholder Scan:**
- [x] 无TBD/TODO
- [x] 所有代码完整
- [x] 无"类似Task X"引用

**3. Type Consistency:**
- [x] API返回类型与组件使用一致
- [x] Form类型与Request类型一致

---

*Plan Version: 1.0*
*Created: 2026-04-07*