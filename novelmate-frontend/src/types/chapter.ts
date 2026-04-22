// 章节相关类型

/** 章节状态 */
export enum ChapterStatus {
  DRAFT = 'DRAFT',
  IN_PROGRESS = 'IN_PROGRESS',
  COMPLETED = 'COMPLETED',
  PUBLISHED = 'PUBLISHED',
}

/** 章节响应 */
export interface ChapterResponse {
  id: number
  novelId: number
  volumeId: number | null  // 所属卷ID
  chapterNumber: number
  title: string
  content: string
  wordCount: number
  status: ChapterStatus
  createdAt: string
  updatedAt: string
}

/** 章节版本响应 */
export interface ChapterVersionResponse {
  id: number
  chapterId: number
  versionNumber: number
  content: string
  wordCount: number
  createdAt: string
  createdBy: string
}

/** 版本对比响应 */
export interface DiffResponse {
  chapterId: number
  version1Id: number
  version2Id: number
  diffs: TextDiff[]
}

export interface TextDiff {
  type: 'ADDED' | 'REMOVED' | 'UNCHANGED'
  text: string
  lineNumber?: number
}

/** 创建章节请求 */
export interface ChapterCreateRequest {
  title: string
  content?: string
  chapterNumber?: number
  volumeId?: number  // 所属卷ID
}

/** 更新章节请求 */
export interface ChapterUpdateRequest {
  title?: string
  content?: string
  status?: ChapterStatus
}

/** 自动保存状态 */
export interface AutoSaveStatus {
  hasPending: boolean
  contentLength: number | null
  timestamp: string | null
}