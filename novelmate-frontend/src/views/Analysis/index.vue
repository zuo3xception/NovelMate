<template>
  <div class="analysis-page">
    <header class="page-header">
      <h1>📊 内容分析</h1>
      <p>AI驱动的内容分析工具，帮助你优化作品</p>
    </header>

    <div class="analysis-content">
      <!-- 导入区域 -->
      <div class="import-section">
        <div class="section-header">
          <h2>导入小说</h2>
          <p class="section-desc">支持 TXT、EPUB、DOCX 格式</p>
        </div>

        <div class="upload-area" @click="triggerUpload" @dragover.prevent @drop.prevent="handleDrop">
          <input ref="fileInput" type="file" accept=".txt,.epub,.docx" hidden @change="handleFileChange" />
          <div v-if="!uploadingFile" class="upload-placeholder">
            <div class="upload-icon">📄</div>
            <p>拖拽文件到这里，或点击选择</p>
            <p class="upload-hint">最大支持 10MB</p>
          </div>
          <div v-else class="upload-progress">
            <div class="progress-spinner"></div>
            <p>正在导入...</p>
          </div>
        </div>

        <div v-if="uploadForm.show" class="upload-form">
          <div class="form-item">
            <label>小说标题</label>
            <input v-model="uploadForm.title" class="form-input" placeholder="输入小说标题" />
          </div>
          <div class="form-item">
            <label>文件格式</label>
            <select v-model="uploadForm.format" class="form-select">
              <option value="TXT">TXT</option>
              <option value="EPUB">EPUB</option>
              <option value="DOCX">DOCX</option>
            </select>
          </div>
          <div class="form-actions">
            <button class="btn secondary" @click="cancelUpload">取消</button>
            <button class="btn primary" :disabled="!uploadForm.title" @click="doImport">确认导入</button>
          </div>
        </div>
      </div>

      <!-- 导入历史 -->
      <div class="imports-section">
        <div class="section-header">
          <h2>导入记录</h2>
        </div>

        <div v-if="imports.length === 0" class="empty-state">
          <p>暂无导入记录</p>
        </div>

        <div v-else class="imports-list">
          <div v-for="item in imports" :key="item.id" class="import-item" @click="selectImport(item)">
            <div class="import-info">
              <span class="import-title">{{ item.novelTitle }}</span>
              <span class="import-meta">{{ item.fileFormat }} · {{ item.wordCount }}字</span>
              <span class="import-status" :class="item.status.toLowerCase()">
                {{ getStatusText(item.status) }}
              </span>
            </div>
            <div class="import-actions">
              <button class="btn-small" @click.stop="analyzeImport(item)">分析</button>
              <button class="btn-small danger" @click.stop="deleteImport(item)">删除</button>
            </div>
          </div>
        </div>
      </div>

      <!-- 分析结果 -->
      <div v-if="selectedImport" class="analysis-results">
        <div class="results-header">
          <h2>{{ selectedImport.novelTitle }} - 分析结果</h2>
          <button class="btn small" @click="closeAnalysis">关闭</button>
        </div>

        <!-- 分析类型选择 -->
        <div class="analysis-tabs">
          <button :class="{ active: analysisTab === 'structure' }" @click="analysisTab = 'structure'">
            📖 结构分析
          </button>
          <button :class="{ active: analysisTab === 'character' }" @click="analysisTab = 'character'">
            👤 角色分析
          </button>
          <button :class="{ active: analysisTab === 'emotion' }" @click="analysisTab = 'emotion'">
            💭 情感曲线
          </button>
          <button :class="{ active: analysisTab === 'consistency' }" @click="analysisTab = 'consistency'">
            ✅ 一致性检查
          </button>
          <button :class="{ active: analysisTab === 'plot' }" @click="analysisTab = 'plot'">
            🎭 情节分析
          </button>
          <button :class="{ active: analysisTab === 'style' }" @click="analysisTab = 'style'">
            🎨 风格分析
          </button>
        </div>

        <!-- 加载状态 -->
        <div v-if="analysisLoading" class="analysis-loading">
          <div class="progress-spinner"></div>
          <p>正在分析...</p>
        </div>

        <!-- 结构分析 -->
        <div v-else-if="analysisTab === 'structure' && structureAnalysis" class="analysis-panel">
          <div class="analysis-card">
            <h3>整体结构</h3>
            <div class="structure-summary">
              <div class="stat-item">
                <span class="stat-label">总章节</span>
                <span class="stat-value">{{ structureAnalysis.totalChapters }}</span>
              </div>
              <div class="stat-item">
                <span class="stat-label">总字数</span>
                <span class="stat-value">{{ structureAnalysis.totalWords }}</span>
              </div>
              <div class="stat-item">
                <span class="stat-label">平均章节长度</span>
                <span class="stat-value">{{ structureAnalysis.avgChapterLength }}</span>
              </div>
            </div>
          </div>
          <div class="analysis-card">
            <h3>章节分布</h3>
            <div class="chapter-distribution">
              <div v-for="(chapter, idx) in structureAnalysis.chapters" :key="idx" class="chapter-bar">
                <span class="chapter-num">第{{ chapter.chapterNumber }}章</span>
                <div class="bar-container">
                  <div class="bar-fill" :style="{ width: getBarWidth(chapter.wordCount, structureAnalysis.maxChapterLength) }"></div>
                </div>
                <span class="chapter-words">{{ chapter.wordCount }}字</span>
              </div>
            </div>
          </div>
          <div v-if="structureAnalysis.pacingAnalysis" class="analysis-card">
            <h3>节奏分析</h3>
            <p class="analysis-text">{{ structureAnalysis.pacingAnalysis }}</p>
          </div>
        </div>

        <!-- 角色分析 -->
        <div v-else-if="analysisTab === 'character' && characterAnalysis" class="analysis-panel">
          <div class="analysis-card">
            <h3>主要角色</h3>
            <div class="character-list">
              <div v-for="char in characterAnalysis.mainCharacters" :key="char.name" class="character-item">
                <div class="char-avatar">{{ char.name.charAt(0) }}</div>
                <div class="char-info">
                  <span class="char-name">{{ char.name }}</span>
                  <span class="char-role">{{ char.role }}</span>
                  <p class="char-desc">{{ char.description }}</p>
                </div>
                <div class="char-stats">
                  <span>出场次数: {{ char.appearanceCount }}</span>
                  <span>重要度: {{ char.importanceScore }}</span>
                </div>
              </div>
            </div>
          </div>
          <div v-if="characterAnalysis.relationshipMap" class="analysis-card">
            <h3>角色关系</h3>
            <div class="relationship-list">
              <div v-for="rel in characterAnalysis.relationshipMap" :key="rel.from + rel.to" class="relationship-item">
                <span class="rel-from">{{ rel.from }}</span>
                <span class="rel-type">{{ rel.relationship }}</span>
                <span class="rel-to">{{ rel.to }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 情感分析 -->
        <div v-else-if="analysisTab === 'emotion' && emotionAnalysis" class="analysis-panel">
          <div class="analysis-card">
            <h3>情感曲线</h3>
            <div class="emotion-chart">
              <div class="chart-container">
                <div v-for="(point, idx) in emotionAnalysis.emotionCurve" :key="idx"
                     class="emotion-point"
                     :style="{ left: `${(idx / emotionAnalysis.emotionCurve.length) * 100}%`, bottom: `${point.value * 50}%` }">
                  <div class="point-dot" :class="getEmotionClass(point.emotion)"></div>
                </div>
              </div>
              <div class="chart-labels">
                <span>低</span>
                <span>中</span>
                <span>高</span>
              </div>
            </div>
          </div>
          <div class="analysis-card">
            <h3>情感分布</h3>
            <div class="emotion-stats">
              <div v-for="stat in emotionAnalysis.emotionDistribution" :key="stat.emotion" class="emotion-stat">
                <span class="emotion-label" :class="getEmotionClass(stat.emotion)">{{ stat.emotion }}</span>
                <span class="emotion-percent">{{ stat.percentage }}%</span>
              </div>
            </div>
          </div>
          <div v-if="emotionAnalysis.keyEmotionalMoments" class="analysis-card">
            <h3>情感高潮点</h3>
            <div class="moment-list">
              <div v-for="moment in emotionAnalysis.keyEmotionalMoments" :key="moment.chapter" class="moment-item">
                <span class="moment-chapter">第{{ moment.chapter }}章</span>
                <span class="moment-emotion">{{ moment.emotion }}</span>
                <span class="moment-desc">{{ moment.description }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 一致性检查 -->
        <div v-else-if="analysisTab === 'consistency' && consistencyAnalysis" class="analysis-panel">
          <div class="analysis-card">
            <h3>一致性评分</h3>
            <div class="consistency-score">
              <div class="score-circle" :class="getScoreClass(consistencyAnalysis.overallScore)">
                {{ consistencyAnalysis.overallScore }}
              </div>
              <p class="score-label">整体一致性得分</p>
            </div>
          </div>
          <div v-if="consistencyAnalysis.issues?.length" class="analysis-card warning">
            <h3>发现的问题</h3>
            <div class="issue-list">
              <div v-for="issue in consistencyAnalysis.issues" :key="issue.type + issue.location" class="issue-item">
                <span class="issue-type">{{ issue.type }}</span>
                <span class="issue-location">{{ issue.location }}</span>
                <p class="issue-desc">{{ issue.description }}</p>
                <p class="issue-suggestion">建议: {{ issue.suggestion }}</p>
              </div>
            </div>
          </div>
          <div v-else class="analysis-card success">
            <h3>✓ 无明显一致性问题</h3>
          </div>
        </div>

        <!-- 情节分析 -->
        <div v-else-if="analysisTab === 'plot' && plotAnalysis" class="analysis-panel">
          <div class="analysis-card">
            <h3>情节结构</h3>
            <div class="plot-structure">
              <div v-for="stage in plotAnalysis.plotStages" :key="stage.name" class="stage-item">
                <span class="stage-name">{{ stage.name }}</span>
                <span class="stage-range">第{{ stage.startChapter }}-{{ stage.endChapter }}章</span>
                <p class="stage-desc">{{ stage.description }}</p>
              </div>
            </div>
          </div>
          <div v-if="plotAnalysis.conflicts" class="analysis-card">
            <h3>冲突分析</h3>
            <div class="conflict-list">
              <div v-for="conflict in plotAnalysis.conflicts" :key="conflict.type" class="conflict-item">
                <span class="conflict-type">{{ conflict.type }}</span>
                <span class="conflict-intensity">强度: {{ conflict.intensity }}</span>
                <p class="conflict-desc">{{ conflict.description }}</p>
              </div>
            </div>
          </div>
          <div v-if="plotAnalysis.pacingScore" class="analysis-card">
            <h3>节奏评分</h3>
            <div class="pacing-score">
              <span class="score-value">{{ plotAnalysis.pacingScore }}</span>
              <p class="score-desc">{{ plotAnalysis.pacingAnalysis }}</p>
            </div>
          </div>
        </div>

        <!-- 风格分析 -->
        <div v-else-if="analysisTab === 'style' && styleAnalysis" class="analysis-panel">
          <div class="analysis-card">
            <h3>写作风格</h3>
            <div class="style-tags">
              <span v-for="tag in styleAnalysis.styleTags" :key="tag" class="style-tag">{{ tag }}</span>
            </div>
          </div>
          <div class="analysis-card">
            <h3>语言特征</h3>
            <div class="language-stats">
              <div class="stat-row">
                <span class="stat-label">平均句子长度</span>
                <span class="stat-value">{{ styleAnalysis.avgSentenceLength }}字</span>
              </div>
              <div class="stat-row">
                <span class="stat-label">对话占比</span>
                <span class="stat-value">{{ styleAnalysis.dialogueRatio }}%</span>
              </div>
              <div class="stat-row">
                <span class="stat-label">描写占比</span>
                <span class="stat-value">{{ styleAnalysis.descriptionRatio }}%</span>
              </div>
              <div class="stat-row">
                <span class="stat-label">形容词密度</span>
                <span class="stat-value">{{ styleAnalysis.adjectiveDensity }}</span>
              </div>
            </div>
          </div>
          <div v-if="styleAnalysis.frequentWords" class="analysis-card">
            <h3>高频词汇</h3>
            <div class="word-cloud">
              <span v-for="word in styleAnalysis.frequentWords.slice(0, 20)" :key="word.word"
                    class="word-item"
                    :style="{ fontSize: `${Math.min(word.count / 10 + 12, 24)}px` }">
                {{ word.word }}
              </span>
            </div>
          </div>
        </div>

        <!-- 无数据提示 -->
        <div v-else class="no-data">
          <p>点击"分析"按钮开始分析</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { analysisApi } from '@/api'
import type {
  ImportNovelResponse,
  StructureAnalysis,
  CharacterAnalysis,
  EmotionAnalysis,
  ConsistencyAnalysis,
  PlotAnalysisResult,
  StyleAnalysisResult,
} from '@/types'

// 文件上传
const fileInput = ref<HTMLInputElement>()
const uploadingFile = ref(false)
const selectedFile = ref<File | null>(null)
const uploadForm = reactive({
  show: false,
  title: '',
  format: 'TXT' as string,
})

// 导入记录
const imports = ref<ImportNovelResponse[]>([])
const selectedImport = ref<ImportNovelResponse | null>(null)

// 分析结果
const analysisTab = ref('structure')
const analysisLoading = ref(false)
const structureAnalysis = ref<StructureAnalysis | null>(null)
const characterAnalysis = ref<CharacterAnalysis | null>(null)
const emotionAnalysis = ref<EmotionAnalysis | null>(null)
const consistencyAnalysis = ref<ConsistencyAnalysis | null>(null)
const plotAnalysis = ref<PlotAnalysisResult | null>(null)
const styleAnalysis = ref<StyleAnalysisResult | null>(null)

onMounted(() => {
  loadImports()
})

const loadImports = async () => {
  try {
    imports.value = await analysisApi.listImports()
  } catch (error) {
    imports.value = []
  }
}

const triggerUpload = () => {
  if (!uploadingFile.value && !uploadForm.show) {
    fileInput.value?.click()
  }
}

const handleFileChange = (e: Event) => {
  const file = (e.target as HTMLInputElement).files?.[0]
  if (file) {
    selectedFile.value = file
    uploadForm.title = file.name.replace(/\.(txt|epub|docx)$/i, '')
    uploadForm.format = file.name.split('.').pop()?.toUpperCase() || 'TXT'
    uploadForm.show = true
  }
}

const handleDrop = (e: DragEvent) => {
  const file = e.dataTransfer?.files?.[0]
  if (file) {
    const ext = file.name.split('.').pop()?.toLowerCase()
    if (['txt', 'epub', 'docx'].includes(ext || '')) {
      selectedFile.value = file
      uploadForm.title = file.name.replace(/\.(txt|epub|docx)$/i, '')
      uploadForm.format = ext?.toUpperCase() || 'TXT'
      uploadForm.show = true
    } else {
      ElMessage.warning('只支持 TXT、EPUB、DOCX 格式')
    }
  }
}

const cancelUpload = () => {
  uploadForm.show = false
  selectedFile.value = null
  if (fileInput.value) fileInput.value.value = ''
}

const doImport = async () => {
  if (!selectedFile.value || !uploadForm.title) return

  uploadingFile.value = true
  uploadForm.show = false

  try {
    const result = await analysisApi.importNovel(uploadForm.title, uploadForm.format, selectedFile.value)
    ElMessage.success('导入成功')
    imports.value.unshift(result)
    selectedFile.value = null
    if (fileInput.value) fileInput.value.value = ''
  } catch (error) {
    ElMessage.error('导入失败')
  } finally {
    uploadingFile.value = false
  }
}

const selectImport = (item: ImportNovelResponse) => {
  selectedImport.value = item
  clearAnalysis()
}

const analyzeImport = async (item: ImportNovelResponse) => {
  selectedImport.value = item
  clearAnalysis()
  await runAnalysis()
}

const runAnalysis = async () => {
  if (!selectedImport.value) return

  analysisLoading.value = true
  clearAnalysis()

  try {
    const importId = selectedImport.value.id

    // 根据当前标签页加载对应分析
    if (analysisTab.value === 'structure') {
      structureAnalysis.value = await analysisApi.structureAnalysis(importId)
    } else if (analysisTab.value === 'character') {
      characterAnalysis.value = await analysisApi.characterAnalysis(importId)
    } else if (analysisTab.value === 'emotion') {
      emotionAnalysis.value = await analysisApi.emotionAnalysis(importId)
    } else if (analysisTab.value === 'consistency') {
      consistencyAnalysis.value = await analysisApi.consistencyCheck(importId)
    } else if (analysisTab.value === 'plot') {
      plotAnalysis.value = await analysisApi.plotAnalysis(importId)
    } else if (analysisTab.value === 'style') {
      styleAnalysis.value = await analysisApi.styleAnalysis(importId)
    }
  } catch (error) {
    ElMessage.error('分析失败')
  } finally {
    analysisLoading.value = false
  }
}

const clearAnalysis = () => {
  structureAnalysis.value = null
  characterAnalysis.value = null
  emotionAnalysis.value = null
  consistencyAnalysis.value = null
  plotAnalysis.value = null
  styleAnalysis.value = null
}

const closeAnalysis = () => {
  selectedImport.value = null
  clearAnalysis()
}

const deleteImport = async (item: ImportNovelResponse) => {
  try {
    await ElMessageBox.confirm(`确定删除《${item.novelTitle}》的导入记录？`, '确认删除', { type: 'warning' })
    await analysisApi.deleteImport(item.id)
    ElMessage.success('已删除')
    imports.value = imports.value.filter(i => i.id !== item.id)
    if (selectedImport.value?.id === item.id) {
      closeAnalysis()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    PENDING: '等待处理',
    PROCESSING: '处理中',
    COMPLETED: '已完成',
    FAILED: '失败',
  }
  return map[status] || status
}

const getBarWidth = (value: number, max: number) => {
  return `${Math.min((value / max) * 100, 100)}%`
}

const getEmotionClass = (emotion: string) => {
  const classes: Record<string, string> = {
    joy: 'emotion-positive',
    happy: 'emotion-positive',
    excitement: 'emotion-positive',
    sad: 'emotion-negative',
    anger: 'emotion-negative',
    fear: 'emotion-negative',
    neutral: 'emotion-neutral',
  }
  return classes[emotion.toLowerCase()] || 'emotion-neutral'
}

const getScoreClass = (score: number) => {
  if (score >= 80) return 'score-good'
  if (score >= 60) return 'score-medium'
  return 'score-low'
}
</script>

<style scoped>
.analysis-page {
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

.section-header {
  margin-bottom: 15px;
}

.section-header h2 {
  color: #8fd0ff;
  font-size: 18px;
  margin: 0 0 5px 0;
}

.section-desc {
  color: rgba(100, 180, 255, 0.5);
  font-size: 14px;
  margin: 0;
}

/* 导入区域 */
.import-section {
  margin-bottom: 30px;
}

.upload-area {
  border: 2px dashed rgba(100, 180, 255, 0.3);
  border-radius: 12px;
  padding: 40px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
  background: rgba(100, 180, 255, 0.05);
}

.upload-area:hover {
  border-color: rgba(100, 180, 255, 0.5);
  background: rgba(100, 180, 255, 0.08);
}

.upload-icon {
  font-size: 48px;
  margin-bottom: 15px;
}

.upload-placeholder p {
  color: rgba(100, 180, 255, 0.7);
  margin: 0 0 5px 0;
}

.upload-hint {
  font-size: 12px;
  color: rgba(100, 180, 255, 0.5);
}

.upload-progress {
  color: #8fd0ff;
}

.progress-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid rgba(100, 180, 255, 0.2);
  border-top-color: #8fd0ff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 15px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.upload-form {
  margin-top: 20px;
  padding: 20px;
  background: rgba(100, 180, 255, 0.08);
  border-radius: 10px;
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

.form-input, .form-select {
  width: 100%;
  padding: 10px 12px;
  background: rgba(100, 180, 255, 0.1);
  border: 1px solid rgba(100, 180, 255, 0.3);
  border-radius: 6px;
  color: #8fd0ff;
  font-size: 14px;
}

.form-select {
  cursor: pointer;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.btn {
  padding: 10px 20px;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.btn.secondary {
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.45);
  color: #8fd0ff;
}

.btn.primary {
  background: rgba(100, 180, 255, 0.25);
  border: 1px solid rgba(100, 180, 255, 0.6);
  color: #8fd0ff;
}

.btn.primary:hover:not(:disabled) {
  background: rgba(100, 180, 255, 0.35);
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn.small {
  padding: 6px 12px;
  font-size: 12px;
}

/* 导入列表 */
.imports-section {
  margin-bottom: 30px;
}

.empty-state {
  text-align: center;
  padding: 40px;
  color: rgba(100, 180, 255, 0.5);
}

.imports-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.import-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.import-item:hover {
  border-color: rgba(100, 180, 255, 0.4);
  background: rgba(100, 180, 255, 0.12);
}

.import-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.import-title {
  color: #8fd0ff;
  font-weight: 500;
}

.import-meta {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
}

.import-status {
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.import-status.completed { background: rgba(100, 255, 150, 0.2); color: #90ffaa; }
.import-status.processing { background: rgba(255, 200, 100, 0.2); color: #ffc864; }
.import-status.pending { background: rgba(100, 180, 255, 0.2); }
.import-status.failed { background: rgba(255, 100, 100, 0.2); color: #ff8888; }

.import-actions {
  display: flex;
  gap: 8px;
}

.btn-small {
  padding: 5px 10px;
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

/* 分析结果 */
.analysis-results {
  background: rgba(100, 180, 255, 0.05);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 12px;
  padding: 20px;
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.results-header h2 {
  color: #8fd0ff;
  font-size: 18px;
  margin: 0;
}

.analysis-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.analysis-tabs button {
  padding: 10px 16px;
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.3);
  border-radius: 6px;
  color: rgba(100, 180, 255, 0.7);
  cursor: pointer;
  transition: all 0.2s;
  font-size: 13px;
}

.analysis-tabs button.active {
  background: rgba(100, 180, 255, 0.2);
  border-color: rgba(100, 180, 255, 0.5);
  color: #8fd0ff;
}

.analysis-loading {
  text-align: center;
  padding: 60px;
  color: #8fd0ff;
}

.no-data {
  text-align: center;
  padding: 40px;
  color: rgba(100, 180, 255, 0.5);
}

.analysis-panel {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.analysis-card {
  background: rgba(100, 180, 255, 0.08);
  border-radius: 10px;
  padding: 20px;
}

.analysis-card h3 {
  color: #8fd0ff;
  font-size: 16px;
  margin: 0 0 15px 0;
}

.analysis-card.warning {
  border: 1px solid rgba(255, 200, 100, 0.3);
}

.analysis-card.success {
  border: 1px solid rgba(100, 255, 150, 0.3);
  text-align: center;
  color: #90ffaa;
}

.analysis-text {
  color: rgba(100, 180, 255, 0.85);
  line-height: 1.6;
  margin: 0;
}

/* 结构分析 */
.structure-summary {
  display: flex;
  gap: 30px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.stat-label {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
}

.stat-value {
  color: #8fd0ff;
  font-size: 24px;
  font-weight: 600;
}

.chapter-distribution {
  max-height: 300px;
  overflow-y: auto;
}

.chapter-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.chapter-num {
  color: rgba(100, 180, 255, 0.7);
  font-size: 12px;
  width: 60px;
}

.bar-container {
  flex: 1;
  height: 8px;
  background: rgba(100, 180, 255, 0.1);
  border-radius: 4px;
}

.bar-fill {
  height: 100%;
  background: linear-gradient(90deg, rgba(100, 180, 255, 0.4), rgba(100, 180, 255, 0.8));
  border-radius: 4px;
}

.chapter-words {
  color: rgba(100, 180, 255, 0.6);
  font-size: 12px;
  width: 50px;
  text-align: right;
}

/* 角色分析 */
.character-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.character-item {
  display: flex;
  gap: 15px;
  padding: 15px;
  background: rgba(100, 180, 255, 0.05);
  border-radius: 8px;
}

.char-avatar {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(100, 180, 255, 0.3), rgba(100, 180, 255, 0.6));
  display: flex;
  align-items: center;
  justify-content: center;
  color: #8fd0ff;
  font-size: 20px;
  font-weight: 600;
}

.char-info {
  flex: 1;
}

.char-name {
  color: #8fd0ff;
  font-weight: 500;
  margin-right: 10px;
}

.char-role {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
}

.char-desc {
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
  margin: 5px 0 0 0;
}

.char-stats {
  display: flex;
  flex-direction: column;
  gap: 5px;
  color: rgba(100, 180, 255, 0.6);
  font-size: 12px;
}

.relationship-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.relationship-item {
  display: flex;
  align-items: center;
  gap: 10px;
  color: rgba(100, 180, 255, 0.7);
}

.rel-from, .rel-to {
  color: #8fd0ff;
}

.rel-type {
  color: rgba(100, 180, 255, 0.5);
  font-size: 12px;
}

/* 情感分析 */
.emotion-chart {
  position: relative;
}

.chart-container {
  height: 150px;
  position: relative;
  border-bottom: 1px solid rgba(100, 180, 255, 0.2);
}

.emotion-point {
  position: absolute;
}

.point-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.emotion-positive { background: #90ffaa; }
.emotion-negative { background: #ff8888; }
.emotion-neutral { background: #8fd0ff; }

.chart-labels {
  display: flex;
  justify-content: space-between;
  margin-top: 5px;
  color: rgba(100, 180, 255, 0.5);
  font-size: 12px;
}

.emotion-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.emotion-stat {
  display: flex;
  align-items: center;
  gap: 8px;
}

.emotion-label {
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.emotion-percent {
  color: rgba(100, 180, 255, 0.7);
}

.moment-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.moment-item {
  display: flex;
  gap: 15px;
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
}

.moment-chapter, .moment-emotion {
  color: #8fd0ff;
}

/* 一致性检查 */
.consistency-score {
  text-align: center;
  padding: 20px;
}

.score-circle {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  font-weight: 600;
  margin: 0 auto 10px;
}

.score-good { background: rgba(100, 255, 150, 0.2); color: #90ffaa; border: 2px solid rgba(100, 255, 150, 0.4); }
.score-medium { background: rgba(255, 200, 100, 0.2); color: #ffc864; border: 2px solid rgba(255, 200, 100, 0.4); }
.score-low { background: rgba(255, 100, 100, 0.2); color: #ff8888; border: 2px solid rgba(255, 100, 100, 0.4); }

.score-label {
  color: rgba(100, 180, 255, 0.7);
  margin: 0;
}

.issue-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.issue-item {
  padding: 15px;
  background: rgba(255, 200, 100, 0.1);
  border-radius: 8px;
}

.issue-type {
  color: #ffc864;
  font-weight: 500;
}

.issue-location {
  color: rgba(100, 180, 255, 0.6);
  font-size: 12px;
  margin-left: 10px;
}

.issue-desc, .issue-suggestion {
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
  margin: 8px 0 0 0;
}

.issue-suggestion {
  color: rgba(100, 255, 150, 0.7);
}

/* 情节分析 */
.plot-structure {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.stage-item {
  padding: 15px;
  background: rgba(100, 180, 255, 0.05);
  border-radius: 8px;
}

.stage-name {
  color: #8fd0ff;
  font-weight: 500;
}

.stage-range {
  color: rgba(100, 180, 255, 0.6);
  font-size: 12px;
  margin-left: 10px;
}

.stage-desc {
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
  margin: 8px 0 0 0;
}

.conflict-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.conflict-item {
  padding: 10px;
  background: rgba(100, 180, 255, 0.05);
  border-radius: 6px;
}

.conflict-type {
  color: #8fd0ff;
}

.conflict-intensity {
  color: rgba(100, 180, 255, 0.6);
  font-size: 12px;
  margin-left: 10px;
}

.conflict-desc {
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
  margin: 5px 0 0 0;
}

.pacing-score {
  text-align: center;
}

.score-value {
  color: #8fd0ff;
  font-size: 36px;
  font-weight: 600;
}

.score-desc {
  color: rgba(100, 180, 255, 0.7);
  margin: 10px 0 0 0;
}

/* 风格分析 */
.style-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.style-tag {
  padding: 5px 12px;
  background: rgba(100, 180, 255, 0.15);
  border-radius: 6px;
  color: #8fd0ff;
  font-size: 13px;
}

.language-stats {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.stat-row {
  display: flex;
  justify-content: space-between;
}

.stat-row .stat-label {
  color: rgba(100, 180, 255, 0.7);
}

.stat-row .stat-value {
  color: #8fd0ff;
  font-size: 14px;
}

.word-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: center;
}

.word-item {
  color: rgba(100, 180, 255, 0.7);
  transition: all 0.2s;
}

.word-item:hover {
  color: #8fd0ff;
}
</style>