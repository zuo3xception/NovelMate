<template>
  <div class="outline-edit-panel">
    <!-- 未选择时的提示 -->
    <div v-if="!outline" class="empty-panel">
      <div class="empty-icon">📋</div>
      <div class="empty-text">请选择左侧大纲节点进行编辑</div>
    </div>

    <!-- 编辑表单 -->
    <div v-else class="edit-container">
      <!-- 顶部操作栏 -->
      <header class="edit-header">
        <div class="header-left">
          <span class="edit-title">{{ isNew ? '新建大纲' : '编辑大纲' }}</span>
        </div>
        <div class="header-right">
          <el-popover
            v-model:visible="showAiPopover"
            placement="bottom"
            :width="360"
            popper-class="ai-suggestion-popover"
          >
            <template #reference>
              <button class="header-btn ai" :disabled="aiLoading" @click="getAISuggestions">
                {{ aiLoading ? '生成中...' : 'AI建议' }}
              </button>
            </template>
            <div class="ai-suggestion-list">
              <div v-if="aiLoading" class="ai-loading">
                正在生成建议...
              </div>
              <div v-else-if="aiSuggestions.length === 0" class="ai-empty">
                暂无建议
              </div>
              <div v-else>
                <div
                  v-for="(item, index) in aiSuggestions"
                  :key="index"
                  class="ai-suggestion-item"
                >
                  <div class="suggestion-header">
                    <span class="suggestion-type">{{ item.type }}</span>
                    <span class="suggestion-title">{{ item.title }}</span>
                  </div>
                  <div class="suggestion-desc">{{ item.description }}</div>
                  <div class="suggestion-reason">{{ item.reason }}</div>
                  <button class="apply-btn" @click="applySuggestion(item)">应用</button>
                </div>
              </div>
            </div>
          </el-popover>
          <button class="header-btn save" :disabled="saving" @click="saveOutline">
            {{ saving ? '保存中...' : '保存' }}
          </button>
        </div>
      </header>

      <!-- 表单内容 -->
      <div class="edit-content">
        <!-- 标题 -->
        <div class="form-item">
          <label>标题</label>
          <input
            v-model="formData.title"
            class="form-input"
            placeholder="输入大纲标题"
          />
        </div>

        <!-- 章节范围 -->
        <div class="form-item">
          <label>章节范围</label>
          <div class="chapter-range-inputs">
            <div class="range-input-group">
              <span class="range-label">起始章</span>
              <el-input-number
                v-model="formData.startChapterNumber"
                :min="chapterRangeMin"
                :max="chapterRangeMax"
                :disabled="!hasChapterRange"
                style="width: 100%"
              />
            </div>
            <div class="range-input-group">
              <span class="range-label">结束章</span>
              <el-input-number
                v-model="formData.endChapterNumber"
                :min="chapterRangeMin"
                :max="chapterRangeMax"
                :disabled="!hasChapterRange"
                style="width: 100%"
              />
            </div>
          </div>
          <div v-if="parentOutline && parentOutline.startChapterNumber && parentOutline.endChapterNumber" class="range-hint">
            父大纲范围：第{{ parentOutline.startChapterNumber }}-{{ parentOutline.endChapterNumber }}章
          </div>
        </div>

        <!-- 参与角色 -->
        <div class="form-item">
          <label>参与角色</label>
          <el-select
            v-model="formData.characterIds"
            multiple
            collapse-tags
            collapse-tags-tooltip
            placeholder="选择参与角色"
            popper-class="dark-select-dropdown"
            style="width: 100%"
          >
            <el-option
              v-for="char in characters"
              :key="char.id"
              :label="char.name"
              :value="char.id"
            />
          </el-select>
        </div>

        <!-- 关联卷 -->
        <div class="form-item">
          <label>关联卷</label>
          <!-- 子大纲：继承父大纲的卷，不可修改 -->
          <template v-if="parentOutline">
            <div v-if="parentOutline.volumeId" class="inherited-volume">
              <span class="volume-name">{{ getParentVolumeName }}</span>
              <span class="inherit-hint">（继承自父大纲）</span>
            </div>
            <div v-else class="no-volume-hint">
              父大纲未关联卷，子大纲也无法关联卷
            </div>
          </template>
          <!-- 根大纲：可以自由选择卷 -->
          <template v-else>
            <el-select
              v-model="formData.volumeId"
              placeholder="选择关联的卷"
              popper-class="dark-select-dropdown"
              style="width: 100%"
            >
              <el-option
                v-for="vol in volumes"
                :key="vol.id"
                :label="vol.title"
                :value="vol.id"
              />
            </el-select>
            <div v-if="volumes.length === 0" class="volume-hint">
              当前小说尚未创建卷，
              <a class="link" @click="goToChapterWorkspace">前往小说创作台创建</a>
            </div>
          </template>
        </div>

        <!-- 内容梗概（富文本） -->
        <div class="form-item content-item">
          <label>内容梗概</label>
          <div class="rich-editor-wrapper">
            <editor-content :editor="editor" />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useEditor, EditorContent } from '@tiptap/vue-3'
