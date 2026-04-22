# 用户认证扩展计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task.

**Goal:** 补充用户认证相关功能，包括第三方登录、密码找回、邮箱验证等

**Architecture:** 前端扩展登录注册页面，添加新功能入口；后端补充相应API

**Tech Stack:** Vue 3, TypeScript, Element Plus, Spring Boot 3.2

---

## 文件结构

```
novelmate-frontend/src/
├── views/Login.vue          # 修改：扩展登录页面
├── views/User/
│   ├── ForgotPassword.vue   # 新增：密码找回
│   └── EmailVerify.vue      # 新增：邮箱验证
├── api/auth.ts              # 修改：扩展API

novelmate-backend/
└── novelmate-interfaces/src/main/java/.../controller/
    └── AuthController.java  # 修改：扩展认证API
```

---

## Task 1: 扩展登录页面

**Files:**
- Modify: `novelmate-frontend/src/views/Login.vue`

- [ ] **Step 1: 读取现有登录页面**

读取 `views/Login.vue` 内容，了解当前结构

- [ ] **Step 2: 添加第三方登录和密码找回入口**

在登录表单下方添加:
```vue
<!-- 在登录按钮后添加 -->
<div class="extra-actions">
  <el-button type="text" @click="showForgotPassword = true">忘记密码？</el-button>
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
```

添加状态和方法:
```typescript
const showForgotPassword = ref(false)

const thirdPartyLogin = (provider: 'wechat' | 'qq') => {
  // 跳转到OAuth授权页面
  window.location.href = `/api/auth/oauth/${provider}`
}
```

添加样式:
```css
.extra-actions {
  text-align: right;
  margin-bottom: 16px;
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
}

.third-party-btn .icon {
  font-weight: bold;
}

.third-party-btn.wechat {
  background: rgba(7, 193, 96, 0.2);
  border-color: rgba(7, 193, 96, 0.5);
  color: #07c160;
}

.third-party-btn.qq {
  background: rgba(18, 183, 245, 0.2);
  border-color: rgba(18, 183, 245, 0.5);
  color: #12b7f5;
}
```

- [ ] **Step 3: 提交登录页面扩展**

```bash
git add novelmate-frontend/src/views/Login.vue
git commit -m "feat(frontend): add third-party login and forgot password entry to login page"
```

---

## Task 2: 密码找回页面

**Files:**
- Create: `novelmate-frontend/src/views/User/ForgotPassword.vue`
- Modify: `novelmate-frontend/src/router/index.ts`

- [ ] **Step 1: 创建密码找回页面**

