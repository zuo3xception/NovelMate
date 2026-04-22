<template>
  <div class="outline-tree">
    <div
      v-for="node in localNodes"
      :key="node.id"
      class="outline-node"
      :class="{ expanded: expandedMap[node.id], selected: selectedId === node.id }"
    >
      <div class="node-header" @click="handleSelect(node)">
        <span class="drag-handle">⋮⋮</span>
        <span class="expand-btn" @click.stop="toggleExpand(node.id)">
          {{ node.children?.length ? (expandedMap[node.id] ? '▼' : '▶') : '•' }}
        </span>
        <span class="node-icon">{{ node.type === 'VOLUME' ? '📁' : '📂' }}</span>
        <span class="node-title">{{ node.title }}</span>
        <span v-if="node.startChapterNumber && node.endChapterNumber" class="chapter-range">
          [第{{ node.startChapterNumber }}-{{ node.endChapterNumber }}章]
        </span>
        <div class="node-actions" @click.stop>
          <el-button size="small" text @click="$emit('addChild', node)">+子项</el-button>
          <el-button size="small" text type="danger" @click="$emit('delete', node)">删除</el-button>
        </div>
      </div>

      <!-- 子节点 -->
      <div v-if="node.children?.length && expandedMap[node.id]" class="node-children">
        <OutlineTree
          :nodes="node.children"
          :selected-id="selectedId"
          @select="$emit('select', $event)"
          @edit="$emit('edit', $event)"
          @add-child="$emit('addChild', $event)"
          @delete="$emit('delete', $event)"
        />
      </div>
    </div>

    <!-- 空状态 -->
    <div v-if="localNodes.length === 0" class="empty-state">
      <div class="empty-icon">📋</div>
      <div class="empty-text">暂无大纲</div>
      <div class="empty-hint">点击上方"新建卷"开始规划</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, reactive } from 'vue'
import type { OutlineResponse } from '@/types/outline'

// Explicitly define component name for recursive usage
defineOptions({
  name: 'OutlineTree'
})

const props = defineProps<{
  nodes: OutlineResponse[]
  selectedId?: number | null
}>()

const emit = defineEmits<{
  select: [node: OutlineResponse]
  edit: [node: OutlineResponse]
  addChild: [node: OutlineResponse]
  delete: [node: OutlineResponse]
}>()

const localNodes = ref<OutlineResponse[]>([...props.nodes])
const expandedMap = reactive<Record<number, boolean>>({})

// 初始化展开状态的函数（必须定义在 watch 之前，因为 immediate: true 会立即执行）
const initExpandedMap = (nodes: OutlineResponse[]) => {
  for (const node of nodes) {
    if (expandedMap[node.id] === undefined) {
      expandedMap[node.id] = true // 默认展开
    }
    if (node.children?.length) {
      initExpandedMap(node.children)
    }
  }
}

// 初始化展开状态（默认展开）
watch(() => props.nodes, (newNodes) => {
  localNodes.value = [...newNodes]
  initExpandedMap(newNodes)
}, { deep: true, immediate: true })

const toggleExpand = (nodeId: number) => {
  expandedMap[nodeId] = !expandedMap[nodeId]
}

const handleSelect = (node: OutlineResponse) => {
  emit('select', node)
}
</script>

<style scoped>
.outline-tree {
  padding: 8px;
  height: 100%;
}

.outline-node {
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.15);
  border-radius: 6px;
  margin-bottom: 4px;
  transition: all 0.2s;
}

.outline-node.selected {
  background: rgba(100, 180, 255, 0.15);
  border-color: rgba(100, 180, 255, 0.4);
}

.outline-node:hover:not(.selected) {
  background: rgba(100, 180, 255, 0.12);
}

.node-header {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 10px;
  cursor: pointer;
}

.drag-handle {
  cursor: move;
  color: rgba(100, 180, 255, 0.4);
  font-size: 12px;
}

.expand-btn {
  cursor: pointer;
  color: rgba(100, 180, 255, 0.6);
  width: 14px;
  font-size: 10px;
}

.node-icon {
  font-size: 14px;
}

.node-title {
  flex: 1;
  color: #8fd0ff;
  font-weight: 500;
  font-size: 13px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.chapter-range {
  color: rgba(100, 180, 255, 0.6);
  font-size: 12px;
}

.node-actions {
  display: none;
  gap: 4px;
}

.node-header:hover .node-actions {
  display: flex;
}

.node-actions .el-button {
  font-size: 12px;
  padding: 2px 6px;
}

.node-children {
  margin-left: 20px;
  padding: 4px 8px;
  border-top: 1px solid rgba(100, 180, 255, 0.1);
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 40px 16px;
}

.empty-icon { font-size: 36px; margin-bottom: 12px; }
.empty-text { color: rgba(100, 180, 255, 0.7); font-size: 14px; margin-bottom: 6px; }
.empty-hint { color: rgba(100, 180, 255, 0.5); font-size: 12px; }
</style>