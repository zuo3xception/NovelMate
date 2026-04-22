<template>
  <div class="novel-detail-page">
    <!-- 头部信息 -->
    <div class="novel-header">
      <div class="header-left">
        <button class="back-btn" @click="goBack">← 返回</button>
        <div class="novel-info">
          <h1 class="novel-title">{{ novel?.title || '加载中...' }}</h1>
          <div class="novel-meta">
            <span class="genre">{{ novel?.genre || '未分类' }}</span>
            <span class="word-count">{{ formatWordCount(novel?.currentWordCount) }}</span>
            <span class="status-tag" :class="novel?.status?.toLowerCase() || 'draft'">
              {{ getStatusText(novel?.status) }}
            </span>
          </div>
        </div>
      </div>
      <div class="header-actions">
        <button class="action-btn" @click="editNovel">⚙ 设置</button>
        <button class="action-btn primary" @click="createChapter">+ 新章节</button>
      </div>
    </div>

    <!-- 标签页导航 -->
    <div class="tabs-container">
      <div class="tabs-nav">
        <div
          v-for="tab in tabs"
          :key="tab.key"
          class="tab-item"
          :class="{ active: activeTab === tab.key }"
          @click="activeTab = tab.key"
        >
          {{ tab.icon }} {{ tab.label }}
        </div>
      </div>

      <!-- 章节列表 - 左右分栏布局 -->
      <div v-show="activeTab === 'chapters'" class="tab-content chapter-workspace">
        <!-- 左侧导航 -->
        <div class="nav-panel">
          <ChapterTree
            :novel-id="novelId"
            :chapters="chapters"
            :loading="loadingChapters"
            @select="selectChapter"
            @editChapter="editChapter"
            @deleteChapter="deleteChapter"
            @editVolume="editVolume"
            @deleteVolume="deleteVolume"
            @reload="loadChapters"
          />
        </div>

        <!-- 右侧编辑器 -->
        <div class="editor-panel">
          <ChapterEditorPanel
            :novel-id="novelId"
            :chapter="selectedChapter"
            :volume-id="selectedVolumeId"
            @saved="onChapterSaved"
          />
        </div>
      </div>

      <!-- 大纲规划 -->
      <div v-show="activeTab === 'outline'" class="tab-content">
        <OutlinePanel ref="outlinePanelRef" :novel-id="novelId" />
      </div>

      <!-- 角色管理 -->
      <div v-show="activeTab === 'characters'" class="tab-content">
        <CharacterPanel ref="characterPanelRef" :novel-id="novelId" />
      </div>

      <!-- 世界观 -->
      <div v-show="activeTab === 'world'" class="tab-content">
        <WorldPanel :novel-id="novelId" />
      </div>
    </div>

    <!-- 编辑小说弹窗 -->
    <el-dialog
      v-model="editDialogVisible"
      title="小说设置"
      width="500px"
    >
      <el-form :model="editForm" label-position="top">
        <el-form-item label="标题">
          <el-input v-model="editForm.title" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="editForm.genre" popper-class="dark-select-dropdown">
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
          <el-input v-model="editForm.synopsis" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="目标字数">
          <el-input-number v-model="editForm.targetWordCount" :min="0" :step="10000" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="editForm.status" popper-class="dark-select-dropdown">
            <el-option label="草稿" value="draft" />
            <el-option label="连载中" value="ongoing" />
            <el-option label="已完结" value="completed" />
            <el-option label="暂停" value="paused" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <button class="dialog-btn secondary" @click="editDialogVisible = false">取消</button>
        <button class="dialog-btn primary" @click="saveNovel">保存</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { novelApi, chapterApi, volumeApi } from '@/api'
import type { NovelResponse, ChapterResponse, NovelStatus, VolumeResponse } from '@/types'
import ChapterTree from '@/components/editor/ChapterTree.vue'
import ChapterEditorPanel from '@/components/editor/ChapterEditorPanel.vue'
import OutlinePanel from '@/views/Creation/Outline/index.vue'
import CharacterPanel from '@/views/Creation/Character/index.vue'
import WorldPanel from '@/views/Creation/World/index.vue'

const route = useRoute()
const router = useRouter()

const novelId = computed(() => Number(route.params.id))

