<template>
  <div class="consistency-check-panel">
    <div class="panel-header">
      <h4>一致性检查</h4>
      <el-button type="primary" size="small" :loading="checking" @click="runCheck">
        {{ checking ? '检查中...' : '开始检查' }}
      </el-button>
    </div>

    <div class="check-options">
      <el-checkbox-group v-model="checkTypes">
        <el-checkbox label="character">角色一致性</el-checkbox>
        <el-checkbox label="timeline">时间线一致性</el-checkbox>
        <el-checkbox label="worldview">世界观一致性</el-checkbox>
        <el-checkbox label="relationship">关系一致性</el-checkbox>
      </el-checkbox-group>
    </div>

    <div v-if="!results.length && !checking && !checked" class="panel-hint">
      <p>检查小说内容的一致性</p>
      <ul>
        <li>角色设定前后一致</li>
        <li>时间线逻辑合理</li>
        <li>世界观规则遵守</li>
        <li>角色关系连贯</li>
      </ul>
    </div>

    <div v-if="checking" class="checking-state">
      <el-icon class="is-loading"><Loading /></el-icon>
      <p>正在检查一致性...</p>
      <div class="progress-items">
        <div v-for="type in checkTypes" :key="type" class="progress-item">
          <span>{{ getTypeLabel(type) }}</span>
          <el-progress :percentage="getProgress(type)" :stroke-width="6" />
        </div>
      </div>
    </div>

    <div v-if="results.length" class="results-list">
      <div class="results-summary">
        <span class="pass-count">{{ passCount }} 项通过</span>
        <span class="issue-count">{{ issueCount }} 项问题</span>
      </div>

      <div v-for="result in results" :key="result.id" class="result-item" :class="result.status">
        <div class="result-header">
          <el-tag :type="getStatusType(result.status)" size="small">
            {{ getStatusText(result.status) }}
          </el-tag>
          <span class="result-type">{{ getTypeLabel(result.checkType) }}</span>
        </div>
        <p class="result-message">{{ result.message }}</p>
        <div v-if="result.details" class="result-details">
          <div v-for="detail in result.details" :key="detail" class="detail-item">
            {{ detail }}
          </div>
        </div>
        <div v-if="result.references" class="result-references">
          <span class="label">相关位置:</span>
          <span v-for="(ref, idx) in result.references" :key="idx" class="reference-link">
            第{{ ref.chapter }}章 {{ ref.location }}
          </span>
        </div>
      </div>
    </div>

    <div v-if="results.length && issueCount === 0" class="all-pass-state">
      <el-icon size="32" color="#67c23a"><CircleCheckFilled /></el-icon>
      <p>所有一致性检查通过</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading, CircleCheckFilled } from '@element-plus/icons-vue'

interface ConsistencyResult {
  id: number
  checkType: string
  status: 'pass' | 'warning' | 'error'
  message: string
  details?: string[]
  references?: { chapter: number; location: string }[]
}

const props = defineProps<{
  novelId: number
  content?: string
}>()

const checking = ref(false)
const checked = ref(false)
const checkTypes = ref(['character', 'timeline', 'worldview', 'relationship'])
const results = ref<ConsistencyResult[]>([])
const progressMap = ref<Record<string, number>>({})

const passCount = computed(() => results.value.filter(r => r.status === 'pass').length)
const issueCount = computed(() => results.value.filter(r => r.status !== 'pass').length)

const getTypeLabel = (type: string) => {
  const map: Record<string, string> = {
    character: '角色一致性',
    timeline: '时间线一致性',
    worldview: '世界观一致性',
    relationship: '关系一致性'
  }
  return map[type] || type
}

const getStatusText = (status: string) => {
  const map: Record<string, string> = { pass: '通过', warning: '警告', error: '错误' }
  return map[status] || status
}

const getStatusType = (status: string) => {
  const map: Record<string, string> = { pass: 'success', warning: 'warning', error: 'danger' }
  return map[status] || ''
}

const getProgress = (type: string) => progressMap.value[type] || 0

