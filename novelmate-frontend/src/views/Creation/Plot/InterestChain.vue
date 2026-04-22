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
  display: inline-block;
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