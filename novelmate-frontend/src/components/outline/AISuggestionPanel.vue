<template>
  <div class="ai-suggestion-panel">
    <div class="panel-header">
      <h4>AI 大纲建议</h4>
      <el-button size="small" :loading="generating" @click="generateSuggestions">
        {{ generating ? '生成中...' : '生成建议' }}
      </el-button>
    </div>

    <div v-if="!suggestions.length && !generating" class="panel-hint">
      <p>AI将根据现有大纲和小说设定，提供剧情发展建议</p>
    </div>

    <div v-if="generating" class="generating-state">
      <el-icon class="is-loading"><Loading /></el-icon>
      <p>正在分析大纲结构...</p>
    </div>

    <div v-if="suggestions.length" class="suggestions-list">
      <div v-for="(sug, idx) in suggestions" :key="idx" class="suggestion-item">
        <div class="sug-header">
          <el-tag :type="getSuggestionType(sug.type)" size="small">{{ sug.type }}</el-tag>
          <el-button size="small" type="primary" @click="applySuggestion(sug)">应用</el-button>
        </div>
        <div class="sug-title">{{ sug.title }}</div>
        <p class="sug-desc">{{ sug.description }}</p>
        <div v-if="sug.reason" class="sug-reason">
          <span class="label">建议理由:</span> {{ sug.reason }}
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'

interface Suggestion {
  type: string
  title: string
  description: string
  reason?: string
  position?: number
}

const _props = defineProps<{
  novelId: number
  currentNode?: any
}>()

const emit = defineEmits<{ apply: [suggestion: Suggestion] }>()

const generating = ref(false)
const suggestions = ref<Suggestion[]>([])

const generateSuggestions = async () => {
  generating.value = true
  try {
    // Mock data - in real implementation, call AI API
    await new Promise(resolve => setTimeout(resolve, 2000))
    suggestions.value = [
      {
        type: '冲突升级',
        title: '增加反派势力介入',
        description: '在第十章后引入新的反派势力，制造更大的危机',
        reason: '当前剧情节奏较为平缓，需要增加冲突张力'
      },
      {
        type: '伏笔埋设',
        title: '主角身世伏笔',
        description: '在第五章加入主角身世的神秘暗示',
        reason: '为后续揭秘铺垫，增加读者期待感'
      },
      {
        type: '角色发展',
        title: '配角性格深化',
        description: '为配角B增加背景故事和成长弧线',
        reason: '配角形象较为单薄，可丰富角色层次'
      }
    ]
    ElMessage.success('建议已生成')
  } catch (error) {
    ElMessage.error('生成失败')
  } finally {
    generating.value = false
  }
}

const applySuggestion = (sug: Suggestion) => {
  emit('apply', sug)
  ElMessage.success('已应用到大纲')
}

const getSuggestionType = (type: string): 'primary' | 'success' | 'warning' | 'info' | 'danger' => {
  const map: Record<string, 'primary' | 'success' | 'warning' | 'info' | 'danger'> = {
    '冲突升级': 'danger',
    '伏笔埋设': 'warning',
    '角色发展': 'success'
  }
  return map[type] || 'info'
}
</script>

<style scoped>
.ai-suggestion-panel {
  background: rgba(100, 180, 255, 0.05);
  border-radius: 8px;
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
  text-align: center;
  padding: 20px;
  color: rgba(100, 180, 255, 0.6);
}

.generating-state {
  text-align: center;
  padding: 40px;
  color: rgba(100, 180, 255, 0.6);
}

.suggestions-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.suggestion-item {
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.15);
  border-radius: 8px;
  padding: 12px;
}

.sug-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.sug-title {
  color: #8fd0ff;
  font-weight: 500;
  margin-bottom: 6px;
}

.sug-desc {
  color: rgba(100, 180, 255, 0.8);
  font-size: 13px;
  margin: 0 0 8px 0;
}

.sug-reason {
  font-size: 12px;
  color: rgba(100, 180, 255, 0.6);
}

.sug-reason .label {
  color: rgba(100, 180, 255, 0.5);
}
</style>