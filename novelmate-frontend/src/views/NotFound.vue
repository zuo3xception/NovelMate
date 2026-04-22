<template>
  <div class="not-found-page">
    <div class="not-found-content">
      <div class="error-code">404</div>
      <h1>页面未找到</h1>
      <p>抱歉，您访问的页面不存在</p>
      <button class="home-btn" @click="goHome">返回首页</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const goHome = () => {
  router.push({ name: 'Home' })
}
</script>

<style scoped>
.not-found-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0c1424 0%, #122238 50%, #0a1830 100%);
}

.not-found-content {
  text-align: center;
}

.error-code {
  font-size: 120px;
  font-weight: bold;
  color: rgba(100, 180, 255, 0.3);
  line-height: 1;
  margin-bottom: 20px;
}

.not-found-content h1 {
  color: #8fd0ff;
  font-size: 32px;
  margin: 0 0 15px 0;
}

.not-found-content p {
  color: rgba(100, 180, 255, 0.6);
  margin: 0 0 30px 0;
}

.home-btn {
  padding: 14px 40px;
  background: rgba(100, 180, 255, 0.25);
  border: 1px solid rgba(100, 180, 255, 0.6);
  border-radius: 10px;
  color: #8fd0ff;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.2s;
}

.home-btn:hover {
  background: rgba(100, 180, 255, 0.35);
  box-shadow: 0 0 30px rgba(100, 180, 255, 0.3);
}
</style>