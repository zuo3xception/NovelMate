<template>
  <div class="login-page">
    <!-- 背景光效 -->
    <div class="bg-glow"></div>

    <!-- 悬浮登录卡片 -->
    <div class="login-card">
      <!-- Logo 区域 -->
      <div class="logo-section">
        <div class="logo">◈ NovelMate</div>
        <div class="subtitle">AI创作平台 · 身份验证</div>
      </div>

      <!-- 登录表单 -->
      <el-form
        v-if="mode === 'login'"
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        @submit.prevent="handleLogin"
      >
        <div class="form-label">▸ 用户名</div>
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="输入用户名"
            size="large"
          />
        </el-form-item>

        <div class="form-label">▸ 密码</div>
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="输入密码"
            size="large"
            show-password
          />
        </el-form-item>

        <el-button
          type="primary"
          size="large"
          class="login-btn"
          :loading="userStore.loading"
          @click="handleLogin"
        >
          ◈ 进入系统
        </el-button>

        <!-- 扩展功能 -->
        <div class="extra-actions">
          <router-link to="/forgot-password">忘记密码？</router-link>
        </div>

        <div class="divider">
          <span>其他登录方式</span>
        </div>

        <div class="third-party-login">
          <el-button class="third-party-btn wechat" @click="thirdPartyLogin('wechat')">
            <span class="icon">微</span> 微信登录
          </el-button>
          <el-button class="third-party-btn qq" @click="thirdPartyLogin('qq')">
            <span class="icon">Q</span> QQ登录
          </el-button>
        </div>
      </el-form>

      <!-- 注册表单 -->
      <el-form
        v-else
        ref="registerFormRef"
        :model="registerForm"
        :rules="registerRules"
        @submit.prevent="handleRegister"
      >
        <div class="form-label">▸ 用户名</div>
        <el-form-item prop="username">
          <el-input
            v-model="registerForm.username"
            placeholder="设置用户名"
            size="large"
          />
        </el-form-item>

        <div class="form-label">▸ 邮箱</div>
        <el-form-item prop="email">
          <el-input
            v-model="registerForm.email"
            placeholder="输入邮箱"
            size="large"
          />
        </el-form-item>

        <div class="form-label">▸ 密码</div>
        <el-form-item prop="password">
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="设置密码"
            size="large"
            show-password
          />
        </el-form-item>

        <el-button
          type="primary"
          size="large"
          class="login-btn"
          :loading="userStore.loading"
          @click="handleRegister"
        >
          ◈ 创建账户
        </el-button>
      </el-form>

      <!-- 切换链接 -->
      <div class="switch-mode">
        <span v-if="mode === 'login'">
          没有账号？<a @click="mode = 'register'">创建新账户</a>
        </span>
        <span v-else>
          已有账号？<a @click="mode = 'login'">返回登录</a>
        </span>
      </div>
    </div>

    <!-- 底部装饰 -->
    <div class="footer-deco">
      ⟳ Neural Network Authentication System v2.0 ⟳
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const mode = ref<'login' | 'register'>('login')
const loginFormRef = ref<FormInstance>()
const registerFormRef = ref<FormInstance>()

const loginForm = reactive({
  username: '',
  password: '',
})

const registerForm = reactive({
  username: '',
  email: '',
  password: '',
})

const loginRules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

const registerRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度 3-20 字符', trigger: 'blur' },
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入有效邮箱', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 字符', trigger: 'blur' },
  ],
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return

  const result = await userStore.login(loginForm.username, loginForm.password)
  if (result.success) {
    ElMessage.success('登录成功')
    const redirect = route.query.redirect as string
    router.push(redirect || '/')
  } else {
    ElMessage.error(result.message)
  }
}

const handleRegister = async () => {
  if (!registerFormRef.value) return
  const valid = await registerFormRef.value.validate().catch(() => false)
  if (!valid) return

  const result = await userStore.register(
    registerForm.username,
    registerForm.email,
    registerForm.password
  )
  if (result.success) {
    ElMessage.success('注册成功，请登录')
    mode.value = 'login'
    loginForm.username = registerForm.username
  } else {
    ElMessage.error(result.message)
  }
}

const thirdPartyLogin = (provider: 'wechat' | 'qq') => {
  // 跳转到OAuth授权页面
  window.location.href = `/api/auth/oauth/${provider}`
}
</script>

