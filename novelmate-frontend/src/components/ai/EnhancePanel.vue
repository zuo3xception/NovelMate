<template>
  <div class="enhance-panel">
    <div class="panel-header">
      <h4>智能增强</h4>
    </div>

    <div class="panel-desc">
      选中文字后，结合知识库和市场数据进行增强
    </div>

    <div v-if="!selectedText" class="hint-box">
      <p>请在编辑器中选中需要增强的文字</p>
    </div>

    <div v-else class="selected-preview">
      <div class="preview-label">选中内容:</div>
      <div class="preview-text">"{{ selectedText.substring(0, 100) }}{{ selectedText.length > 100 ? '...' : '' }}"</div>
    </div>

    <div class="form-section">
      <div class="form-item">
        <label>增强类型</label>
        <el-select v-model="enhancementType" style="width: 100%">
          <el-option label="描写增强" value="description" />
          <el-option label="情感增强" value="emotion" />
          <el-option label="动作增强" value="action" />
          <el-option label="对话增强" value="dialogue" />
          <el-option label="综合增强" value="comprehensive" />
        </el-select>
      </div>

      <div class="form-item">
        <label>知识库</label>
        <el-select v-model="knowledgeBaseIds" multiple placeholder="选择参考知识库" style="width: 100%">
          <el-option v-for="kb in knowledgeBases" :key="kb.id" :label="kb.name" :value="kb.id" />
        </el-select>
      </div>

      <div class="form-item checkbox-item">
        <el-checkbox v-model="marketDataEnabled">融合市场热门数据</el-checkbox>
      </div>
    </div>

    <el-button type="primary" :disabled="!selectedText" :loading="enhancing" @click="runEnhance" style="width: 100%">
      {{ enhancing ? '增强中...' : '开始增强' }}
    </el-button>

    <div v-if="result" class="result-section">
      <div class="result-header">
        <span>增强结果</span>
        <el-button size="small" type="primary" @click="$emit('insert', result)">替换</el-button>
      </div>
      <div class="result-content">{{ result }}</div>
      <div v-if="enhancementSources.length" class="sources">
        <span class="sources-label">增强来源:</span>
        <el-tag v-for="src in enhancementSources" :key="src" size="small" style="margin-right: 4px">{{ src }}</el-tag>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps<{
  chapterId: number
  selectedText: string
}>()

const emit = defineEmits<{ insert: [content: string] }>()

const knowledgeBases = ref<{ id: number; name: string }[]>([])
const enhancementType = ref('comprehensive')
const knowledgeBaseIds = ref<number[]>([])
const marketDataEnabled = ref(true)
const enhancing = ref(false)
const result = ref('')
const enhancementSources = ref<string[]>([])

onMounted(() => {
  knowledgeBases.value = [
    { id: 1, name: '修仙常识' },
    { id: 2, name: '战斗描写' },
    { id: 3, name: '情感表达' }
  ]
})

const runEnhance = async () => {
  if (!props.selectedText) return

  enhancing.value = true
  try {
    // Mock result for now
    await new Promise(resolve => setTimeout(resolve, 2000))
    result.value = `【增强后的内容】\n${props.selectedText}\n\n这里添加了更多细节描写...`
    enhancementSources.value = ['知识库: 修仙常识', '市场热门元素']
    ElMessage.success('增强完成')
  } catch (error) {
    ElMessage.error('增强失败')
  } finally {
    enhancing.value = false
  }
}
</script>

<style scoped>
.enhance-panel {
  padding: 16px;
}

.panel-header h4 {
  color: #8fd0ff;
  margin: 0 0 8px 0;
}

.panel-desc {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
  margin-bottom: 16px;
}

.hint-box {
  background: rgba(100, 180, 255, 0.1);
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  color: rgba(100, 180, 255, 0.6);
  margin-bottom: 16px;
}

.selected-preview {
  background: rgba(100, 180, 255, 0.08);
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 16px;
}

.preview-label {
  color: rgba(100, 180, 255, 0.6);
  font-size: 12px;
  margin-bottom: 4px;
}

.preview-text {
  color: #8fd0ff;
  font-size: 13px;
}

.form-section {
  margin-bottom: 16px;
}

.form-item {
  margin-bottom: 12px;
}

.form-item label {
  display: block;
  color: rgba(100, 180, 255, 0.8);
  font-size: 13px;
  margin-bottom: 8px;
}

.checkbox-item {
  margin-bottom: 16px;
}

.result-section {
  margin-top: 16px;
  background: rgba(100, 180, 255, 0.08);
  border-radius: 8px;
  padding: 12px;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  color: #8fd0ff;
}

.result-content {
  color: rgba(100, 180, 255, 0.85);
  font-size: 14px;
  line-height: 1.7;
  white-space: pre-wrap;
}

.sources {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid rgba(100, 180, 255, 0.1);
}

.sources-label {
  color: rgba(100, 180, 255, 0.6);
  font-size: 12px;
  margin-right: 8px;
}
</style>