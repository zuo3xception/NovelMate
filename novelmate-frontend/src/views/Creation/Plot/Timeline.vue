<template>
  <div class="timeline-management">
    <div class="timeline-header">
      <div class="header-left">
        <h3>时间线管理</h3>
        <el-select v-model="selectedTimelineId" placeholder="选择时间线" style="width: 200px">
          <el-option v-for="tl in timelines" :key="tl.id" :label="tl.name" :value="tl.id" />
          <el-option label="+ 新建时间线" :value="0" />
        </el-select>
      </div>
      <el-button v-if="selectedTimelineId && selectedTimelineId > 0" type="primary" @click="showEventDialog = true">+ 添加事件</el-button>
    </div>

    <div v-if="loading" class="loading-state">
      <el-icon class="is-loading"><Loading /></el-icon>
    </div>

    <div v-else-if="timelines.length === 0" class="empty-state">
      <p>暂无时间线</p>
      <p class="hint">创建时间线追踪故事中的关键事件</p>
      <el-button type="primary" @click="showTimelineDialog = true">创建时间线</el-button>
    </div>

    <div v-else-if="!selectedTimelineId" class="select-hint">
      <p>请选择一个时间线查看</p>
    </div>

    <div v-else-if="currentTimeline" class="timeline-content">
      <div v-if="currentTimeline.description" class="timeline-info">
        <p>{{ currentTimeline.description }}</p>
      </div>

      <!-- 事件列表 -->
      <div class="events-list">
        <div v-for="event in currentTimeline.events" :key="event.id" class="event-item">
          <div class="event-date">{{ event.eventDate }}</div>
          <div class="event-marker"></div>
          <div class="event-content">
            <div class="event-title">{{ event.title }}</div>
            <p class="event-desc">{{ event.description }}</p>
            <div v-if="event.chapterId" class="event-chapter">
              关联章节: 章节{{ event.chapterId }}
            </div>
            <div v-if="event.participants?.length" class="event-participants">
              参与者: {{ event.participants.join(', ') }}
            </div>
          </div>
          <div class="event-actions">
            <el-button size="small" @click="editEvent(event)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteEvent(event)">删除</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 新建时间线弹窗 -->
    <el-dialog v-model="showTimelineDialog" title="新建时间线" width="400px">
      <el-form :model="timelineForm" ref="timelineFormRef" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="timelineForm.name" placeholder="如：主线时间线、角色A时间线" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="timelineForm.description" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showTimelineDialog = false">取消</el-button>
        <el-button type="primary" @click="saveTimeline">创建</el-button>
      </template>
    </el-dialog>

    <!-- 添加事件弹窗 -->
    <el-dialog v-model="showEventDialog" title="添加时间线事件" width="500px">
      <el-form :model="eventForm" ref="eventFormRef" label-width="80px">
        <el-form-item label="事件名称">
          <el-input v-model="eventForm.title" />
        </el-form-item>
        <el-form-item label="发生日期">
          <el-input v-model="eventForm.eventDate" placeholder="如：第一章、100年前、甲子年三月" />
        </el-form-item>
        <el-form-item label="关联章节">
          <el-input v-model.number="eventForm.chapterId" placeholder="章节ID" type="number" />
        </el-form-item>
        <el-form-item label="参与者">
          <el-input v-model="participantsInput" placeholder="用逗号分隔多个参与者" />
        </el-form-item>
        <el-form-item label="事件描述">
          <el-input v-model="eventForm.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEventDialog = false">取消</el-button>
        <el-button type="primary" @click="saveEvent">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { plotApi } from '@/api/plot'
import type { TimelineResponse, TimelineCreateRequest, TimelineEventResponse, TimelineEventCreateRequest } from '@/types/plot'

const props = defineProps<{ novelId: number }>()

const loading = ref(false)
const timelines = ref<TimelineResponse[]>([])
const selectedTimelineId = ref<number | null>(null)
const showTimelineDialog = ref(false)
const showEventDialog = ref(false)
const editingEvent = ref<TimelineEventResponse | null>(null)
const timelineFormRef = ref()
const eventFormRef = ref()
const participantsInput = ref('')

