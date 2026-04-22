<template>
  <div class="chapter-list">
    <!-- 工具栏 -->
    <div class="toolbar">
      <div class="search-box">
        <input
          v-model="searchQuery"
          type="text"
          placeholder="搜索章节..."
          class="search-input"
        />
      </div>
      <div class="view-toggle">
        <button
          :class="{ active: viewMode === 'list' }"
          @click="viewMode = 'list'"
        >列表</button>
        <button
          :class="{ active: viewMode === 'card' }"
          @click="viewMode = 'card'"
        >卡片</button>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
      <span>加载中...</span>
    </div>

    <!-- 空状态 -->
    <div v-else-if="filteredChapters.length === 0" class="empty-state">
      <div class="empty-icon">📖</div>
      <div class="empty-text">暂无章节</div>
      <div class="empty-hint">点击右上角"新章节"开始创作</div>
    </div>

    <!-- 列表视图 -->
    <div v-else-if="viewMode === 'list'" class="list-view">
      <div class="list-header">
        <span class="col-number">序号</span>
        <span class="col-title">标题</span>
        <span class="col-words">字数</span>
        <span class="col-status">状态</span>
        <span class="col-updated">更新时间</span>
        <span class="col-actions">操作</span>
      </div>
      <div
        v-for="chapter in filteredChapters"
        :key="chapter.id"
        class="list-row"
        @click="$emit('edit', chapter)"
      >
        <span class="col-number">
          <span class="drag-handle">⋮⋮</span>
          {{ chapter.chapterNumber }}
        </span>
        <span class="col-title">{{ chapter.title }}</span>
        <span class="col-words">{{ formatWordCount(chapter.wordCount) }}</span>
        <span class="col-status">
          <span class="status-badge" :class="chapter.status.toLowerCase()">
            {{ getStatusText(chapter.status) }}
          </span>
        </span>
        <span class="col-updated">{{ formatDate(chapter.updatedAt) }}</span>
        <span class="col-actions" @click.stop>
          <button class="btn-icon" title="编辑" @click="$emit('edit', chapter)">✎</button>
          <button class="btn-icon delete" title="删除" @click="$emit('delete', chapter)">✕</button>
        </span>
      </div>
    </div>

    <!-- 卡片视图 -->
    <div v-else class="card-view">
      <div
        v-for="chapter in filteredChapters"
        :key="chapter.id"
        class="chapter-card"
        @click="$emit('edit', chapter)"
      >
        <div class="card-header">
          <span class="chapter-number">第{{ chapter.chapterNumber }}章</span>
          <span class="status-badge" :class="chapter.status.toLowerCase()">
            {{ getStatusText(chapter.status) }}
          </span>
        </div>
        <h3 class="card-title">{{ chapter.title }}</h3>
        <div class="card-meta">
          <span>{{ formatWordCount(chapter.wordCount) }}</span>
          <span>{{ formatDate(chapter.updatedAt) }}</span>
        </div>
        <div class="card-actions" @click.stop>
          <button class="btn-icon" @click="$emit('edit', chapter)">✎ 编辑</button>
          <button class="btn-icon delete" @click="$emit('delete', chapter)">删除</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import type { ChapterResponse } from '@/types'

// 简化的拖拽实现（不依赖 vuedraggable）
const draggable = {
  props: ['modelValue', 'itemKey', 'handle'],
  emits: ['update:modelValue', 'end'],
  setup(props: any, { slots }: any) {
    return () => slots.default ? slots.default({ element: props.modelValue }) : null
  }
}

const props = defineProps<{
  novelId: number
  chapters: ChapterResponse[]
  loading?: boolean
}>()

const emit = defineEmits<{
  edit: [chapter: ChapterResponse]
  delete: [chapter: ChapterResponse]
  reorder: [chapters: ChapterResponse[]]
}>()

const searchQuery = ref('')
const viewMode = ref<'list' | 'card'>('list')
const localChapters = ref<ChapterResponse[]>([...props.chapters])

watch(() => props.chapters, (newChapters) => {
  localChapters.value = [...newChapters]
})

const filteredChapters = computed(() => {
  if (!searchQuery.value) return localChapters.value
  const query = searchQuery.value.toLowerCase()
  return localChapters.value.filter(c =>
    c.title.toLowerCase().includes(query)
  )
})

