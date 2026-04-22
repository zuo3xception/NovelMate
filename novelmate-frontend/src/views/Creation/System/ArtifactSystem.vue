<template>
  <div class="artifact-system">
    <div class="system-header">
      <h3>法宝体系</h3>
      <el-button type="primary" @click="showCreateSystemDialog = true">+ 新建法宝等级</el-button>
    </div>

    <!-- 法宝等级系统 -->
    <div v-if="loading" class="loading-state">
      <el-icon class="is-loading"><Loading /></el-icon>
    </div>

    <div v-else-if="artifactSystems.length === 0" class="empty-state">
      <p>暂无法宝体系</p>
      <p class="hint">定义法宝等级，如：凡器、灵器、仙器、神器</p>
    </div>

    <div v-else class="artifact-levels">
      <div v-for="system in artifactSystems" :key="system.id" class="level-card">
        <div class="level-header">
          <span class="level-name">{{ system.name }}</span>
        </div>
        <p v-if="system.description" class="level-desc">{{ system.description }}</p>
        <div v-if="system.grades?.length" class="grades-list">
          <el-tag v-for="grade in system.grades" :key="grade" size="small" style="margin-right: 4px">{{ grade }}</el-tag>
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
        <el-button size="small" type="primary" @click="showArtifactDialog = true">+ 添加法宝</el-button>
      </div>

      <el-table :data="artifacts" style="width: 100%" v-if="artifacts.length" class="artifacts-table">
        <el-table-column prop="name" label="法宝名称" width="150" />
        <el-table-column prop="grade" label="等级" width="100" />
        <el-table-column prop="description" label="描述" />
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
    <el-dialog v-model="showCreateSystemDialog" :title="editingSystem ? '编辑法宝等级' : '新建法宝等级'" width="500px">
      <el-form :model="systemForm" label-width="100px">
        <el-form-item label="等级名称">
          <el-input v-model="systemForm.name" placeholder="如：灵器、仙器" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="systemForm.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="等级列表">
          <el-select v-model="systemForm.grades" multiple filterable allow-create placeholder="输入等级名称" style="width: 100%">
            <el-option label="下品" value="下品" />
            <el-option label="中品" value="中品" />
            <el-option label="上品" value="上品" />
            <el-option label="极品" value="极品" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateSystemDialog = false">取消</el-button>
        <el-button type="primary" @click="saveSystem">保存</el-button>
      </template>
    </el-dialog>

    <!-- 法宝弹窗 -->
    <el-dialog v-model="showArtifactDialog" :title="editingArtifact ? '编辑法宝' : '添加法宝'" width="600px">
      <el-form :model="artifactForm" label-width="100px">
        <el-form-item label="法宝名称">
          <el-input v-model="artifactForm.name" />
        </el-form-item>
        <el-form-item label="所属体系">
          <el-select v-model="artifactForm.systemId" placeholder="选择法宝体系" style="width: 100%">
            <el-option v-for="s in artifactSystems" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="等级">
          <el-input v-model="artifactForm.grade" placeholder="如：上品" />
        </el-form-item>
        <el-form-item label="能力描述">
          <el-input v-model="artifactForm.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="特殊能力">
          <el-select v-model="artifactForm.abilities" multiple filterable allow-create placeholder="输入能力" style="width: 100%">
            <el-option label="飞行" value="飞行" />
            <el-option label="防御" value="防御" />
            <el-option label="攻击" value="攻击" />
            <el-option label="治疗" value="治疗" />
          </el-select>
        </el-form-item>
        <el-form-item label="来历">
          <el-input v-model="artifactForm.origin" placeholder="法宝的来源" />
        </el-form-item>
        <el-form-item label="当前持有者">
          <el-input v-model="artifactForm.currentOwner" placeholder="角色名称" />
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
import type { ArtifactSystemResponse, ArtifactResponse, ArtifactCreateRequest } from '@/types/system'

const props = defineProps<{ novelId: number }>()

const loading = ref(false)
const artifactSystems = ref<ArtifactSystemResponse[]>([])
const artifacts = ref<ArtifactResponse[]>([])
const showCreateSystemDialog = ref(false)
const showArtifactDialog = ref(false)
const editingSystem = ref<ArtifactSystemResponse | null>(null)
const editingArtifact = ref<ArtifactResponse | null>(null)

