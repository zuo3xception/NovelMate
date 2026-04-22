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
  position: relative;
  overflow: hidden;
}

.email-verify-page::before {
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

.verify-card {
  width: 400px;
  background: linear-gradient(180deg, rgba(18, 30, 50, 0.98) 0%, rgba(12, 22, 40, 0.98) 100%);
  border: 1px solid rgba(100, 180, 255, 0.3);
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 0 50px rgba(100, 180, 255, 0.2);
  position: relative;
  z-index: 1;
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

.verify-card :deep(.el-button--primary) {
  background: rgba(100, 180, 255, 0.25);
  border-color: rgba(100, 180, 255, 0.6);
  color: #8fd0ff;
  margin-top: 16px;
}

.verify-card :deep(.el-button) {
  background: rgba(100, 180, 255, 0.1);
  border-color: rgba(100, 180, 255, 0.4);
  color: #8fd0ff;
  margin-top: 16px;
}

.verify-card :deep(.el-button:hover) {
  background: rgba(100, 180, 255, 0.2);
  border-color: rgba(100, 180, 255, 0.6);
}
</style>