Create `views/User/ForgotPassword.vue`:
```vue
<template>
  <div class="forgot-password-page">
    <div class="forgot-card">
      <h2>找回密码</h2>
      <p class="desc">输入您的邮箱，我们将发送验证链接</p>

      <el-steps :active="step" simple style="margin-bottom: 30px">
        <el-step title="输入邮箱" />
        <el-step title="验证身份" />
        <el-step title="重置密码" />
      </el-steps>

      <!-- Step 1: 输入邮箱 -->
      <div v-if="step === 0" class="step-content">
        <el-form :model="form" :rules="emailRules" ref="formRef">
          <el-form-item prop="email">
            <el-input v-model="form.email" placeholder="注册邮箱" prefix-icon="Message" size="large" />
          </el-form-item>
          <el-button type="primary" size="large" :loading="sending" @click="sendResetEmail" style="width: 100%">
            发送验证邮件
          </el-button>
        </el-form>
      </div>

      <!-- Step 2: 验证身份 -->
      <div v-if="step === 1" class="step-content">
        <div class="verify-hint">
          <el-icon size="48" color="#67c23a"><CircleCheckFilled /></el-icon>
          <p>验证邮件已发送至 {{ form.email }}</p>
          <p class="sub">请查收邮件并点击验证链接</p>
        </div>
        <el-button size="large" @click="step = 0" style="width: 100%">重新发送</el-button>
      </div>

      <!-- Step 3: 重置密码 -->
      <div v-if="step === 2" class="step-content">
        <el-form :model="resetForm" :rules="resetRules" ref="resetFormRef">
          <el-form-item prop="newPassword">
            <el-input v-model="resetForm.newPassword" type="password" placeholder="新密码" prefix-icon="Lock" size="large" show-password />
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input v-model="resetForm.confirmPassword" type="password" placeholder="确认新密码" prefix-icon="Lock" size="large" show-password />
          </el-form-item>
          <el-button type="primary" size="large" :loading="resetting" @click="resetPassword" style="width: 100%">
            重置密码
          </el-button>
        </el-form>
      </div>

      <div class="back-link">
        <router-link to="/login">返回登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { CircleCheckFilled } from '@element-plus/icons-vue'
import { authApi } from '@/api/auth'

const route = useRoute()
const router = useRouter()

const step = ref(0)
const sending = ref(false)
const resetting = ref(false)
const formRef = ref()
const resetFormRef = ref()

const form = reactive({ email: '' })
const resetForm = reactive({ newPassword: '', confirmPassword: '' })

const emailRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入有效邮箱', trigger: 'blur' }
  ]
}

const resetRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (_rule: any, value: string, callback: any) => {
        if (value !== resetForm.newPassword) callback(new Error('两次密码不一致'))
        else callback()
      },
      trigger: 'blur'
    }
  ]
}

onMounted(() => {
  // 从URL参数获取验证token
  const token = route.query.token as string
  if (token) {
    step.value = 2
  }
})

const sendResetEmail = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  sending.value = true
  try {
    await authApi.sendResetEmail(form.email)
    step.value = 1
    ElMessage.success('验证邮件已发送')
  } catch (error) {
    ElMessage.error('发送失败，请检查邮箱是否正确')
  } finally {
    sending.value = false
  }
}

const resetPassword = async () => {
  const valid = await resetFormRef.value?.validate().catch(() => false)
  if (!valid) return

  const token = route.query.token as string
  resetting.value = true
  try {
    await authApi.resetPassword(token, resetForm.newPassword)
    ElMessage.success('密码重置成功')
    router.push('/login')
  } catch (error) {
    ElMessage.error('重置失败，链接可能已过期')
  } finally {
    resetting.value = false
  }
}
</script>

<style scoped>
.forgot-password-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0c1424 0%, #122238 50%, #0a1830 100%);
}

.forgot-card {
  width: 420px;
  background: rgba(18, 30, 50, 0.95);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 12px;
  padding: 40px;
}

.forgot-card h2 {
  color: #8fd0ff;
  text-align: center;
  margin: 0 0 8px 0;
}

.desc {
  text-align: center;
  color: rgba(100, 180, 255, 0.6);
  margin: 0 0 30px 0;
}

.step-content {
  margin-top: 20px;
}

.verify-hint {
  text-align: center;
  padding: 20px 0;
}

.verify-hint p {
  color: rgba(100, 180, 255, 0.8);
  margin: 16px 0 4px 0;
}

.verify-hint .sub {
  color: rgba(100, 180, 255, 0.5);
  font-size: 13px;
}

.back-link {
  text-align: center;
  margin-top: 20px;
}

.back-link a {
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
}
</style>
```

- [ ] **Step 2: 添加路由**

在 `router/index.ts` 添加路由:
```typescript
{
  path: '/forgot-password',
  name: 'ForgotPassword',
  component: () => import('@/views/User/ForgotPassword.vue'),
  meta: { guest: true },
},
```

- [ ] **Step 3: 扩展认证API**

在 `api/auth.ts` 添加:
```typescript
/** 发送密码重置邮件 */
sendResetEmail: (email: string) =>
  request.post('/auth/forgot-password', null, { params: { email } }),

/** 重置密码 */
resetPassword: (token: string, newPassword: string) =>
  request.post('/auth/reset-password', null, { params: { token, newPassword } }),

/** 发送邮箱验证 */
sendVerificationEmail: () =>
  request.post('/auth/send-verification'),

/** 验证邮箱 */
verifyEmail: (token: string) =>
  request.post('/auth/verify-email', null, { params: { token } }),

/** 第三方登录回调 */
oauthCallback: (provider: string, code: string) =>
  request.get<any, TokenResponse>(`/auth/oauth/${provider}/callback`, { params: { code } }),
```

- [ ] **Step 4: 提交密码找回功能**

```bash
git add novelmate-frontend/src/views/User/ForgotPassword.vue novelmate-frontend/src/router/index.ts novelmate-frontend/src/api/auth.ts
git commit -m "feat(frontend): add forgot password page with email verification flow"
```

---

