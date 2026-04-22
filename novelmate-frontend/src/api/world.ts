import request from '@/utils/request'
import type {
  WorldElementResponse,
  WorldElementCreateRequest,
  WorldElementUpdateRequest,
} from '@/types'

// 世界观 API
export const worldApi = {
  /** 获取世界元素列表 */
  list: (novelId: number, type?: string) =>
    request.get<any, WorldElementResponse[]>(`/novels/${novelId}/world-elements`, {
      params: { type },
    }),

  /** 获取世界元素详情 */
  get: (novelId: number, elementId: number) =>
    request.get<any, WorldElementResponse>(`/novels/${novelId}/world-elements/${elementId}`),

  /** 创建世界元素 */
  create: (novelId: number, data: WorldElementCreateRequest) =>
    request.post<any, WorldElementResponse>(`/novels/${novelId}/world-elements`, data),

  /** 更新世界元素 */
  update: (novelId: number, elementId: number, data: WorldElementUpdateRequest) =>
    request.put<any, WorldElementResponse>(`/novels/${novelId}/world-elements/${elementId}`, data),

  /** 删除世界元素 */
  delete: (novelId: number, elementId: number) =>
    request.delete(`/novels/${novelId}/world-elements/${elementId}`),
}