// 大纲相关类型

/** 大纲类型 - 简化为两种 */
export enum OutlineType {
  VOLUME = 'VOLUME',
  CHAPTER_GROUP = 'CHAPTER_GROUP',
}

/** 大纲响应 */
export interface OutlineResponse {
  id: number
  novelId: number
  parentId: number | null
  type: OutlineType
  title: string
  content: string
  sortOrder: number
  startChapterNumber: number | null
  endChapterNumber: number | null
  volumeId: number | null
  characterIds: number[]
  createdAt: string
  updatedAt: string
  children: OutlineResponse[]
}

/** 创建大纲请求 */
export interface OutlineCreateRequest {
  parentId?: number
  title: string
  content?: string
  sortOrder?: number
  startChapterNumber?: number
  endChapterNumber?: number
  volumeId?: number
  characterIds?: number[]
}

/** 更新大纲请求 */
export interface OutlineUpdateRequest {
  title?: string
  content?: string
  sortOrder?: number
  startChapterNumber?: number
  endChapterNumber?: number
  volumeId?: number
  characterIds?: number[]
}

/** 同卷其他大纲节点 */
export interface SiblingOutline {
  id: number
  title: string
  startChapter: number | null
  endChapter: number | null
  content: string
}

/** 大纲节点AI建议请求 */
export interface OutlineNodeSuggestionRequest {
  outlineId?: number
  volumeId?: number
  currentTitle?: string
  currentContent?: string
  startChapter?: number
  endChapter?: number
  characterIds?: number[]
  siblingOutlines?: SiblingOutline[]
}

/** AI建议项 */
export interface OutlineSuggestionItem {
  type: string
  title: string
  description: string
  reason: string
}

/** 大纲节点AI建议响应 */
export interface OutlineNodeSuggestionResponse {
  suggestions: OutlineSuggestionItem[]
}