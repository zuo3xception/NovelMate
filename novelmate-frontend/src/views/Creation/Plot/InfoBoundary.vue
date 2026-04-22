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
            角色{{ charId }}
          </span>
          <span v-if="!b.knownTo?.length" class="no-data">无</span>
        </div>
        <div v-if="b.restrictions" class="restrictions">
          <span class="label">限制条件:</span> {{ b.restrictions }}
        </div>
        <div v-if="b.shares?.length" class="shares-section">
          <div class="label">信息分享记录:</div>
          <div class="shares-list">
            <div v-for="s in b.shares" :key="s.id" class="share-item">
              角色{{ s.fromCharacterId }} → 角色{{ s.toCharacterId }}
              <span v-if="s.chapterId">(章节{{ s.chapterId }})</span>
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
        <el-form-item label="知情者ID">
          <el-input v-model="knownToInput" placeholder="用逗号分隔角色ID" />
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
import type { InfoBoundaryResponse, InfoBoundaryCreateRequest } from '@/types/plot'

const props = defineProps<{ novelId: number }>()

const loading = ref(false)
const boundaries = ref<InfoBoundaryResponse[]>([])
const showCreateDialog = ref(false)
const editingBoundary = ref<InfoBoundaryResponse | null>(null)
const formRef = ref()
const knownToInput = ref('')

const boundaryForm = reactive<InfoBoundaryCreateRequest>({
  name: '',
  description: '',
  infoType: 'SECRET',
  knownTo: [],
  restrictions: ''
})

onMounted(() => loadBoundaries())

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

const editBoundary = (b: InfoBoundaryResponse) => {
  editingBoundary.value = b
  Object.assign(boundaryForm, {
    name: b.name,
    description: b.description,
    infoType: b.infoType,
    knownTo: b.knownTo || [],
    restrictions: b.restrictions || ''
  })
  knownToInput.value = (b.knownTo || []).join(', ')
  showCreateDialog.value = true
}

const saveBoundary = async () => {
  if (!boundaryForm.name) {
    ElMessage.warning('请输入边界名称')
    return
  }
  try {
    boundaryForm.knownTo = knownToInput.value.split(',').map(s => parseInt(s.trim())).filter(n => !isNaN(n))
    if (editingBoundary.value) {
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
  knownToInput.value = ''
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

.no-data {
  color: rgba(100, 180, 255, 0.4);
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