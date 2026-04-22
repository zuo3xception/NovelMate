// 小说相关类型

/** 小说状态 */
export enum NovelStatus {
  DRAFT = 'draft',
  ONGOING = 'ongoing',
  COMPLETED = 'completed',
  PAUSED = 'paused',
}

/** 小说响应 */
export interface NovelResponse {
  id: number
  userId: number
  title: string
  genre: string
  synopsis: string
  targetWordCount: number
  currentWordCount: number
  status: NovelStatus
  coverImage: string | null
  createdAt: string
  updatedAt: string
}

/** 小说统计 */
export interface NovelStatsResponse {
  totalChapters: number
  totalWords: number
  completedChapters: number
  averageChapterLength: number
  lastActivityAt: string | null
}

/** 创建小说请求 */
export interface NovelCreateRequest {
  title: string
  genre: string
  synopsis?: string
  targetWordCount?: number
}

/** 更新小说请求 */
export interface NovelUpdateRequest {
  title?: string
  genre?: string
  synopsis?: string
  targetWordCount?: number
  status?: NovelStatus
  coverImage?: string
}

/** 分页响应 */
export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
  first: boolean
  last: boolean
}