## Task 3: 邮箱验证页面

**Files:**
- Create: `novelmate-frontend/src/views/User/EmailVerify.vue`

- [ ] **Step 1: 创建邮箱验证页面**

Create `views/User/EmailVerify.vue`:
```vue
<template>
  <div class="email-verify-page">
    <div class="verify-card">
      <div v-if="verifying" class="verify-status">
        <el-icon class="is-loading" size="48"><Loading /></el-icon>
        <p>正在验证邮箱...</p>
      </div>

      <div v-else-if="success" class="verify-status success">
        <el-icon size="48" color="#67c23a"><CircleCheckFilled /></el-icon>
        <h3>邮箱验证成功</h3>
        <p>您的邮箱已成功验证</p>
        <el-button type="primary" @click="goToHome">进入工作台</el-button>
      </div>

      <div v-else class="verify-status failed">
        <el-icon size="48" color="#f56c6c"><CircleCloseFilled /></el-icon>
        <h3>验证失败</h3>
        <p>{{ errorMessage }}</p>
        <el-button @click="resendVerification">重新发送验证邮件</el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Loading, CircleCheckFilled, CircleCloseFilled } from '@element-plus/icons-vue'
import { authApi } from '@/api/auth'

const route = useRoute()
const router = useRouter()

const verifying = ref(true)
const success = ref(false)
const errorMessage = ref('')

onMounted(async () => {
  const token = route.query.token as string
  if (!token) {
    verifying.value = false
    errorMessage.value = '无效的验证链接'
    return
  }

  try {
    await authApi.verifyEmail(token)
    success.value = true
  } catch (error: any) {
    errorMessage.value = error.response?.data?.message || '验证链接已过期或无效'
  } finally {
    verifying.value = false
  }
})

const goToHome = () => {
  router.push('/creation/novels')
}

const resendVerification = async () => {
  try {
    await authApi.sendVerificationEmail()
    ElMessage.success('验证邮件已发送')
  } catch (error) {
    ElMessage.error('发送失败')
  }
}
</script>

<style scoped>
.email-verify-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0c1424 0%, #122238 50%, #0a1830 100%);
}

.verify-card {
  width: 400px;
  background: rgba(18, 30, 50, 0.95);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 12px;
  padding: 40px;
}

.verify-status {
  text-align: center;
}

.verify-status p {
  color: rgba(100, 180, 255, 0.7);
  margin-top: 16px;
}

.verify-status h3 {
  color: #8fd0ff;
  margin: 16px 0 8px 0;
}

.verify-status.success p {
  color: rgba(100, 180, 255, 0.6);
}

.verify-status.failed p {
  color: rgba(245, 108, 108, 0.8);
}
</style>
```

- [ ] **Step 2: 添加路由**

```typescript
{
  path: '/verify-email',
  name: 'EmailVerify',
  component: () => import('@/views/User/EmailVerify.vue'),
  meta: { guest: true },
},
```

- [ ] **Step 3: 提交邮箱验证功能**

```bash
git add novelmate-frontend/src/views/User/EmailVerify.vue novelmate-frontend/src/router/index.ts
git commit -m "feat(frontend): add email verification page"
```

---

## Task 4: 后端API扩展 (如需)

**Files:**
- Check: `novelmate-backend/.../controller/AuthController.java`

- [ ] **Step 1: 检查后端API完整性**

确认后端有以下API:
- POST /api/auth/forgot-password - 发送重置邮件
- POST /api/auth/reset-password - 重置密码
- POST /api/auth/send-verification - 发送验证邮件
- POST /api/auth/verify-email - 验证邮箱
- GET /api/auth/oauth/{provider} - 第三方登录
- GET /api/auth/oauth/{provider}/callback - 第三方登录回调

如缺少，需在后端补充相应Controller方法和Service

---

## Self-Review Checklist

**1. Spec Coverage:**
- [x] FR-003 验证通知 - Task 3
- [x] FR-005 第三方登录 - Task 1
- [x] FR-007~008 密码找回 - Task 2
- [x] FR-009~011 邮箱验证 - Task 3

**2. Placeholder Scan:**
- [x] 无TBD/TODO
- [x] 所有代码完整

**3. Type Consistency:**
- [x] API方法签名正确
- [x] 路由配置正确

---

*Plan Version: 1.0*
*Created: 2026-04-07*