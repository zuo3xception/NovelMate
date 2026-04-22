<template>
  <div class="outline-panel">
    <!-- 工具栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <button class="create-btn" @click="createRootOutline">+ 新建卷</button>
      </div>
    </div>

    <!-- 主内容区 - 左右分栏 -->
    <div class="outline-workspace">
      <!-- 左侧树形导航 -->
      <div class="nav-panel">
        <OutlineTree
          :nodes="outlines"
          :selected-id="selectedOutline?.id"
          @select="selectOutline"
          @edit="selectOutline"
          @delete="deleteOutline"
          @add-child="addChildOutline"
        />
      </div>

      <!-- 右侧编辑面板 -->
      <div class="edit-panel">
        <OutlineEditPanel
          ref="editPanelRef"
          :novel-id="novelId"
          :outline="editingOutline"
          :parent-outline="parentOutline"
          :is-new="isCreating"
          :sibling-outlines="siblingOutlines"
          @saved="onOutlineSaved"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { outlineApi } from '@/api'
import type { OutlineResponse } from '@/types'
import type { SiblingOutline } from '@/types/outline'
import OutlineTree from '@/components/outline/OutlineTree.vue'
import OutlineEditPanel from '@/components/outline/OutlineEditPanel.vue'

const props = defineProps<{
  novelId: number
}>()

const outlines = ref<OutlineResponse[]>([])

// 编辑状态
const selectedOutline = ref<OutlineResponse | null>(null)
const editingOutline = ref<OutlineResponse | null>(null)
const parentOutline = ref<OutlineResponse | null>(null)
const isCreating = ref(false)

// 编辑面板引用
const editPanelRef = ref<InstanceType<typeof OutlineEditPanel> | null>(null)

onMounted(() => {
  loadOutlines()
})

const loadOutlines = async () => {
  try {
    outlines.value = await outlineApi.getTree(props.novelId)
  } catch (error) {
    outlines.value = []
  }
}

// 暴露刷新方法供父组件调用
const refresh = async () => {
  await loadOutlines()
  // 同时刷新编辑面板的卷和角色列表
  editPanelRef.value?.refresh()
}

defineExpose({
  refresh
})

// 选择节点进行编辑
const selectOutline = (outline: OutlineResponse) => {
  selectedOutline.value = outline
  editingOutline.value = outline
  parentOutline.value = outline.parentId ? findOutlineById(outline.parentId) : null
  isCreating.value = false
}

// 根据ID查找大纲节点
const findOutlineById = (id: number, nodes: OutlineResponse[] = outlines.value): OutlineResponse | null => {
  for (const node of nodes) {
    if (node.id === id) return node
    if (node.children?.length) {
      const found = findOutlineById(id, node.children)
      if (found) return found
    }
  }
  return null
}

// 创建根节点（卷）
const createRootOutline = () => {
  selectedOutline.value = null
  editingOutline.value = {
    id: 0,
    novelId: props.novelId,
    parentId: null,
    type: 'VOLUME' as any,
    title: '',
    content: '',
    sortOrder: 0,
    startChapterNumber: null,
    endChapterNumber: null,
    volumeId: null,
    characterIds: [],
    createdAt: '',
    updatedAt: '',
    children: []
  }
  parentOutline.value = null
  isCreating.value = true
}

// 添加子节点
const addChildOutline = (parent: OutlineResponse) => {
  selectedOutline.value = null
  editingOutline.value = {
    id: 0,
    novelId: props.novelId,
    parentId: parent.id,
    type: 'CHAPTER_GROUP' as any,
    title: '',
    content: '',
    sortOrder: 0,
    startChapterNumber: parent.startChapterNumber,
    endChapterNumber: parent.endChapterNumber,
    volumeId: parent.volumeId,
    characterIds: [],
    createdAt: '',
    updatedAt: '',
    children: []
  }
  parentOutline.value = parent
  isCreating.value = true
}

// 保存后回调
const onOutlineSaved = async (_outline: OutlineResponse) => {
  await loadOutlines()
  // 选中新保存的节点
  selectedOutline.value = _outline
  editingOutline.value = _outline
  isCreating.value = false
}

// 删除大纲
const deleteOutline = async (outline: OutlineResponse) => {
  try {
    await ElMessageBox.confirm(`确定删除"${outline.title}"？子节点也将被删除。`, '确认删除', {
      type: 'warning',
    })
    await outlineApi.delete(props.novelId, outline.id)
    ElMessage.success('已删除')
    // 清空选中状态
    if (selectedOutline.value?.id === outline.id) {
      selectedOutline.value = null
      editingOutline.value = null
    }
    await loadOutlines()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 计算同卷其他大纲节点（用于AI建议）
const siblingOutlines = computed<SiblingOutline[]>(() => {
  // 当前编辑大纲的volumeId
  const currentVolumeId = editingOutline.value?.volumeId || parentOutline.value?.volumeId
  if (!currentVolumeId) return []

  // 找到同卷的所有大纲节点（排除当前节点）
  const siblings: SiblingOutline[] = []
  const currentId = editingOutline.value?.id

  const collectSiblings = (nodes: OutlineResponse[]) => {
    for (const node of nodes) {
      // 排除当前节点
      if (node.id === currentId) continue
      // 同卷的大纲节点
      if (node.volumeId === currentVolumeId) {
        siblings.push({
          id: node.id,
          title: node.title,
          startChapter: node.startChapterNumber,
          endChapter: node.endChapterNumber,
          content: node.content,
        })
      }
      // 继续遍历子节点
      if (node.children?.length) {
        collectSiblings(node.children)
      }
    }
  }

  collectSiblings(outlines.value)
  return siblings
})
</script>

<style scoped>
.outline-panel {
  height: calc(100vh - 180px);
  display: flex;
  flex-direction: column;
  padding: 12px;
}

/* 工具栏 */
.toolbar {
  margin-bottom: 12px;
}

.toolbar-left {
  display: flex;
  gap: 10px;
}

.create-btn {
  padding: 8px 16px;
  font-size: 13px;
  background: rgba(100, 180, 255, 0.25);
  border: 1px solid rgba(100, 180, 255, 0.6);
  border-radius: 6px;
  color: #8fd0ff;
  cursor: pointer;
  transition: all 0.2s;
}

.create-btn:hover {
  background: rgba(100, 180, 255, 0.35);
}

/* 工作区 - 左右分栏 */
.outline-workspace {
  flex: 1;
  display: flex;
  gap: 0;
  min-height: 0;
}

.nav-panel {
  width: 320px;
  min-width: 320px;
  border-right: 1px solid rgba(100, 180, 255, 0.2);
  overflow-y: auto;
  background: rgba(18, 30, 50, 0.5);
}

.edit-panel {
  flex: 1;
  height: 100%;
  background: rgba(100, 180, 255, 0.03);
}
</style>