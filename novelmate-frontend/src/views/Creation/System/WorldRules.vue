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
          <el-tag :type="getCategoryType(rule.category)">{{ getCategoryText(rule.category) }}</el-tag>
        </div>
        <p class="rule-desc">{{ rule.description }}</p>
        <div v-if="rule.exceptions" class="rule-exceptions">
          <span class="label">例外情况:</span>
          <span class="value">{{ rule.exceptions }}</span>
        </div>
        <div v-if="rule.examples" class="rule-examples">
          <span class="label">示例:</span>
          <span class="value">{{ rule.examples }}</span>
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
        <el-form-item label="规则类别" prop="category">
          <el-select v-model="ruleForm.category" style="width: 100%">
            <el-option label="因果法则" value="CAUSALITY" />
            <el-option label="自然法则" value="NATURAL" />
            <el-option label="道德法则" value="MORAL" />
            <el-option label="力量法则" value="POWER" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="规则描述">
          <el-input v-model="ruleForm.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="例外情况">
          <el-input v-model="ruleForm.exceptions" placeholder="规则的例外条件" />
        </el-form-item>
        <el-form-item label="示例">
          <el-input v-model="ruleForm.examples" type="textarea" :rows="2" placeholder="规则应用的具体示例" />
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
import type { WorldRuleResponse, WorldRuleCreateRequest } from '@/types/system'

const props = defineProps<{ novelId: number }>()

const loading = ref(false)
const rules = ref<WorldRuleResponse[]>([])
const showCreateDialog = ref(false)
const editingRule = ref<WorldRuleResponse | null>(null)
const formRef = ref()

interface RuleForm {
  name: string
  category: string
  description: string
  exceptions: string
  examples: string
}

const ruleForm = reactive<RuleForm>({
  name: '',
  category: 'OTHER',
  description: '',
  exceptions: '',
  examples: ''
})

const ruleRules = {
  name: [{ required: true, message: '请输入规则名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择规则类别', trigger: 'change' }]
}

onMounted(() => loadRules())

const loadRules = async () => {
  loading.value = true
  try {
    rules.value = await systemApi.getWorldRules(props.novelId)
  } catch (error) {
    rules.value = []
  } finally {
    loading.value = false
  }
}

const editRule = (rule: WorldRuleResponse) => {
  editingRule.value = rule
  Object.assign(ruleForm, {
    name: rule.name,
    category: rule.category,
    description: rule.description || '',
    exceptions: rule.exceptions || '',
    examples: rule.examples || ''
  })
  showCreateDialog.value = true
}

const saveRule = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  try {
    const requestData: WorldRuleCreateRequest = {
      name: ruleForm.name,
      category: ruleForm.category,
      description: ruleForm.description,
      exceptions: ruleForm.exceptions,
      examples: ruleForm.examples
    }

    if (editingRule.value) {
      await systemApi.updateWorldRule(props.novelId, editingRule.value.id, requestData)
      ElMessage.success('更新成功')
    } else {
      await systemApi.createWorldRule(props.novelId, requestData)
      ElMessage.success('创建成功')
    }
    showCreateDialog.value = false
    resetForm()
    await loadRules()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const deleteRule = async (rule: WorldRuleResponse) => {
  try {
    await ElMessageBox.confirm(`确定删除规则"${rule.name}"？`, '确认删除', { type: 'warning' })
    await systemApi.deleteWorldRule(props.novelId, rule.id)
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
    category: 'OTHER',
    description: '',
    exceptions: '',
    examples: ''
  })
}

const getCategoryText = (category: string) => {
  const map: Record<string, string> = {
    CAUSALITY: '因果法则',
    NATURAL: '自然法则',
    MORAL: '道德法则',
    POWER: '力量法则',
    OTHER: '其他'
  }
  return map[category] || category
}

const getCategoryType = (category: string) => {
  const map: Record<string, string> = {
    CAUSALITY: 'danger',
    NATURAL: 'warning',
    MORAL: 'success',
    POWER: 'info',
    OTHER: ''
  }
  return map[category] || ''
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

.rule-exceptions, .rule-examples {
  font-size: 13px;
  margin-bottom: 8px;
}

.rule-exceptions .label, .rule-examples .label {
  color: rgba(100, 180, 255, 0.6);
  margin-right: 8px;
}

.rule-exceptions .value, .rule-examples .value {
  color: rgba(100, 180, 255, 0.85);
}

.rule-actions {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}
</style>