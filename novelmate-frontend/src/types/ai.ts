// AI 生成相关类型

/** AI 生成类型 */
export enum AiGenerationType {
  CONTINUATION = 'CONTINUATION',
  EXPANSION = 'EXPANSION',
  ENHANCEMENT = 'ENHANCEMENT',
  IMITATION = 'IMITATION',
  VARIATION = 'VARIATION',
  CHAT = 'CHAT',
}

/** 生成响应 */
export interface GenerationResponse {
  id: number
  chapterId: number
  generatedContent: string
  generationType: AiGenerationType
  modelName: string
  tokensUsed: number
  qualityScore: number | null
  isAccepted: boolean | null
  enhancementSources: string[]
  referenceWorkTitle: string | null
  createdAt: string
}

/** 续写请求 */
export interface ContinueWritingRequest {
  contextParagraphs?: number
  maxLength?: number
  targetWordCount?: number
  temperature?: number
  stylePreference?: string
  enableKnowledgeEnhance?: boolean
  enableMarketEnhance?: boolean
  /** 参与续写的角色ID列表 */
  participatingCharacterIds?: number[]
  /** 续写剧情梗概/方向提示 */
  plotSummary?: string
}

/** 扩写请求 */
export interface ExpandRequest {
  selectedText: string
  direction?: string
  targetLength?: number
  focusPoints?: string[]
}

/** 增强请求 */
export interface EnhancementRequest {
  selectedText: string
  enhancementType: string
  knowledgeBaseIds?: number[]
  marketDataEnabled?: boolean
}

/** 仿写请求 */
export interface ImitateRequest {
  selectedText: string
  referenceWorkId: number
  styleAspects?: string[]
}

/** 多版本生成请求 */
export interface VariationsRequest {
  context: string
  count?: number
  variationType?: string
  constraints?: string[]
}

/** 角色对话请求 */
export interface ChatRequest {
  novelId: number
  characterId: number
  message: string
  context?: string
}

/** 角色对话响应 */
export interface ChatResponse {
  characterId: number
  characterName: string
  response: string
  emotion?: string
  action?: string
}

/** 质量评估响应 */
export interface QualityEvaluationResponse {
  chapterId: number
  overallScore: number
  dimensions: QualityDimension[]
  suggestions: string[]
  analyzedAt: string
}

/** 质量评估维度 */
export interface QualityDimension {
  name: string
  score: number
  comment: string
}

/** 参考作品响应 */
export interface ReferenceWorkResponse {
  id: number
  title: string
  author: string
  genre: string
  styleFeatures: string[]
  sampleText: string
}

/** 创建参考作品请求 */
export interface ReferenceWorkCreateRequest {
  title: string
  author: string
  genre?: string
  styleFeatures?: string[]
  sampleText: string
}