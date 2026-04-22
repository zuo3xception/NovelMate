<template>
  <div class="cultivation-system">
    <div class="system-header">
      <h3>修炼体系</h3>
      <el-button type="primary" @click="showSystemDialog = true">+ 新建修炼体系</el-button>
    </div>

    <!-- 体系列表 -->
    <div v-if="loading" class="loading-state">
      <el-icon class="is-loading"><Loading /></el-icon>
    </div>

    <div v-else-if="systems.length === 0" class="empty-state">
      <p>暂无修炼体系</p>
      <p class="hint">创建修炼境界系统，如：练气、筑基、金丹、元婴等</p>
    </div>

    <div v-else class="systems-list">
      <div v-for="system in systems" :key="system.id" class="system-card">
        <div class="system-title">
          <h4>{{ system.name }}</h4>
          <div class="system-actions">
            <el-button size="small" @click="manageRealms(system)">管理境界</el-button>
            <el-button size="small" type="danger" @click="deleteSystem(system)">删除</el-button>
          </div>
        </div>
        <p class="system-desc">{{ system.description }}</p>
        <div v-if="system.realms?.length" class="realms-preview">
          <span class="realm-tag" v-for="realm in system.realms.slice(0, 5)" :key="realm.id">
            {{ realm.name }}
          </span>
          <span v-if="system.realms.length > 5" class="more">
            +{{ system.realms.length - 5 }}更多
          </span>
        </div>
      </div>
    </div>

    <!-- 新建体系弹窗 -->
    <el-dialog v-model="showSystemDialog" title="新建修炼体系" width="500px">
      <el-form :model="systemForm" :rules="systemRules" ref="systemFormRef" label-width="100px">
        <el-form-item label="体系名称" prop="name">
          <el-input v-model="systemForm.name" placeholder="如：修仙体系、武道体系" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="systemForm.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showSystemDialog = false">取消</el-button>
        <el-button type="primary" @click="saveSystem">创建</el-button>
      </template>
    </el-dialog>

    <!-- 境界管理弹窗 -->
    <el-dialog v-model="showRealmsDialog" title="境界管理" width="700px">
      <div v-if="currentSystem" class="realms-manager">
        <div class="realm-actions">
          <el-button type="primary" size="small" @click="addRealm">+ 添加境界</el-button>
        </div>

        <div class="realms-tree">
          <div v-for="(realm, idx) in realms" :key="realm.id || idx" class="realm-item">
            <div class="realm-order">{{ idx + 1 }}</div>
            <div class="realm-info">
              <el-input v-model="realm.name" placeholder="境界名称" size="small" style="width: 120px" />
              <el-input-number v-model="realm.level" placeholder="等级" size="small" :min="1" style="width: 80px" />
            </div>
            <div class="realm-details">
              <el-input v-model="realm.description" placeholder="境界描述" size="small" />
            </div>
            <div class="realm-actions-row">
              <el-button size="small" @click="saveRealm(realm)">保存</el-button>
              <el-button size="small" type="danger" @click="deleteRealm(realm, idx)">删除</el-button>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { systemApi } from '@/api/system'
import type { CultivationSystemResponse, CultivationRealmResponse, CultivationSystemCreateRequest } from '@/types/system'

const props = defineProps<{ novelId: number }>()

const loading = ref(false)
const systems = ref<CultivationSystemResponse[]>([])
const realms = ref<(CultivationRealmResponse & { isNew?: boolean })[]>([])
const showSystemDialog = ref(false)
const showRealmsDialog = ref(false)
const currentSystem = ref<CultivationSystemResponse | null>(null)
const systemFormRef = ref()

const systemForm = reactive<CultivationSystemCreateRequest>({
  name: '',
  description: ''
})

const systemRules = {
  name: [{ required: true, message: '请输入体系名称', trigger: 'blur' }]
}

onMounted(() => loadSystems())

const loadSystems = async () => {
  loading.value = true
  try {
    systems.value = await systemApi.getCultivationSystems(props.novelId)
  } catch (error) {
    systems.value = []
  } finally {
    loading.value = false
  }
}