<style scoped>
.login-page {
  width: 100%;
  height: 100vh;
  background: linear-gradient(135deg, #0c1424 0%, #122238 50%, #0a1830 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

/* 网格背景 */
.login-page::before {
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
}

/* 背景光效 - 增强 */
.bg-glow {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background:
    radial-gradient(ellipse at 50% 30%, rgba(100, 180, 255, 0.2) 0%, transparent 50%),
    radial-gradient(ellipse at 20% 80%, rgba(100, 180, 255, 0.12) 0%, transparent 40%),
    radial-gradient(ellipse at 80% 70%, rgba(100, 180, 255, 0.1) 0%, transparent 35%);
  pointer-events: none;
}

/* 动态光效线条 */
.login-page::after {
  content: '';
  position: absolute;
  top: 20%;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, transparent, rgba(100, 180, 255, 0.5), transparent);
  animation: scanline 4s linear infinite;
}

@keyframes scanline {
  0% { transform: translateY(0); opacity: 0.4; }
  50% { opacity: 0.8; }
  100% { transform: translateY(60vh); opacity: 0.4; }
}

/* 悬浮登录卡片 */
.login-card {
  width: 360px;
  background: linear-gradient(180deg, rgba(18, 30, 50, 0.98) 0%, rgba(12, 22, 40, 0.98) 100%);
  border: 1px solid rgba(100, 180, 255, 0.5);
  border-radius: 16px;
  padding: 35px;
  box-shadow:
    0 0 50px rgba(100, 180, 255, 0.2),
    inset 0 1px 0 rgba(100, 180, 255, 0.15);
  position: relative;
  z-index: 1;
}

/* Logo 区域 */
.logo-section {
  text-align: center;
  margin-bottom: 30px;
}

.logo {
  color: #8fd0ff;
  font-size: 26px;
  font-weight: bold;
  letter-spacing: 3px;
  margin-bottom: 8px;
  text-shadow: 0 0 25px rgba(100, 180, 255, 0.6);
}

.subtitle {
  color: rgba(100, 180, 255, 0.6);
  font-size: 12px;
  letter-spacing: 1px;
}

/* 表单标签 */
.form-label {
  color: rgba(100, 180, 255, 0.8);
  font-size: 12px;
  margin-bottom: 8px;
  letter-spacing: 1px;
}

/* 表单项样式覆盖 */
.login-card :deep(.el-form-item) {
  margin-bottom: 20px;
}

.login-card :deep(.el-form-item__error) {
  color: #ff8888;
}

/* 登录按钮 */
.login-btn {
  width: 100%;
  margin-top: 10px;
  background: rgba(100, 180, 255, 0.25) !important;
  border: 1px solid rgba(100, 180, 255, 0.6) !important;
  color: #8fd0ff !important;
  font-size: 14px;
  letter-spacing: 2px;
  border-radius: 8px;
  height: 44px;
}

.login-btn:hover {
  background: rgba(100, 180, 255, 0.35) !important;
  border-color: rgba(100, 180, 255, 0.8) !important;
  box-shadow: 0 0 30px rgba(100, 180, 255, 0.4);
}

/* 切换模式链接 */
.switch-mode {
  text-align: center;
  margin-top: 25px;
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
}

.switch-mode a {
  color: #8fd0ff;
  cursor: pointer;
  text-decoration: none;
  transition: all 0.2s;
}

.switch-mode a:hover {
  text-decoration: underline;
  text-shadow: 0 0 15px rgba(100, 180, 255, 0.6);
}

/* 扩展功能 */
.extra-actions {
  text-align: right;
  margin-top: 10px;
}

.extra-actions a {
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
  text-decoration: none;
}

.extra-actions a:hover {
  color: #8fd0ff;
}

.divider {
  display: flex;
  align-items: center;
  margin: 20px 0;
}

.divider::before, .divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: rgba(100, 180, 255, 0.2);
}

.divider span {
  padding: 0 16px;
  color: rgba(100, 180, 255, 0.5);
  font-size: 13px;
}

.third-party-login {
  display: flex;
  gap: 12px;
}

.third-party-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  background: transparent !important;
  border-radius: 8px;
}

.third-party-btn .icon {
  font-weight: bold;
}

.third-party-btn.wechat {
  border: 1px solid rgba(7, 193, 96, 0.5) !important;
  color: #07c160 !important;
}

.third-party-btn.wechat:hover {
  background: rgba(7, 193, 96, 0.15) !important;
}

.third-party-btn.qq {
  border: 1px solid rgba(18, 183, 245, 0.5) !important;
  color: #12b7f5 !important;
}

.third-party-btn.qq:hover {
  background: rgba(18, 183, 245, 0.15) !important;
}

/* 底部装饰 */
.footer-deco {
  position: absolute;
  bottom: 25px;
  left: 0;
  right: 0;
  text-align: center;
  color: rgba(100, 180, 255, 0.4);
  font-size: 11px;
  letter-spacing: 2px;
}
</style>