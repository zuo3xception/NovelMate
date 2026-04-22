<template>
  <div class="chapter-editor-panel">
    <!-- 未选择章节时的提示 -->
    <div v-if="!chapter && !isCreating" class="empty-editor">
      <div class="empty-icon">📝</div>
      <div class="empty-text">请从左侧选择章节进行编辑</div>
      <div class="empty-hint">或点击"新建章节"开始创作</div>
    </div>

    <!-- 编辑器 -->
    <div v-else class="editor-container">
      <!-- 顶部工具栏 -->
      <header class="editor-header">
        <div class="header-left">
          <input
            v-model="chapterTitle"
            class="title-input"
            placeholder="章节标题"
          />
          <span class="word-count">{{ wordCount }} 字</span>
        </div>
        <div class="header-right">
          <el-select v-model="chapterStatus" size="small" class="status-select" popper-class="dark-select-dropdown" @change="updateStatus">
            <el-option label="草稿" value="DRAFT" />
            <el-option label="已写完" value="WRITTEN" />
            <el-option label="已修订" value="REVISED" />
          </el-select>
          <button class="header-btn save" :disabled="saving" @click="saveChapter" title="保存">
            {{ saving ? '...' : '√' }}
          </button>
          <button class="header-btn ai" @click="showAIPanel = !showAIPanel" title="AI助手">
            {{ showAIPanel ? '×' : 'AI' }}
          </button>
        </div>
      </header>

      <!-- 主编辑区 -->
      <div class="editor-main">
        <div class="editor-content">
          <editor-content :editor="editor" />
        </div>

        <!-- AI 助手侧边栏 -->
        <div v-if="showAIPanel" class="ai-sidebar">
          <div class="ai-tabs">
            <button :class="{ active: aiMode === 'continue' }" @click="aiMode = 'continue'">续写</button>
            <button :class="{ active: aiMode === 'enhance' }" @click="aiMode = 'enhance'">增强</button>
          </div>
          <div v-if="aiMode === 'continue'" class="ai-panel">
            <div class="panel-desc">AI 将根据当前内容续写后续情节</div>
            <div class="form-item">
              <label>续写字数</label>
              <input v-model.number="aiContinueLength" type="number" class="form-input" min="100" max="5000" />
            </div>
            <div class="form-item">
              <label>参与角色（可选）</label>
              <el-select
                v-model="aiSelectedCharacters"
                multiple
                collapse-tags
                collapse-tags-tooltip
                placeholder="选择续写出场角色"
                class="form-select"
                popper-class="dark-select-dropdown"
              >
                <el-option
                  v-for="char in aiCharacters"
                  :key="char.id"
                  :label="char.name"
                  :value="char.id"
                />
              </el-select>
            </div>
            <div class="form-item">
              <label>剧情梗概/方向（可选）</label>
              <textarea
                v-model="aiPlotSummary"
                class="form-textarea"
                placeholder="描述续写的剧情走向、关键事件..."
                rows="3"
              />
            </div>
            <div class="form-item">
              <label>风格偏好（可选）</label>
              <input
                v-model="aiStylePreference"
                class="form-input"
                placeholder="如：轻松幽默、紧张刺激..."
              />
            </div>
            <button class="ai-btn-primary" :disabled="aiGenerating" @click="handleAIContinue">
              {{ aiGenerating ? '生成中...' : '开始续写' }}
            </button>
          </div>
          <div v-if="aiGenerating" class="ai-loading">AI 正在生成...</div>
          <div v-if="aiResult" class="ai-result">
            <div class="result-header">
              <span>AI 生成结果</span>
              <button class="btn-small" @click="insertAIResult">插入</button>
            </div>
            <div class="result-content">{{ aiResult }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useEditor, EditorContent } from '@tiptap/vue-3'
import StarterKit from '@tiptap/starter-kit'
import Placeholder from '@tiptap/extension-placeholder'
import { chapterApi, aiApi, characterApi } from '@/api'
import type { ChapterResponse, ChapterStatus, CharacterResponse } from '@/types'

const props = defineProps<{
  novelId: number
  chapter: ChapterResponse | null
  volumeId?: number | null
}>()

const emit = defineEmits<{
  saved: [chapter: ChapterResponse]
}>()

// 状态
const isCreating = computed(() => props.chapter === null)
const chapterTitle = ref('')
const chapterContent = ref('')
const chapterStatus = ref<string>('DRAFT')
const wordCount = computed(() => {
  // 计算纯文本字数，排除HTML标签
  const text = chapterContent.value.replace(/<[^>]*>/g, '').replace(/\s/g, '')
  return text.length
})
const saving = ref(false)
const lastSaved = ref<Date | null>(null)

