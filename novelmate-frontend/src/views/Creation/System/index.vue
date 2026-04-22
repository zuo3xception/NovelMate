<template>
  <div class="system-settings">
    <header class="page-header">
      <h2>体系设定</h2>
      <p>管理小说的数值、修炼、法宝、天道等体系设定</p>
    </header>

    <el-tabs v-model="activeTab" class="system-tabs">
      <el-tab-pane label="数值系统" name="numerical">
        <NumericalSystem :novel-id="novelId" />
      </el-tab-pane>
      <el-tab-pane label="修炼体系" name="cultivation">
        <CultivationSystem :novel-id="novelId" />
      </el-tab-pane>
      <el-tab-pane label="法宝体系" name="artifact">
        <ArtifactSystem :novel-id="novelId" />
      </el-tab-pane>
      <el-tab-pane label="天道规则" name="rules">
        <WorldRules :novel-id="novelId" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import NumericalSystem from './NumericalSystem.vue'
import CultivationSystem from './CultivationSystem.vue'
import ArtifactSystem from './ArtifactSystem.vue'
import WorldRules from './WorldRules.vue'

defineProps<{
  novelId: number
}>()

const activeTab = ref('numerical')
</script>

<style scoped>
.system-settings {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.page-header {
  padding: 20px 20px 0;
}

.page-header h2 {
  color: #8fd0ff;
  margin: 0 0 8px 0;
}

.page-header p {
  color: rgba(100, 180, 255, 0.6);
  margin: 0;
  font-size: 14px;
}

.system-tabs {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.system-tabs :deep(.el-tabs__content) {
  flex: 1;
  overflow-y: auto;
}

.system-tabs :deep(.el-tab-pane) {
  height: 100%;
}
</style>