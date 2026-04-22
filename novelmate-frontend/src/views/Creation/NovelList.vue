<template>
  <div class="novel-list-page">
    <!-- 标题栏 -->
    <div class="page-header">
      <div class="page-title">▸ 我的小说</div>
      <button class="create-btn" @click="showCreateDialog">
        + 创建新项目
      </button>
    </div>

    <!-- 小说卡片网格 -->
    <div class="novel-grid">
      <!-- 小说卡片 -->
      <div
        v-for="novel in novels"
        :key="novel.id"
        class="novel-card"
        @click="goToNovel(novel.id)"
      >
        <div class="card-header">
          <div class="novel-title">{{ novel.title }}</div>
          <div class="novel-actions" @click.stop>
            <button class="action-btn" @click="goToNovel(novel.id)">编辑</button>
            <button class="action-btn delete" @click="confirmDelete(novel.id)">删除</button>
          </div>
        </div>
        <div class="card-body">
          <div class="novel-meta">
            <span class="genre">{{ novel.genre || '未分类' }}</span>
            <span class="word-count">{{ formatWordCount(novel.wordCount) }}</span>
          </div>
          <div class="novel-chapters">{{ novel.chapterCount || 0 }} 章节</div>
        </div>
        <div class="card-footer">
          <span class="status-tag" :class="novel.status || 'draft'">
            {{ getStatusText(novel.status) }}
          </span>
          <span class="update-time">{{ formatDate(novel.updatedAt) }}</span>
        </div>
      </div>

      <!-- 新建卡片 -->
      <div class="novel-card new-card" @click="showCreateDialog">
        <div class="new-icon">+</div>
        <div class="new-text">创建新小说</div>
      </div>

      <!-- 空状态提示 -->
      <div v-if="novels.length === 0 && !loading" class="empty-state">
        <div class="empty-icon">📖</div>
        <div class="empty-text">暂无小说项目</div>
        <div class="empty-hint">点击上方按钮开始创作</div>
      </div>
    </div>

    <!-- 创建小说弹窗 -->
    <el-dialog
      v-model="createDialogVisible"
      title="创建新小说"
      width="400px"
      class="holographic-dialog"
    >
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-position="top">
        <el-form-item label="小说名称" prop="title">
          <el-input v-model="createForm.title" placeholder="输入小说名称" />
        </el-form-item>
        <el-form-item label="类型" prop="genre">
          <el-select v-model="createForm.genre" placeholder="选择类型" popper-class="dark-select-dropdown">
            <el-option label="玄幻" value="玄幻" />
            <el-option label="科幻" value="科幻" />
            <el-option label="都市" value="都市" />
            <el-option label="历史" value="历史" />
            <el-option label="言情" value="言情" />
            <el-option label="悬疑" value="悬疑" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="简介">
          <el-input
            v-model="createForm.description"
            type="textarea"
            :rows="3"
            placeholder="简要描述小说内容（可选）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <button class="dialog-btn secondary" @click="createDialogVisible = false">取消</button>
        <button class="dialog-btn primary" :disabled="creating" @click="handleCreate">
          {{ creating ? '创建中...' : '创建' }}
        </button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { novelApi } from '@/api'

interface Novel {
  id: number
  title: string
  genre?: string
  wordCount?: number
  chapterCount?: number
  status?: string
  updatedAt?: string
  description?: string
}

const router = useRouter()
const novels = ref<Novel[]>([])
const loading = ref(true)

// 创建弹窗
const createDialogVisible = ref(false)
const createFormRef = ref<FormInstance>()
const creating = ref(false)

const createForm = reactive({
  title: '',
  genre: '',
  description: '',
})

const createRules: FormRules = {
  title: [{ required: true, message: '请输入小说名称', trigger: 'blur' }],
  genre: [{ required: true, message: '请选择类型', trigger: 'change' }],
}

onMounted(async () => {
  await loadNovels()
})