// AI 相关
const showAIPanel = ref(false)
const aiMode = ref<'continue' | 'enhance'>('continue')
const aiGenerating = ref(false)
const aiResult = ref('')
const aiContinueLength = ref(500)
const aiPlotSummary = ref('')
const aiSelectedCharacters = ref<number[]>([])
const aiCharacters = ref<CharacterResponse[]>([])
const aiStylePreference = ref('')

// 编辑器
const editor = useEditor({
  content: '',
  extensions: [
    StarterKit,
    Placeholder.configure({
      placeholder: '开始写作...',
    }),
  ],
  onUpdate: ({ editor }) => {
    chapterContent.value = editor.getHTML()
  },
})

// 监听 chapter 变化，加载内容
watch(() => props.chapter, async (newChapter) => {
  if (newChapter && newChapter.id !== 0) {
    // 加载章节内容
    try {
      const detail = await chapterApi.get(props.novelId, newChapter.id)
      chapterTitle.value = detail.title
      chapterStatus.value = detail.status
      chapterContent.value = detail.content || ''  // 初始化字数统计
      editor.value?.commands.setContent(detail.content || '')
    } catch (error) {
      ElMessage.error('加载章节失败')
    }
  } else {
    // 新建章节，清空编辑器
    chapterTitle.value = ''
    chapterStatus.value = 'DRAFT'
    chapterContent.value = ''  // 清空字数统计
    editor.value?.commands.setContent('')
  }
}, { immediate: true })

onUnmounted(() => {
  editor.value?.destroy()
})

// 加载角色列表
const loadCharacters = async () => {
  try {
    aiCharacters.value = await characterApi.list(props.novelId)
  } catch (error) {
    console.error('加载角色列表失败', error)
  }
}

// 当小说ID变化时加载角色
watch(() => props.novelId, (newNovelId) => {
  if (newNovelId) {
    loadCharacters()
  }
}, { immediate: true })

