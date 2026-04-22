<template>
  <div class="chapter-comparison-panel">
    <div class="panel-header">
      <h4>章节对比</h4>
    </div>

    <div class="comparison-config">
      <div class="chapter-select-row">
        <div class="select-item">
          <label>章节 A</label>
          <el-select v-model="chapterA" placeholder="选择章节" popper-class="dark-select-dropdown" @change="loadChapterA">
            <el-option v-for="ch in chapters" :key="ch.id" :label="`第${ch.number}章: ${ch.title}`" :value="ch.id" />
          </el-select>
        </div>
        <div class="select-item">
          <label>章节 B</label>
          <el-select v-model="chapterB" placeholder="选择章节" popper-class="dark-select-dropdown" @change="loadChapterB">
            <el-option v-for="ch in chapters" :key="ch.id" :label="`第${ch.number}章: ${ch.title}`" :value="ch.id" />
          </el-select>
        </div>
      </div>

      <div class="compare-options">
        <el-checkbox-group v-model="compareTypes">
          <el-checkbox label="content">内容对比</el-checkbox>
          <el-checkbox label="style">风格对比</el-checkbox>
          <el-checkbox label="structure">结构对比</el-checkbox>
          <el-checkbox label="emotion">情感对比</el-checkbox>
        </el-checkbox-group>
      </div>

      <el-button type="primary" :disabled="!chapterA || !chapterB || comparing" @click="runComparison">
        {{ comparing ? '对比中...' : '开始对比' }}
      </el-button>
    </div>

    <div v-if="comparing" class="comparing-state">
      <el-icon class="is-loading"><Loading /></el-icon>
      <p>正在对比章节内容...</p>
    </div>

    <div v-if="comparisonResult" class="comparison-result">
      <!-- 差异概览 -->
      <div class="diff-summary">
        <h5>差异概览</h5>
        <div class="summary-stats">
          <div class="stat-item">
            <span class="label">内容相似度</span>
            <el-progress :percentage="comparisonResult.contentSimilarity" :stroke-width="10" />
          </div>
          <div class="stat-item">
            <span class="label">风格相似度</span>
            <el-progress :percentage="comparisonResult.styleSimilarity" :stroke-width="10" />
          </div>
        </div>
      </div>

      <!-- 内容差异 -->
      <div v-if="compareTypes.includes('content')" class="diff-section">
        <h5>内容差异</h5>
        <div class="diff-list">
          <div v-for="diff in comparisonResult.contentDiffs" :key="diff.id" class="diff-item">
            <el-tag :type="diff.type === 'add' ? 'success' : diff.type === 'remove' ? 'danger' : 'warning'" size="small">
              {{ diff.type === 'add' ? '新增' : diff.type === 'remove' ? '删除' : '修改' }}
            </el-tag>
            <div class="diff-content">
              <div v-if="diff.oldText" class="old-text">{{ diff.oldText }}</div>
              <div v-if="diff.newText" class="new-text">{{ diff.newText }}</div>
            </div>
            <div class="diff-location">位置: {{ diff.location }}</div>
          </div>
        </div>
      </div>

      <!-- 风格对比 -->
      <div v-if="compareTypes.includes('style')" class="diff-section">
        <h5>风格对比</h5>
        <div class="style-comparison">
          <div class="style-item">
            <span class="chapter-label">章节 A</span>
            <div class="style-tags">
              <el-tag v-for="tag in comparisonResult.styleA" :key="tag" size="small">{{ tag }}</el-tag>
            </div>
          </div>
          <div class="style-item">
            <span class="chapter-label">章节 B</span>
            <div class="style-tags">
              <el-tag v-for="tag in comparisonResult.styleB" :key="tag" size="small">{{ tag }}</el-tag>
            </div>
          </div>
        </div>
        <div class="style-analysis">
          <p>{{ comparisonResult.styleAnalysis }}</p>
        </div>
      </div>

      <!-- 结构对比 -->
      <div v-if="compareTypes.includes('structure')" class="diff-section">
        <h5>结构对比</h5>
        <div class="structure-comparison">
          <div class="structure-chart">
            <div class="chart-column">
              <div class="column-title">章节 A</div>
              <div v-for="seg in comparisonResult.structureA" :key="seg.name" class="segment" :style="{ height: seg.percent + '%' }">
                {{ seg.name }}
              </div>
            </div>
            <div class="chart-column">
              <div class="column-title">章节 B</div>
              <div v-for="seg in comparisonResult.structureB" :key="seg.name" class="segment" :style="{ height: seg.percent + '%' }">
                {{ seg.name }}
              </div>
            </div>
          </div>
        </div>
        <div class="structure-analysis">
          <p>{{ comparisonResult.structureAnalysis }}</p>
        </div>
      </div>

      <!-- 情感对比 -->
      <div v-if="compareTypes.includes('emotion')" class="diff-section">
        <h5>情感对比</h5>
        <div class="emotion-comparison">
          <div class="emotion-chart">
            <div class="emotion-item">
              <span class="emotion-label">章节 A</span>
              <div class="emotion-bar">
                <div v-for="emo in comparisonResult.emotionsA" :key="emo.name" class="emotion-segment" :style="{ width: emo.percent + '%', background: getEmotionColor(emo.name) }">
                  {{ emo.name }}
                </div>
              </div>
            </div>
            <div class="emotion-item">
              <span class="emotion-label">章节 B</span>
              <div class="emotion-bar">
                <div v-for="emo in comparisonResult.emotionsB" :key="emo.name" class="emotion-segment" :style="{ width: emo.percent + '%', background: getEmotionColor(emo.name) }">
                  {{ emo.name }}
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'