const tabs = [
  { key: 'chapters', label: '章节', icon: '📖' },
  { key: 'outline', label: '大纲', icon: '📋' },
  { key: 'characters', label: '角色', icon: '👤' },
  { key: 'world', label: '世界观', icon: '🌍' },
]

const activeTab = ref('chapters')
const novel = ref<NovelResponse | null>(null)
const chapters = ref<ChapterResponse[]>([])
const loading = ref(true)
const loadingChapters = ref(false)

// 子组件引用
const outlinePanelRef = ref<InstanceType<typeof OutlinePanel> | null>(null)
const characterPanelRef = ref<InstanceType<typeof CharacterPanel> | null>(null)

// 当前选中编辑的章节
const selectedChapter = ref<ChapterResponse | null>(null)
const selectedVolumeId = ref<number | null>(null)

// 编辑弹窗
const editDialogVisible = ref(false)
const editForm = reactive({
  title: '',
  genre: '',
  synopsis: '',
  targetWordCount: 0,
  status: 'draft' as NovelStatus,
})

onMounted(async () => {
  await loadNovel()
  await loadChapters()
})

// 监听 tab 切换，刷新对应面板数据
watch(activeTab, (newTab) => {
  if (newTab === 'outline') {
    outlinePanelRef.value?.refresh()
  } else if (newTab === 'characters') {
    characterPanelRef.value?.refresh()
  }
})

const loadNovel = async () => {
  loading.value = true
  try {
    novel.value = await novelApi.get(novelId.value)
    Object.assign(editForm, {
      title: novel.value.title,
      genre: novel.value.genre,
      synopsis: novel.value.synopsis || '',
      targetWordCount: novel.value.targetWordCount || 0,
      status: novel.value.status,
    })
  } catch (error) {
    ElMessage.error('加载小说信息失败')
  } finally {
    loading.value = false
  }
}

const loadChapters = async () => {
  loadingChapters.value = true
  try {
    chapters.value = await chapterApi.list(novelId.value)
  } catch (error) {
    chapters.value = []
  } finally {
    loadingChapters.value = false
  }
}

const goBack = () => {
  router.push({ name: 'NovelList' })
}

const editNovel = () => {
  editDialogVisible.value = true
}

