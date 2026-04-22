<template>
  <div class="home-page">
    <!-- 背景光效 -->
    <div class="bg-glow"></div>

    <!-- 主内容 -->
    <div class="main-content">
      <!-- Logo -->
      <div class="logo-section">
        <div class="logo">◈ NovelMate</div>
        <div class="tagline">AI驱动的小说创作助手</div>
      </div>

      <!-- 欢迎区域 -->
      <div class="welcome-section">
        <h2>欢迎来到 NovelMate</h2>
        <p>为个人小说作者打造的全流程创作助手</p>

        <!-- 功能亮点 -->
        <div class="features">
          <div class="feature-item">
            <span class="icon">✦</span>
            <span>AI智能续写与扩写</span>
          </div>
          <div class="feature-item">
            <span class="icon">✦</span>
            <span>角色关系图谱分析</span>
          </div>
          <div class="feature-item">
            <span class="icon">✦</span>
            <span>市场趋势洞察</span>
          </div>
          <div class="feature-item">
            <span class="icon">✦</span>
            <span>写作知识中心</span>
          </div>
        </div>

        <!-- 按钮区域 -->
        <div class="action-buttons">
          <button class="primary-btn" @click="goToCreation">
            ▸ 开始创作
          </button>
          <button v-if="!userStore.isLoggedIn" class="secondary-btn" @click="goToLogin">
            登录账户
          </button>
        </div>
      </div>

      <!-- 底部装饰 -->
      <div class="footer-deco">
        ⟳ Neural Creation Engine v2.0 | AI-Powered Writing Platform ⟳
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const goToCreation = () => {
  if (userStore.isLoggedIn) {
    router.push('/creation/novels')
  } else {
    router.push('/login?redirect=/creation/novels')
  }
}

const goToLogin = () => {
  router.push('/login')
}
</script>

<style scoped>
.home-page {
  width: 100%;
  height: 100vh;
  background: linear-gradient(135deg, #0c1424 0%, #122238 50%, #0a1830 100%);
  position: relative;
  overflow: hidden;
}

/* 网格背景 */
.home-page::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image:
    linear-gradient(rgba(100, 180, 255, 0.06) 1px, transparent 1px),
    linear-gradient(90deg, rgba(100, 180, 255, 0.06) 1px, transparent 1px);
  background-size: 60px 60px;
  pointer-events: none;
}

/* 背景光效 - 增强 */
.bg-glow {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background:
    radial-gradient(ellipse at 50% 20%, rgba(100, 180, 255, 0.25) 0%, transparent 50%),
    radial-gradient(ellipse at 20% 80%, rgba(100, 180, 255, 0.15) 0%, transparent 40%),
    radial-gradient(ellipse at 80% 60%, rgba(100, 180, 255, 0.12) 0%, transparent 35%);
  pointer-events: none;
}

/* 动态扫描线 */
.home-page::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, transparent, rgba(100, 180, 255, 0.6), transparent);
  animation: scanline 6s ease-in-out infinite;
}

@keyframes scanline {
  0% { top: 0; opacity: 0; }
  10% { opacity: 1; }
  90% { opacity: 1; }
  100% { top: 100%; opacity: 0; }
}

/* 主内容 */
.main-content {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  padding: 40px;
}

/* Logo 区域 */
.logo-section {
  text-align: center;
  margin-bottom: 60px;
}

.logo {
  color: #8fd0ff;
  font-size: 56px;
  font-weight: bold;
  letter-spacing: 5px;
  margin-bottom: 12px;
  text-shadow: 0 0 40px rgba(100, 180, 255, 0.7);
}

.tagline {
  color: rgba(100, 180, 255, 0.7);
  font-size: 18px;
  letter-spacing: 3px;
}

/* 欢迎区域 */
.welcome-section {
  text-align: center;
}

.welcome-section h2 {
  color: #8fd0ff;
  font-size: 36px;
  margin-bottom: 18px;
  letter-spacing: 3px;
  text-shadow: 0 0 25px rgba(100, 180, 255, 0.5);
}

.welcome-section p {
  color: rgba(100, 180, 255, 0.7);
  font-size: 18px;
  margin-bottom: 45px;
}

/* 功能亮点 */
.features {
  display: flex;
  justify-content: center;
  gap: 35px;
  margin-bottom: 55px;
  flex-wrap: wrap;
}

.feature-item {
  color: rgba(100, 180, 255, 0.9);
  font-size: 15px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 24px;
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.25);
  border-radius: 8px;
}

.feature-item .icon {
  color: #8fd0ff;
  font-size: 16px;
}

/* 按钮区域 */
.action-buttons {
  display: flex;
  gap: 25px;
}

.primary-btn {
  padding: 18px 50px;
  background: rgba(100, 180, 255, 0.25);
  border: 1px solid rgba(100, 180, 255, 0.6);
  border-radius: 10px;
  color: #8fd0ff;
  font-size: 17px;
  cursor: pointer;
  transition: all 0.2s ease;
  letter-spacing: 2px;
  box-shadow: 0 0 25px rgba(100, 180, 255, 0.15);
}

.primary-btn:hover {
  background: rgba(100, 180, 255, 0.35);
  border-color: rgba(100, 180, 255, 0.85);
  box-shadow: 0 0 40px rgba(100, 180, 255, 0.4);
  transform: translateY(-3px);
}

.secondary-btn {
  padding: 18px 35px;
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.45);
  border-radius: 10px;
  color: #8fd0ff;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.secondary-btn:hover {
  border-color: rgba(100, 180, 255, 0.7);
  background: rgba(100, 180, 255, 0.1);
}

/* 底部装饰 */
.footer-deco {
  position: absolute;
  bottom: 30px;
  color: rgba(100, 180, 255, 0.45);
  font-size: 11px;
  letter-spacing: 3px;
}
</style>