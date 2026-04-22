<template>
  <div class="world-panel">
    <div class="world-content">
      <p>世界观设定页面 - 待实现</p>
    </div>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  novelId: number
}>()
</script>

<style scoped>
.world-panel {
  padding: 20px;
}

.world-content {
  color: rgba(100, 180, 255, 0.7);
  text-align: center;
  padding: 60px 20px;
}
</style>