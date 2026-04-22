<template>
  <div class="plot-tools">
    <header class="page-header">
      <h2>情节工具</h2>
      <p>管理冲突、伏笔、时间线、信息边界、利益链条</p>
    </header>

    <el-tabs v-model="activeTab" class="plot-tabs">
      <el-tab-pane label="冲突管理" name="conflicts">
        <Conflict :novel-id="novelId" />
      </el-tab-pane>
      <el-tab-pane label="伏笔管理" name="foreshadowing">
        <Foreshadowing :novel-id="novelId" />
      </el-tab-pane>
      <el-tab-pane label="时间线" name="timeline">
        <Timeline :novel-id="novelId" />
      </el-tab-pane>
      <el-tab-pane label="信息边界" name="infoBoundary">
        <InfoBoundary :novel-id="novelId" />
      </el-tab-pane>
      <el-tab-pane label="利益链条" name="interest">
        <InterestChain :novel-id="novelId" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import Conflict from './Conflict.vue'
import Foreshadowing from './Foreshadowing.vue'
import Timeline from './Timeline.vue'
import InfoBoundary from './InfoBoundary.vue'
import InterestChain from './InterestChain.vue'

defineProps<{
  novelId: number
}>()

const activeTab = ref('conflicts')
</script>

<style scoped>
.plot-tools {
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

.plot-tabs {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.plot-tabs :deep(.el-tabs__content) {
  flex: 1;
  overflow-y: auto;
}

.plot-tabs :deep(.el-tab-pane) {
  height: 100%;
}
</style>