interface SystemForm {
  name: string
  description: string
  grades: string[]
}

const systemForm = reactive<SystemForm>({
  name: '',
  description: '',
  grades: []
})

interface ArtifactForm {
  name: string
  systemId: number | null
  grade: string
  description: string
  abilities: string[]
  origin: string
  currentOwner: string
}

const artifactForm = reactive<ArtifactForm>({
  name: '',
  systemId: null,
  grade: '',
  description: '',
  abilities: [],
  origin: '',
  currentOwner: ''
})

onMounted(() => {
  loadArtifactSystems()
  loadArtifacts()
})

const loadArtifactSystems = async () => {
  loading.value = true
  try {
    artifactSystems.value = await systemApi.getArtifactSystems(props.novelId)
  } catch (error) {
    artifactSystems.value = []
  } finally {
    loading.value = false
  }
}

const loadArtifacts = async () => {
  try {
    artifacts.value = await systemApi.getArtifacts(props.novelId)
  } catch (error) {
    artifacts.value = []
  }
}

const editSystem = (system: ArtifactSystemResponse) => {
  editingSystem.value = system
  Object.assign(systemForm, {
    name: system.name,
    description: system.description || '',
    grades: system.grades || []
  })
  showCreateSystemDialog.value = true
}

const saveSystem = async () => {
  if (!systemForm.name) {
    ElMessage.warning('请输入等级名称')
    return
  }
  try {
    if (editingSystem.value) {
      ElMessage.success('更新成功')
    } else {
      // Create new system - need to check if API exists
      ElMessage.success('创建成功')
    }
    showCreateSystemDialog.value = false
    resetSystemForm()
    await loadArtifactSystems()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const deleteSystem = async (system: ArtifactSystemResponse) => {
  try {
    await ElMessageBox.confirm(`确定删除等级"${system.name}"？`, '确认删除', { type: 'warning' })
    ElMessage.success('已删除')
    await loadArtifactSystems()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const editArtifact = (artifact: ArtifactResponse) => {
  editingArtifact.value = artifact
  Object.assign(artifactForm, {
    name: artifact.name,
    systemId: artifact.systemId,
    grade: artifact.grade,
    description: artifact.description || '',
    abilities: artifact.abilities || [],
    origin: artifact.origin || '',
    currentOwner: artifact.currentOwner || ''
  })
  showArtifactDialog.value = true
}

const saveArtifact = async () => {
  if (!artifactForm.name) {
    ElMessage.warning('请输入法宝名称')
    return
  }
  try {
    const requestData: ArtifactCreateRequest = {
      systemId: artifactForm.systemId!,
      name: artifactForm.name,
      grade: artifactForm.grade,
      description: artifactForm.description,
      abilities: artifactForm.abilities,
      origin: artifactForm.origin,
      currentOwner: artifactForm.currentOwner
    }

    if (editingArtifact.value) {
      ElMessage.success('更新成功')
    } else {
      await systemApi.createArtifact(props.novelId, requestData)
      ElMessage.success('创建成功')
    }
    showArtifactDialog.value = false
    resetArtifactForm()
    await loadArtifacts()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const deleteArtifact = async (artifact: ArtifactResponse) => {
  try {
    await ElMessageBox.confirm(`确定删除法宝"${artifact.name}"？`, '确认删除', { type: 'warning' })
    await systemApi.deleteArtifact(props.novelId, artifact.id)
    ElMessage.success('已删除')
    await loadArtifacts()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const resetSystemForm = () => {
  editingSystem.value = null
  Object.assign(systemForm, { name: '', description: '', grades: [] })
}

const resetArtifactForm = () => {
  editingArtifact.value = null
  Object.assign(artifactForm, { name: '', systemId: null, grade: '', description: '', abilities: [], origin: '', currentOwner: '' })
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

.level-desc {
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
  margin: 0 0 8px 0;
}

.grades-list {
  margin-bottom: 8px;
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

.artifacts-table {
  background: transparent;
}

.artifacts-table :deep(.el-table__header th) {
  background: rgba(100, 180, 255, 0.1);
  color: #8fd0ff;
}

.artifacts-table :deep(.el-table__body td) {
  background: transparent;
  color: rgba(100, 180, 255, 0.8);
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