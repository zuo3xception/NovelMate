<template>
  <div class="novel-analysis-page">
    <!-- 顶部工具栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-select v-model="selectedImportId" placeholder="选择导入的小说" popper-class="dark-select-dropdown" @change="loadAnalysis">
          <el-option v-for="imp in imports" :key="imp.id" :label="imp.novelTitle || '未知小说'" :value="imp.id" />
        </el-select>
      </div>
      <div class="toolbar-right">
        <el-button type="primary" @click="showImportDialog = true">导入新小说</el-button>
      </div>
    </div>

    <!-- 导入弹窗 -->
    <el-dialog v-model="showImportDialog" title="导入小说" width="500px">
      <el-form :model="importForm" label-position="top">
        <el-form-item label="小说标题">
          <el-input v-model="importForm.title" placeholder="输入小说标题" />
        </el-form-item>
        <el-form-item label="文件格式">
          <el-select v-model="importForm.fileFormat" popper-class="dark-select-dropdown">
            <el-option label="TXT" value="TXT" />
            <el-option label="EPUB" value="EPUB" />
            <el-option label="DOCX" value="DOCX" />
          </el-select>
        </el-form-item>
        <el-form-item label="上传文件">
          <input type="file" :accept="getAcceptTypes()" @change="handleFileChange" />
        </el-form-item>
      </el-form>
      <template #footer>
        <button class="dialog-btn secondary" @click="showImportDialog = false">取消</button>
        <button class="dialog-btn primary" :disabled="importing" @click="submitImport">
          {{ importing ? '导入中...' : '开始导入' }}
        </button>
      </template>
    </el-dialog>

    <!-- 导入进度 -->
    <div v-if="importProgress" class="import-progress">
      <el-progress :percentage="importProgress.progress" :stroke-width="8" />
      <p>{{ importProgress.status }} - 已处理 {{ importProgress.processedChunks }} / {{ importProgress.totalChunks }} 段</p>
    </div>

    <!-- 主内容区 -->
    <div v-if="selectedImportId" class="analysis-content">
      <!-- 分析类型选择 -->
      <div class="analysis-tabs">
        <button :class="{ active: analysisTab === 'structure' }" @click="analysisTab = 'structure'">结构分析</button>
        <button :class="{ active: analysisTab === 'character' }" @click="analysisTab = 'character'">角色分析</button>
        <button :class="{ active: analysisTab === 'emotion' }" @click="analysisTab = 'emotion'">情感分析</button>
        <button :class="{ active: analysisTab === 'plot' }" @click="analysisTab = 'plot'">情节分析</button>
        <button :class="{ active: analysisTab === 'style' }" @click="analysisTab = 'style'">风格分析</button>
        <button :class="{ active: analysisTab === 'consistency' }" @click="analysisTab = 'consistency'">一致性检查</button>
        <button :class="{ active: analysisTab === 'comparison' }" @click="analysisTab = 'comparison'">章节对比</button>
      </div>

      <!-- 结构分析 -->
      <div v-if="analysisTab === 'structure'" class="analysis-panel">
        <div v-if="loadingStructure" class="loading-state">
          <el-icon class="is-loading"><Loading /></el-icon>
          <p>正在分析结构...</p>
        </div>
        <div v-else-if="structureResult" class="result-content">
          <div class="stat-cards">
            <div class="stat-card">
              <span class="label">总字数</span>
              <span class="value">{{ structureResult.totalWords }}</span>
            </div>
            <div class="stat-card">
              <span class="label">总章节</span>
              <span class="value">{{ structureResult.totalChapters }}</span>
            </div>
            <div class="stat-card">
              <span class="label">平均章节长度</span>
              <span class="value">{{ structureResult.avgChapterLength }}</span>
            </div>
          </div>
          <div class="act-structure">
            <h5>三幕结构</h5>
            <div v-for="act in structureResult.actStructure" :key="act.act" class="act-item">
              <span class="act-label">第{{ act.act }}幕</span>
              <span class="act-range">第{{ act.startChapter }}-{{ act.endChapter }}章</span>
              <span class="act-percent">{{ act.percentage }}%</span>
            </div>
          </div>
          <div class="pacing-info">
            <h5>节奏分析</h5>
            <p v-for="rec in structureResult.pacing.recommendations" :key="rec">{{ rec }}</p>
          </div>
        </div>
      </div>

      <!-- 角色分析 -->
      <div v-if="analysisTab === 'character'" class="analysis-panel">
        <div v-if="loadingCharacter" class="loading-state">
          <el-icon class="is-loading"><Loading /></el-icon>
          <p>正在分析角色...</p>
        </div>
        <div v-else-if="characterResult" class="result-content">
          <div class="character-list">
            <h5>主要角色</h5>
            <div v-for="char in characterResult.mainCharacters" :key="char.name" class="character-item">
              <span class="char-name">{{ char.name }}</span>
              <span class="char-role">{{ char.role }}</span>
              <span class="char-appearances">出场 {{ char.appearances }} 次</span>
            </div>
          </div>
          <div class="relationship-map">
            <h5>角色关系</h5>
            <div v-for="rel in characterResult.relationshipMap" :key="`${rel.from}-${rel.to}`" class="relationship-item">
              <span class="rel-from">{{ rel.from }}</span>
              <span class="rel-type">{{ rel.relationship }}</span>
              <span class="rel-to">{{ rel.to }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 情感分析 -->
      <div v-if="analysisTab === 'emotion'" class="analysis-panel">
        <div v-if="loadingEmotion" class="loading-state">
          <el-icon class="is-loading"><Loading /></el-icon>
          <p>正在分析情感...</p>
        </div>
        <div v-else-if="emotionResult" class="result-content">
          <div class="overall-tone">
            <h5>整体基调</h5>
            <p>{{ emotionResult.overallTone }}</p>
          </div>
          <div class="emotion-distribution">
            <h5>情感分布</h5>
            <div class="distribution-bar">
              <div v-for="emo in emotionResult.emotionDistribution" :key="emo.emotion" class="emotion-segment" :style="{ width: emo.percentage + '%' }">
                {{ emo.emotion }}
              </div>
            </div>
          </div>
          <div class="emotion-curve">
            <h5>情感曲线</h5>
            <div class="curve-chart">
              <div v-for="point in emotionResult.emotionCurve" :key="point.chapterNumber" class="curve-point" :style="{ left: (point.chapterNumber * 5) + '%' }">
                <span class="point-label">第{{ point.chapterNumber }}章</span>
                <span class="point-emotion">{{ point.emotion }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 情节分析 -->
      <div v-if="analysisTab === 'plot'" class="analysis-panel">
        <div v-if="loadingPlot" class="loading-state">
          <el-icon class="is-loading"><Loading /></el-icon>
          <p>正在分析情节...</p>
        </div>
        <div v-else-if="plotResult" class="result-content">
          <div class="plot-stages">
            <h5>情节阶段</h5>
            <div v-for="stage in plotResult.plotStages" :key="stage.name" class="stage-item">
              <span class="stage-name">{{ stage.name }}</span>
              <span class="stage-chapters">第{{ stage.startChapter }}-{{ stage.endChapter }}章</span>
            </div>
          </div>
          <div class="conflicts">
            <h5>冲突事件</h5>
            <div v-for="conf in plotResult.conflicts" :key="conf.chapter" class="conflict-item">
              <span class="conf-chapter">第{{ conf.chapter }}章</span>
              <span class="conf-type">{{ conf.type }}</span>
              <span class="conf-desc">{{ conf.description }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 风格分析 -->
      <div v-if="analysisTab === 'style'" class="analysis-panel">
        <div v-if="loadingStyle" class="loading-state">
          <el-icon class="is-loading"><Loading /></el-icon>
          <p>正在分析风格...</p>
        </div>
        <div v-else-if="styleResult" class="result-content">
          <div class="style-tags">
            <h5>风格标签</h5>
            <el-tag v-for="tag in styleResult.styleTags" :key="tag">{{ tag }}</el-tag>
          </div>
          <div class="style-metrics">
            <div class="metric-item">
              <span class="label">平均句长</span>
              <span class="value">{{ styleResult.avgSentenceLength }} 字</span>
            </div>
            <div class="metric-item">
              <span class="label">对话占比</span>
              <span class="value">{{ (styleResult.dialogueRatio * 100).toFixed(1) }}%</span>
            </div>
            <div class="metric-item">
              <span class="label">描写占比</span>
              <span class="value">{{ (styleResult.descriptionRatio * 100).toFixed(1) }}%</span>
            </div>
          </div>
          <div class="frequent-words">
            <h5>高频词</h5>
            <div v-for="word in styleResult.frequentWords" :key="word.word" class="word-item">
              <span class="word">{{ word.word }}</span>
              <span class="count">{{ word.count }} 次</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 一致性检查 -->
      <div v-if="analysisTab === 'consistency'" class="analysis-panel">
        <ConsistencyCheck :novel-id="selectedImportId" />
      </div>

      <!-- 章节对比 -->
      <div v-if="analysisTab === 'comparison'" class="analysis-panel">
        <ChapterComparison :novel-id="selectedImportId" />
      </div>
    </div>

    <!-- 空状态 -->
    <div v-else class="empty-state">
      <div class="empty-icon">📊</div>
      <div class="empty-text">请选择或导入小说开始分析</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { analysisApi } from '@/api'
import type {
  ImportNovelResponse,
  ImportProgressResponse,
  StructureAnalysis,
  CharacterAnalysis,
  EmotionAnalysis,
  PlotAnalysisResult,
  StyleAnalysisResult,
} from '@/types'
import ConsistencyCheck from '@/components/validation/ConsistencyCheck.vue'
import ChapterComparison from '@/components/validation/ChapterComparison.vue'

const imports = ref<ImportNovelResponse[]>([])
const selectedImportId = ref<number | null>(null)
const showImportDialog = ref(false)
const importing = ref(false)
const importProgress = ref<ImportProgressResponse | null>(null)

const importForm = reactive({
  title: '',
  fileFormat: 'TXT',
  file: null as File | null,
})

const analysisTab = ref<'structure' | 'character' | 'emotion' | 'plot' | 'style' | 'consistency' | 'comparison'>('structure')

const loadingStructure = ref(false)
const loadingCharacter = ref(false)
const loadingEmotion = ref(false)
const loadingPlot = ref(false)
const loadingStyle = ref(false)

const structureResult = ref<StructureAnalysis | null>(null)
const characterResult = ref<CharacterAnalysis | null>(null)
const emotionResult = ref<EmotionAnalysis | null>(null)
const plotResult = ref<PlotAnalysisResult | null>(null)
const styleResult = ref<StyleAnalysisResult | null>(null)

onMounted(async () => {
  await loadImports()
})

const loadImports = async () => {
  try {
    imports.value = await analysisApi.listImports()
  } catch (error) {
    imports.value = []
  }
}

const loadAnalysis = async () => {
  if (!selectedImportId.value) return

  // Load all analysis results
  await loadStructure()
  await loadCharacter()
  await loadEmotion()
  await loadPlot()
  await loadStyle()
}

const loadStructure = async () => {
  if (!selectedImportId.value) return
  loadingStructure.value = true
  try {
    structureResult.value = await analysisApi.structureAnalysis(selectedImportId.value)
  } catch (error) {
    structureResult.value = null
  } finally {
    loadingStructure.value = false
  }
}

const loadCharacter = async () => {
  if (!selectedImportId.value) return
  loadingCharacter.value = true
  try {
    characterResult.value = await analysisApi.characterAnalysis(selectedImportId.value)
  } catch (error) {
    characterResult.value = null
  } finally {
    loadingCharacter.value = false
  }
}

const loadEmotion = async () => {
  if (!selectedImportId.value) return
  loadingEmotion.value = true
  try {
    emotionResult.value = await analysisApi.emotionAnalysis(selectedImportId.value)
  } catch (error) {
    emotionResult.value = null
  } finally {
    loadingEmotion.value = false
  }
}

const loadPlot = async () => {
  if (!selectedImportId.value) return
  loadingPlot.value = true
  try {
    plotResult.value = await analysisApi.plotAnalysis(selectedImportId.value)
  } catch (error) {
    plotResult.value = null
  } finally {
    loadingPlot.value = false
  }
}

const loadStyle = async () => {
  if (!selectedImportId.value) return
  loadingStyle.value = true
  try {
    styleResult.value = await analysisApi.styleAnalysis(selectedImportId.value)
  } catch (error) {
    styleResult.value = null
  } finally {
    loadingStyle.value = false
  }
}

const getAcceptTypes = () => {
  const types: Record<string, string> = {
    TXT: '.txt',
    EPUB: '.epub',
    DOCX: '.docx',
  }
  return types[importForm.fileFormat] || '.txt'
}

const handleFileChange = (event: Event) => {
  const target = event.target as HTMLInputElement
  if (target.files && target.files[0]) {
    importForm.file = target.files[0]
  }
}

const submitImport = async () => {
  if (!importForm.title.trim() || !importForm.file) {
    ElMessage.warning('请填写标题并选择文件')
    return
  }

  importing.value = true
  importProgress.value = null

  try {
    const result = await analysisApi.importNovel(importForm.title, importForm.fileFormat, importForm.file)

    // Poll for progress
    const pollProgress = async () => {
      if (result.taskId) {
        const progress = await analysisApi.getImportProgress(result.id)
        importProgress.value = progress

        if (progress.status === 'COMPLETED') {
          ElMessage.success('导入完成')
          await loadImports()
          selectedImportId.value = result.novelId || result.id
          showImportDialog.value = false
          importing.value = false
          importProgress.value = null
        } else if (progress.status === 'FAILED') {
          ElMessage.error(progress.errorMessage || '导入失败')
          importing.value = false
          importProgress.value = null
        } else {
          setTimeout(pollProgress, 2000)
        }
      }
    }

    await pollProgress()
  } catch (error) {
    ElMessage.error('导入失败')
    importing.value = false
  }
}
</script>

<style scoped>
.novel-analysis-page {
  padding: 20px;
  min-height: calc(100vh - 60px);
  background: linear-gradient(135deg, #0c1424 0%, #122238 50%, #0a1830 100%);
}

.toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}

.toolbar-left, .toolbar-right {
  display: flex;
  gap: 12px;
}

.import-progress {
  margin-bottom: 20px;
  padding: 16px;
  background: rgba(100, 180, 255, 0.1);
  border-radius: 8px;
}

.import-progress p {
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
  margin-top: 10px;
}

.analysis-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
}

.analysis-tabs button {
  padding: 10px 20px;
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.3);
  color: rgba(100, 180, 255, 0.7);
  border-radius: 6px;
  cursor: pointer;
}

.analysis-tabs button.active {
  background: rgba(100, 180, 255, 0.2);
  border-color: rgba(100, 180, 255, 0.5);
  color: #8fd0ff;
}

.analysis-panel {
  background: rgba(100, 180, 255, 0.08);
  border-radius: 10px;
  padding: 20px;
}

.loading-state {
  text-align: center;
  padding: 60px;
  color: rgba(100, 180, 255, 0.6);
}

.result-content {
  color: #8fd0ff;
}

.stat-cards {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  flex: 1;
  background: rgba(100, 180, 255, 0.1);
  border-radius: 8px;
  padding: 16px;
  text-align: center;
}

.stat-card .label {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
}

.stat-card .value {
  display: block;
  font-size: 24px;
  margin-top: 8px;
}

.result-content h5 {
  color: #8fd0ff;
  margin: 20px 0 12px 0;
}

.act-item, .character-item, .relationship-item, .stage-item, .conflict-item, .metric-item, .word-item {
  display: flex;
  gap: 15px;
  padding: 10px;
  background: rgba(100, 180, 255, 0.05);
  border-radius: 6px;
  margin-bottom: 8px;
}

.act-label, .char-name, .rel-from, .stage-name, .conf-chapter, .word {
  color: #8fd0ff;
}

.act-range, .char-role, .rel-type, .stage-chapters, .conf-type {
  color: rgba(100, 180, 255, 0.7);
}

.act-percent, .char-appearances, .rel-to, .conf-desc, .count {
  color: rgba(100, 180, 255, 0.5);
}

.distribution-bar {
  display: flex;
  height: 30px;
  border-radius: 6px;
  overflow: hidden;
}

.emotion-segment {
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(100, 180, 255, 0.3);
  color: #8fd0ff;
  font-size: 12px;
}

.curve-chart {
  position: relative;
  height: 100px;
  background: rgba(100, 180, 255, 0.1);
  border-radius: 6px;
}

.curve-point {
  position: absolute;
  bottom: 0;
  transform: translateX(-50%);
}

.point-label, .point-emotion {
  display: block;
  font-size: 11px;
  color: rgba(100, 180, 255, 0.7);
}

.style-tags {
  margin-bottom: 20px;
}

.style-tags :deep(.el-tag) {
  margin-right: 8px;
}

.frequent-words {
  display: flex;
  gap: 10px;
}

.metric-item .label, .metric-item .value {
  display: block;
}

.metric-item .label {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
}

.metric-item .value {
  color: #8fd0ff;
  font-size: 16px;
}

.empty-state {
  text-align: center;
  padding: 100px 20px;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 15px;
}

.empty-text {
  color: rgba(100, 180, 255, 0.7);
  font-size: 18px;
}

.dialog-btn {
  padding: 10px 24px;
  border-radius: 8px;
  cursor: pointer;
  margin-left: 12px;
}

.dialog-btn.secondary {
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.45);
  color: #8fd0ff;
}

.dialog-btn.primary {
  background: rgba(100, 180, 255, 0.25);
  border: 1px solid rgba(100, 180, 255, 0.6);
  color: #8fd0ff;
}

.dialog-btn.primary:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>