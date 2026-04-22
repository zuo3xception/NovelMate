// 灵感相关类型

/** 灵感类型 */
export enum InspirationType {
  IDEA = 'IDEA',
  QUOTE = 'QUOTE',
  SCENE = 'SCENE',
  CHARACTER = 'CHARACTER',
  DIALOGUE = 'DIALOGUE',
  PLOT_TWIST = 'PLOT_TWIST',
  WORLD_BUILDING = 'WORLD_BUILDING',
  OTHER = 'OTHER',
}

/** 灵感优先级 */
export enum InspirationPriority {
  LOW = 'LOW',
  MEDIUM = 'MEDIUM',
  HIGH = 'HIGH',
}

/** 灵感响应 */
export interface InspirationResponse {
  id: number
  novelId: number
  type: InspirationType
  title: string
  content: string
  source: string
  priority: InspirationPriority
  tags: string[]
  relatedCharacterIds: number[]
  relatedChapterId: number | null
  isUsed: boolean
  usedInChapter: number | null
  createdAt: string
  updatedAt: string
}

/** 创建灵感请求 */
export interface InspirationCreateRequest {
  type: InspirationType
  title: string
  content: string
  source?: string
  priority?: InspirationPriority
  tags?: string[]
  relatedCharacterIds?: number[]
  relatedChapterId?: number
}

/** 更新灵感请求 */
export interface InspirationUpdateRequest {
  type?: InspirationType
  title?: string
  content?: string
  source?: string
  priority?: InspirationPriority
  tags?: string[]
  relatedCharacterIds?: number[]
  relatedChapterId?: number
  isUsed?: boolean
  usedInChapter?: number
}