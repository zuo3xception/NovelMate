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
            <el-input v-model="form.email" placeholder="注册邮箱" size="large" />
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
            <el-input v-model="resetForm.newPassword" type="password" placeholder="新密码" size="large" show-password />
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input v-model="resetForm.confirmPassword" type="password" placeholder="确认新密码" size="large" show-password />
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
  position: relative;
  overflow: hidden;
}

.forgot-password-page::before {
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

.forgot-card {
  width: 420px;
  background: linear-gradient(180deg, rgba(18, 30, 50, 0.98) 0%, rgba(12, 22, 40, 0.98) 100%);
  border: 1px solid rgba(100, 180, 255, 0.3);
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 0 50px rgba(100, 180, 255, 0.2);
  position: relative;
  z-index: 1;
}

.forgot-card h2 {
  color: #8fd0ff;
  text-align: center;
  margin: 0 0 8px 0;
  font-size: 24px;
}

.desc {
  text-align: center;
  color: rgba(100, 180, 255, 0.6);
  margin: 0 0 30px 0;
  font-size: 14px;
}

.step-content {
  margin-top: 20px;
}

.forgot-card :deep(.el-form-item) {
  margin-bottom: 20px;
}

.forgot-card :deep(.el-step__title) {
  color: rgba(100, 180, 255, 0.7);
}

.forgot-card :deep(.el-step__icon) {
  background: rgba(100, 180, 255, 0.2);
  border-color: rgba(100, 180, 255, 0.5);
}

.forgot-card :deep(.el-step.is-process .el-step__icon) {
  background: rgba(100, 180, 255, 0.4);
  border-color: #8fd0ff;
}

.forgot-card :deep(.el-step.is-finish .el-step__icon) {
  background: rgba(103, 194, 58, 0.3);
  border-color: #67c23a;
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
  text-decoration: none;
}

.back-link a:hover {
  color: #8fd0ff;
}

.forgot-card :deep(.el-button--primary) {
  background: rgba(100, 180, 255, 0.25);
  border-color: rgba(100, 180, 255, 0.6);
  color: #8fd0ff;
}

.forgot-card :deep(.el-button--primary:hover) {
  background: rgba(100, 180, 255, 0.35);
  border-color: rgba(100, 180, 255, 0.8);
}

.forgot-card :deep(.el-input__wrapper) {
  background: rgba(100, 180, 255, 0.08);
  border-color: rgba(100, 180, 255, 0.3);
}
</style>