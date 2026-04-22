<template>
  <div class="chapter-editor-page">
    <!-- 顶部工具栏 -->
    <header class="editor-header">
      <div class="header-left">
        <button class="back-btn" @click="goBack">← 返回</button>
        <div class="chapter-info">
          <input
            v-model="chapterTitle"
            class="title-input"
            placeholder="章节标题"
          />
          <span class="word-count">{{ wordCount }} 字</span>
        </div>
      </div>
      <div class="header-right">
        <span class="auto-save-status" :class="{ saved: lastSaved }">
          {{ autoSaveStatus }}
        </span>
        <el-select v-model="chapterStatus" size="small" popper-class="dark-select-dropdown" @change="updateStatus">
          <el-option label="草稿" value="DRAFT" />
          <el-option label="写作中" value="IN_PROGRESS" />
          <el-option label="已完成" value="COMPLETED" />
        </el-select>
        <button class="save-btn" :disabled="saving" @click="saveChapter">
          {{ saving ? '保存中...' : '保存' }}
        </button>
      </div>
    </header>

    <!-- 主编辑区 -->
    <div class="editor-container">
      <!-- 编辑器主体 -->
      <div class="editor-main">
        <div class="editor-content">
          <editor-content :editor="editor" />
        </div>
      </div>

      <!-- AI 助手侧边栏 -->
      <div class="ai-sidebar" :class="{ open: showAIPanel }">
        <div class="sidebar-toggle" @click="showAIPanel = !showAIPanel">
          <span v-if="!showAIPanel">&lt; AI助手</span>
          <span v-else>&gt;</span>
        </div>
        <div v-if="showAIPanel" class="sidebar-content">
          <div class="ai-tabs">
            <button :class="{ active: aiMode === 'continue' }" @click="aiMode = 'continue'">续写</button>
            <button :class="{ active: aiMode === 'expand' }" @click="aiMode = 'expand'">扩写</button>
            <button :class="{ active: aiMode === 'enhance' }" @click="aiMode = 'enhance'">增强</button>
            <button :class="{ active: aiMode === 'imitate' }" @click="aiMode = 'imitate'">仿写</button>
            <button :class="{ active: aiMode === 'variations' }" @click="aiMode = 'variations'">多版本</button>
            <button :class="{ active: aiMode === 'quality' }" @click="aiMode = 'quality'">评估</button>
            <button :class="{ active: aiMode === 'roleplay' }" @click="aiMode = 'roleplay'">对话</button>
            <button :class="{ active: aiMode === 'validate' }" @click="aiMode = 'validate'">校验</button>
          </div>

          <!-- AI 续写面板 -->
          <div v-if="aiMode === 'continue'" class="ai-panel">
            <div class="panel-desc">AI 将根据当前内容续写后续情节</div>
            <div class="form-item">
              <label>续写字数</label>
              <input v-model.number="aiContinueLength" type="number" class="form-input" />
            </div>
            <button class="ai-btn" :disabled="aiGenerating" @click="handleAIContinue">
              {{ aiGenerating ? '生成中...' : '开始续写' }}
            </button>
          </div>

          <!-- AI 扩写面板 -->
          <div v-if="aiMode === 'expand'" class="ai-panel">
            <div class="panel-desc">选中文字后点击扩写</div>
            <div class="selected-text" v-if="selectedText">
              "{{ selectedText.substring(0, 50) }}..."
            </div>
            <button class="ai-btn" :disabled="!selectedText || aiGenerating" @click="handleAIExpand">
              {{ aiGenerating ? '生成中...' : '扩写选中内容' }}
            </button>
          </div>

          <!-- 多版本面板 -->
          <div v-if="aiMode === 'variations'" class="ai-panel">
            <div class="panel-desc">生成多个版本供选择</div>
            <div class="form-item">
              <label>生成数量</label>
              <input v-model.number="aiVariationCount" type="number" min="2" max="5" class="form-input" />
            </div>
            <button class="ai-btn" :disabled="aiGenerating" @click="handleAIVariations">
              {{ aiGenerating ? '生成中...' : '生成多版本' }}
            </button>
          </div>

          <!-- 智能增强面板 -->
          <div v-if="aiMode === 'enhance'" class="ai-panel">
            <EnhancePanel
              :chapter-id="Number(chapterId)"
              :selected-text="getSelectedText()"
              @insert="insertAIResult"
            />
          </div>

          <!-- 仿写面板 -->
          <div v-if="aiMode === 'imitate'" class="ai-panel">
            <ImitatePanel
              :chapter-id="Number(chapterId)"
              :selected-text="getSelectedText()"
              @insert="insertAIResult"
            />
          </div>

          <!-- 质量评估面板 -->
          <div v-if="aiMode === 'quality'" class="ai-panel">
            <QualityPanel :chapter-id="Number(chapterId)" />
          </div>

          <!-- 角色对话面板 -->
          <div v-if="aiMode === 'roleplay'" class="ai-panel roleplay-panel-container">
            <RoleplayPanel :novel-id="novelId" />
          </div>

          <!-- 内容校验面板 -->
          <div v-if="aiMode === 'validate'" class="ai-panel">
            <ValidationPanel
              :novel-id="novelId"
              :chapter-id="Number(chapterId)"
              :content="editor?.getHTML() || ''"
            />
          </div>

          <!-- AI 生成结果 -->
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

    <!-- 版本历史抽屉 -->
    <el-drawer v-model="showVersionHistory" title="版本历史" direction="rtl" size="400px">
      <div class="version-list">
        <div v-for="version in versions" :key="version.id" class="version-item">
          <div class="version-info">
            <span class="version-number">v{{ version.versionNumber }}</span>
            <span class="version-date">{{ formatDate(version.createdAt) }}</span>
            <span class="version-words">{{ version.wordCount }}字</span>
          </div>
          <div class="version-actions">
            <button @click="previewVersion(version)">预览</button>
            <button @click="rollbackVersion(version)">恢复</button>
          </div>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useEditor, EditorContent } from '@tiptap/vue-3'