import StarterKit from '@tiptap/starter-kit'
import Placeholder from '@tiptap/extension-placeholder'
import { outlineApi, volumeApi, characterApi, aiApi } from '@/api'
import type { OutlineResponse, VolumeResponse, CharacterResponse } from '@/types'
import type { SiblingOutline, OutlineNodeSuggestionResponse, OutlineSuggestionItem } from '@/types/outline'

const props = defineProps<{
  novelId: number
  outline: OutlineResponse | null
  parentOutline?: OutlineResponse | null
  isNew?: boolean
  siblingOutlines?: SiblingOutline[]
}>()

const emit = defineEmits<{
  saved: [outline: OutlineResponse]
  cancel: []
}>()

const router = useRouter()

// 数据
const volumes = ref<VolumeResponse[]>([])
const characters = ref<CharacterResponse[]>([])
const saving = ref(false)

// AI建议相关
const aiLoading = ref(false)
const aiSuggestions = ref<OutlineSuggestionItem[]>([])
const showAiPopover = ref(false)

// 表单数据
const formData = reactive({
  title: '',
  content: '',
  characterIds: [] as number[],
  startChapterNumber: null as number | null,
  endChapterNumber: null as number | null,
  volumeId: null as number | null,
})

// 章节范围限制
const chapterRangeMin = computed(() => {
  if (props.parentOutline && props.parentOutline.startChapterNumber) {
    return props.parentOutline.startChapterNumber
  }
  return 1
})

const chapterRangeMax = computed(() => {
  if (props.parentOutline && props.parentOutline.endChapterNumber) {
    return props.parentOutline.endChapterNumber
  }
  return 99999 // 无上限时使用大数值
})

// 判断是否有有效的章节范围限制
const hasChapterRange = computed(() => {
  return chapterRangeMin.value <= chapterRangeMax.value
})

// 获取父大纲关联的卷名称
const getParentVolumeName = computed(() => {
  if (!props.parentOutline?.volumeId) return ''
  const vol = volumes.value.find(v => v.id === props.parentOutline!.volumeId)
  return vol?.title || '未知卷'
})

// 富文本编辑器
const editor = useEditor({
  content: '',
  extensions: [
    StarterKit,
    Placeholder.configure({
      placeholder: '描述这一部分的内容概要...',
    }),
  ],
  onUpdate: ({ editor }) => {
    formData.content = editor.getHTML()
  },
})

// 加载卷列表
const loadVolumes = async () => {
  try {
    volumes.value = await volumeApi.list(props.novelId)
  } catch (error) {
    volumes.value = []
  }
}

// 加载角色列表
const loadCharacters = async () => {
  try {
    characters.value = await characterApi.list(props.novelId)
  } catch (error) {
    characters.value = []
  }
}

// 初始化加载
onMounted(() => {
  loadVolumes()
  loadCharacters()
})

// 暴露刷新方法供父组件调用
const refresh = async () => {
  await loadVolumes()
  await loadCharacters()
}

defineExpose({
  refresh
})

// 重置表单（必须定义在 watch 之前，因为 immediate: true 会立即执行）
const resetForm = async () => {
  formData.title = ''
  formData.content = ''
  formData.characterIds = []
  formData.startChapterNumber = null
  formData.endChapterNumber = null
  // 子大纲重置时继承父大纲的 volumeId
  formData.volumeId = props.parentOutline?.volumeId || null
  await nextTick()
  if (editor.value) {
    editor.value.commands.setContent('')
  }
}

