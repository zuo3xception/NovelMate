<template>
  <div class="character-panel">
    <!-- 工具栏 -->
    <div class="toolbar">
      <div class="search-box">
        <input v-model="searchQuery" type="text" placeholder="搜索角色..." class="search-input" />
      </div>
      <button class="create-btn" @click="showCreateDialog = true">+ 新建角色</button>
    </div>

    <!-- 角色列表 -->
    <div class="character-grid">
      <div
        v-for="character in filteredCharacters"
        :key="character.id"
        class="character-card"
        @click="selectCharacter(character)"
      >
        <div class="avatar">
          <span v-if="!character.avatar">{{ character.name.charAt(0) }}</span>
          <img v-else :src="character.avatar" />
        </div>
        <div class="character-info">
          <h4 class="name">{{ character.name }}</h4>
          <p class="identity">{{ character.identity || '未设置身份' }}</p>
          <div class="tags">
            <span class="tag">{{ getGenderText(character.gender) }}</span>
            <span v-if="character.age" class="tag">{{ character.age }}</span>
          </div>
        </div>
        <div class="card-actions">
          <button @click.stop="editCharacter(character)">编辑</button>
          <button class="delete" @click.stop="deleteCharacter(character)">删除</button>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="characters.length === 0" class="empty-state">
        <div class="empty-icon">👤</div>
        <div class="empty-text">暂无角色</div>
        <div class="empty-hint">点击"新建角色"添加你的第一个角色</div>
      </div>
    </div>

    <!-- 创建/编辑弹窗 -->
    <el-dialog
      v-model="showCreateDialog"
      :title="editingCharacter ? '编辑角色' : '创建角色'"
      width="600px"
    >
      <el-form :model="characterForm" label-position="top">
        <div class="form-row">
          <el-form-item label="角色名称" class="flex-2">
            <el-input v-model="characterForm.name" placeholder="输入角色名称" />
          </el-form-item>
          <el-form-item label="性别" class="flex-1">
            <el-select v-model="characterForm.gender" popper-class="dark-select-dropdown">
              <el-option label="男" value="MALE" />
              <el-option label="女" value="FEMALE" />
              <el-option label="其他" value="OTHER" />
              <el-option label="未知" value="UNKNOWN" />
            </el-select>
          </el-form-item>
        </div>
        <div class="form-row">
          <el-form-item label="年龄" class="flex-1">
            <el-input v-model="characterForm.age" placeholder="如：25岁" />
          </el-form-item>
          <el-form-item label="身份" class="flex-1">
            <el-input v-model="characterForm.identity" placeholder="如：主角、反派" />
          </el-form-item>
        </div>
        <el-form-item label="性格特点">
          <el-input v-model="characterForm.personality" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="外貌描述">
          <el-input v-model="characterForm.appearance" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="背景故事">
          <el-input v-model="characterForm.background" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <button class="dialog-btn secondary" @click="showCreateDialog = false">取消</button>
        <button class="dialog-btn primary" @click="saveCharacter">保存</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { characterApi } from '@/api'
import type { CharacterResponse, Gender } from '@/types'

const props = defineProps<{
  novelId: number
}>()

const characters = ref<CharacterResponse[]>([])
const searchQuery = ref('')
const showCreateDialog = ref(false)
const editingCharacter = ref<CharacterResponse | null>(null)

const characterForm = reactive({
  name: '',
  gender: 'UNKNOWN' as Gender,
  age: '',
  identity: '',
  personality: '',
  appearance: '',
  background: '',
})

const filteredCharacters = computed(() => {
  if (!searchQuery.value) return characters.value
  const query = searchQuery.value.toLowerCase()
  return characters.value.filter(c =>
    c.name.toLowerCase().includes(query) ||
    c.identity?.toLowerCase().includes(query)
  )
})

onMounted(() => {
  loadCharacters()
})

const loadCharacters = async () => {
  try {
    characters.value = await characterApi.list(props.novelId)
  } catch (error) {
    characters.value = []
  }
}

// 暴露刷新方法供父组件调用
const refresh = async () => {
  await loadCharacters()
}

defineExpose({
  refresh
})

const selectCharacter = (_character: CharacterResponse) => {
  // 跳转到角色详情页
  // router.push({ name: 'CharacterDetail', params: { characterId: _character.id } })
}

