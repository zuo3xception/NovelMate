<template>
  <div class="creation-layout">
    <!-- 顶部导航栏 -->
    <header class="top-nav">
      <div class="logo">◈ NovelMate</div>

      <nav class="nav-tabs">
        <div
          class="nav-tab"
          :class="{ active: currentRoute === 'NovelList' }"
          @click="goTo('NovelList')"
        >
          📚 小说
        </div>
        <div class="nav-tab" @click="showComing('分析')">
          📊 分析
        </div>
        <div class="nav-tab" @click="showComing('灵感')">
          💡 灵感
        </div>
        <div class="nav-tab" @click="showComing('知识库')">
          📚 知识库
        </div>
      </nav>

      <div class="user-section">
        <span class="username">{{ userStore.username }}</span>
        <button class="logout-btn" @click="handleLogout">退出</button>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="main-content">
      <router-view />
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const currentRoute = computed(() => route.name as string)

// 初始化时获取用户信息
onMounted(async () => {
  if (userStore.isLoggedIn && !userStore.userInfo) {
    await userStore.fetchUserInfo()
  }
})

const goTo = (name: string) => {
  router.push({ name })
}

const showComing = (feature: string) => {
  ElMessage.info(`${feature}功能即将上线`)
}

const handleLogout = async () => {
  await userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/')
}
</script>

<style scoped>
.creation-layout {
  width: 100%;
  height: 100vh;
  background: linear-gradient(135deg, #0c1424 0%, #122238 50%, #0a1830 100%);
  display: flex;
  flex-direction: column;
  position: relative;
  overflow: hidden;
}

/* 网格背景 */
.creation-layout::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image:
    linear-gradient(rgba(100, 180, 255, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(100, 180, 255, 0.05) 1px, transparent 1px);
  background-size: 50px 50px;
  pointer-events: none;
  z-index: 0;
}

/* 顶部导航栏 */
.top-nav {
  height: 64px;
  background: linear-gradient(180deg, rgba(18, 30, 50, 0.98) 0%, rgba(12, 22, 40, 0.98) 100%);
  border-bottom: 1px solid rgba(100, 180, 255, 0.4);
  display: flex;
  align-items: center;
  padding: 0 30px;
  gap: 30px;
  position: relative;
  z-index: 10;
  box-shadow: 0 2px 25px rgba(0, 0, 0, 0.4);
}

.logo {
  color: #8fd0ff;
  font-size: 20px;
  font-weight: bold;
  letter-spacing: 2px;
  text-shadow: 0 0 20px rgba(100, 180, 255, 0.6);
}

/* 导航标签 */
.nav-tabs {
  display: flex;
  gap: 8px;
  flex: 1;
}

.nav-tab {
  padding: 10px 20px;
  color: rgba(100, 180, 255, 0.75);
  font-size: 14px;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.2s ease;
  border: 1px solid transparent;
}

.nav-tab:hover {
  color: #8fd0ff;
  background: rgba(100, 180, 255, 0.1);
}

.nav-tab.active {
  color: #8fd0ff;
  background: rgba(100, 180, 255, 0.15);
  border: 1px solid rgba(100, 180, 255, 0.5);
  box-shadow: 0 0 20px rgba(100, 180, 255, 0.2);
}

/* 用户区域 */
.user-section {
  display: flex;
  align-items: center;
  gap: 15px;
}

.username {
  color: rgba(100, 180, 255, 0.9);
  font-size: 14px;
  font-weight: 500;
}

.logout-btn {
  padding: 8px 16px;
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.45);
  border-radius: 6px;
  color: #8fd0ff;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.logout-btn:hover {
  border-color: rgba(100, 180, 255, 0.7);
  background: rgba(100, 180, 255, 0.12);
}

/* 主内容区 */
.main-content {
  flex: 1;
  overflow-y: auto;
  padding: 25px 35px;
  position: relative;
  z-index: 1;
}

/* 顶部光效 */
.main-content::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 250px;
  background: radial-gradient(ellipse at 50% 0%, rgba(100, 180, 255, 0.15) 0%, transparent 70%);
  pointer-events: none;
}
</style>