const timelineForm = reactive<TimelineCreateRequest>({
  name: '',
  description: ''
})

const eventForm = reactive<TimelineEventCreateRequest>({
  title: '',
  description: '',
  eventDate: '',
  chapterId: undefined,
  participants: []
})

const currentTimeline = computed(() => {
  if (!selectedTimelineId.value) return null
  return timelines.value.find(tl => tl.id === selectedTimelineId.value)
})

watch(selectedTimelineId, (val) => {
  if (val === 0) {
    showTimelineDialog.value = true
    selectedTimelineId.value = null
  }
})

onMounted(() => loadTimelines())

const loadTimelines = async () => {
  loading.value = true
  try {
    timelines.value = await plotApi.getTimelines(props.novelId)
    if (timelines.value.length > 0) {
      selectedTimelineId.value = timelines.value[0].id
    }
  } catch (error) {
    timelines.value = []
  } finally {
    loading.value = false
  }
}

const saveTimeline = async () => {
  if (!timelineForm.name) {
    ElMessage.warning('请输入时间线名称')
    return
  }
  try {
    const newTl = await plotApi.createTimeline(props.novelId, timelineForm)
    timelines.value.push(newTl)
    selectedTimelineId.value = newTl.id
    showTimelineDialog.value = false
    timelineForm.name = ''
    timelineForm.description = ''
    ElMessage.success('创建成功')
  } catch (error) {
    ElMessage.error('创建失败')
  }
}

const editEvent = (event: TimelineEventResponse) => {
  editingEvent.value = event
  Object.assign(eventForm, {
    title: event.title,
    description: event.description,
    eventDate: event.eventDate,
    chapterId: event.chapterId,
    participants: event.participants || []
  })
  participantsInput.value = (event.participants || []).join(', ')
  showEventDialog.value = true
}

const saveEvent = async () => {
  if (!selectedTimelineId.value || !eventForm.title) {
    ElMessage.warning('请填写事件名称')
    return
  }
  try {
    eventForm.participants = participantsInput.value.split(',').map(s => s.trim()).filter(Boolean)
    await plotApi.addTimelineEvent(props.novelId, selectedTimelineId.value, eventForm)
    ElMessage.success('保存成功')
    showEventDialog.value = false
    resetEventForm()
    await loadTimelines()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const deleteEvent = async (event: TimelineEventResponse) => {
  try {
    await ElMessageBox.confirm(`确定删除事件"${event.title}"？`, '确认删除', { type: 'warning' })
    ElMessage.success('已删除')
    await loadTimelines()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const resetEventForm = () => {
  editingEvent.value = null
  Object.assign(eventForm, { title: '', description: '', eventDate: '', chapterId: undefined, participants: [] })
  participantsInput.value = ''
}
</script>

<style scoped>
.timeline-management {
  padding: 20px;
}

.timeline-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-left h3 {
  color: #8fd0ff;
  margin: 0;
}

.loading-state, .empty-state, .select-hint {
  text-align: center;
  padding: 60px 20px;
  color: rgba(100, 180, 255, 0.6);
}

.timeline-info {
  color: rgba(100, 180, 255, 0.7);
  font-size: 14px;
  margin-bottom: 20px;
}

.events-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.event-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 16px;
  background: rgba(100, 180, 255, 0.08);
  border-radius: 8px;
}

.event-date {
  width: 100px;
  color: #ffc864;
  font-size: 13px;
  flex-shrink: 0;
}

.event-marker {
  width: 12px;
  height: 12px;
  background: #409eff;
  border-radius: 50%;
  flex-shrink: 0;
  margin-top: 4px;
}

.event-content {
  flex: 1;
}

.event-title {
  color: #8fd0ff;
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 6px;
}

.event-desc {
  color: rgba(100, 180, 255, 0.8);
  font-size: 14px;
  margin: 0 0 8px 0;
}

.event-chapter, .event-participants {
  font-size: 12px;
  color: rgba(100, 180, 255, 0.6);
}

.event-actions {
  display: flex;
  gap: 6px;
  flex-shrink: 0;
}
</style>