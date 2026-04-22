import request from '@/utils/request'
import type { NovelResponse, NovelCreateRequest, NovelUpdateRequest, NovelStatsResponse, PageResponse } from '@/types'

// 小说 API
export const novelApi = {
  /** 获取小说列表 */
  list: (params?: { status?: string; search?: string; page?: number; size?: number }) =>
    request.get<any, NovelResponse[] | PageResponse<NovelResponse>>('/novels', { params }),

  /** 获取小说详情 */
  get: (id: number) =>
    request.get<any, NovelResponse>(`/novels/${id}`),

  /** 创建小说 */
  create: (data: NovelCreateRequest) =>
    request.post<any, NovelResponse>('/novels', data),

  /** 更新小说 */
  update: (id: number, data: NovelUpdateRequest) =>
    request.put<any, NovelResponse>(`/novels/${id}`, data),

  /** 删除小说 */
  delete: (id: number) =>
    request.delete(`/novels/${id}`),

  /** 获取小说统计 */
  stats: (id: number) =>
    request.get<any, NovelStatsResponse>(`/novels/${id}/stats`),

  /** 获取用户创作统计 */
  userStats: () =>
    request.get<any, { totalNovels: number; totalWords: number }>('/novels/user-stats'),
}