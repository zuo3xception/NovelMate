<template>
  <div class="validation-panel">
    <div class="panel-header">
      <h4>内容校验</h4>
      <el-button type="primary" size="small" :loading="validating" @click="runValidation">
        {{ validating ? '校验中...' : '开始校验' }}
      </el-button>
    </div>

    <div v-if="!issues.length && !validating && !validated" class="panel-hint">
      <p>校验章节内容的一致性和合理性</p>
      <ul>
        <li>角色设定一致性</li>
        <li>时间线合理性</li>
        <li>世界观规则遵守</li>
        <li>前后文连贯性</li>
      </ul>
    </div>

    <div v-if="validating" class="validating-state">
      <el-icon class="is-loading"><Loading /></el-icon>
      <p>正在分析章节内容...</p>
    </div>

    <div v-if="issues.length" class="issues-list">
      <div class="issues-summary">
        <span class="error-count">{{ errorCount }} 个错误</span>
        <span class="warning-count">{{ warningCount }} 个警告</span>
      </div>

      <div v-for="issue in issues" :key="issue.id" class="issue-item" :class="issue.severity">
        <div class="issue-header">
          <el-tag :type="getSeverityType(issue.severity)" size="small">
            {{ getSeverityText(issue.severity) }}
          </el-tag>
          <span class="issue-type">{{ issue.type }}</span>
        </div>
        <p class="issue-message">{{ issue.message }}</p>
        <div v-if="issue.location" class="issue-location">
          位置: 第{{ issue.location.line }}行
        </div>
        <div v-if="issue.suggestion" class="issue-suggestion">
          建议: {{ issue.suggestion }}
        </div>
      </div>
    </div>

    <div v-if="issues.length === 0 && validated" class="success-state">
      <el-icon size="32" color="#67c23a"><CircleCheckFilled /></el-icon>
      <p>校验通过，未发现问题</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading, CircleCheckFilled } from '@element-plus/icons-vue'

interface ValidationIssue {
  id: number
  severity: 'error' | 'warning' | 'info'
  type: string
  message: string
  location?: { line: number; column?: number }
  suggestion?: string
}

const props = defineProps<{
  novelId: number
  chapterId: number
  content: string
}>()

const validating = ref(false)
const validated = ref(false)
const issues = ref<ValidationIssue[]>([])

const errorCount = computed(() => issues.value.filter(i => i.severity === 'error').length)
const warningCount = computed(() => issues.value.filter(i => i.severity === 'warning').length)

const runValidation = async () => {
  validating.value = true
  try {
    // Mock validation - in real implementation, call API
    await new Promise(resolve => setTimeout(resolve, 2000))

    // Mock results
    issues.value = [
      {
        id: 1,
        severity: 'warning',
        type: '角色一致性',
        message: '角色"张三"在前文中描述为30岁，本章中提到25岁',
        location: { line: 45 },
        suggestion: '检查角色年龄设定，确保前后一致'
      },
      {
        id: 2,
        severity: 'info',
        type: '时间线',
        message: '本章时间跳跃较大，可能需要过渡说明',
        suggestion: '考虑添加时间过渡描述'
      }
    ]

    validated.value = true
    if (issues.value.length === 0) {
      ElMessage.success('校验通过')
    } else {
      ElMessage.warning(`发现 ${issues.value.length} 个问题`)
    }
  } catch (error) {
    ElMessage.error('校验失败')
  } finally {
    validating.value = false
  }
}

const getSeverityText = (severity: string) => {
  const map: Record<string, string> = { error: '错误', warning: '警告', info: '提示' }
  return map[severity] || severity
}

const getSeverityType = (severity: string) => {
  const map: Record<string, string> = { error: 'danger', warning: 'warning', info: 'info' }
  return map[severity] || ''
}
</script>

<style scoped>
.validation-panel {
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

.validating-state, .success-state {
  text-align: center;
  padding: 40px 0;
  color: rgba(100, 180, 255, 0.6);
}

.issues-summary {
  margin-bottom: 12px;
  font-size: 13px;
}

.error-count {
  color: #f56c6c;
  margin-right: 12px;
}

.warning-count {
  color: #e6a23c;
}

.issues-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.issue-item {
  background: rgba(100, 180, 255, 0.08);
  border-radius: 8px;
  padding: 12px;
  border-left: 3px solid;
}

.issue-item.error {
  border-left-color: #f56c6c;
}

.issue-item.warning {
  border-left-color: #e6a23c;
}

.issue-item.info {
  border-left-color: #409eff;
}

.issue-header {
  display: flex;
  gap: 8px;
  align-items: center;
  margin-bottom: 6px;
}

.issue-type {
  color: rgba(100, 180, 255, 0.8);
  font-size: 13px;
}

.issue-message {
  color: #8fd0ff;
  margin: 0 0 6px 0;
  font-size: 14px;
}

.issue-location, .issue-suggestion {
  font-size: 12px;
  color: rgba(100, 180, 255, 0.6);
  margin-top: 4px;
}

.issue-suggestion {
  color: rgba(103, 194, 58, 0.8);
}
</style>