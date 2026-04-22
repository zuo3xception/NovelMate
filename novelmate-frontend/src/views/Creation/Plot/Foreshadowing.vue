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
              <span class="value">{{ fs.plantChapterId ? `章节${fs.plantChapterId}` : '未设置' }}</span>
            </div>
            <div class="reveal-info">
              <span class="label">揭示章节:</span>
              <span class="value">{{ fs.revealChapterId ? `章节${fs.revealChapterId}` : '未设置' }}</span>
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
    <div v-else class="matrix-view">
      <div v-if="matrixLoading" class="loading-state">
        <el-icon class="is-loading"><Loading /></el-icon>
      </div>
      <div v-else-if="matrixData" class="matrix-container">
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
              <span v-if="getCellStatus(fs.id, ch.id)" :class="['status-dot', getCellStatus(fs.id, ch.id)!]"></span>
            </div>
          </div>
        </div>

        <div class="matrix-legend">
          <span class="legend-item"><span class="status-dot PLANTED"></span> 已埋设</span>
          <span class="legend-item"><span class="status-dot HINTED"></span> 已暗示</span>
          <span class="legend-item"><span class="status-dot REVEALED"></span> 已揭示</span>
        </div>
      </div>
      <div v-else class="empty-state">
        <p>暂无矩阵数据</p>
        <el-button type="primary" @click="loadMatrix">加载矩阵</el-button>
      </div>
    </div>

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
          <el-input v-model.number="fsForm.plantChapterId" placeholder="章节ID" type="number" />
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
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { plotApi } from '@/api/plot'
import type { ForeshadowingResponse, ForeshadowingCreateRequest, ForeshadowingMatrixResponse, ForeshadowingStatus } from '@/types/plot'

const props = defineProps<{ novelId: number }>()

const loading = ref(false)
const matrixLoading = ref(false)
const foreshadowings = ref<ForeshadowingResponse[]>([])
const matrixData = ref<ForeshadowingMatrixResponse | null>(null)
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

watch(viewMode, (val) => {
  if (val === 'matrix' && !matrixData.value) {
    loadMatrix()
  }
})

onMounted(() => loadForeshadowings())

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

const editForeshadowing = (fs: ForeshadowingResponse) => {
  editingFs.value = fs
  Object.assign(fsForm, {
    title: fs.title,
    description: fs.description,
    plantChapterId: fs.plantChapterId || undefined,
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

const getCellStatus = (fsId: number, chId: number): ForeshadowingStatus | null => {
  if (!matrixData.value?.matrix) return null
  const key = `${fsId}-${chId}`
  return (matrixData.value.matrix as Record<string, ForeshadowingStatus>)[key] || null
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

/* Matrix View */
.matrix-container {
  background: rgba(100, 180, 255, 0.05);
  border-radius: 8px;
  padding: 16px;
  overflow-x: auto;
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
  white-space: nowrap;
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
  white-space: nowrap;
}

.matrix-cell {
  width: 60px;
  height: 28px;
  flex-shrink: 0;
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

.status-dot.PLANTED {
  background: #67c23a;
}

.status-dot.HINTED {
  background: #e6a23c;
}

.status-dot.REVEALED {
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