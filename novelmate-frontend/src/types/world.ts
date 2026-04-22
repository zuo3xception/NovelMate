// 世界观相关类型

/** 世界元素类型 */
export enum WorldElementType {
  LOCATION = 'LOCATION',
  ORGANIZATION = 'ORGANIZATION',
  ITEM = 'ITEM',
  CONCEPT = 'CONCEPT',
  CUSTOM = 'CUSTOM',
}

/** 世界元素响应 */
export interface WorldElementResponse {
  id: number
  novelId: number
  type: WorldElementType
  name: string
  description: string
  attributes: Record<string, any>
  parent: WorldElementResponse | null
  createdAt: string
  updatedAt: string
}

/** 创建世界元素请求 */
export interface WorldElementCreateRequest {
  type: WorldElementType
  name: string
  description?: string
  attributes?: Record<string, any>
  parentId?: number
}

/** 更新世界元素请求 */
export interface WorldElementUpdateRequest {
  type?: WorldElementType
  name?: string
  description?: string
  attributes?: Record<string, any>
  parentId?: number
}