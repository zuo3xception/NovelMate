import request from '@/utils/request'
import type {
  InspirationResponse,
  InspirationCreateRequest,
  InspirationUpdateRequest,
} from '@/types'

// 灵感 API
export const inspirationApi = {
  /** 获取灵感列表 */
  list: (novelId: number, type?: string, isUsed?: boolean) =>
    request.get<any, InspirationResponse[]>(`/novels/${novelId}/inspirations`, {
      params: { type, isUsed },
    }),

  /** 获取灵感详情 */
  get: (novelId: number, inspirationId: number) =>
    request.get<any, InspirationResponse>(`/novels/${novelId}/inspirations/${inspirationId}`),

  /** 创建灵感 */
  create: (novelId: number, data: InspirationCreateRequest) =>
    request.post<any, InspirationResponse>(`/novels/${novelId}/inspirations`, data),

  /** 更新灵感 */
  update: (novelId: number, inspirationId: number, data: InspirationUpdateRequest) =>
    request.put<any, InspirationResponse>(`/novels/${novelId}/inspirations/${inspirationId}`, data),

  /** 删除灵感 */
  delete: (novelId: number, inspirationId: number) =>
    request.delete(`/novels/${novelId}/inspirations/${inspirationId}`),

  /** 标记为已使用 */
  markUsed: (novelId: number, inspirationId: number, chapterId: number) =>
    request.put<any, InspirationResponse>(`/novels/${novelId}/inspirations/${inspirationId}/used`, null, {
      params: { chapterId },
    }),

  /** 批量导入 */
  batchImport: (novelId: number, inspirations: InspirationCreateRequest[]) =>
    request.post<any, InspirationResponse[]>(`/novels/${novelId}/inspirations/batch`, inspirations),
}