interface Chapter {
  id: number
  number: number
  title: string
}

interface ComparisonResult {
  contentSimilarity: number
  styleSimilarity: number
  contentDiffs: { id: number; type: string; oldText?: string; newText?: string; location: string }[]
  styleA: string[]
  styleB: string[]
  styleAnalysis: string
  structureA: { name: string; percent: number }[]
  structureB: { name: string; percent: number }[]
  structureAnalysis: string
  emotionsA: { name: string; percent: number }[]
  emotionsB: { name: string; percent: number }[]
}

const props = defineProps<{
  novelId: number
}>()

const chapters = ref<Chapter[]>([])
const chapterA = ref<number | null>(null)
const chapterB = ref<number | null>(null)
const compareTypes = ref(['content', 'style', 'structure', 'emotion'])
const comparing = ref(false)
const comparisonResult = ref<ComparisonResult | null>(null)

// Mock chapters - in real implementation, load from API
chapters.value = [
  { id: 1, number: 1, title: '开端' },
  { id: 2, number: 2, title: '相遇' },
  { id: 3, number: 3, title: '冲突' },
  { id: 4, number: 4, title: '转折' },
  { id: 5, number: 5, title: '高潮' }
]

const loadChapterA = async () => {
  // In real implementation, load chapter content
}

const loadChapterB = async () => {
  // In real implementation, load chapter content
}

const runComparison = async () => {
  if (!chapterA.value || !chapterB.value) {
    ElMessage.warning('请选择两个章节进行对比')
    return
  }

  if (chapterA.value === chapterB.value) {
    ElMessage.warning('请选择不同的章节进行对比')
    return
  }

  comparing.value = true
  comparisonResult.value = null

  try {
    // Mock comparison - in real implementation, call API
    await new Promise(resolve => setTimeout(resolve, 2000))

    comparisonResult.value = {
      contentSimilarity: 72,
      styleSimilarity: 85,
      contentDiffs: [
        { id: 1, type: 'add', newText: '新增了一段关于主角内心挣扎的描写', location: '第3段' },
        { id: 2, type: 'remove', oldText: '删除了原有的场景描写', location: '第5段' },
        { id: 3, type: 'modify', oldText: '原: 他坚定地走向前方', newText: '改: 他犹豫片刻，最终迈步向前', location: '第7段' }
      ],
      styleA: ['简洁', '冷静', '叙事性强'],
      styleB: ['细腻', '感性', '描写丰富'],
      styleAnalysis: '章节A风格偏简洁叙事，章节B更注重情感描写，两者风格差异主要体现在描写密度和情感表达方式上。',
      structureA: [
        { name: '开端', percent: 20 },
        { name: '铺垫', percent: 30 },
        { name: '高潮', percent: 35 },
        { name: '结尾', percent: 15 }
      ],
      structureB: [
        { name: '开端', percent: 15 },
        { name: '铺垫', percent: 40 },
        { name: '高潮', percent: 30 },
        { name: '结尾', percent: 15 }
      ],
      structureAnalysis: '章节B的铺垫部分更长，节奏更舒缓；章节A的高潮部分占比更大，节奏更紧凑。',
      emotionsA: [
        { name: '紧张', percent: 40 },
        { name: '坚定', percent: 35 },
        { name: '期待', percent: 25 }
      ],
      emotionsB: [
        { name: '犹豫', percent: 30 },
        { name: '悲伤', percent: 25 },
        { name: '希望', percent: 45 }
      ]
    }

    ElMessage.success('对比完成')
  } catch (error) {
    ElMessage.error('对比失败')
  } finally {
    comparing.value = false
  }
}

