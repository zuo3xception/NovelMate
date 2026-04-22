<template>
  <div class="quality-panel">
    <div class="panel-header">
      <h4>质量评估</h4>
      <el-button type="primary" size="small" :loading="evaluating" @click="runEvaluation">
        {{ evaluating ? '评估中...' : '开始评估' }}
      </el-button>
    </div>

    <div v-if="!result && !evaluating" class="panel-hint">
      <p>AI将对当前章节进行多维度质量评估</p>
      <ul>
        <li>情节连贯性</li>
        <li>人物塑造</li>
        <li>语言表达</li>
        <li>节奏把控</li>
      </ul>
    </div>

    <div v-if="evaluating" class="evaluating-state">
      <el-icon class="is-loading"><Loading /></el-icon>
      <p>正在分析章节内容...</p>
    </div>

    <div v-if="result" class="result-section">
      <div class="overall-score">
        <div class="score-circle" :style="{ background: getScoreColor(result.overallScore) }">
          {{ result.overallScore.toFixed(1) }}
        </div>
        <span class="score-label">综合评分</span>
      </div>

      <div class="dimensions">
        <div v-for="dim in result.dimensions" :key="dim.name" class="dimension-item">
          <div class="dim-header">
            <span class="dim-name">{{ dim.name }}</span>
            <span class="dim-score">{{ dim.score }}</span>
          </div>
          <el-progress :percentage="dim.score * 10" :color="getScoreColor(dim.score)" :show-text="false" />
          <p class="dim-comment">{{ dim.comment }}</p>
        </div>
      </div>

      <div v-if="result.suggestions?.length" class="suggestions">
        <h5>改进建议</h5>
        <ul>
          <li v-for="(sug, idx) in result.suggestions" :key="idx">{{ sug }}</li>
        </ul>
      </div>

      <div class="result-footer">
        <span class="eval-time">评估时间: {{ formatDate(result.analyzedAt) }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { aiApi } from '@/api/ai'
import type { QualityEvaluationResponse } from '@/types/ai'

const props = defineProps<{ chapterId: number }>()

const evaluating = ref(false)
const result = ref<QualityEvaluationResponse | null>(null)

const runEvaluation = async () => {
  evaluating.value = true
  try {
    result.value = await aiApi.evaluateQuality(props.chapterId)
    ElMessage.success('评估完成')
  } catch (error) {
    ElMessage.error('评估失败')
  } finally {
    evaluating.value = false
  }
}

const getScoreColor = (score: number) => {
  if (score >= 8) return '#67c23a'
  if (score >= 6) return '#409eff'
  if (score >= 4) return '#e6a23c'
  return '#f56c6c'
}

const formatDate = (date: string) => new Date(date).toLocaleString('zh-CN')
</script>

<style scoped>
.quality-panel {
  padding: 16px;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.panel-header h4 {
  color: #8fd0ff;
  margin: 0;
}

.panel-hint {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
}

.panel-hint ul {
  padding-left: 16px;
  margin-top: 8px;
}

.evaluating-state {
  text-align: center;
  padding: 40px 0;
  color: rgba(100, 180, 255, 0.6);
}

.overall-score {
  text-align: center;
  margin-bottom: 20px;
}

.score-circle {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  font-weight: bold;
  color: #fff;
}

.score-label {
  display: block;
  margin-top: 8px;
  color: rgba(100, 180, 255, 0.7);
  font-size: 14px;
}

.dimension-item {
  margin-bottom: 16px;
}

.dim-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4px;
}

.dim-name {
  color: #8fd0ff;
  font-size: 13px;
}

.dim-score {
  color: rgba(100, 180, 255, 0.8);
  font-size: 13px;
}

.dim-comment {
  color: rgba(100, 180, 255, 0.6);
  font-size: 12px;
  margin: 4px 0 0 0;
}

.suggestions {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid rgba(100, 180, 255, 0.1);
}

.suggestions h5 {
  color: #8fd0ff;
  margin: 0 0 8px 0;
  font-size: 14px;
}

.suggestions ul {
  padding-left: 16px;
  margin: 0;
}

.suggestions li {
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
  margin-bottom: 4px;
}

.result-footer {
  margin-top: 16px;
  text-align: right;
}

.eval-time {
  font-size: 11px;
  color: rgba(100, 180, 255, 0.5);
}
</style>