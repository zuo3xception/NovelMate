<template>
  <div class="imitate-panel">
    <div class="panel-header">
      <h4>仿写功能</h4>
    </div>

    <div class="panel-desc">
      选择参考作品，AI将模仿其风格重写选中内容
    </div>

    <div v-if="!selectedText" class="hint-box">
      <p>请在编辑器中选中需要仿写的文字</p>
    </div>

    <div v-else class="selected-preview">
      <div class="preview-label">选中内容:</div>
      <div class="preview-text">"{{ selectedText.substring(0, 100) }}{{ selectedText.length > 100 ? '...' : '' }}"</div>
    </div>

    <div class="form-section">
      <div class="form-item">
        <label>参考作品</label>
        <el-select v-model="selectedWorkId" placeholder="选择参考作品" style="width: 100%">
          <el-option v-for="work in referenceWorks" :key="work.id" :label="work.title" :value="work.id">
            <span>{{ work.title }}</span>
            <span style="color: rgba(100, 180, 255, 0.5); font-size: 12px; margin-left: 8px;">{{ work.author }}</span>
          </el-option>
        </el-select>
      </div>

      <div class="form-item">
        <label>风格维度</label>
        <el-checkbox-group v-model="styleAspects">
          <el-checkbox label="narrative">叙事风格</el-checkbox>
          <el-checkbox label="dialogue">对话方式</el-checkbox>
          <el-checkbox label="description">描写手法</el-checkbox>
          <el-checkbox label="emotion">情感表达</el-checkbox>
        </el-checkbox-group>
      </div>
    </div>

    <div class="action-row">
      <el-button type="primary" :disabled="!selectedText || !selectedWorkId" :loading="generating" @click="runImitate">
        {{ generating ? '仿写中...' : '开始仿写' }}
      </el-button>
      <el-button size="small" @click="showWorkManager = true">管理参考作品</el-button>
    </div>

    <div v-if="result" class="result-section">
      <div class="result-header">
        <span>仿写结果</span>
        <el-button size="small" type="primary" @click="$emit('insert', result)">插入</el-button>
      </div>
      <div class="result-content">{{ result }}</div>
    </div>

    <!-- 参考作品管理弹窗 -->
    <el-dialog v-model="showWorkManager" title="参考作品管理" width="600px">
      <ReferenceWorkManager @refresh="loadReferenceWorks" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { aiApi } from '@/api/ai'
import ReferenceWorkManager from './ReferenceWorkManager.vue'
import type { ReferenceWorkResponse } from '@/types/ai'

const props = defineProps<{
  chapterId: number
  selectedText: string
}>()

const emit = defineEmits<{ insert: [content: string] }>()

const referenceWorks = ref<ReferenceWorkResponse[]>([])
const selectedWorkId = ref<number | null>(null)
const styleAspects = ref<string[]>(['narrative', 'description'])
const generating = ref(false)
const result = ref('')
const showWorkManager = ref(false)

onMounted(() => loadReferenceWorks())

const loadReferenceWorks = async () => {
  try {
    referenceWorks.value = await aiApi.listReferenceWorks()
  } catch (error) {
    referenceWorks.value = []
  }
}

const runImitate = async () => {
  if (!props.selectedText || !selectedWorkId.value) return

  generating.value = true
  try {
    const res = await aiApi.imitate(props.chapterId, {
      selectedText: props.selectedText,
      referenceWorkId: selectedWorkId.value,
      styleAspects: styleAspects.value
    })
    result.value = res.generatedContent
    ElMessage.success('仿写完成')
  } catch (error) {
    ElMessage.error('仿写失败')
  } finally {
    generating.value = false
  }
}
</script>

<style scoped>
.imitate-panel {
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

.action-row {
  display: flex;
  gap: 8px;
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
}
</style>