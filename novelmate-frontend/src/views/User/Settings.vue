<template>
  <div class="user-settings-page">
    <header class="page-header">
      <h1>⚙️ 个人中心</h1>
      <p>管理你的账户、写作目标和AI配置</p>
    </header>

    <!-- 导航标签 -->
    <div class="settings-tabs">
      <button :class="{ active: activeTab === 'profile' }" @click="activeTab = 'profile'">
        👤 个人资料
      </button>
      <button :class="{ active: activeTab === 'goals' }" @click="activeTab = 'goals'">
        🎯 写作目标
      </button>
      <button :class="{ active: activeTab === 'llm' }" @click="activeTab = 'llm'">
        🤖 AI 配置
      </button>
      <button :class="{ active: activeTab === 'backup' }" @click="activeTab = 'backup'">
        💾 数据备份
      </button>
    </div>

    <!-- 个人资料 -->
    <div v-show="activeTab === 'profile'" class="tab-content">
      <div class="profile-section">
        <div class="profile-card">
          <div class="avatar-section">
            <div class="avatar">{{ userStore.user?.username?.charAt(0)?.toUpperCase() || 'U' }}</div>
            <div class="user-info">
              <h2>{{ userStore.user?.nickname || userStore.user?.username }}</h2>
              <p class="email">{{ userStore.user?.email }}</p>
              <span class="role-badge">{{ userStore.user?.role }}</span>
            </div>
          </div>

          <div class="stats-grid">
            <div class="stat-card">
              <span class="stat-value">{{ stats?.totalNovels || 0 }}</span>
              <span class="stat-label">小说作品</span>
            </div>
            <div class="stat-card">
              <span class="stat-value">{{ formatWordCount(stats?.totalWords) }}</span>
              <span class="stat-label">总字数</span>
            </div>
            <div class="stat-card">
              <span class="stat-value">{{ stats?.totalChapters || 0 }}</span>
              <span class="stat-label">章节总数</span>
            </div>
            <div class="stat-card">
              <span class="stat-value">{{ stats?.streakDays || 0 }}</span>
              <span class="stat-label">连续写作</span>
            </div>
          </div>
        </div>

        <div class="settings-card">
          <h3>修改资料</h3>
          <el-form :model="profileForm" label-position="top">
            <el-form-item label="昵称">
              <el-input v-model="profileForm.nickname" placeholder="输入昵称" />
            </el-form-item>
            <el-form-item>
              <button class="btn primary" @click="updateProfile">保存修改</button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>

    <!-- 写作目标 -->
    <div v-show="activeTab === 'goals'" class="tab-content">
      <div class="section-header">
        <h2>写作目标</h2>
        <button class="btn primary" @click="showGoalDialog = true">+ 新建目标</button>
      </div>

      <div v-if="goals.length === 0" class="empty-state">
        <p>暂无写作目标</p>
        <p class="hint">设置写作目标，帮助你保持创作动力</p>
      </div>

      <div v-else class="goals-list">
        <div v-for="goal in goals" :key="goal.id" class="goal-card">
          <div class="goal-header">
            <span class="goal-type" :class="goal.goalType.toLowerCase()">
              {{ getGoalTypeText(goal.goalType) }}
            </span>
            <span class="goal-status" :class="{ active: goal.isActive }">
              {{ goal.isActive ? '进行中' : '已暂停' }}
            </span>
          </div>
          <div class="goal-progress">
            <div class="progress-info">
              <span class="current">{{ goal.currentValue }}</span>
              <span class="separator">/</span>
              <span class="target">{{ goal.targetValue }}</span>
              <span class="unit">{{ getGoalUnit(goal.goalType) }}</span>
            </div>
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: getProgressPercent(goal) + '%' }"></div>
            </div>
          </div>
          <div class="goal-meta">
            <span>开始: {{ formatDate(goal.startDate) }}</span>
            <button class="btn-small danger" @click="deleteGoal(goal)">删除</button>
          </div>
        </div>
      </div>

      <!-- 新建目标弹窗 -->
      <el-dialog v-model="showGoalDialog" title="新建写作目标" width="400px">
        <el-form :model="goalForm" label-position="top">
          <el-form-item label="目标类型">
            <el-select v-model="goalForm.goalType" popper-class="dark-select-dropdown">
              <el-option label="每日字数" value="DAILY_WORDS" />
              <el-option label="每周章节数" value="WEEKLY_CHAPTERS" />
              <el-option label="每月字数" value="MONTHLY_WORDS" />
            </el-select>
          </el-form-item>
          <el-form-item label="目标值">
            <el-input-number v-model="goalForm.targetValue" :min="1" />
          </el-form-item>
        </el-form>
        <template #footer>
          <button class="btn secondary" @click="showGoalDialog = false">取消</button>
          <button class="btn primary" @click="createGoal">创建</button>
        </template>
      </el-dialog>
    </div>

    <!-- AI 配置 -->
    <div v-show="activeTab === 'llm'" class="tab-content">
      <div class="section-header">
        <h2>LLM 配置</h2>
        <button class="btn primary" @click="showLLMDialog = true">+ 添加配置</button>
      </div>

      <div class="llm-notice">
        <p>💡 配置你的 AI 模型 API 密钥，启用真实的 AI 生成功能</p>
      </div>

      <div v-if="llmConfigs.length === 0" class="empty-state">
        <p>暂无 LLM 配置</p>
        <p class="hint">添加你的 AI 模型配置，解锁完整 AI 功能</p>
      </div>

      <div v-else class="llm-list">
        <div v-for="config in llmConfigs" :key="config.id" class="llm-card" :class="{ default: config.isActive }">
          <div class="llm-header">
            <span class="llm-provider">{{ config.provider }}</span>
            <span class="llm-model">{{ config.modelName }}</span>
            <span v-if="config.isActive" class="default-badge">默认</span>
          </div>
          <div class="llm-details">
            <div class="detail-item">
              <span class="label">Temperature:</span>
              <span class="value">{{ config.temperature }}</span>
            </div>
            <div class="detail-item">
              <span class="label">Max Tokens:</span>
              <span class="value">{{ config.maxTokens }}</span>
            </div>
          </div>
          <div class="llm-actions">
            <button v-if="!config.isActive" class="btn-small" @click="setDefaultConfig(config)">设为默认</button>
            <button class="btn-small danger" @click="deleteConfig(config)">删除</button>
          </div>
        </div>
      </div>

      <!-- 新建LLM配置弹窗 -->
      <el-dialog v-model="showLLMDialog" title="添加 LLM 配置" width="500px">
        <el-form :model="llmForm" label-position="top">
          <el-form-item label="提供商">
            <el-select v-model="llmForm.provider" popper-class="dark-select-dropdown" @change="onProviderChange">
              <el-option label="OpenAI" value="openai" />
              <el-option label="Anthropic Claude" value="claude" />
              <el-option label="DeepSeek" value="deepseek" />
              <el-option label="阿里通义千问" value="tongyi" />
            </el-select>
          </el-form-item>
          <el-form-item label="模型">
            <el-select v-model="llmForm.modelName" popper-class="dark-select-dropdown">
              <el-option v-for="model in availableModels" :key="model" :label="model" :value="model" />
            </el-select>
          </el-form-item>
          <el-form-item label="API Key">
            <el-input v-model="llmForm.apiKey" type="password" placeholder="sk-..." show-password />
          </el-form-item>
          <el-form-item label="Base URL (可选)">
            <el-input v-model="llmForm.baseUrl" placeholder="自定义 API 端点" />
          </el-form-item>
          <div class="form-row">
            <el-form-item label="Temperature">
              <el-slider v-model="llmForm.temperature" :min="0" :max="1" :step="0.1" show-input />
            </el-form-item>
            <el-form-item label="Max Tokens">
              <el-input-number v-model="llmForm.maxTokens" :min="100" :max="32000" :step="100" />
            </el-form-item>
          </div>
        </el-form>
        <template #footer>
          <button class="btn secondary" @click="showLLMDialog = false">取消</button>
          <button class="btn primary" @click="createLLMConfig">添加</button>
        </template>
      </el-dialog>
    </div>

    <!-- 数据备份 -->
    <div v-show="activeTab === 'backup'" class="tab-content">
      <div class="section-header">
        <h2>数据备份</h2>
        <div class="header-actions">
          <button class="btn secondary" @click="exportAll">📥 导出全部</button>
          <button class="btn primary" @click="createBackup">💾 创建备份</button>
        </div>
      </div>

      <div v-if="backups.length === 0" class="empty-state">
        <p>暂无备份记录</p>
        <p class="hint">定期备份你的创作数据，防止数据丢失</p>
      </div>

      <div v-else class="backup-list">
        <div v-for="backup in backups" :key="backup.id" class="backup-card">
          <div class="backup-info">
            <span class="backup-name">{{ backup.filename }}</span>
            <span class="backup-meta">
              {{ formatFileSize(backup.fileSize) }} · {{ backup.novelCount }} 小说 · {{ backup.chapterCount }} 章节
            </span>
          </div>
          <div class="backup-status" :class="backup.status.toLowerCase()">
            {{ getBackupStatusText(backup.status) }}
          </div>
          <div class="backup-date">{{ formatDate(backup.createdAt) }}</div>
          <div class="backup-actions">
            <button class="btn-small" :disabled="backup.status !== 'COMPLETED'" @click="downloadBackup(backup)">下载</button>
            <button class="btn-small danger" @click="deleteBackup(backup)">删除</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { userApi } from '@/api/user'
