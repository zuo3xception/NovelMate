import request from '@/utils/request'
import type {
  OutlineResponse,
  OutlineCreateRequest,
  OutlineUpdateRequest,
} from '@/types'

// 大纲 API
export const outlineApi = {
  /** 获取大纲树 */
  getTree: (novelId: number) =>
    request.get<any, OutlineResponse[]>(`/novels/${novelId}/outlines`),

  /** 获取大纲节点详情 */
  get: (novelId: number, outlineId: number) =>
    request.get<any, OutlineResponse>(`/novels/${novelId}/outlines/${outlineId}`),

  /** 获取子大纲节点 */
  getChildren: (novelId: number, outlineId: number) =>
    request.get<any, OutlineResponse[]>(`/novels/${novelId}/outlines/${outlineId}/children`),

  /** 创建大纲节点 */
  create: (novelId: number, data: OutlineCreateRequest) =>
    request.post<any, OutlineResponse>(`/novels/${novelId}/outlines`, data),

  /** 更新大纲节点 */
  update: (novelId: number, outlineId: number, data: OutlineUpdateRequest) =>
    request.put<any, OutlineResponse>(`/novels/${novelId}/outlines/${outlineId}`, data),

  /** 删除大纲节点 */
  delete: (novelId: number, outlineId: number) =>
    request.delete(`/novels/${novelId}/outlines/${outlineId}`),
}