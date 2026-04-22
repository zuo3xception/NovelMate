import request from '@/utils/request'
import type {
  WritingGoalResponse,
  WritingGoalCreateRequest,
  LLMConfigResponse,
  LLMConfigCreateRequest,
  UserStatsResponse,
  UserBackupResponse,
} from '@/types'

// 用户相关 API
export const userApi = {
  // ==================== 写作目标 ====================

  /** 获取写作目标列表 */
  getWritingGoals: () =>
    request.get<any, WritingGoalResponse[]>('/user/goals'),

  /** 创建写作目标 */
  createWritingGoal: (data: WritingGoalCreateRequest) =>
    request.post<any, WritingGoalResponse>('/user/goals', data),

  /** 删除写作目标 */
  deleteWritingGoal: (goalId: number) =>
    request.delete(`/user/goals/${goalId}`),

  // ==================== LLM 配置 ====================

  /** 获取 LLM 配置列表 */
  getLLMConfigs: () =>
    request.get<any, LLMConfigResponse[]>('/user/llm-configs'),

  /** 创建 LLM 配置 */
  createLLMConfig: (data: LLMConfigCreateRequest) =>
    request.post<any, LLMConfigResponse>('/user/llm-configs', data),

  /** 删除 LLM 配置 */
  deleteLLMConfig: (configId: number) =>
    request.delete(`/user/llm-configs/${configId}`),

  /** 设置默认 LLM 配置 */
  setDefaultLLMConfig: (configId: number) =>
    request.put<any, LLMConfigResponse>(`/user/llm-configs/${configId}/default`),

  // ==================== 用户统计 ====================

  /** 获取用户统计数据 */
  getUserStats: () =>
    request.get<any, UserStatsResponse>('/user/stats'),

  // ==================== 数据备份 ====================

  /** 获取备份列表 */
  getBackups: () =>
    request.get<any, UserBackupResponse[]>('/user/backups'),

  /** 创建备份 */
  createBackup: () =>
    request.post<any, UserBackupResponse>('/user/backups'),

  /** 下载备份 */
  downloadBackup: (backupId: number) =>
    request.get<any, Blob>(`/user/backups/${backupId}/download`, { responseType: 'blob' }),

  /** 删除备份 */
  deleteBackup: (backupId: number) =>
    request.delete(`/user/backups/${backupId}`),

  // ==================== 数据导出 ====================

  /** 导出所有小说 */
  exportAllNovels: () =>
    request.get<any, Blob>('/user/export/novels', { responseType: 'blob' }),

  /** 导出指定小说 */
  exportNovel: (novelId: number) =>
    request.get<any, Blob>(`/user/export/novels/${novelId}`, { responseType: 'blob' }),
}