const getEmotionColor = (name: string) => {
  const colors: Record<string, string> = {
    '紧张': '#f56c6c',
    '坚定': '#409eff',
    '期待': '#67c23a',
    '犹豫': '#e6a23c',
    '悲伤': '#909399',
    '希望': '#67c23a'
  }
  return colors[name] || '#8fd0ff'
}
</script>

<style scoped>
.chapter-comparison-panel {
  padding: 16px;
}

.panel-header {
  margin-bottom: 16px;
}

.panel-header h4 {
  color: #8fd0ff;
  margin: 0;
}

.comparison-config {
  background: rgba(100, 180, 255, 0.08);
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
}

.chapter-select-row {
  display: flex;
  gap: 20px;
  margin-bottom: 16px;
}

.select-item {
  flex: 1;
}

.select-item label {
  display: block;
  color: rgba(100, 180, 255, 0.8);
  font-size: 13px;
  margin-bottom: 8px;
}

.compare-options {
  margin-bottom: 16px;
}

.compare-options :deep(.el-checkbox) {
  color: rgba(100, 180, 255, 0.8);
}

.comparing-state {
  text-align: center;
  padding: 40px;
  color: rgba(100, 180, 255, 0.6);
}

.comparison-result {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.diff-summary, .diff-section {
  background: rgba(100, 180, 255, 0.08);
  border-radius: 8px;
  padding: 16px;
}

.diff-summary h5, .diff-section h5 {
  color: #8fd0ff;
  margin: 0 0 12px 0;
  font-size: 14px;
}

.summary-stats {
  display: flex;
  gap: 20px;
}

.stat-item {
  flex: 1;
}

.stat-item .label {
  display: block;
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
  margin-bottom: 8px;
}

.diff-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.diff-item {
  background: rgba(100, 180, 255, 0.05);
  border-radius: 6px;
  padding: 12px;
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.diff-content {
  flex: 1;
}

.old-text {
  color: rgba(245, 108, 108, 0.8);
  font-size: 13px;
}

.new-text {
  color: rgba(103, 194, 58, 0.8);
  font-size: 13px;
}

.diff-location {
  color: rgba(100, 180, 255, 0.5);
  font-size: 12px;
}

.style-comparison, .structure-comparison, .emotion-comparison {
  display: flex;
  gap: 20px;
}

.style-item, .emotion-item {
  flex: 1;
}

.chapter-label, .emotion-label {
  display: block;
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
  margin-bottom: 8px;
}

.style-tags {
  display: flex;
  gap: 8px;
}

.style-analysis, .structure-analysis {
  margin-top: 12px;
  color: rgba(100, 180, 255, 0.8);
  font-size: 13px;
  line-height: 1.6;
}

.structure-chart {
  display: flex;
  gap: 20px;
  height: 200px;
}

.chart-column {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: rgba(100, 180, 255, 0.05);
  border-radius: 8px;
  padding: 8px;
}

.column-title {
  color: rgba(100, 180, 255, 0.7);
  font-size: 12px;
  text-align: center;
  margin-bottom: 8px;
}

.segment {
  background: rgba(100, 180, 255, 0.3);
  color: #8fd0ff;
  font-size: 11px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  min-height: 20px;
}

.emotion-bar {
  display: flex;
  height: 24px;
  border-radius: 4px;
  overflow: hidden;
}

.emotion-segment {
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 11px;
  min-width: 40px;
}
</style>