import { useUserStore } from '@/stores/user'
import type {
  WritingGoalResponse,
  WritingGoalCreateRequest,
  LLMConfigResponse,
  LLMConfigCreateRequest,
  UserStatsResponse,
  UserBackupResponse,
} from '@/types'

const userStore = useUserStore()

// 导航
const activeTab = ref('profile')

// 个人资料
const stats = ref<UserStatsResponse | null>(null)
const profileForm = reactive({
  nickname: '',
})

// 写作目标
const goals = ref<WritingGoalResponse[]>([])
const showGoalDialog = ref(false)
const goalForm = reactive<WritingGoalCreateRequest>({
  goalType: 'DAILY_WORDS',
  targetValue: 1000,
})

// LLM配置
const llmConfigs = ref<LLMConfigResponse[]>([])
const showLLMDialog = ref(false)
const llmForm = reactive<LLMConfigCreateRequest>({
  provider: 'openai',
  modelName: 'gpt-4o',
  apiKey: '',
  baseUrl: '',
  temperature: 0.7,
  maxTokens: 4096,
})

// 备份
const backups = ref<UserBackupResponse[]>([])

// 可用模型列表
const availableModels = computed(() => {
  const models: Record<string, string[]> = {
    openai: ['gpt-4o', 'gpt-4o-mini', 'gpt-4-turbo', 'gpt-3.5-turbo'],
    claude: ['claude-3-5-sonnet-20241022', 'claude-3-opus-20240229', 'claude-3-haiku-20240307'],
    deepseek: ['deepseek-chat', 'deepseek-coder'],
    tongyi: ['qwen-turbo', 'qwen-plus', 'qwen-max'],
  }
  return models[llmForm.provider] || []
})