// 监听 outline 变化，填充表单
watch(() => props.outline, async (newOutline) => {
  if (newOutline) {
    formData.title = newOutline.title
    formData.content = newOutline.content || ''
    formData.characterIds = newOutline.characterIds || []
    formData.startChapterNumber = newOutline.startChapterNumber
    formData.endChapterNumber = newOutline.endChapterNumber
    // 子大纲继承父大纲的 volumeId
    if (props.parentOutline) {
      formData.volumeId = props.parentOutline.volumeId || null
    } else {
      formData.volumeId = newOutline.volumeId || null
    }
    // 使用 nextTick 确保编辑器已初始化
    await nextTick()
    if (editor.value) {
      editor.value.commands.setContent(newOutline.content || '')
    }
  } else {
    await resetForm()
  }
}, { immediate: true })

// 清理编辑器
onUnmounted(() => {
  editor.value?.destroy()
})

// 保存大纲
const saveOutline = async () => {
  if (!formData.title.trim()) {
    ElMessage.warning('请输入标题')
    return
  }

  saving.value = true
  try {
    // 子大纲使用父大纲的 volumeId
    const volumeIdToSave = props.parentOutline
      ? props.parentOutline.volumeId
      : formData.volumeId

    const data = {
      title: formData.title,
      content: formData.content,
      characterIds: formData.characterIds,
      parentId: props.parentOutline?.id ?? undefined,
      volumeId: volumeIdToSave ?? undefined,
      startChapterNumber: formData.startChapterNumber ?? undefined,
      endChapterNumber: formData.endChapterNumber ?? undefined,
    }

    if (props.isNew || !props.outline?.id) {
      const newOutline = await outlineApi.create(props.novelId, data)
      emit('saved', newOutline)
      ElMessage.success('创建成功')
    } else {
      const updated = await outlineApi.update(props.novelId, props.outline.id, data)
      emit('saved', updated)
      ElMessage.success('保存成功')
    }
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

// 跳转到章节工作区创建卷
const goToChapterWorkspace = () => {
  router.push({
    name: 'NovelDetail',
    params: { id: props.novelId },
    query: { tab: 'chapters' }
  })
}

// 获取AI建议
const getAISuggestions = async () => {
  if (!props.outline && !props.isNew) {
    ElMessage.warning('请先选择或创建大纲')
    return
  }

  // 必须有volumeId才能调用AI建议
  const volumeId = props.parentOutline?.volumeId || formData.volumeId
  if (!volumeId) {
    ElMessage.warning('请先选择关联的卷')
    return
  }

  aiLoading.value = true
  showAiPopover.value = true
  try {
    const response: OutlineNodeSuggestionResponse = await aiApi.suggestOutlineNode(props.novelId, {
      outlineId: props.outline?.id || undefined,
      volumeId: volumeId,
      currentTitle: formData.title || undefined,
      currentContent: formData.content || undefined,
      startChapter: formData.startChapterNumber || undefined,
      endChapter: formData.endChapterNumber || undefined,
      characterIds: formData.characterIds.length > 0 ? formData.characterIds : undefined,
      siblingOutlines: props.siblingOutlines || undefined,
    })
    aiSuggestions.value = response.suggestions || []
  } catch (error) {
    ElMessage.error('获取AI建议失败')
    aiSuggestions.value = []
  } finally {
    aiLoading.value = false
  }
}

// 应用AI建议
const applySuggestion = (suggestion: OutlineSuggestionItem) => {
  if (suggestion.title) {
    formData.title = suggestion.title
  }
  if (suggestion.description) {
    formData.content = suggestion.description
    editor.value?.commands.setContent(suggestion.description)
  }
  showAiPopover.value = false
  ElMessage.success('已应用AI建议')
}
</script>

<style scoped>
.outline-edit-panel {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: rgba(18, 30, 50, 0.5);
}

/* 空状态 */
.empty-panel {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: rgba(100, 180, 255, 0.6);
}

.empty-icon { font-size: 48px; margin-bottom: 16px; }
.empty-text { font-size: 16px; }

/* 编辑容器 */
.edit-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

/* 头部 */
.edit-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: rgba(18, 30, 50, 0.8);
  border-bottom: 1px solid rgba(100, 180, 255, 0.2);
}

.edit-title {
  color: #8fd0ff;
  font-size: 14px;
  font-weight: 500;
}

.header-btn {
  padding: 6px 16px;
  background: rgba(100, 180, 255, 0.25);
  border: 1px solid rgba(100, 180, 255, 0.5);
  border-radius: 6px;
  color: #8fd0ff;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.2s;
}

.header-btn:hover:not(:disabled) {
  background: rgba(100, 180, 255, 0.35);
}

.header-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 表单内容 */
.edit-content {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

.form-item {
  margin-bottom: 16px;
}

.form-item label {
  display: block;
  color: rgba(100, 180, 255, 0.8);
  font-size: 13px;
  margin-bottom: 8px;
}

.form-input {
  width: 100%;
  padding: 10px 12px;
  background: rgba(100, 180, 255, 0.1);
  border: 1px solid rgba(100, 180, 255, 0.3);
  border-radius: 6px;
  color: #8fd0ff;
  font-size: 14px;
}

.form-input:focus {
  outline: none;
  border-color: rgba(100, 180, 255, 0.5);
}

/* 章节范围 */
.chapter-range-inputs {
  display: flex;
  gap: 12px;
}

.range-input-group {
  flex: 1;
}

.range-label {
  display: block;
  color: rgba(100, 180, 255, 0.6);
  font-size: 12px;
  margin-bottom: 6px;
}

.range-hint {
  color: rgba(100, 180, 255, 0.5);
  font-size: 12px;
  margin-top: 6px;
}

/* 卷提示 */
.volume-hint {
  color: rgba(100, 180, 255, 0.5);
  font-size: 12px;
  margin-top: 6px;
}

.link {
  color: #8fd0ff;
  cursor: pointer;
  text-decoration: underline;
}

.link:hover {
  color: rgba(100, 180, 255, 0.9);
}

/* 继承卷显示 */
.inherited-volume {
  padding: 10px 12px;
  background: rgba(100, 180, 255, 0.15);
  border: 1px solid rgba(100, 180, 255, 0.35);
  border-radius: 6px;
}

.volume-name {
  color: #8fd0ff;
  font-size: 14px;
}

.inherit-hint {
  color: rgba(100, 180, 255, 0.5);
  font-size: 12px;
}

.no-volume-hint {
  color: rgba(100, 180, 255, 0.5);
  font-size: 13px;
  padding: 10px 12px;
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 6px;
}

/* 富文本编辑器 */
.content-item {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.rich-editor-wrapper {
  flex: 1;
  min-height: 200px;
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.25);
  border-radius: 6px;
  overflow: hidden;
}

.rich-editor-wrapper :deep(.tiptap) {
  min-height: 200px;
  padding: 12px;
  outline: none;
  color: #8fd0ff;
  line-height: 1.8;
  font-size: 14px;
}

.rich-editor-wrapper :deep(.tiptap p.is-editor-empty:first-child::before) {
  content: attr(data-placeholder);
  float: left;
  color: rgba(100, 180, 255, 0.4);
  pointer-events: none;
  height: 0;
}

.rich-editor-wrapper :deep(.tiptap p) {
  margin-bottom: 0.8em;
}

.rich-editor-wrapper :deep(.tiptap ul),
.rich-editor-wrapper :deep(.tiptap ol) {
  padding-left: 1.5em;
  margin-bottom: 0.8em;
}

/* AI建议按钮 */
.header-btn.ai {
  background: rgba(80, 200, 120, 0.25);
  border-color: rgba(80, 200, 120, 0.5);
}

.header-btn.ai:hover:not(:disabled) {
  background: rgba(80, 200, 120, 0.35);
}

/* AI建议Popover样式 */
.ai-suggestion-list {
  max-height: 400px;
  overflow-y: auto;
}

.ai-loading,
.ai-empty {
  text-align: center;
  color: rgba(100, 180, 255, 0.6);
  padding: 20px;
}

.ai-suggestion-item {
  padding: 12px;
  border-bottom: 1px solid rgba(100, 180, 255, 0.15);
}

.ai-suggestion-item:last-child {
  border-bottom: none;
}

.suggestion-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.suggestion-type {
  background: rgba(100, 180, 255, 0.2);
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  color: #8fd0ff;
}

.suggestion-title {
  font-weight: 500;
  color: #fff;
  font-size: 14px;
}

.suggestion-desc {
  color: rgba(255, 255, 255, 0.8);
  font-size: 13px;
  margin-bottom: 6px;
  line-height: 1.5;
}

.suggestion-reason {
  color: rgba(100, 180, 255, 0.6);
  font-size: 12px;
  margin-bottom: 8px;
}

.apply-btn {
  padding: 4px 12px;
  background: rgba(80, 200, 120, 0.25);
  border: 1px solid rgba(80, 200, 120, 0.5);
  border-radius: 4px;
  color: rgba(80, 200, 120, 0.9);
  cursor: pointer;
  font-size: 12px;
  transition: all 0.2s;
}

.apply-btn:hover {
  background: rgba(80, 200, 120, 0.35);
}
</style>