const onDragEnd = () => {
  emit('reorder', localChapters.value)
}

const formatWordCount = (count?: number) => {
  if (!count) return '0字'
  if (count >= 10000) return `${(count / 10000).toFixed(1)}万字`
  return `${count}字`
}

const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    DRAFT: '草稿',
    IN_PROGRESS: '写作中',
    COMPLETED: '已完成',
    PUBLISHED: '已发布',
  }
  return map[status] || status
}

const formatDate = (date?: string) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}
</script>

<style scoped>
.chapter-list {
  min-height: 300px;
}

/* 工具栏 */
.toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}

.search-input {
  padding: 10px 15px;
  background: rgba(100, 180, 255, 0.1);
  border: 1px solid rgba(100, 180, 255, 0.3);
  border-radius: 8px;
  color: #8fd0ff;
  width: 250px;
}

.search-input::placeholder {
  color: rgba(100, 180, 255, 0.5);
}

.view-toggle {
  display: flex;
  gap: 5px;
}

.view-toggle button {
  padding: 8px 16px;
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.3);
  color: rgba(100, 180, 255, 0.7);
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
}

.view-toggle button.active {
  background: rgba(100, 180, 255, 0.2);
  border-color: rgba(100, 180, 255, 0.5);
  color: #8fd0ff;
}

/* 加载和空状态 */
.loading-state,
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: rgba(100, 180, 255, 0.6);
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid rgba(100, 180, 255, 0.2);
  border-top-color: #8fd0ff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 15px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.empty-icon { font-size: 48px; margin-bottom: 15px; }
.empty-text { font-size: 18px; margin-bottom: 8px; }
.empty-hint { font-size: 14px; color: rgba(100, 180, 255, 0.5); }

/* 列表视图 */
.list-view {
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 8px;
  overflow: hidden;
}

.list-header {
  display: grid;
  grid-template-columns: 80px 1fr 100px 100px 120px 100px;
  padding: 12px 15px;
  background: rgba(100, 180, 255, 0.1);
  color: rgba(100, 180, 255, 0.8);
  font-size: 13px;
  font-weight: 500;
}

.list-row {
  display: grid;
  grid-template-columns: 80px 1fr 100px 100px 120px 100px;
  padding: 15px;
  border-bottom: 1px solid rgba(100, 180, 255, 0.1);
  color: #8fd0ff;
  cursor: pointer;
  transition: background 0.2s;
}

.list-row:hover {
  background: rgba(100, 180, 255, 0.08);
}

.list-row:last-child {
  border-bottom: none;
}

.drag-handle {
  cursor: grab;
  color: rgba(100, 180, 255, 0.4);
  margin-right: 10px;
}

.col-title {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.status-badge {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-badge.draft { background: rgba(100, 180, 255, 0.2); }
.status-badge.in_progress { background: rgba(255, 200, 100, 0.2); color: #ffc864; }
.status-badge.completed { background: rgba(100, 255, 150, 0.2); color: #90ffaa; }
.status-badge.published { background: rgba(150, 100, 255, 0.2); color: #b090ff; }

.btn-icon {
  background: transparent;
  border: none;
  color: rgba(100, 180, 255, 0.7);
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 4px;
  transition: all 0.2s;
}

.btn-icon:hover {
  color: #8fd0ff;
  background: rgba(100, 180, 255, 0.15);
}

.btn-icon.delete:hover {
  color: #ff8888;
  background: rgba(255, 100, 100, 0.15);
}

/* 卡片视图 */
.card-view {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 15px;
}

.chapter-card {
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.25);
  border-radius: 10px;
  padding: 18px;
  cursor: pointer;
  transition: all 0.2s;
}

.chapter-card:hover {
  border-color: rgba(100, 180, 255, 0.5);
  box-shadow: 0 0 25px rgba(100, 180, 255, 0.15);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.chapter-number {
  color: rgba(100, 180, 255, 0.7);
  font-size: 12px;
}

.card-title {
  color: #8fd0ff;
  font-size: 16px;
  margin: 0 0 12px 0;
}

.card-meta {
  display: flex;
  gap: 15px;
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
  margin-bottom: 12px;
}

.card-actions {
  display: flex;
  gap: 10px;
  padding-top: 12px;
  border-top: 1px solid rgba(100, 180, 255, 0.15);
}
</style>