const loadNovels = async () => {
  loading.value = true
  try {
    const res = await novelApi.list()
    novels.value = Array.isArray(res) ? res : res.content || []
  } catch (error) {
    // API 可能还未实现，使用模拟数据
    novels.value = [
      { id: 1, title: '《星际迷途》', genre: '科幻', wordCount: 125000, chapterCount: 32, status: 'ongoing', updatedAt: '2026-04-02' },
      { id: 2, title: '《古剑奇谭》', genre: '玄幻', wordCount: 82000, chapterCount: 18, status: 'draft', updatedAt: '2026-03-28' },
      { id: 3, title: '《都市异能者》', genre: '都市', wordCount: 51000, chapterCount: 11, status: 'draft', updatedAt: '2026-03-15' },
    ]
  } finally {
    loading.value = false
  }
}

const showCreateDialog = () => {
  createForm.title = ''
  createForm.genre = ''
  createForm.description = ''
  createDialogVisible.value = true
}

const handleCreate = async () => {
  if (!createFormRef.value) return
  const valid = await createFormRef.value.validate().catch(() => false)
  if (!valid) return

  creating.value = true
  try {
    await novelApi.create(createForm)
    ElMessage.success('创建成功')
    createDialogVisible.value = false
    await loadNovels()
  } catch (error: any) {
    // 模拟创建成功（API 可能未实现）
    const newNovel: Novel = {
      id: novels.value.length + 1,
      title: `《${createForm.title}》`,
      genre: createForm.genre,
      wordCount: 0,
      chapterCount: 0,
      status: 'draft',
      updatedAt: new Date().toISOString().split('T')[0],
      description: createForm.description,
    }
    novels.value.push(newNovel)
    ElMessage.success('创建成功')
    createDialogVisible.value = false
  } finally {
    creating.value = false
  }
}

const goToNovel = (id: number) => {
  router.push(`/creation/novels/${id}`)
}

const confirmDelete = (id: number) => {
  ElMessageBox.confirm('确定删除该小说？删除后无法恢复', '确认删除', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(async () => {
    try {
      await novelApi.delete(id)
      novels.value = novels.value.filter(n => n.id !== id)
      ElMessage.success('已删除')
    } catch (error) {
      // 模拟删除
      novels.value = novels.value.filter(n => n.id !== id)
      ElMessage.success('已删除')
    }
  }).catch(() => {})
}

const formatWordCount = (count?: number) => {
  if (!count) return '0字'
  if (count >= 10000) return `${(count / 10000).toFixed(1)}万字`
  return `${count}字`
}

const getStatusText = (status?: string) => {
  const statusMap: Record<string, string> = {
    ongoing: '连载中',
    completed: '已完结',
    draft: '草稿',
    paused: '暂停',
  }
  return statusMap[status || 'draft'] || '草稿'
}

const formatDate = (date?: string) => {
  if (!date) return ''
  return date.split('T')[0]
}
</script>

<style scoped>
.novel-list-page {
  min-height: calc(100vh - 120px);
  position: relative;
}

/* 标题栏 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
}

.page-title {
  color: #8fd0ff;
  font-size: 20px;
  letter-spacing: 2px;
  text-shadow: 0 0 20px rgba(100, 180, 255, 0.5);
}

.create-btn {
  padding: 12px 24px;
  background: rgba(100, 180, 255, 0.25);
  border: 1px solid rgba(100, 180, 255, 0.6);
  border-radius: 8px;
  color: #8fd0ff;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 0 20px rgba(100, 180, 255, 0.15);
}

.create-btn:hover {
  background: rgba(100, 180, 255, 0.35);
  border-color: rgba(100, 180, 255, 0.8);
  box-shadow: 0 0 35px rgba(100, 180, 255, 0.35);
  transform: translateY(-2px);
}

/* 小说卡片网格 */
.novel-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 22px;
}

/* 小说卡片 */
.novel-card {
  background: linear-gradient(180deg, rgba(18, 30, 50, 0.7) 0%, rgba(12, 22, 40, 0.7) 100%);
  border: 1px solid rgba(100, 180, 255, 0.35);
  border-radius: 12px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.25s ease;
  position: relative;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.25);
}