const saveChapter = async () => {
  if (!chapterTitle.value.trim()) {
    ElMessage.warning('请输入章节标题')
    return
  }

  saving.value = true
  try {
    const data = {
      title: chapterTitle.value,
      content: editor.value?.getHTML() || '',
      status: chapterStatus.value as ChapterStatus,
      volumeId: props.volumeId,
    }

    if (isCreating.value || props.chapter?.id === 0) {
      const newChapter = await chapterApi.create(props.novelId, data)
      emit('saved', newChapter)
      ElMessage.success('创建成功')
    } else {
      await chapterApi.update(props.novelId, props.chapter!.id, data)
      emit('saved', props.chapter!)
      ElMessage.success('保存成功')
    }

    lastSaved.value = new Date()
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

const updateStatus = async () => {
  if (isCreating.value || props.chapter?.id === 0) return
  try {
    await chapterApi.updateStatus(props.novelId, props.chapter!.id, chapterStatus.value as ChapterStatus)
  } catch (error) {
    console.error('更新状态失败', error)
  }
}

// AI 续写
const handleAIContinue = async () => {
  aiGenerating.value = true
  aiResult.value = ''
  try {
    const chapterIdForAI = props.chapter?.id || 0
    const result = await aiApi.continueWriting(props.novelId, chapterIdForAI, {
      targetWordCount: aiContinueLength.value,
      participatingCharacterIds: aiSelectedCharacters.value.length > 0 ? aiSelectedCharacters.value : undefined,
      plotSummary: aiPlotSummary.value || undefined,
      stylePreference: aiStylePreference.value || undefined,
    })
    aiResult.value = result.generatedContent
  } catch (error) {
    ElMessage.error('AI 续写失败')
  } finally {
    aiGenerating.value = false
  }
}

const insertAIResult = () => {
  if (aiResult.value && editor.value) {
    editor.value.chain().focus().insertContent(aiResult.value).run()
    aiResult.value = ''
  }
}
</script>

<style scoped>
.chapter-editor-panel {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #0c1424 0%, #122238 50%, #0a1830 100%);
}

/* 空状态 */
.empty-editor {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: rgba(100, 180, 255, 0.6);
}

.empty-icon { font-size: 64px; margin-bottom: 24px; }
.empty-text { font-size: 22px; margin-bottom: 12px; }
.empty-hint { font-size: 16px; color: rgba(100, 180, 255, 0.5); }

/* 编辑器容器 */
.editor-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

/* 头部 */
.editor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 20px;
  background: rgba(18, 30, 50, 0.95);
  border-bottom: 1px solid rgba(100, 180, 255, 0.25);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.title-input {
  font-size: 16px;
  color: #8fd0ff;
  background: transparent;
  border: none;
  border-bottom: 1px solid rgba(100, 180, 255, 0.3);
  padding: 5px 10px;
  min-width: 200px;
}

.title-input:focus {
  outline: none;
  border-bottom-color: rgba(100, 180, 255, 0.7);
}

.word-count {
  color: rgba(100, 180, 255, 0.6);
  font-size: 12px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-select {
  min-width: 80px;
}

.header-btn {
  padding: 6px 12px;
  background: rgba(100, 180, 255, 0.15);
  border: 1px solid rgba(100, 180, 255, 0.4);
  border-radius: 4px;
  color: #8fd0ff;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 13px;
  min-width: 40px;
  text-align: center;
}

.header-btn:hover:not(:disabled) {
  background: rgba(100, 180, 255, 0.25);
}

.header-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.header-btn.save {
  background: rgba(100, 180, 255, 0.25);
  border-color: rgba(100, 180, 255, 0.5);
  font-weight: bold;
}

.header-btn.ai {
  min-width: 36px;
}

.ai-btn:hover {
  background: rgba(100, 180, 255, 0.25);
}

/* 编辑器主体 */
.editor-main {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.editor-content {
  flex: 1;
  overflow-y: auto;
  padding: 30px 50px;
}

.editor-content :deep(.tiptap) {
  min-height: 100%;
  outline: none;
  color: #8fd0ff;
  line-height: 2;
  font-size: 16px;
}

.editor-content :deep(.tiptap p) {
  margin-bottom: 1.2em;
}

.editor-content :deep(.tiptap p.is-editor-empty:first-child::before) {
  content: attr(data-placeholder);
  float: left;
  color: rgba(100, 180, 255, 0.4);
  pointer-events: none;
  height: 0;
}

/* AI 侧边栏 */
.ai-sidebar {
  width: 320px;
  background: rgba(18, 30, 50, 0.98);
  border-left: 1px solid rgba(100, 180, 255, 0.2);
  padding: 20px;
  overflow-y: auto;
}

.ai-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
}

.ai-tabs button {
  flex: 1;
  padding: 10px;
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.3);
  border-radius: 6px;
  color: rgba(100, 180, 255, 0.7);
  cursor: pointer;
  font-size: 14px;
}

.ai-tabs button.active {
  background: rgba(100, 180, 255, 0.2);
  color: #8fd0ff;
}

.ai-panel {
  background: rgba(100, 180, 255, 0.08);
  border-radius: 8px;
  padding: 20px;
}

.panel-desc {
  color: rgba(100, 180, 255, 0.6);
  font-size: 14px;
  margin-bottom: 15px;
}

.form-item {
  margin-bottom: 15px;
}

.form-item label {
  display: block;
  color: rgba(100, 180, 255, 0.8);
  font-size: 14px;
  margin-bottom: 8px;
}

.form-input {
  width: 100%;
  padding: 12px;
  background: rgba(100, 180, 255, 0.1);
  border: 1px solid rgba(100, 180, 255, 0.3);
  border-radius: 6px;
  color: #8fd0ff;
  font-size: 14px;
}

.form-select {
  width: 100%;
}

.form-textarea {
  width: 100%;
  padding: 12px;
  background: rgba(100, 180, 255, 0.1);
  border: 1px solid rgba(100, 180, 255, 0.3);
  border-radius: 6px;
  color: #8fd0ff;
  font-size: 14px;
  resize: vertical;
  min-height: 60px;
}

.ai-btn-primary {
  width: 100%;
  padding: 12px;
  background: rgba(100, 180, 255, 0.25);
  border: 1px solid rgba(100, 180, 255, 0.5);
  border-radius: 8px;
  color: #8fd0ff;
  cursor: pointer;
  font-size: 15px;
}

.ai-btn-primary:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.ai-loading {
  margin-top: 20px;
  color: rgba(100, 180, 255, 0.7);
  text-align: center;
  font-size: 14px;
}

.ai-result {
  margin-top: 20px;
  background: rgba(100, 180, 255, 0.1);
  border-radius: 8px;
  padding: 15px;
}

.result-header {
  display: flex;
  justify-content: space-between;
  color: #8fd0ff;
  margin-bottom: 10px;
  font-size: 14px;
}

.btn-small {
  padding: 6px 14px;
  background: rgba(100, 180, 255, 0.25);
  border: 1px solid rgba(100, 180, 255, 0.4);
  border-radius: 6px;
  color: #8fd0ff;
  cursor: pointer;
  font-size: 13px;
}

.result-content {
  color: rgba(100, 180, 255, 0.85);
  font-size: 14px;
  line-height: 1.7;
  max-height: 250px;
  overflow-y: auto;
}
</style>