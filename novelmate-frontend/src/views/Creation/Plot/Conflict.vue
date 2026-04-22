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
      <div v-for="conflict in filteredConflicts" :key="conflict.id" class="conflict-card" :class="{ resolved: conflict.status === 'RESOLVED' }">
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
          <el-button size="small" @click="editConflict(conflict)">编辑</el-button>
          <el-button
            v-if="conflict.status !== 'RESOLVED'"
            size="small"
            type="success"
            @click="resolveConflict(conflict)"
          >
            解决
          </el-button>
          <el-button size="small" type="danger" @click="deleteConflict(conflict)">删除</el-button>
        </div>
      </div>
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
import type { PlotConflictResponse, PlotConflictCreateRequest, ConflictStatus, ConflictType } from '@/types/plot'

const props = defineProps<{ novelId: number }>()

const loading = ref(false)
const conflicts = ref<PlotConflictResponse[]>([])
const statusFilter = ref<ConflictStatus | ''>('')
const showCreateDialog = ref(false)
const editingConflict = ref<PlotConflictResponse | null>(null)
const formRef = ref()

const conflictForm = reactive<PlotConflictCreateRequest>({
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

onMounted(() => loadConflicts())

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

const editConflict = (conflict: PlotConflictResponse) => {
  editingConflict.value = conflict
  Object.assign(conflictForm, {
    title: conflict.title,
    type: conflict.type,
    description: conflict.description,
    intensity: conflict.intensity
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
  Object.assign(conflictForm, { title: '', type: 'INTERPERSONAL', description: '', intensity: 5 })
}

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