const runCheck = async () => {
  if (checkTypes.value.length === 0) {
    ElMessage.warning('请选择至少一项检查类型')
    return
  }

  checking.value = true
  results.value = []
  progressMap.value = {}

  try {
    // Simulate progress for each check type
    for (const type of checkTypes.value) {
      progressMap.value[type] = 0
      for (let i = 0; i <= 100; i += 20) {
        await new Promise(resolve => setTimeout(resolve, 300))
        progressMap.value[type] = i
      }
    }

    // Mock results - in real implementation, call API
    results.value = [
      {
        id: 1,
        checkType: 'character',
        status: 'pass',
        message: '主角"张三"设定前后一致',
        details: ['年龄: 25岁', '职业: 武者', '性格: 坚韧']
      },
      {
        id: 2,
        checkType: 'character',
        status: 'warning',
        message: '配角"李四"在第10章与第15章性格描述有差异',
        details: ['第10章: 性格温和', '第15章: 性格暴躁'],
        references: [{ chapter: 10, location: '第3段' }, { chapter: 15, location: '第5段' }]
      },
      {
        id: 3,
        checkType: 'timeline',
        status: 'pass',
        message: '时间线逻辑合理'
      },
      {
        id: 4,
        checkType: 'timeline',
        status: 'error',
        message: '第12章时间跳跃不合理: 从春季直接跳到冬季',
        details: ['第11章末尾: 春季三月', '第12章开头: 冬季十二月'],
        references: [{ chapter: 11, location: '结尾' }, { chapter: 12, location: '开头' }]
      },
      {
        id: 5,
        checkType: 'worldview',
        status: 'pass',
        message: '世界观规则遵守一致'
      },
      {
        id: 6,
        checkType: 'relationship',
        status: 'warning',
        message: '角色关系"张三-李四"在第8章后未再提及',
        details: ['第5章: 建立师徒关系', '第8章: 最后提及', '后续章节未出现互动'],
        references: [{ chapter: 5, location: '第10段' }, { chapter: 8, location: '第2段' }]
      }
    ]

    checked.value = true
    if (issueCount.value === 0) {
      ElMessage.success('一致性检查全部通过')
    } else {
      ElMessage.warning(`发现 ${issueCount.value} 个一致性问题`)
    }
  } catch (error) {
    ElMessage.error('一致性检查失败')
  } finally {
    checking.value = false
  }
}
</script>

<style scoped>
.consistency-check-panel {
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

.check-options {
  margin-bottom: 16px;
  padding: 12px;
  background: rgba(100, 180, 255, 0.08);
  border-radius: 8px;
}

.check-options :deep(.el-checkbox) {
  color: rgba(100, 180, 255, 0.8);
}

.panel-hint {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
}

.panel-hint ul {
  padding-left: 16px;
  margin-top: 8px;
}

.checking-state, .all-pass-state {
  text-align: center;
  padding: 40px 0;
  color: rgba(100, 180, 255, 0.6);
}

.progress-items {
  margin-top: 20px;
}

.progress-item {
  margin-bottom: 12px;
  text-align: left;
}

.progress-item span {
  display: block;
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
  margin-bottom: 6px;
}

.results-summary {
  margin-bottom: 12px;
  font-size: 13px;
}

.pass-count {
  color: #67c23a;
  margin-right: 12px;
}

.issue-count {
  color: #e6a23c;
}

.results-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.result-item {
  background: rgba(100, 180, 255, 0.08);
  border-radius: 8px;
  padding: 12px;
  border-left: 3px solid;
}

.result-item.pass {
  border-left-color: #67c23a;
}

.result-item.warning {
  border-left-color: #e6a23c;
}

.result-item.error {
  border-left-color: #f56c6c;
}

.result-header {
  display: flex;
  gap: 8px;
  align-items: center;
  margin-bottom: 6px;
}

.result-type {
  color: rgba(100, 180, 255, 0.8);
  font-size: 13px;
}

.result-message {
  color: #8fd0ff;
  margin: 0 0 6px 0;
  font-size: 14px;
}

.result-details {
  margin-top: 8px;
}

.detail-item {
  font-size: 12px;
  color: rgba(100, 180, 255, 0.6);
  padding: 4px 8px;
  background: rgba(100, 180, 255, 0.05);
  border-radius: 4px;
  margin-bottom: 4px;
}

.result-references {
  font-size: 12px;
  color: rgba(100, 180, 255, 0.6);
  margin-top: 8px;
}

.result-references .label {
  color: rgba(100, 180, 255, 0.5);
}

.reference-link {
  color: rgba(100, 180, 255, 0.7);
  margin-left: 8px;
  cursor: pointer;
}

.reference-link:hover {
  color: #8fd0ff;
}
</style>