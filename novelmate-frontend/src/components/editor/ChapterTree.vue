<template>
  <div class="chapter-tree">
    <!-- 工具栏 -->
    <div class="toolbar">
      <button class="action-btn" @click="createVolume">+ 新建卷</button>
      <button class="action-btn" @click="createChapter(null)">+ 新建章节</button>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
      <span>加载中...</span>
    </div>

    <!-- 空状态 -->
    <div v-else-if="treeData.length === 0 && unassignedChapters.length === 0" class="empty-state">
      <div class="empty-icon">📖</div>
      <div class="empty-text">暂无章节</div>
      <div class="empty-hint">点击上方按钮开始创作</div>
    </div>

    <!-- 树形结构 -->
    <div v-else class="tree-container">
      <!-- 未分卷章节 -->
      <div v-if="unassignedChapters.length > 0" class="volume-group">
        <div class="volume-header" @click="toggleDefaultVolume">
          <span class="expand-icon">{{ defaultExpanded ? '▼' : '▶' }}</span>
          <span class="volume-title">未分卷</span>
          <span class="volume-count">{{ unassignedChapters.length }}章</span>
        </div>
        <div v-show="defaultExpanded" class="chapter-list">
          <div
            v-for="chapter in unassignedChapters"
            :key="chapter.id"
            class="chapter-item"
            @click="$emit('select', chapter)"
          >
            <span class="chapter-number">{{ chapter.chapterNumber }}</span>
            <span class="chapter-title" :title="chapter.title">{{ chapter.title }}</span>
            <span class="chapter-status" :class="chapter.status.toLowerCase()">{{ getStatusText(chapter.status) }}</span>
            <span class="chapter-words">{{ chapter.wordCount || 0 }}</span>
            <div class="chapter-actions" @click.stop>
              <el-dropdown trigger="click" @command="(cmd: string) => handleMoveChapter(chapter, cmd)">
                <button class="btn-icon" title="移动">↔</button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item v-for="v in volumes" :key="v.id" :command="String(v.id)">
                      移动到：{{ v.title }}
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
              <button class="btn-icon delete" title="删除" @click="$emit('deleteChapter', chapter)">✕</button>
            </div>
          </div>
        </div>
      </div>

      <!-- 各卷章节 -->
      <div v-for="volume in treeData" :key="volume.id" class="volume-group">
        <div class="volume-header" @click="toggleVolume(volume.id)">
          <span class="expand-icon">{{ expandedVolumes.includes(volume.id) ? '▼' : '▶' }}</span>
          <span class="volume-title" :title="'第' + volume.volumeNumber + '卷：' + volume.title">
            第{{ volume.volumeNumber }}卷：{{ volume.title }}
          </span>
          <span class="volume-count">{{ volume.chapterCount || 0 }}章</span>
          <div class="volume-actions" @click.stop>
            <button class="btn-icon" title="编辑卷" @click="$emit('editVolume', volume)">✎</button>
            <button class="btn-icon" title="新建章节" @click="createChapter(volume.id)">+</button>
            <button class="btn-icon delete" title="删除卷" @click="$emit('deleteVolume', volume)">✕</button>
          </div>
        </div>
        <div v-show="expandedVolumes.includes(volume.id)" class="chapter-list">
          <div
            v-for="chapter in getChaptersByVolume(volume.id)"
            :key="chapter.id"
            class="chapter-item"
            @click="$emit('select', chapter)"
          >
            <span class="chapter-number">{{ chapter.chapterNumber }}</span>
            <span class="chapter-title" :title="chapter.title">{{ chapter.title }}</span>
            <span class="chapter-status" :class="chapter.status.toLowerCase()">{{ getStatusText(chapter.status) }}</span>
            <span class="chapter-words">{{ chapter.wordCount || 0 }}</span>
            <div class="chapter-actions" @click.stop>
              <el-dropdown trigger="click" @command="(cmd: string) => handleMoveChapter(chapter, cmd)">
                <button class="btn-icon" title="移动">↔</button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="null">移到未分卷</el-dropdown-item>
                    <el-dropdown-item v-for="v in volumes.filter(v => v.id !== volume.id)" :key="v.id" :command="String(v.id)">
                      移动到：{{ v.title }}
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
              <button class="btn-icon delete" title="删除" @click="$emit('deleteChapter', chapter)">✕</button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 新建卷弹窗 -->
    <el-dialog v-model="volumeDialogVisible" title="新建卷" width="400px">
      <el-form :model="volumeForm" label-position="top">
        <el-form-item label="卷名">
          <el-input v-model="volumeForm.title" placeholder="如：第一卷：风云初起" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="volumeForm.description" type="textarea" :rows="3" placeholder="卷简介（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <button class="dialog-btn secondary" @click="volumeDialogVisible = false">取消</button>
        <button class="dialog-btn primary" @click="submitVolume">创建</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { volumeApi, chapterApi } from '@/api'
