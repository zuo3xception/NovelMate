import request from '@/utils/request'
import type {
  UserResponse,
  UserCreateRequest,
  UserLoginRequest,
  UserUpdateRequest,
  TokenResponse,
  RefreshTokenRequest,
  UserSettingResponse,
} from '@/types'

// 认证 API
export const authApi = {
  /** 用户注册 */
  register: (data: UserCreateRequest) =>
    request.post<any, UserResponse>('/auth/register', data),

  /** 用户登录 */
  login: (data: UserLoginRequest) =>
    request.post<any, TokenResponse>('/auth/login', data),

  /** 刷新令牌 */
  refreshToken: (data: RefreshTokenRequest) =>
    request.post<any, TokenResponse>('/auth/refresh', data),

  /** 获取当前用户信息 */
  me: () =>
    request.get<any, UserResponse>('/auth/me'),

  /** 更新用户信息 */
  updateMe: (data: UserUpdateRequest) =>
    request.put<any, UserResponse>('/auth/me', data),

  /** 更新用户资料 (别名) */
  updateProfile: (data: UserUpdateRequest) =>
    request.put<any, UserResponse>('/auth/me', data),

  /** 修改密码 */
  changePassword: (oldPassword: string, newPassword: string) =>
    request.post('/auth/change-password', null, {
      params: { oldPassword, newPassword },
    }),

  /** 获取用户设置 */
  getSettings: () =>
    request.get<any, UserSettingResponse>('/auth/settings'),

  /** 更新用户设置 */
  updateSettings: (params: {
    defaultLlmId?: number
    autoSaveInterval?: number
    theme?: string
    language?: string
  }) =>
    request.put<any, UserSettingResponse>('/auth/settings', null, { params }),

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
}