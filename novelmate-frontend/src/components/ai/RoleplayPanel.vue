<template>
  <div class="roleplay-panel">
    <div class="panel-header">
      <h4>角色对话</h4>
      <el-button size="small" @click="clearHistory">清空对话</el-button>
    </div>

    <div class="character-select">
      <el-select v-model="selectedCharacterId" placeholder="选择对话角色" style="width: 100%">
        <el-option v-for="c in characters" :key="c.id" :label="c.name" :value="c.id">
          <span>{{ c.name }}</span>
          <span style="color: rgba(100, 180, 255, 0.5); font-size: 12px; margin-left: 8px;">{{ c.role }}</span>
        </el-option>
      </el-select>
    </div>

    <div v-if="!selectedCharacterId" class="hint-box">
      <p>选择一个角色开始对话</p>
      <p class="sub-hint">AI将模拟该角色的性格和说话方式</p>
    </div>

    <div v-else class="chat-container">
      <div class="chat-messages" ref="messagesRef">
        <div v-if="messages.length === 0" class="empty-chat">
          <p>开始与 {{ selectedCharacter?.name }} 对话</p>
        </div>

        <div v-for="(msg, idx) in messages" :key="idx" class="message" :class="msg.role">
          <div class="msg-avatar">{{ msg.role === 'user' ? '我' : selectedCharacter?.name?.charAt(0) }}</div>
          <div class="msg-content">
            <div class="msg-text">{{ msg.content }}</div>
            <div v-if="msg.emotion" class="msg-emotion">情绪: {{ msg.emotion }}</div>
            <div v-if="msg.action" class="msg-action">动作: {{ msg.action }}</div>
          </div>
        </div>
      </div>

      <div class="chat-input">
        <el-input
          v-model="inputMessage"
          placeholder="输入消息..."
          @keyup.enter="sendMessage"
        >
          <template #append>
            <el-button :loading="sending" @click="sendMessage">发送</el-button>
          </template>
        </el-input>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, nextTick, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { aiApi } from '@/api/ai'
import { characterApi } from '@/api/character'
import type { ChatResponse } from '@/types/ai'

interface Message {
  role: 'user' | 'assistant'
  content: string
  emotion?: string
  action?: string
}

const props = defineProps<{ novelId: number }>()

const characters = ref<{ id: number; name: string; role: string }[]>([])
const selectedCharacterId = ref<number | null>(null)
const messages = ref<Message[]>([])
const inputMessage = ref('')
const sending = ref(false)
const messagesRef = ref<HTMLElement>()

const selectedCharacter = computed(() => characters.value.find(c => c.id === selectedCharacterId.value))

onMounted(() => loadCharacters())

const loadCharacters = async () => {
  try {
    const res = await characterApi.list(props.novelId)
    characters.value = res.map(c => ({ id: c.id, name: c.name, role: c.role || '角色' }))
  } catch (error) {
    characters.value = []
  }
}

const sendMessage = async () => {
  if (!inputMessage.value.trim() || !selectedCharacterId.value) return

  const userMessage = inputMessage.value.trim()
  messages.value.push({ role: 'user', content: userMessage })
  inputMessage.value = ''
  sending.value = true

  await nextTick()
  scrollToBottom()

  try {
    const res: ChatResponse = await aiApi.chat({
      novelId: props.novelId,
      characterId: selectedCharacterId.value,
      message: userMessage
    })
    messages.value.push({
      role: 'assistant',
      content: res.response,
      emotion: res.emotion,
      action: res.action
    })
    await nextTick()
    scrollToBottom()
  } catch (error) {
    ElMessage.error('对话失败')
    messages.value.pop()
  } finally {
    sending.value = false
  }
}

const clearHistory = async () => {
  try {
    await ElMessageBox.confirm('确定清空对话记录？', '确认', { type: 'warning' })
    await aiApi.clearChatHistory(props.novelId, selectedCharacterId.value || undefined)
    messages.value = []
    ElMessage.success('已清空')
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('清空失败')
  }
}

const scrollToBottom = () => {
  if (messagesRef.value) {
    messagesRef.value.scrollTop = messagesRef.value.scrollHeight
  }
}
</script>

<style scoped>
.roleplay-panel {
  padding: 16px;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.panel-header h4 {
  color: #8fd0ff;
  margin: 0;
}

.character-select {
  margin-bottom: 12px;
}

.hint-box {
  text-align: center;
  padding: 40px 20px;
  color: rgba(100, 180, 255, 0.6);
}

.sub-hint {
  font-size: 12px;
  color: rgba(100, 180, 255, 0.4);
  margin-top: 4px;
}

.chat-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  margin-bottom: 12px;
  padding: 8px;
  background: rgba(100, 180, 255, 0.05);
  border-radius: 8px;
}

.empty-chat {
  text-align: center;
  padding: 40px;
  color: rgba(100, 180, 255, 0.5);
}

.message {
  display: flex;
  gap: 10px;
  margin-bottom: 12px;
}

.message.user {
  flex-direction: row-reverse;
}

.msg-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: rgba(100, 180, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  color: #8fd0ff;
  flex-shrink: 0;
}

.message.user .msg-avatar {
  background: rgba(64, 158, 255, 0.3);
}

.msg-content {
  max-width: 70%;
}

.msg-text {
  background: rgba(100, 180, 255, 0.1);
  border-radius: 8px;
  padding: 10px;
  color: rgba(100, 180, 255, 0.9);
  font-size: 14px;
  line-height: 1.5;
}

.message.user .msg-text {
  background: rgba(64, 158, 255, 0.2);
}

.msg-emotion, .msg-action {
  font-size: 11px;
  color: rgba(100, 180, 255, 0.5);
  margin-top: 4px;
}

.chat-input {
  flex-shrink: 0;
}
</style>