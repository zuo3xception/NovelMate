import request from '@/utils/request'
import type {
  CharacterResponse,
  CharacterCreateRequest,
  CharacterUpdateRequest,
  CharacterRelationshipResponse,
  CharacterRelationshipRequest,
} from '@/types'

// 角色 API
export const characterApi = {
  /** 获取角色列表 */
  list: (novelId: number) =>
    request.get<any, CharacterResponse[]>(`/novels/${novelId}/characters`),

  /** 获取角色详情 */
  get: (novelId: number, characterId: number) =>
    request.get<any, CharacterResponse>(`/novels/${novelId}/characters/${characterId}`),

  /** 创建角色 */
  create: (novelId: number, data: CharacterCreateRequest) =>
    request.post<any, CharacterResponse>(`/novels/${novelId}/characters`, data),

  /** 更新角色 */
  update: (novelId: number, characterId: number, data: CharacterUpdateRequest) =>
    request.put<any, CharacterResponse>(`/novels/${novelId}/characters/${characterId}`, data),

  /** 删除角色 */
  delete: (novelId: number, characterId: number) =>
    request.delete(`/novels/${novelId}/characters/${characterId}`),

  /** 获取角色关系 */
  getRelationships: (novelId: number, characterId: number) =>
    request.get<any, CharacterRelationshipResponse[]>(
      `/novels/${novelId}/characters/${characterId}/relationships`
    ),

  /** 创建角色关系 */
  createRelationship: (novelId: number, characterId: number, data: CharacterRelationshipRequest) =>
    request.post<any, CharacterRelationshipResponse>(
      `/novels/${novelId}/characters/${characterId}/relationships`,
      data
    ),

  /** 删除角色关系 */
  deleteRelationship: (novelId: number, characterId: number, relationshipId: number) =>
    request.delete(`/novels/${novelId}/characters/${characterId}/relationships/${relationshipId}`),
}