import type { VolumeResponse, ChapterResponse } from '@/types'

const props = defineProps<{
  novelId: number
  chapters: ChapterResponse[]
  loading?: boolean
}>()

const emit = defineEmits<{
  select: [chapter: ChapterResponse]  // 选中章节（不跳转，在右侧编辑）
  editChapter: [chapter: ChapterResponse]
  deleteChapter: [chapter: ChapterResponse]
  editVolume: [volume: VolumeResponse]
  deleteVolume: [volume: VolumeResponse]
  moveChapter: [chapter: ChapterResponse, volumeId: number | null]
  reload: []
}>()

// 卷列表
const volumes = ref<VolumeResponse[]>([])
const loadingVolumes = ref(false)
const expandedVolumes = ref<number[]>([])
const defaultExpanded = ref(true)

// 新建卷弹窗
const volumeDialogVisible = ref(false)
const volumeForm = ref({
  title: '',
  description: ''
})

// 新建章节的目标卷ID（null表示未分卷）
const targetVolumeId = ref<number | null>(null)

// 加载卷列表
const loadVolumes = async () => {
  loadingVolumes.value = true
  try {
    volumes.value = await volumeApi.list(props.novelId)
    // 默认展开所有卷
    expandedVolumes.value = volumes.value.map(v => v.id)
  } catch (error) {
    volumes.value = []
  } finally {
    loadingVolumes.value = false
  }
}

onMounted(() => {
  loadVolumes()
})

// 计算属性
const treeData = computed(() => volumes.value)

const unassignedChapters = computed(() =>
  props.chapters.filter(c => c.volumeId === null)
)

const getChaptersByVolume = (volumeId: number) =>
  props.chapters.filter(c => c.volumeId === volumeId)

const getUnassignedWordCount = () =>
  unassignedChapters.value.reduce((sum, c) => sum + (c.wordCount || 0), 0)

// 展开/折叠
const toggleVolume = (volumeId: number) => {
  const index = expandedVolumes.value.indexOf(volumeId)
  if (index > -1) {
    expandedVolumes.value.splice(index, 1)
  } else {
    expandedVolumes.value.push(volumeId)
  }
}

const toggleDefaultVolume = () => {
  defaultExpanded.value = !defaultExpanded.value
}

// 创建卷
const createVolume = () => {
  volumeForm.value = { title: '', description: '' }
  volumeDialogVisible.value = true
}

const submitVolume = async () => {
  if (!volumeForm.value.title.trim()) {
    ElMessage.warning('请输入卷名')
    return
  }
  try {
    await volumeApi.create(props.novelId, volumeForm.value)
    ElMessage.success('创建成功')
    volumeDialogVisible.value = false
    await loadVolumes()
    emit('reload')
  } catch (error) {
    ElMessage.error('创建失败')
  }
}

// 移动章节到卷
const handleMoveChapter = async (chapter: ChapterResponse, volumeIdStr: string) => {
  const targetVolumeId = volumeIdStr === 'null' ? null : Number(volumeIdStr)
  try {
    await volumeApi.moveChapter(props.novelId, chapter.id, targetVolumeId)
    ElMessage.success('移动成功')
    await loadVolumes()
    emit('reload')
  } catch (error) {
    ElMessage.error('移动失败')
  }
}

// 创建章节
const createChapter = (volumeId: number | null) => {
  // 通知父组件创建章节，传入 volumeId
  emit('editChapter', {
    id: 0,
    novelId: props.novelId,
    volumeId,
    chapterNumber: 0,
    title: '',
    content: '',
    wordCount: 0,
    status: 'DRAFT' as any,
    createdAt: '',
    updatedAt: ''
  } as ChapterResponse)
}

// 格式化
const formatWordCount = (count?: number) => {
  if (!count) return '0字'
  if (count >= 10000) return `${(count / 10000).toFixed(1)}万字`
  return `${count}字`
}

const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    DRAFT: '草稿',
    WRITTEN: '已写完',
    REVISED: '已修订',
  }
  return map[status] || status
}
</script>

