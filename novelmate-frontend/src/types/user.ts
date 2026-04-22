// 用户相关类型

/** 用户角色 */
export enum UserRole {
  USER = 'USER',
  ADMIN = 'ADMIN',
}

/** 用户响应 */
export interface UserResponse {
  id: number
  username: string
  email: string
  nickname: string | null
  avatar: string | null
  role: UserRole
  createdAt: string
}

/** 创建用户请求 */
export interface UserCreateRequest {
  username: string
  email: string
  password: string
}

/** 登录请求 */
export interface UserLoginRequest {
  username: string
  password: string
}

/** 更新用户请求 */
export interface UserUpdateRequest {
  nickname?: string
  avatar?: string
}

/** Token响应 */
export interface TokenResponse {
  accessToken: string
  refreshToken: string
  tokenType: string
  expiresIn: number
}

/** 刷新Token请求 */
export interface RefreshTokenRequest {
  refreshToken: string
}

/** 用户设置响应 */
export interface UserSettingResponse {
  userId: number
  defaultLlmId: number | null
  autoSaveInterval: number
  theme: string
  language: string
}

/** 写作目标响应 */
export interface WritingGoalResponse {
  id: number
  userId: number
  goalType: 'DAILY_WORDS' | 'WEEKLY_CHAPTERS' | 'MONTHLY_WORDS'
  targetValue: number
  currentValue: number
  startDate: string
  endDate: string | null
  isActive: boolean
}

/** 创建写作目标请求 */
export interface WritingGoalCreateRequest {
  goalType: string
  targetValue: number
  startDate?: string
  endDate?: string
}

/** LLM配置响应 */
export interface LLMConfigResponse {
  id: number
  userId: number
  provider: string
  modelName: string
  apiKey: string
  baseUrl: string | null
  temperature: number
  maxTokens: number
  isActive: boolean
}

/** 创建LLM配置请求 */
export interface LLMConfigCreateRequest {
  provider: string
  modelName: string
  apiKey: string
  baseUrl?: string
  temperature?: number
  maxTokens?: number
}

/** 用户统计响应 */
export interface UserStatsResponse {
  userId: number
  totalNovels: number
  totalWords: number
  totalChapters: number
  completedNovels: number
  ongoingNovels: number
  writingDays: number
  avgDailyWords: number
  monthlyWords: number
  streakDays: number
}

/** 用户备份响应 */
export interface UserBackupResponse {
  id: number
  userId: number
  filename: string
  fileSize: number
  novelCount: number
  chapterCount: number
  status: 'PENDING' | 'COMPLETED' | 'FAILED'
  createdAt: string
}

/** 用户个人资料 */
export interface UserProfile {
  id: number
  username: string
  email: string
  nickname: string | null
  avatar: string | null
  role: UserRole
  createdAt: string
  stats: UserStatsResponse
}