const saveSystem = async () => {
  const valid = await systemFormRef.value?.validate().catch(() => false)
  if (!valid) return

  try {
    await systemApi.createCultivationSystem(props.novelId, systemForm)
    ElMessage.success('创建成功')
    showSystemDialog.value = false
    resetSystemForm()
    await loadSystems()
  } catch (error) {
    ElMessage.error('创建失败')
  }
}

const deleteSystem = async (system: CultivationSystemResponse) => {
  try {
    await ElMessageBox.confirm(`确定删除修炼体系"${system.name}"？`, '确认删除', { type: 'warning' })
    await systemApi.deleteCultivationSystem(props.novelId, system.id)
    ElMessage.success('已删除')
    await loadSystems()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const manageRealms = (system: CultivationSystemResponse) => {
  currentSystem.value = system
  realms.value = system.realms || []
  showRealmsDialog.value = true
}

const addRealm = () => {
  realms.value.push({
    id: 0,
    systemId: currentSystem.value!.id,
    name: '',
    level: realms.value.length + 1,
    description: '',
    powerRange: '',
    breakthroughConditions: '',
    isNew: true
  } as CultivationRealmResponse & { isNew?: boolean })
}

const saveRealm = async (realm: CultivationRealmResponse & { isNew?: boolean }) => {
  if (!realm.name) {
    ElMessage.warning('请输入境界名称')
    return
  }
  try {
    if (realm.isNew || !realm.id) {
      // Create new realm
      const newRealm = await systemApi.createCultivationRealm(props.novelId, currentSystem.value!.id, {
        name: realm.name,
        level: realm.level,
        description: realm.description
      })
      realm.id = newRealm.id
      realm.isNew = false
    } else {
      // Update existing realm
      await systemApi.updateCultivationRealm(props.novelId, realm.id, {
        name: realm.name,
        level: realm.level,
        description: realm.description
      })
    }
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const deleteRealm = async (realm: CultivationRealmResponse & { isNew?: boolean }, idx: number) => {
  if (realm.isNew || !realm.id) {
    realms.value.splice(idx, 1)
    return
  }
  try {
    await ElMessageBox.confirm(`确定删除境界"${realm.name}"？`, '确认删除', { type: 'warning' })
    await systemApi.deleteCultivationRealm(props.novelId, realm.id)
    realms.value.splice(idx, 1)
    ElMessage.success('已删除')
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const resetSystemForm = () => {
  systemForm.name = ''
  systemForm.description = ''
}
</script>

<style scoped>
.cultivation-system {
  padding: 20px;
}

.system-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.system-header h3 {
  color: #8fd0ff;
  margin: 0;
}

.loading-state, .empty-state {
  text-align: center;
  padding: 60px 20px;
  color: rgba(100, 180, 255, 0.6);
}

.systems-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.system-card {
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 8px;
  padding: 16px;
}

.system-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.system-title h4 {
  color: #8fd0ff;
  margin: 0;
}

.system-desc {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
  margin: 0 0 12px 0;
}

.realms-preview {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.realm-tag {
  padding: 4px 10px;
  background: rgba(100, 180, 255, 0.15);
  border-radius: 4px;
  font-size: 12px;
  color: #8fd0ff;
}

.more {
  color: rgba(100, 180, 255, 0.5);
  font-size: 12px;
}

/* 境界管理 */
.realms-manager {
  min-height: 200px;
}

.realm-actions {
  margin-bottom: 16px;
}

.realm-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(100, 180, 255, 0.05);
  border-radius: 6px;
  margin-bottom: 8px;
}

.realm-order {
  width: 24px;
  height: 24px;
  background: rgba(100, 180, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #8fd0ff;
  font-size: 12px;
  font-weight: 600;
  flex-shrink: 0;
}

.realm-info {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

.realm-details {
  flex: 1;
}

.realm-actions-row {
  display: flex;
  gap: 6px;
  flex-shrink: 0;
}
</style>