onMounted(() => {
  loadStats()
  loadGoals()
  loadLLMConfigs()
  loadBackups()
})

const loadStats = async () => {
  try {
    stats.value = await userApi.getUserStats()
  } catch (error) {
    stats.value = null
  }
}

const loadGoals = async () => {
  try {
    goals.value = await userApi.getWritingGoals()
  } catch (error) {
    goals.value = []
  }
}

const loadLLMConfigs = async () => {
  try {
    llmConfigs.value = await userApi.getLLMConfigs()
  } catch (error) {
    llmConfigs.value = []
  }
}

const loadBackups = async () => {
  try {
    backups.value = await userApi.getBackups()
  } catch (error) {
    backups.value = []
  }
}

const updateProfile = async () => {
  try {
    await userStore.updateProfile({ nickname: profileForm.nickname })
    ElMessage.success('资料已更新')
  } catch (error) {
    ElMessage.error('更新失败')
  }
}

const createGoal = async () => {
  try {
    await userApi.createWritingGoal(goalForm)
    ElMessage.success('目标已创建')
    showGoalDialog.value = false
    await loadGoals()
  } catch (error) {
    ElMessage.error('创建失败')
  }
}

const deleteGoal = async (goal: WritingGoalResponse) => {
  try {
    await ElMessageBox.confirm('确定删除此写作目标？', '确认删除', { type: 'warning' })
    await userApi.deleteWritingGoal(goal.id)
    ElMessage.success('已删除')
    await loadGoals()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const onProviderChange = () => {
  llmForm.modelName = availableModels.value[0] || ''
}

const createLLMConfig = async () => {
  if (!llmForm.apiKey) {
    ElMessage.warning('请输入 API Key')
    return
  }
  try {
    await userApi.createLLMConfig(llmForm)
    ElMessage.success('配置已添加')
    showLLMDialog.value = false
    await loadLLMConfigs()
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

const setDefaultConfig = async (config: LLMConfigResponse) => {
  try {
    await userApi.setDefaultLLMConfig(config.id)
    ElMessage.success('已设为默认')
    await loadLLMConfigs()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const deleteConfig = async (config: LLMConfigResponse) => {
  try {
    await ElMessageBox.confirm('确定删除此 LLM 配置？', '确认删除', { type: 'warning' })
    await userApi.deleteLLMConfig(config.id)
    ElMessage.success('已删除')
    await loadLLMConfigs()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const createBackup = async () => {
  try {
    ElMessage.info('正在创建备份...')
    await userApi.createBackup()
    ElMessage.success('备份已创建')
    await loadBackups()
  } catch (error) {
    ElMessage.error('备份失败')
  }
}

const downloadBackup = async (backup: UserBackupResponse) => {
  try {
    const blob = await userApi.downloadBackup(backup.id)
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = backup.filename
    a.click()
    window.URL.revokeObjectURL(url)
  } catch (error) {
    ElMessage.error('下载失败')
  }
}

const deleteBackup = async (backup: UserBackupResponse) => {
  try {
    await ElMessageBox.confirm('确定删除此备份？', '确认删除', { type: 'warning' })
    await userApi.deleteBackup(backup.id)
    ElMessage.success('已删除')
    await loadBackups()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const exportAll = async () => {
  try {
    const blob = await userApi.exportAllNovels()
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `novels_${new Date().toISOString().slice(0, 10)}.zip`
    a.click()
    window.URL.revokeObjectURL(url)
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

// 工具函数
const formatWordCount = (count?: number) => {
  if (!count) return '0'
  if (count >= 10000) return `${(count / 10000).toFixed(1)}万`
  return count.toLocaleString()
}

const formatFileSize = (bytes: number) => {
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  return (bytes / 1024 / 1024).toFixed(1) + ' MB'
}

const formatDate = (date: string) => {
  return new Date(date).toLocaleDateString('zh-CN')
}

const getGoalTypeText = (type: string) => {
  const map: Record<string, string> = {
    DAILY_WORDS: '每日字数',
    WEEKLY_CHAPTERS: '每周章节',
    MONTHLY_WORDS: '每月字数',
  }
  return map[type] || type
}

const getGoalUnit = (type: string) => {
  const map: Record<string, string> = {
    DAILY_WORDS: '字',
    WEEKLY_CHAPTERS: '章',
    MONTHLY_WORDS: '字',
  }
  return map[type] || ''
}

const getProgressPercent = (goal: WritingGoalResponse) => {
  return Math.min((goal.currentValue / goal.targetValue) * 100, 100)
}

const getBackupStatusText = (status: string) => {
  const map: Record<string, string> = {
    PENDING: '处理中',
    COMPLETED: '已完成',
    FAILED: '失败',
  }
  return map[status] || status
}
</script>

<style scoped>
.user-settings-page {
  padding: 30px;
}

.page-header {
  margin-bottom: 30px;
}

.page-header h1 {
  color: #8fd0ff;
  font-size: 28px;
  margin: 0 0 10px 0;
}

.page-header p {
  color: rgba(100, 180, 255, 0.6);
  margin: 0;
}

/* 导航标签 */
.settings-tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 25px;
}

.settings-tabs button {
  padding: 12px 20px;
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.3);
  border-radius: 8px;
  color: rgba(100, 180, 255, 0.7);
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
}

.settings-tabs button:hover {
  border-color: rgba(100, 180, 255, 0.5);
  background: rgba(100, 180, 255, 0.1);
}

.settings-tabs button.active {
  background: rgba(100, 180, 255, 0.2);
  border-color: rgba(100, 180, 255, 0.5);
  color: #8fd0ff;
}

.tab-content {
  min-height: 400px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h2 {
  color: #8fd0ff;
  font-size: 18px;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 10px;
}

/* 按钮 */
.btn {
  padding: 10px 20px;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.btn.primary {
  background: rgba(100, 180, 255, 0.25);
  border: 1px solid rgba(100, 180, 255, 0.6);
  color: #8fd0ff;
}

.btn.secondary {
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.45);
  color: #8fd0ff;
}

.btn.primary:hover:not(:disabled) {
  background: rgba(100, 180, 255, 0.35);
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-small {
  padding: 6px 12px;
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.4);
  border-radius: 4px;
  color: #8fd0ff;
  cursor: pointer;
  font-size: 12px;
}

.btn-small.danger {
  border-color: rgba(255, 100, 100, 0.4);
  color: #ff8888;
}

/* 个人资料 */
.profile-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.profile-card {
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 12px;
  padding: 25px;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 25px;
}

.avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(100, 180, 255, 0.3), rgba(100, 180, 255, 0.6));
  display: flex;
  align-items: center;
  justify-content: center;
  color: #8fd0ff;
  font-size: 32px;
  font-weight: 600;
}

.user-info h2 {
  color: #8fd0ff;
  font-size: 24px;
  margin: 0 0 5px 0;
}

.user-info .email {
  color: rgba(100, 180, 255, 0.6);
  margin: 0 0 8px 0;
}

.role-badge {
  padding: 3px 10px;
  background: rgba(100, 255, 150, 0.2);
  border-radius: 4px;
  color: #90ffaa;
  font-size: 12px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 15px;
}

.stat-card {
  text-align: center;
  padding: 15px;
  background: rgba(100, 180, 255, 0.05);
  border-radius: 8px;
}

.stat-value {
  display: block;
  color: #8fd0ff;
  font-size: 28px;
  font-weight: 600;
  margin-bottom: 5px;
}

.stat-label {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
}

.settings-card {
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 12px;
  padding: 25px;
}

.settings-card h3 {
  color: #8fd0ff;
  font-size: 16px;
  margin: 0 0 20px 0;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: rgba(100, 180, 255, 0.05);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 12px;
}

.empty-state p {
  color: rgba(100, 180, 255, 0.7);
  margin: 0 0 5px 0;
}

.empty-state .hint {
  color: rgba(100, 180, 255, 0.5);
  font-size: 13px;
}

/* 写作目标 */
.goals-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.goal-card {
  padding: 20px;
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 10px;
}

.goal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.goal-type {
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 13px;
}

.goal-type.daily_words { background: rgba(100, 255, 150, 0.2); color: #90ffaa; }
.goal-type.weekly_chapters { background: rgba(255, 200, 100, 0.2); color: #ffc864; }
.goal-type.monthly_words { background: rgba(100, 180, 255, 0.2); }

.goal-status {
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
  background: rgba(100, 180, 255, 0.1);
  color: rgba(100, 180, 255, 0.6);
}

.goal-status.active {
  background: rgba(100, 255, 150, 0.15);
  color: #90ffaa;
}

.goal-progress {
  margin-bottom: 15px;
}

.progress-info {
  display: flex;
  align-items: baseline;
  gap: 5px;
  margin-bottom: 10px;
}

.progress-info .current { color: #8fd0ff; font-size: 24px; font-weight: 600; }
.progress-info .separator { color: rgba(100, 180, 255, 0.5); }
.progress-info .target { color: rgba(100, 180, 255, 0.7); font-size: 18px; }
.progress-info .unit { color: rgba(100, 180, 255, 0.5); font-size: 14px; }

.progress-bar {
  height: 8px;
  background: rgba(100, 180, 255, 0.1);
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, rgba(100, 180, 255, 0.4), rgba(100, 255, 150, 0.6));
  border-radius: 4px;
  transition: width 0.3s;
}

.goal-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: rgba(100, 180, 255, 0.5);
  font-size: 13px;
}

/* LLM 配置 */
.llm-notice {
  padding: 15px;
  background: rgba(100, 180, 255, 0.1);
  border-radius: 8px;
  margin-bottom: 20px;
}

.llm-notice p {
  color: rgba(100, 180, 255, 0.7);
  margin: 0;
  font-size: 14px;
}

.llm-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.llm-card {
  padding: 20px;
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 10px;
}

.llm-card.default {
  border-color: rgba(100, 255, 150, 0.4);
}

.llm-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 15px;
}

.llm-provider {
  padding: 4px 10px;
  background: rgba(100, 180, 255, 0.15);
  border-radius: 4px;
  color: #8fd0ff;
  font-size: 13px;
  font-weight: 500;
}

.llm-model {
  color: rgba(100, 180, 255, 0.7);
  font-size: 14px;
}

.default-badge {
  margin-left: auto;
  padding: 3px 8px;
  background: rgba(100, 255, 150, 0.15);
  border-radius: 4px;
  color: #90ffaa;
  font-size: 12px;
}

.llm-details {
  display: flex;
  gap: 20px;
  margin-bottom: 15px;
}

.detail-item {
  display: flex;
  gap: 5px;
  font-size: 13px;
}

.detail-item .label {
  color: rgba(100, 180, 255, 0.6);
}

.detail-item .value {
  color: #8fd0ff;
}

.llm-actions {
  display: flex;
  gap: 10px;
}

.form-row {
  display: flex;
  gap: 20px;
}

.form-row .el-form-item {
  flex: 1;
}

/* 备份 */
.backup-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.backup-card {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 15px 20px;
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 8px;
}

.backup-info {
  flex: 1;
}

.backup-name {
  color: #8fd0ff;
  font-weight: 500;
  display: block;
  margin-bottom: 5px;
}

.backup-meta {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
}

.backup-status {
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 12px;
}

.backup-status.completed { background: rgba(100, 255, 150, 0.2); color: #90ffaa; }
.backup-status.pending { background: rgba(255, 200, 100, 0.2); color: #ffc864; }
.backup-status.failed { background: rgba(255, 100, 100, 0.2); color: #ff8888; }

.backup-date {
  color: rgba(100, 180, 255, 0.5);
  font-size: 13px;
}

.backup-actions {
  display: flex;
  gap: 8px;
}
</style>