const editCharacter = (character: CharacterResponse) => {
  editingCharacter.value = character
  Object.assign(characterForm, {
    name: character.name,
    gender: character.gender,
    age: character.age || '',
    identity: character.identity || '',
    personality: character.personality || '',
    appearance: character.appearance || '',
    background: character.background || '',
  })
  showCreateDialog.value = true
}

const saveCharacter = async () => {
  if (!characterForm.name.trim()) {
    ElMessage.warning('请输入角色名称')
    return
  }

  try {
    if (editingCharacter.value) {
      await characterApi.update(props.novelId, editingCharacter.value.id, characterForm)
      ElMessage.success('更新成功')
    } else {
      await characterApi.create(props.novelId, characterForm)
      ElMessage.success('创建成功')
    }
    showCreateDialog.value = false
    await loadCharacters()
    resetForm()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const deleteCharacter = async (character: CharacterResponse) => {
  try {
    await ElMessageBox.confirm(`确定删除角色"${character.name}"？`, '确认删除', {
      type: 'warning',
    })
    await characterApi.delete(props.novelId, character.id)
    ElMessage.success('已删除')
    await loadCharacters()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const resetForm = () => {
  editingCharacter.value = null
  Object.assign(characterForm, {
    name: '',
    gender: 'UNKNOWN',
    age: '',
    identity: '',
    personality: '',
    appearance: '',
    background: '',
  })
}

const getGenderText = (gender: Gender) => {
  const map: Record<Gender, string> = {
    MALE: '男',
    FEMALE: '女',
    OTHER: '其他',
    UNKNOWN: '未知',
  }
  return map[gender] || '未知'
}
</script>

<style scoped>
.character-panel {
  padding: 20px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}

.search-input {
  padding: 10px 15px;
  background: rgba(100, 180, 255, 0.1);
  border: 1px solid rgba(100, 180, 255, 0.3);
  border-radius: 8px;
  color: #8fd0ff;
  width: 250px;
}

.create-btn {
  padding: 10px 20px;
  background: rgba(100, 180, 255, 0.25);
  border: 1px solid rgba(100, 180, 255, 0.6);
  border-radius: 8px;
  color: #8fd0ff;
  cursor: pointer;
}

.create-btn:hover {
  background: rgba(100, 180, 255, 0.35);
}

.character-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 18px;
}

.character-card {
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.25);
  border-radius: 12px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
}

.character-card:hover {
  border-color: rgba(100, 180, 255, 0.5);
  box-shadow: 0 0 25px rgba(100, 180, 255, 0.15);
}

.avatar {
  width: 70px;
  height: 70px;
  background: rgba(100, 180, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: #8fd0ff;
  margin-bottom: 15px;
  overflow: hidden;
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.character-info {
  flex: 1;
}

.name {
  color: #8fd0ff;
  font-size: 17px;
  margin: 0 0 5px 0;
}

.identity {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
  margin: 0 0 10px 0;
}

.tags {
  display: flex;
  gap: 8px;
  justify-content: center;
}

.tag {
  padding: 3px 10px;
  background: rgba(100, 180, 255, 0.15);
  border-radius: 4px;
  font-size: 12px;
  color: rgba(100, 180, 255, 0.8);
}

.card-actions {
  margin-top: 15px;
  display: flex;
  gap: 10px;
}

.card-actions button {
  padding: 6px 14px;
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.4);
  border-radius: 6px;
  color: #8fd0ff;
  cursor: pointer;
  font-size: 12px;
}

.card-actions button:hover {
  background: rgba(100, 180, 255, 0.15);
}

.card-actions button.delete:hover {
  border-color: rgba(255, 100, 100, 0.5);
  color: #ff8888;
}

.empty-state {
  grid-column: 1 / -1;
  text-align: center;
  padding: 60px 20px;
}

.empty-icon { font-size: 48px; margin-bottom: 15px; }
.empty-text { color: rgba(100, 180, 255, 0.7); font-size: 18px; margin-bottom: 8px; }
.empty-hint { color: rgba(100, 180, 255, 0.5); font-size: 14px; }

.form-row {
  display: flex;
  gap: 15px;
}

.flex-1 { flex: 1; }
.flex-2 { flex: 2; }

.dialog-btn {
  padding: 10px 24px;
  border-radius: 8px;
  cursor: pointer;
  margin-left: 12px;
}

.dialog-btn.secondary {
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.45);
  color: #8fd0ff;
}

.dialog-btn.primary {
  background: rgba(100, 180, 255, 0.25);
  border: 1px solid rgba(100, 180, 255, 0.6);
  color: #8fd0ff;
}
</style>