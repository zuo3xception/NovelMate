import { defineStore } from 'pinia'
import { authApi } from '@/api'

interface UserInfo {
  id: number
  username: string
  email?: string
  avatar?: string
  nickname?: string
  role?: string // 添加 role
}

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: null as UserInfo | null,
    loading: false,
  }),
  getters: {
    isLoggedIn: (state) => !!state.token,
    username: (state) => state.userInfo?.nickname || state.userInfo?.username || '用户',
    user: (state) => state.userInfo, // 添加 user getter
  },
  actions: {
    setToken(token: string) {
      this.token = token
      localStorage.setItem('token', token)
    },
    setUserInfo(info: UserInfo) {
      this.userInfo = info
    },
    async login(username: string, password: string) {
      this.loading = true
      try {
        const res = await authApi.login({ username, password })
        // 后端返回 { accessToken, refreshToken, tokenType }
        const token = res.accessToken
        if (token) {
          this.setToken(token)
          // 登录成功后获取用户信息
          await this.fetchUserInfo()
        }
        return { success: !!token, message: token ? '' : '登录失败：未获取到token' }
      } catch (error: any) {
        return { success: false, message: error.response?.data?.message || '登录失败' }
      } finally {
        this.loading = false
      }
    },
    async fetchUserInfo() {
      try {
        const res = await authApi.me()
        this.setUserInfo({
          id: res.id,
          username: res.username,
          email: res.email,
          avatar: res.avatar ?? undefined,
          nickname: res.nickname ?? undefined,
        })
      } catch (error) {
        console.error('获取用户信息失败', error)
      }
    },
    async register(username: string, email: string, password: string) {
      this.loading = true
      try {
        await authApi.register({ username, email, password })
        return { success: true, message: '注册成功' }
      } catch (error: any) {
        return { success: false, message: error.response?.data?.message || '注册失败' }
      } finally {
        this.loading = false
      }
    },
    async logout() {
      this.clearToken()
    },
    clearToken() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('token')
    },
    // 添加 updateProfile action
    async updateProfile(data: { nickname?: string; avatar?: string }) {
      try {
        const res = await authApi.updateProfile(data)
        this.setUserInfo({
          id: res.id,
          username: res.username,
          email: res.email,
          avatar: res.avatar ?? undefined,
          nickname: res.nickname ?? undefined,
        })
        return { success: true }
      } catch (error: any) {
        return { success: false, message: error.response?.data?.message || '更新失败' }
      }
    },
    // 初始化时尝试恢复用户信息
    async init() {
      if (this.token && !this.userInfo) {
        await this.fetchUserInfo()
      }
    },
  },
})