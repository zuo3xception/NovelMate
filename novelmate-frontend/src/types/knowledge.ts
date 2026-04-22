// 知识中心相关类型

/** 知识类型 */
export enum KnowledgeType {
  TECHNIQUE = 'TECHNIQUE',
  THEORY = 'THEORY',
  EXAMPLE = 'EXAMPLE',
  TEMPLATE = 'TEMPLATE',
}

/** 知识级别 */
export enum KnowledgeLevel {
  BEGINNER = 'BEGINNER',
  INTERMEDIATE = 'INTERMEDIATE',
  ADVANCED = 'ADVANCED',
  EXPERT = 'EXPERT',
}

/** 知识文章响应 */
export interface KnowledgeArticleResponse {
  id: number
  title: string
  type: KnowledgeType // 使用 type 而非 knowledgeType
  knowledgeType: KnowledgeType
  content: string
  summary: string
  level: KnowledgeLevel
  tags: string[]
  source: string
  references: string[]
  viewCount: number
  isPublic: boolean
  createdAt: string
  updatedAt: string
}

/** 创建知识文章请求 */
export interface KnowledgeArticleCreateRequest {
  title: string
  knowledgeType: KnowledgeType
  content: string
  summary?: string
  level?: KnowledgeLevel
  tags?: string[]
  source?: string
  references?: string[]
  isPublic?: boolean
}

/** 术语定义响应 */
export interface TermDefinitionResponse {
  id: number
  term: string
  definition: string
  category: string
  examples: string[]
  relatedTerms: string[]
  seeAlso: string[]
}

/** 创建术语请求 */
export interface TermCreateRequest {
  term: string
  definition: string
  category?: string
  examples?: string[]
  relatedTerms?: string[]
}

/** 案例研究响应 */
export interface CaseStudyResponse {
  id: number
  title: string // 添加 title
  workTitle: string
  author: string
  genre: string
  analysisType: string
  difficulty: string
  summary: string
  analysis: string
  analysisContent: string // 添加 analysisContent
  keyPoints: string[]
  takeaways: string[]
  exercises: string[] // 添加 exercises
  relatedArticles: number[]
  viewCount: number
  avgRating: number
  commentCount: number // 添加 commentCount
  createdAt: string
}

/** 创建案例研究请求 */
export interface CaseStudyCreateRequest {
  workTitle: string
  author?: string
  genre?: string
  analysisType: string
  difficulty?: string
  summary: string
  analysis: string
  keyPoints?: string[]
  takeaways?: string[]
}

/** 案例评论响应 */
export interface CaseStudyCommentResponse {
  id: number
  caseStudyId: number
  userId: number
  username: string
  content: string
  rating: number
  createdAt: string
}

/** 创建案例评论请求 */
export interface CaseStudyCommentCreateRequest {
  content: string
  rating?: number
}

/** 写作模板响应 */
export interface WritingTemplateResponse {
  id: number
  name: string
  category: string
  genre: string
  difficulty: string
  description: string
  template: string
  content: string // 添加 content (与 template 同义)
  tags: string[] // 添加 tags
  placeholders: TemplatePlaceholder[]
  examples: string[]
  usageCount: number
  popularity: number
  isPublic: boolean
  isCollected: boolean // 添加 isCollected
  notes: string // 添加 notes
  createdAt: string
}

/** 模板占位符 */
export interface TemplatePlaceholder {
  key: string
  label: string
  type: 'TEXT' | 'SELECT' | 'MULTISELECT'
  options?: string[]
  defaultValue?: string
}

/** 创建写作模板请求 */
export interface WritingTemplateCreateRequest {
  name: string
  category: string
  genre?: string
  difficulty?: string
  description: string
  template: string
  placeholders?: TemplatePlaceholder[]
  examples?: string[]
  isPublic?: boolean
}

/** 用户模板收藏响应 */
export interface UserTemplateCollectionResponse {
  id: number
  templateId: number
  templateName: string
  notes: string
  collectedAt: string
  template: WritingTemplateResponse // 添加完整模板对象
}

/** 收藏模板请求 */
export interface TemplateCollectRequest {
  notes?: string
}

/** 学习路径响应 */
export interface LearningPathResponse {
  id: number
  title: string
  name: string // 添加 name (与 title 同义)
  description: string
  difficulty: KnowledgeLevel
  level: KnowledgeLevel // 添加 level (与 difficulty 同义)
  estimatedHours: number
  totalDuration: string // 添加 totalDuration
  steps: LearningStep[]
  prerequisites: string[]
  outcomes: string[]
  progress: number // 添加 progress
}

/** 学习步骤 */
export interface LearningStep {
  order: number
  title: string
  articleId: number
  articleTitle: string
  estimatedMinutes: number
  duration: string // 添加 duration
  description: string // 添加 description
}

/** AI问答响应 */
export interface QAResponse {
  question: string
  answer: string
  sources: Record<string, any>[]
  confidence: number
  followUpQuestions: string[]
}

/** AI问答请求 */
export interface QARequest {
  question: string
  context?: string
}

/** 问答记录响应 */
export interface QARecordResponse {
  id: number
  userId: number
  question: string
  answer: string
  sources: string[]
  rating: number | null
  feedback: string | null
  createdAt: string
}

/** 问答评分请求 */
export interface QARatingRequest {
  rating: number
  feedback?: string
}