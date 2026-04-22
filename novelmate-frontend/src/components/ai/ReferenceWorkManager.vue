<template>
  <div class="reference-work-manager">
    <div class="manager-header">
      <el-button type="primary" size="small" @click="showCreateDialog = true">+ 添加作品</el-button>
    </div>

    <el-table :data="works" style="width: 100%">
      <el-table-column prop="title" label="作品名称" width="150" />
      <el-table-column prop="author" label="作者" width="100" />
      <el-table-column prop="genre" label="类型" width="80" />
      <el-table-column label="风格特征">
        <template #default="{ row }">
          <el-tag v-for="f in row.styleFeatures?.slice(0, 3)" :key="f" size="small" style="margin-right: 4px">{{ f }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="80">
        <template #default="{ row }">
          <el-button type="danger" size="small" @click="deleteWork(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 添加作品弹窗 -->
    <el-dialog v-model="showCreateDialog" title="添加参考作品" width="500px">
      <el-form :model="workForm" ref="formRef" label-width="80px">
        <el-form-item label="作品名称" prop="title">
          <el-input v-model="workForm.title" />
        </el-form-item>
        <el-form-item label="作者">
          <el-input v-model="workForm.author" />
        </el-form-item>
        <el-form-item label="类型">
          <el-input v-model="workForm.genre" />
        </el-form-item>
        <el-form-item label="风格特征">
          <el-select v-model="workForm.styleFeatures" multiple filterable allow-create placeholder="输入风格标签" style="width: 100%">
            <el-option label="简洁明快" value="简洁明快" />
            <el-option label="华丽辞藻" value="华丽辞藻" />
            <el-option label="幽默诙谐" value="幽默诙谐" />
            <el-option label="严肃深沉" value="严肃深沉" />
          </el-select>
        </el-form-item>
        <el-form-item label="示例文本">
          <el-input v-model="workForm.sampleText" type="textarea" :rows="4" placeholder="粘贴一段代表性文字" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="createWork">添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { aiApi } from '@/api/ai'
import type { ReferenceWorkResponse, ReferenceWorkCreateRequest } from '@/types/ai'

const emit = defineEmits<{ refresh: [] }>()

const works = ref<ReferenceWorkResponse[]>([])
const showCreateDialog = ref(false)
const formRef = ref()

const workForm = reactive<ReferenceWorkCreateRequest>({
  title: '',
  author: '',
  genre: '',
  styleFeatures: [],
  sampleText: ''
})

onMounted(() => loadWorks())

const loadWorks = async () => {
  try {
    works.value = await aiApi.listReferenceWorks()
  } catch (error) {
    works.value = []
  }
}

const createWork = async () => {
  if (!workForm.title || !workForm.sampleText) {
    ElMessage.warning('请填写作品名称和示例文本')
    return
  }
  try {
    await aiApi.createReferenceWork(workForm)
    ElMessage.success('添加成功')
    showCreateDialog.value = false
    resetForm()
    await loadWorks()
    emit('refresh')
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

const deleteWork = async (work: ReferenceWorkResponse) => {
  try {
    await ElMessageBox.confirm(`确定删除"${work.title}"？`, '确认删除', { type: 'warning' })
    await aiApi.deleteReferenceWork(work.id)
    ElMessage.success('已删除')
    await loadWorks()
    emit('refresh')
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const resetForm = () => {
  Object.assign(workForm, { title: '', author: '', genre: '', styleFeatures: [], sampleText: '' })
}
</script>

<style scoped>
.reference-work-manager {
  padding: 16px;
}

.manager-header {
  margin-bottom: 16px;
}
</style>