const saveNovel = async () => {
  try {
    await novelApi.update(novelId.value, editForm)
    ElMessage.success('保存成功')
    editDialogVisible.value = false
    await loadNovel()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const createChapter = () => {
  // 在右侧显示空白编辑器（新建章节）
  selectedChapter.value = null
  selectedVolumeId.value = null
}

const selectChapter = (chapter: ChapterResponse) => {
  // 在右侧编辑器中显示选中章节
  selectedChapter.value = chapter
  selectedVolumeId.value = chapter.volumeId
}

const onChapterSaved = async (chapter: ChapterResponse) => {
  // 保存后刷新章节列表和小说信息（更新字数统计）
  await loadChapters()
  await loadNovel()
  // 更新选中的章节（如果是新建的）
  if (selectedChapter.value === null || selectedChapter.value.id === 0) {
    selectedChapter.value = chapter
  }
}

const editChapter = (chapter: ChapterResponse) => {
  // id 为 0 表示新建章节，跳转到独立编辑器页面
  if (chapter.id === 0) {
    router.push({
      name: 'ChapterEditor',
      params: { novelId: novelId.value, chapterId: 'new' },
      query: chapter.volumeId ? { volumeId: chapter.volumeId } : {}
    })
  } else {
    // 跳转到独立编辑器页面
    router.push({ name: 'ChapterEditor', params: { novelId: novelId.value, chapterId: chapter.id } })
  }
}

const deleteChapter = async (chapter: ChapterResponse) => {
  try {
    await ElMessageBox.confirm(`确定删除章节《${chapter.title}》？`, '确认删除', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await chapterApi.delete(novelId.value, chapter.id)
    ElMessage.success('已删除')
    await loadChapters()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const reorderChapters = async (newOrder: ChapterResponse[]) => {
  // 更新本地顺序
  chapters.value = newOrder
  // TODO: 调用API保存新顺序
}

const editVolume = (volume: VolumeResponse) => {
  // TODO: 实现卷编辑弹窗
  ElMessage.info('卷编辑功能开发中')
}

const deleteVolume = async (volume: VolumeResponse) => {
  try {
    await ElMessageBox.confirm(`确定删除卷《${volume.title}》？章节将移到未分卷区域`, '确认删除', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await volumeApi.delete(novelId.value, volume.id)
    ElMessage.success('已删除')
    await loadChapters()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const formatWordCount = (count?: number) => {
  if (!count) return '0字'
  if (count >= 10000) return `${(count / 10000).toFixed(1)}万字`
  return `${count}字`
}

const getStatusText = (status?: string | NovelStatus) => {
  const statusMap: Record<string, string> = {
    DRAFT: '草稿',
    ONGOING: '连载中',
    COMPLETED: '已完结',
    PAUSED: '暂停',
    draft: '草稿',
    ongoing: '连载中',
    completed: '已完结',
    paused: '暂停',
  }
  return statusMap[status || 'DRAFT'] || '草稿'
}
</script>

<style scoped>
.novel-detail-page {
  min-height: calc(100vh - 80px);
}

/* 头部 */
.novel-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
  padding: 12px 20px;
  background: rgba(18, 30, 50, 0.8);
  border-radius: 8px;
  border: 1px solid rgba(100, 180, 255, 0.2);
}

.header-left {
  display: flex;
  align-items: flex-start;
  gap: 20px;
}

.back-btn {
  padding: 6px 14px;
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.4);
  border-radius: 4px;
  color: #8fd0ff;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 13px;
}

.novel-title {
  color: #8fd0ff;
  font-size: 22px;
  margin: 0 0 8px 0;
  text-shadow: 0 0 20px rgba(100, 180, 255, 0.4);
}

.novel-meta {
  display: flex;
  gap: 15px;
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
}

.status-tag {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-tag.draft { background: rgba(100, 180, 255, 0.2); }
.status-tag.ongoing { background: rgba(100, 255, 150, 0.2); color: #90ffaa; }
.status-tag.completed { background: rgba(100, 180, 255, 0.3); }
.status-tag.paused { background: rgba(255, 200, 100, 0.2); color: #ffc864; }

.header-actions {
  display: flex;
  gap: 10px;
}

.action-btn {
  padding: 8px 16px;
  border-radius: 6px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.45);
  color: #8fd0ff;
}

.action-btn:hover {
  border-color: rgba(100, 180, 255, 0.7);
  background: rgba(100, 180, 255, 0.1);
}

.action-btn.primary {
  background: rgba(100, 180, 255, 0.25);
  border-color: rgba(100, 180, 255, 0.6);
}

/* 标签页 */
.tabs-container {
  background: rgba(100, 180, 255, 0.05);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 8px;
  overflow: hidden;
}

.tabs-nav {
  display: flex;
  border-bottom: 1px solid rgba(100, 180, 255, 0.2);
  background: rgba(18, 30, 50, 0.5);
}

.tab-item {
  padding: 12px 25px;
  color: rgba(100, 180, 255, 0.7);
  cursor: pointer;
  transition: all 0.2s;
  border-bottom: 2px solid transparent;
  font-size: 13px;
}

.tab-item:hover {
  color: #8fd0ff;
  background: rgba(100, 180, 255, 0.05);
}

.tab-item.active {
  color: #8fd0ff;
  background: rgba(100, 180, 255, 0.1);
  border-bottom-color: #8fd0ff;
}

.tab-content {
  padding: 20px;
  min-height: 400px;
}

/* 章节工作区 - 左右分栏 */
.chapter-workspace {
  display: flex;
  gap: 0;
  padding: 0;
  min-height: calc(100vh - 250px);
  height: calc(100vh - 250px);
}

.nav-panel {
  width: 320px;
  min-width: 320px;
  border-right: 1px solid rgba(100, 180, 255, 0.2);
  overflow-y: auto;
  background: rgba(18, 30, 50, 0.5);
}

.editor-panel {
  flex: 1;
  height: 100%;
  background: rgba(100, 180, 255, 0.03);
}

/* 弹窗按钮 */
.dialog-btn {
  padding: 8px 20px;
  border-radius: 6px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
  margin-left: 10px;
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
</style>