import StarterKit from '@tiptap/starter-kit'
import Placeholder from '@tiptap/extension-placeholder'
import { chapterApi, aiApi } from '@/api'
import type { ChapterVersionResponse, ChapterStatus } from '@/types'
import QualityPanel from '@/components/ai/QualityPanel.vue'
import ImitatePanel from '@/components/ai/ImitatePanel.vue'
import RoleplayPanel from '@/components/ai/RoleplayPanel.vue'
import EnhancePanel from '@/components/ai/EnhancePanel.vue'
import ValidationPanel from '@/components/validation/ValidationPanel.vue'

const route = useRoute()
const router = useRouter()

const novelId = computed(() => Number(route.params.novelId))
const chapterId = computed(() => route.params.chapterId as string)
const volumeId = computed(() => route.query.volumeId ? Number(route.query.volumeId) : null)
const isNewChapter = computed(() => chapterId.value === 'new' || chapterId.value === '0')

// 章节数据
const chapterTitle = ref('')
const chapterContent = ref('')
const chapterStatus = ref<string>('DRAFT')
const wordCount = computed(() => chapterContent.value.length)
const saving = ref(false)
const lastSaved = ref<Date | null>(null)
const autoSaveStatus = computed(() => {
  if (lastSaved.value) {
    return `已保存 ${lastSaved.value.toLocaleTimeString()}`
  }
  return '未保存'
})

