<template>
  <div class="character-detail">
    <div class="detail-header">
      <button class="back-btn" @click="goBack">← 返回</button>
      <h2>{{ character?.name || '角色详情' }}</h2>
    </div>
    <div class="detail-content">
      <p>角色详情页面 - 待实现</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import type { CharacterResponse } from '@/types'

const router = useRouter()

const goBack = () => {
  router.back()
}

// TODO: 实现角色详情功能
const character = ref<CharacterResponse | null>(null)
</script>

<style scoped>
.character-detail {
  padding: 20px;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
}

.back-btn {
  padding: 8px 16px;
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.4);
  border-radius: 6px;
  color: #8fd0ff;
  cursor: pointer;
}

.detail-header h2 {
  color: #8fd0ff;
  margin: 0;
}

.detail-content {
  color: rgba(100, 180, 255, 0.7);
}
</style>