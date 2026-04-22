// 情节工具相关类型

/** 冲突类型 */
export enum ConflictType {
  INTERNAL = 'INTERNAL',
  INTERPERSONAL = 'INTERPERSONAL',
  SOCIETAL = 'SOCIETAL',
  NATURE = 'NATURE',
  SUPERNATURAL = 'SUPERNATURAL',
}

/** 冲突状态 */
export enum ConflictStatus {
  POTENTIAL = 'POTENTIAL',
  ACTIVE = 'ACTIVE',
  RESOLVED = 'RESOLVED',
  ABANDONED = 'ABANDONED',
}

/** 情节冲突响应 */
export interface PlotConflictResponse {
  id: number
  novelId: number
  title: string
  type: ConflictType
  status: ConflictStatus
  description: string
  resolution: string | null
  intensity: number
  participants: ConflictParticipantResponse[]
  relatedChapters: ConflictChapterResponse[]
  createdAt: string
  updatedAt: string
}

/** 冲突参与者 */
export interface ConflictParticipantResponse {
  characterId: number
  characterName: string
  role: string
  motivation: string
}

/** 冲突相关章节 */
export interface ConflictChapterResponse {
  chapterId: number
  chapterTitle: string
  involvement: string
}

/** 创建冲突请求 */
export interface PlotConflictCreateRequest {
  title: string
  type: ConflictType
  description?: string
  intensity?: number
}

/** 伏笔状态 */
export enum ForeshadowingStatus {
  PLANTED = 'PLANTED',
  HINTED = 'HINTED',
  REVEALED = 'REVEALED',
  ABANDONED = 'ABANDONED',
}

/** 伏笔响应 */
export interface ForeshadowingResponse {
  id: number
  novelId: number
  title: string
  description: string
  plantChapterId: number | null
  plantContent: string
  revealChapterId: number | null
  revealContent: string | null
  status: ForeshadowingStatus
  importance: number
  createdAt: string
  updatedAt: string
}

/** 伏笔矩阵响应 */
export interface ForeshadowingMatrixResponse {
  foreshadowings: ForeshadowingResponse[]
  chapters: { id: number; title: string; number: number }[]
  matrix: Record<string, string>[] // foreshadowingId -> chapterId -> status
}

/** 创建伏笔请求 */
export interface ForeshadowingCreateRequest {
  title: string
  description?: string
  plantChapterId?: number
  plantContent?: string
  importance?: number
}

/** 时间线响应 */
export interface TimelineResponse {
  id: number
  novelId: number
  name: string
  description: string
  events: TimelineEventResponse[]
}

/** 时间线事件响应 */
export interface TimelineEventResponse {
  id: number
  timelineId: number
  title: string
  description: string
  eventDate: string
  displayOrder: number
  chapterId: number | null
  chapterTitle: string | null
  participants: string[]
}

/** 创建时间线请求 */
export interface TimelineCreateRequest {
  name: string
  description?: string
}

/** 创建时间线事件请求 */
export interface TimelineEventCreateRequest {
  title: string
  description?: string
  eventDate: string
  chapterId?: number
  participants?: string[]
}

/** 信息边界响应 */
export interface InfoBoundaryResponse {
  id: number
  novelId: number
  name: string
  description: string
  infoType: string
  knownTo: number[] // character IDs
  restrictions: string
  shares: InfoSharingResponse[]
}

/** 信息分享响应 */
export interface InfoSharingResponse {
  id: number
  boundaryId: number
  fromCharacterId: number
  toCharacterId: number
  chapterId: number | null
  method: string
  consequence: string
}

/** 利益链响应 */
export interface InterestResponse {
  id: number
  novelId: number
  name: string
  description: string
  resource: string
  relations: InterestRelationResponse[]
}

/** 利益关系响应 */
export interface InterestRelationResponse {
  id: number
  interestId: number
  characterId: number
  characterName: string
  stance: string
  action: string
  expectedGain: string
  actualGain: string | null
}

/** 创建信息边界请求 */
export interface InfoBoundaryCreateRequest {
  name: string
  description?: string
  infoType: string
  knownTo?: number[]
  restrictions?: string
}

/** 创建利益链请求 */
export interface InterestCreateRequest {
  name: string
  description?: string
  resource: string
}