// 编辑器
const editor = useEditor({
  content: chapterContent.value,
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

// AI 相关
const showAIPanel = ref(false)
const aiMode = ref<'continue' | 'expand' | 'variations' | 'enhance' | 'imitate' | 'quality' | 'roleplay' | 'validate'>('continue')
const aiGenerating = ref(false)
const aiResult = ref('')
const aiContinueLength = ref(500)
const aiVariationCount = ref(3)
const selectedText = ref('')

// 获取选中文本
const getSelectedText = () => {
  const { from, to, empty } = editor.value?.state.selection || {}
  if (empty || from === undefined || to === undefined) return ''
  return editor.value?.state.doc.textBetween(from, to) || ''
}

// 版本历史
const showVersionHistory = ref(false)
const versions = ref<ChapterVersionResponse[]>([])

onMounted(async () => {
  if (!isNewChapter.value) {
    await loadChapter()
    await loadVersions()
  }
})

onUnmounted(() => {
  editor.value?.destroy()
})

const loadChapter = async () => {
  try {
    const chapter = await chapterApi.get(novelId.value, Number(chapterId.value))
    chapterTitle.value = chapter.title
    chapterStatus.value = chapter.status
    editor.value?.commands.setContent(chapter.content || '')
  } catch (error) {
    ElMessage.error('加载章节失败')
  }
}

const loadVersions = async () => {
  try {
    versions.value = await chapterApi.versions(novelId.value, Number(chapterId.value))
  } catch (error) {
    console.error('加载版本历史失败', error)
  }
}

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
      volumeId: volumeId.value,  // 传递卷ID
    }

    if (isNewChapter.value) {
      const newChapter = await chapterApi.create(novelId.value, data)
      router.replace({
        name: 'ChapterEditor',
        params: { novelId: novelId.value, chapterId: newChapter.id },
      })
    } else {
      await chapterApi.update(novelId.value, Number(chapterId.value), data)
    }

    lastSaved.value = new Date()
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

const updateStatus = async () => {
  if (isNewChapter.value) return
  try {
    await chapterApi.updateStatus(novelId.value, Number(chapterId.value), chapterStatus.value as ChapterStatus)
  } catch (error) {
    console.error('更新状态失败', error)
  }
}

const goBack = () => {
  router.push({ name: 'NovelDetail', params: { id: novelId.value } })
}

// AI 功能
const handleAIContinue = async () => {
  aiGenerating.value = true
  aiResult.value = ''
  try {
    const result = await aiApi.continueWriting(novelId.value, Number(chapterId.value), {
      maxLength: aiContinueLength.value,
    })
    aiResult.value = result.generatedContent
  } catch (error) {
    ElMessage.error('AI 续写失败')
  } finally {
    aiGenerating.value = false
  }
}

const handleAIExpand = async () => {
  aiGenerating.value = true
  aiResult.value = ''
  try {
    const result = await aiApi.expand(Number(chapterId.value), {
      selectedText: selectedText.value,
    })
    aiResult.value = result.generatedContent
  } catch (error) {
    ElMessage.error('AI 扩写失败')
  } finally {
    aiGenerating.value = false
  }
}

const handleAIVariations = async () => {
  aiGenerating.value = true
  aiResult.value = ''
  try {
    const results = await aiApi.variations(Number(chapterId.value), {
      context: editor.value?.getText().slice(-500) || '',
      count: aiVariationCount.value,
    })
    aiResult.value = results.map((r, i) => `【版本${i + 1}】\n${r.generatedContent}`).join('\n\n---\n\n')
  } catch (error) {
    ElMessage.error('AI 生成失败')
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

const previewVersion = async (_version: ChapterVersionResponse) => {
  // TODO: 实现版本预览
  ElMessage.info('版本预览功能开发中')
}

const rollbackVersion = async (version: ChapterVersionResponse) => {
  try {
    await chapterApi.rollback(novelId.value, Number(chapterId.value), version.id)
    await loadChapter()
    ElMessage.success('已恢复到该版本')
  } catch (error) {
    ElMessage.error('恢复失败')
  }
}

const formatDate = (date: string) => {
  return new Date(date).toLocaleString('zh-CN')
}
</script>

<style scoped>
.chapter-editor-page {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #0c1424 0%, #122238 50%, #0a1830 100%);
}

/* 头部 */
.editor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: rgba(18, 30, 50, 0.95);
  border-bottom: 1px solid rgba(100, 180, 255, 0.3);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.back-btn {
  padding: 8px 16px;
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.4);
  border-radius: 6px;
  color: #8fd0ff;
  cursor: pointer;
  transition: all 0.2s;
}

.back-btn:hover {
  border-color: rgba(100, 180, 255, 0.7);
  background: rgba(100, 180, 255, 0.1);
}

.chapter-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.title-input {
  font-size: 18px;
  color: #8fd0ff;
  background: transparent;
  border: none;
  border-bottom: 1px solid rgba(100, 180, 255, 0.3);
  padding: 5px 10px;
  min-width: 300px;
}

.title-input:focus {
  outline: none;
  border-bottom-color: rgba(100, 180, 255, 0.6);
}

.word-count {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 15px;
}

.auto-save-status {
  color: rgba(100, 180, 255, 0.5);
  font-size: 12px;
}

.auto-save-status.saved {
  color: rgba(100, 255, 150, 0.7);
}

.save-btn {
  padding: 10px 24px;
  background: rgba(100, 180, 255, 0.25);
  border: 1px solid rgba(100, 180, 255, 0.6);
  border-radius: 8px;
  color: #8fd0ff;
  cursor: pointer;
  transition: all 0.2s;
}

.save-btn:hover:not(:disabled) {
  background: rgba(100, 180, 255, 0.35);
  box-shadow: 0 0 20px rgba(100, 180, 255, 0.3);
}

.save-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 编辑器容器 */
.editor-container {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.editor-main {
  flex: 1;
  overflow-y: auto;
  padding: 40px;
}

.editor-content {
  max-width: 800px;
  margin: 0 auto;
  min-height: 100%;
  background: rgba(100, 180, 255, 0.05);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 12px;
  padding: 40px;
}

/* Tiptap 编辑器样式 */
.editor-content :deep(.tiptap) {
  min-height: 500px;
  outline: none;
}

.editor-content :deep(.tiptap p) {
  color: #8fd0ff;
  line-height: 1.8;
  margin-bottom: 1em;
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
  width: 0;
  background: rgba(18, 30, 50, 0.98);
  border-left: 1px solid rgba(100, 180, 255, 0.2);
  transition: width 0.3s;
  position: relative;
}

.ai-sidebar.open {
  width: 350px;
}

.sidebar-toggle {
  position: absolute;
  left: -40px;
  top: 50%;
  transform: translateY(-50%);
  padding: 20px 10px;
  background: rgba(100, 180, 255, 0.15);
  border-radius: 8px 0 0 8px;
  color: #8fd0ff;
  cursor: pointer;
  writing-mode: vertical-rl;
}

.sidebar-content {
  padding: 20px;
  height: 100%;
  overflow-y: auto;
}

.ai-tabs {
  display: flex;
  gap: 5px;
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
  transition: all 0.2s;
}

.ai-tabs button.active {
  background: rgba(100, 180, 255, 0.2);
  border-color: rgba(100, 180, 255, 0.5);
  color: #8fd0ff;
}

.ai-panel {
  background: rgba(100, 180, 255, 0.08);
  border-radius: 8px;
  padding: 20px;
}

.roleplay-panel-container {
  padding: 0;
  background: transparent;
  height: 400px;
  overflow: hidden;
}

.panel-desc {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
  margin-bottom: 15px;
}

.form-item {
  margin-bottom: 15px;
}

.form-item label {
  display: block;
  color: rgba(100, 180, 255, 0.8);
  font-size: 13px;
  margin-bottom: 8px;
}

.form-input {
  width: 100%;
  padding: 10px;
  background: rgba(100, 180, 255, 0.1);
  border: 1px solid rgba(100, 180, 255, 0.3);
  border-radius: 6px;
  color: #8fd0ff;
}

.ai-btn {
  width: 100%;
  padding: 12px;
  background: rgba(100, 180, 255, 0.25);
  border: 1px solid rgba(100, 180, 255, 0.5);
  border-radius: 8px;
  color: #8fd0ff;
  cursor: pointer;
  transition: all 0.2s;
}

.ai-btn:hover:not(:disabled) {
  background: rgba(100, 180, 255, 0.35);
}

.ai-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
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
  align-items: center;
  margin-bottom: 10px;
  color: #8fd0ff;
}

.btn-small {
  padding: 5px 12px;
  background: rgba(100, 180, 255, 0.25);
  border: 1px solid rgba(100, 180, 255, 0.4);
  border-radius: 4px;
  color: #8fd0ff;
  cursor: pointer;
  font-size: 12px;
}

.result-content {
  color: rgba(100, 180, 255, 0.85);
  font-size: 14px;
  line-height: 1.7;
  max-height: 300px;
  overflow-y: auto;
}

/* 版本历史 */
.version-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  background: rgba(100, 180, 255, 0.08);
  border-radius: 8px;
  margin-bottom: 10px;
}

.version-info {
  display: flex;
  gap: 15px;
  color: rgba(100, 180, 255, 0.8);
  font-size: 13px;
}

.version-actions button {
  padding: 5px 12px;
  margin-left: 8px;
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.4);
  border-radius: 4px;
  color: #8fd0ff;
  cursor: pointer;
  font-size: 12px;
}
</style>