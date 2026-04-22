import axios from 'axios'
import type { AxiosInstance, AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'

const request: AxiosInstance = axios.create({
  baseURL: '/api/v1',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
})

// Request interceptor
request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// Response interceptor
request.interceptors.response.use(
  (response: AxiosResponse) => {
    return response.data
  },
  (error) => {
    if (error.response) {
      const { status, data } = error.response
      // 判断是否是登录/注册等认证请求
      const isAuthRequest = error.config.url?.includes('/auth/login') ||
                           error.config.url?.includes('/auth/register') ||
                           error.config.url?.includes('/auth/forgot-password') ||
                           error.config.url?.includes('/auth/reset-password')

      if (status === 401) {
        if (isAuthRequest) {
          // 认证请求的401错误，不显示弹窗，让调用方处理
          // 直接抛出错误，带有错误信息
        } else {
          // Token过期的401错误，清除token并重定向
          localStorage.removeItem('token')
          ElMessage.error('登录已过期，请重新登录')
          window.location.href = '/login'
        }
      } else if (status === 403) {
        ElMessage.error(data.message || '没有权限访问')
      } else if (status === 404) {
        // 404错误不显示弹窗，让调用方处理
      } else if (status === 500) {
        ElMessage.error(data.message || '服务器内部错误')
      }
      // 其他错误（400等）不显示弹窗，让调用方处理
    } else {
      // 网络错误才在拦截器显示
      ElMessage.error('网络错误，请检查网络连接')
    }
    return Promise.reject(error)
  }
)

export default request