import request from '@/utils/request'
import type { VolumeResponse, VolumeCreateRequest, VolumeUpdateRequest } from '@/types'

// 卷 API
export const volumeApi = {
  /** 获取卷列表 */
  list: (novelId: number) =>
    request.get<any, VolumeResponse[]>(`/novels/${novelId}/volumes`),

  /** 创建卷 */
  create: (novelId: number, data: VolumeCreateRequest) =>
    request.post<any, VolumeResponse>(`/novels/${novelId}/volumes`, data),

  /** 获取卷详情 */
  get: (novelId: number, volumeId: number) =>
    request.get<any, VolumeResponse>(`/volumes/${volumeId}`, { params: { novelId } }),

  /** 更新卷 */
  update: (novelId: number, volumeId: number, data: VolumeUpdateRequest) =>
    request.put<any, VolumeResponse>(`/volumes/${volumeId}`, data, { params: { novelId } }),

  /** 删除卷 */
  delete: (novelId: number, volumeId: number) =>
    request.delete(`/volumes/${volumeId}`, { params: { novelId } }),

  /** 移动章节到卷 */
  moveChapter: (novelId: number, chapterId: number, volumeId: number | null) =>
    request.put(`/chapters/${chapterId}/volume`, null, {
      params: { novelId, volumeId }
    }),
}