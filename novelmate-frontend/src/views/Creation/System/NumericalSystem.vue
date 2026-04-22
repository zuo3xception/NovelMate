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

interface AttributeForm {
  name: string
  type: 'NUMBER' | 'PERCENTAGE' | 'CALCULATED'
  baseValue: number
  maxValue: number
  growthFormula: string
  description: string
}

const attrForm = reactive<AttributeForm>({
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
    attributes.value = await systemApi.getAttributes(props.novelId)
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
    type: (attr as any).type || 'NUMBER',
    baseValue: (attr as any).baseValue || attr.defaultValue || 0,
    maxValue: attr.maxValue,
    growthFormula: (attr as any).growthFormula || '',
    description: attr.description || ''
  })
  showCreateDialog.value = true
}

const saveAttribute = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  try {
    const requestData: SystemAttributeCreateRequest = {
      name: attrForm.name,
      displayName: attrForm.name,
      description: attrForm.description,
      minValue: 0,
      maxValue: attrForm.maxValue,
      defaultValue: attrForm.baseValue,
      unit: attrForm.type === 'PERCENTAGE' ? '%' : ''
    }

    if (editingAttr.value) {
      await systemApi.updateAttribute(props.novelId, editingAttr.value.id, requestData)
      ElMessage.success('更新成功')
    } else {
      await systemApi.createAttribute(props.novelId, requestData)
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
    await systemApi.deleteAttribute(props.novelId, attr.id)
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