<style scoped>
.chapter-tree {
  height: 100%;
  display: flex;
  flex-direction: column;
}

/* 工具栏 */
.toolbar {
  display: flex;
  gap: 8px;
  padding: 12px 15px;
  background: rgba(18, 30, 50, 0.8);
  border-bottom: 1px solid rgba(100, 180, 255, 0.2);
}

.action-btn {
  padding: 6px 12px;
  background: rgba(100, 180, 255, 0.15);
  border: 1px solid rgba(100, 180, 255, 0.4);
  border-radius: 4px;
  color: #8fd0ff;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 13px;
}

.action-btn:hover {
  background: rgba(100, 180, 255, 0.25);
  border-color: rgba(100, 180, 255, 0.6);
}

/* 加载和空状态 */
.loading-state,
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 30px;
  color: rgba(100, 180, 255, 0.6);
}

.loading-spinner {
  width: 50px;
  height: 50px;
  border: 4px solid rgba(100, 180, 255, 0.2);
  border-top-color: #8fd0ff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 20px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.empty-icon { font-size: 56px; margin-bottom: 20px; }
.empty-text { font-size: 20px; margin-bottom: 10px; }
.empty-hint { font-size: 15px; color: rgba(100, 180, 255, 0.5); }

/* 树形容器 */
.tree-container {
  flex: 1;
  overflow-y: auto;
}

/* 卷组 */
.volume-group {
  border-bottom: 1px solid rgba(100, 180, 255, 0.15);
}

.volume-group:last-child {
  border-bottom: none;
}

.volume-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 15px;
  cursor: pointer;
  transition: background 0.2s;
  background: rgba(18, 30, 50, 0.3);
}

.volume-header:hover {
  background: rgba(100, 180, 255, 0.1);
}

.expand-icon {
  color: rgba(100, 180, 255, 0.7);
  font-size: 10px;
  width: 16px;
}

.volume-title {
  color: #8fd0ff;
  font-weight: 500;
  font-size: 13px;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.volume-count {
  color: rgba(100, 180, 255, 0.5);
  font-size: 11px;
}

.volume-actions {
  display: flex;
  gap: 4px;
}

/* 章节列表 */
.chapter-list {
  padding-left: 16px;
  background: rgba(100, 180, 255, 0.02);
}

.chapter-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 15px;
  border-bottom: 1px solid rgba(100, 180, 255, 0.08);
  cursor: pointer;
  transition: background 0.2s;
}

.chapter-item:hover {
  background: rgba(100, 180, 255, 0.08);
}

.chapter-item:last-child {
  border-bottom: none;
}

.chapter-number {
  color: rgba(100, 180, 255, 0.5);
  font-size: 11px;
  width: 24px;
  text-align: center;
}

.chapter-title {
  color: #8fd0ff;
  font-size: 13px;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  min-width: 0;
}

.chapter-status {
  padding: 1px 6px;
  border-radius: 3px;
  font-size: 10px;
  flex-shrink: 0;
}

.chapter-status.draft { background: rgba(100, 180, 255, 0.2); color: #8fd0ff; }
.chapter-status.written { background: rgba(255, 200, 100, 0.2); color: #ffc864; }
.chapter-status.revised { background: rgba(100, 255, 150, 0.2); color: #90ffaa; }

.chapter-words {
  color: rgba(100, 180, 255, 0.5);
  font-size: 11px;
  width: 40px;
  text-align: right;
  flex-shrink: 0;
}

.chapter-actions {
  display: flex;
  gap: 4px;
  flex-shrink: 0;
}

/* 按钮 */
.btn-icon {
  background: transparent;
  border: none;
  color: rgba(100, 180, 255, 0.6);
  cursor: pointer;
  padding: 4px 6px;
  border-radius: 3px;
  transition: all 0.2s;
  font-size: 12px;
}

.btn-icon:hover {
  color: #8fd0ff;
  background: rgba(100, 180, 255, 0.15);
}

.btn-icon.delete:hover {
  color: #ff8888;
  background: rgba(255, 100, 100, 0.15);
}

/* 弹窗按钮 */
.dialog-btn {
  padding: 10px 24px;
  border-radius: 8px;
  cursor: pointer;
  margin-left: 10px;
  font-size: 14px;
}

.dialog-btn.secondary {
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.4);
  color: #8fd0ff;
}

.dialog-btn.primary {
  background: rgba(100, 180, 255, 0.25);
  border: 1px solid rgba(100, 180, 255, 0.5);
  color: #8fd0ff;
}
</style>