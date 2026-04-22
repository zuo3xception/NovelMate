<template>
  <div class="outline-node" :style="{ paddingLeft: level * 16 + 'px' }">
    <div class="node-content" @click="toggleExpand">
      <span class="expand-btn" v-if="outline.children?.length">
        {{ isExpanded ? '▼' : '▶' }}
      </span>
      <span class="node-icon">{{ outline.type === 'VOLUME' ? '📁' : '📂' }}</span>
      <span class="node-title">{{ outline.title }}</span>
      <span v-if="outline.startChapterNumber && outline.endChapterNumber" class="chapter-range">
        [第{{ outline.startChapterNumber }}-{{ outline.endChapterNumber }}章]
      </span>
      <div class="node-actions" @click.stop>
        <button @click="$emit('edit', outline)">编辑</button>
        <button v-if="outline.type === 'VOLUME'" @click="$emit('addChild', outline)">+子项</button>
        <button class="delete" @click="$emit('delete', outline)">删除</button>
      </div>
    </div>

    <div v-if="isExpanded && outline.children?.length" class="node-children">
      <OutlineNode
        v-for="child in outline.children"
        :key="child.id"
        :outline="child"
        :level="level + 1"
        @edit="$emit('edit', $event)"
        @delete="$emit('delete', $event)"
        @addChild="$emit('addChild', $event)"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import type { OutlineResponse } from '@/types/outline'

// Explicitly define component name for recursive usage
defineOptions({
  name: 'OutlineNode'
})

defineProps<{
  outline: OutlineResponse
  level: number
}>()

defineEmits<{
  edit: [outline: OutlineResponse]
  delete: [outline: OutlineResponse]
  addChild: [outline: OutlineResponse]
}>()

const isExpanded = ref(true)

const toggleExpand = () => {
  isExpanded.value = !isExpanded.value
}
</script>

<style scoped>
.outline-node {
  user-select: none;
}

.node-content {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 10px;
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 6px;
  margin-bottom: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.node-content:hover {
  background: rgba(100, 180, 255, 0.12);
  border-color: rgba(100, 180, 255, 0.35);
}

.expand-btn {
  color: rgba(100, 180, 255, 0.6);
  font-size: 10px;
  width: 14px;
}

.node-icon {
  font-size: 14px;
}

.node-title {
  flex: 1;
  color: #8fd0ff;
  font-size: 13px;
}

.chapter-range {
  color: rgba(100, 180, 255, 0.6);
  font-size: 12px;
}

.node-actions {
  display: none;
  gap: 6px;
}

.node-content:hover .node-actions {
  display: flex;
}

.node-actions button {
  padding: 3px 8px;
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.4);
  border-radius: 4px;
  color: #8fd0ff;
  font-size: 12px;
  cursor: pointer;
}

.node-actions button:hover {
  background: rgba(100, 180, 255, 0.15);
}

.node-actions button.delete:hover {
  border-color: rgba(255, 100, 100, 0.5);
  color: #ff8888;
}

.node-children {
  margin-left: 8px;
}
</style>