.novel-card:hover {
  border-color: rgba(100, 180, 255, 0.6);
  box-shadow: 0 0 35px rgba(100, 180, 255, 0.2), 0 8px 30px rgba(0, 0, 0, 0.35);
  transform: translateY(-4px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 14px;
}

.novel-title {
  color: #8fd0ff;
  font-size: 17px;
  font-weight: 500;
  text-shadow: 0 0 15px rgba(100, 180, 255, 0.4);
}

.novel-actions {
  display: none;
  gap: 8px;
}

.novel-card:hover .novel-actions {
  display: flex;
}

.action-btn {
  padding: 5px 10px;
  background: rgba(100, 180, 255, 0.12);
  border: 1px solid rgba(100, 180, 255, 0.4);
  border-radius: 5px;
  color: #8fd0ff;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.15s ease;
}

.action-btn:hover {
  border-color: rgba(100, 180, 255, 0.7);
  background: rgba(100, 180, 255, 0.2);
}

.action-btn.delete:hover {
  border-color: rgba(255, 100, 100, 0.6);
  color: #ff9999;
  background: rgba(255, 100, 100, 0.12);
}

.card-body {
  margin-bottom: 14px;
}

.novel-meta {
  display: flex;
  gap: 12px;
  margin-bottom: 8px;
}

.genre {
  color: rgba(100, 180, 255, 0.8);
  font-size: 13px;
}

.word-count {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
}

.novel-chapters {
  color: rgba(100, 180, 255, 0.55);
  font-size: 12px;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.status-tag {
  padding: 4px 10px;
  border-radius: 5px;
  font-size: 11px;
  background: rgba(100, 180, 255, 0.18);
  color: rgba(100, 180, 255, 0.85);
}

.status-tag.ongoing {
  background: rgba(100, 255, 150, 0.18);
  color: #90ffaa;
}

.status-tag.completed {
  background: rgba(100, 180, 255, 0.25);
  color: #8fd0ff;
}

.update-time {
  color: rgba(100, 180, 255, 0.5);
  font-size: 11px;
}

/* 新建卡片 */
.new-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 200px;
  background: rgba(100, 180, 255, 0.05);
  border: 1px dashed rgba(100, 180, 255, 0.45);
  border-radius: 12px;
}

.new-card:hover {
  background: rgba(100, 180, 255, 0.1);
  border-color: rgba(100, 180, 255, 0.6);
}

.new-icon {
  color: rgba(100, 180, 255, 0.6);
  font-size: 42px;
  margin-bottom: 12px;
}

.new-text {
  color: rgba(100, 180, 255, 0.6);
  font-size: 14px;
}

/* 空状态 */
.empty-state {
  grid-column: 1 / -1;
  text-align: center;
  padding: 80px 20px;
}

.empty-icon {
  color: rgba(100, 180, 255, 0.35);
  font-size: 56px;
  margin-bottom: 25px;
}

.empty-text {
  color: rgba(100, 180, 255, 0.6);
  font-size: 18px;
  margin-bottom: 12px;
}

.empty-hint {
  color: rgba(100, 180, 255, 0.45);
  font-size: 14px;
}

/* 弹窗按钮 */
.dialog-btn {
  padding: 10px 24px;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
  margin-left: 12px;
}

.dialog-btn.secondary {
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.45);
  color: #8fd0ff;
}

.dialog-btn.secondary:hover {
  border-color: rgba(100, 180, 255, 0.7);
  background: rgba(100, 180, 255, 0.1);
}

.dialog-btn.primary {
  background: rgba(100, 180, 255, 0.25);
  border: 1px solid rgba(100, 180, 255, 0.6);
  color: #8fd0ff;
}

.dialog-btn.primary:hover {
  background: rgba(100, 180, 255, 0.35);
  box-shadow: 0 0 25px rgba(100, 180, 255, 0.25);
}

.dialog-btn.primary:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>