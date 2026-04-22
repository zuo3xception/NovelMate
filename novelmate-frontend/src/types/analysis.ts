// 内容分析相关类型

/** 分析类型 */
export enum AnalysisType {
  STRUCTURE = 'STRUCTURE',
  CHARACTER = 'CHARACTER',
  EMOTION = 'EMOTION',
  CONSISTENCY = 'CONSISTENCY',
  PLOT = 'PLOT',
  STYLE = 'STYLE',
}

/** 导入小说请求 */
export interface ImportNovelRequest {
  title: string
  sourceType: 'TEXT' | 'FILE' | 'URL'
  content?: string
  file?: File
  url?: string
  autoSplit?: boolean
}

/** 导入小说响应 */
export interface ImportNovelResponse {
  id: number
  taskId: string
  status: 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED'
  message: string
  novelTitle?: string
  novelId?: number
  fileFormat?: string // 添加 fileFormat
  wordCount?: number // 添加 wordCount
}

/** 导入进度响应 */
export interface ImportProgressResponse {
  taskId: string
  status: string
  progress: number
  totalChunks: number
  processedChunks: number
  errorMessage?: string
}

/** 结构分析 */
export interface StructureAnalysis {
  totalWords: number
  totalChapters: number
  avgChapterLength: number
  actStructure: ActStructure[]
  pacing: PacingInfo
  pacingAnalysis: PacingInfo
  chapters: ChapterSummary[] // 添加章节摘要
  maxChapterLength: number // 添加最大章节长度
}

/** 章节摘要 */
export interface ChapterSummary {
  number: number
  chapterNumber: number // 添加 chapterNumber (与 number 同义)
  title: string
  wordCount: number
}

/** 三幕结构 */
export interface ActStructure {
  act: number
  startChapter: number
  endChapter: number
  percentage: number
  description: string
}

/** 节奏信息 */
export interface PacingInfo {
  slowChapters: number[]
  fastChapters: number[]
  recommendations: string[]
}

/** 角色分析 */
export interface CharacterAnalysis {
  characters: CharacterAnalysisItem[]
  interactions: CharacterInteraction[]
  mainCharacters: CharacterAnalysisItem[] // 添加 mainCharacters
  relationshipMap: CharacterInteraction[] // 添加 relationshipMap
}

/** 角色分析项 */
export interface CharacterAnalysisItem {
  name: string
  appearances: number
  dialogues: number
  firstAppearance: number
  lastAppearance: number
  emotionalArc: string
  role: string // 添加 role
  description: string // 添加 description
  appearanceCount: number // 添加 appearanceCount (与 appearances 同义)
  importanceScore: number // 添加 importanceScore
}

/** 角色互动 */
export interface CharacterInteraction {
  character1: string
  character2: string
  interactionCount: number
  relationshipType: string
  from: string // 添加 from (与 character1 同义)
  to: string // 添加 to (与 character2 同义)
  relationship: string // 添加 relationship (与 relationshipType 同义)
}

/** 情感分析 */
export interface EmotionAnalysis {
  overallTone: string
  emotionCurve: EmotionPoint[]
  dominantEmotions: string[]
  emotionalVariety: number
  emotionDistribution: EmotionDistributionItem[] // 修改为数组类型
  keyEmotionalMoments: EmotionPoint[]
}

/** 情感分布项 */
export interface EmotionDistributionItem {
  emotion: string
  percentage: number
  value: number // 添加 value
}

/** 情感点 */
export interface EmotionPoint {
  chapterNumber: number
  emotion: string
  intensity: number
  keywords: string[]
  value: number
  chapter: number // 添加 chapter (与 chapterNumber 同义)
  description: string // 添加 description
}

/** 一致性检查 */
export interface ConsistencyAnalysis {
  issues: ConsistencyIssue[]
  overallScore: number
}

/** 一致性问题 */
export interface ConsistencyIssue {
  type: 'CHARACTER' | 'PLOT' | 'TIMELINE' | 'SETTING' | 'STYLE'
  severity: 'LOW' | 'MEDIUM' | 'HIGH'
  description: string
  location: string
  suggestion: string
}

/** 情节分析 */
export interface PlotAnalysisResult {
  structure: PlotStructure
  conflicts: ConflictEvent[]
  turningPoints: PlotTurn[]
  plotStages: PlotStage[]
  pacingScore: number
  pacingAnalysis: PacingInfo
}

/** 情节结构 */
export interface PlotStructure {
  type: string
  stages: PlotStage[]
}

/** 情节阶段 */
export interface PlotStage {
  name: string
  chapters: number[]
  description: string
  startChapter: number // 添加 startChapter
  endChapter: number // 添加 endChapter
}

/** 冲突事件 */
export interface ConflictEvent {
  chapter: number
  type: string
  parties: string[]
  description: string
  resolution: string | null
  intensity: number // 添加 intensity
}

/** 情节转折 */
export interface PlotTurn {
  chapter: number
  type: string
  description: string
  impact: string
}

/** 风格分析 */
export interface StyleAnalysisResult {
  features: WritingStyleFeatures
  languageStyle: LanguageStyle
  authorFingerprint: AuthorFingerprint
  similarityToReference: { title: string; similarity: number }[]
  styleTags: string[]
  avgSentenceLength: number
  dialogueRatio: number
  descriptionRatio: number
  adjectiveDensity: number
  frequentWords: FrequentWord[] // 修改为对象数组
}

/** 高频词 */
export interface FrequentWord {
  word: string
  count: number
}

/** 写作风格特征 */
export interface WritingStyleFeatures {
  avgSentenceLength: number
  sentenceVariety: number
  dialogueRatio: number
  descriptionRatio: number
  vocabularyRichness: number
  punctuationPatterns: Record<string, number>
}

/** 语言风格 */
export interface LanguageStyle {
  formality: number
  emotionalIntensity: number
  imagery: string[]
  commonPhrases: string[]
  uniqueExpressions: string[]
}

/** 作者指纹 */
export interface AuthorFingerprint {
  signaturePhrases: string[]
  typicalStructures: string[]
  characterNamingPattern: string
  dialogueStyle: string
}

/** 相似度对比结果 */
export interface SimilarityComparison {
  overallSimilarity: number
  structuralSimilarity: number
  stylisticSimilarity: number
  thematicSimilarity: number
  characterSimilarity: number
  detailedAnalysis: string[]
  recommendations: string[]
}

/** 批量相似度对比结果 */
export interface BatchSimilarityResult {
  targetId: number
  comparisons: { referenceId: number; similarity: number; title: string }[]
  averageSimilarity: number
  mostSimilar: { id: number; title: string; similarity: number }
  leastSimilar: { id: number; title: string; similarity: number }
}

// ==================== 章节校验相关 ====================

/** 校验问题 */
export interface ValidationIssue {
  id: number
  severity: 'error' | 'warning' | 'info'
  type: string
  message: string
  location?: { line: number; column?: number }
  suggestion?: string
}

/** 校验结果 */
export interface ValidationResult {
  issues: ValidationIssue[]
  errorCount: number
  warningCount: number
  passed: boolean
}

/** 一致性检查类型 */
export type ConsistencyCheckType = 'character' | 'timeline' | 'worldview' | 'relationship'

/** 一致性检查结果 */
export interface ConsistencyCheckResult {
  id: number
  checkType: ConsistencyCheckType
  status: 'pass' | 'warning' | 'error'
  message: string
  details?: string[]
  references?: { chapter: number; location: string }[]
}

/** 一致性检查响应 */
export interface ConsistencyCheckResponse {
  results: ConsistencyCheckResult[]
  passCount: number
  issueCount: number
  overallScore: number
}

/** 章节对比类型 */
export type ChapterCompareType = 'content' | 'style' | 'structure' | 'emotion'

/** 内容差异 */
export interface ContentDiff {
  id: number
  type: 'add' | 'remove' | 'modify'
  oldText?: string
  newText?: string
  location: string
}

/** 情感分布 */
export interface EmotionDistribution {
  name: string
  percent: number
}

/** 结构段 */
export interface StructureSegment {
  name: string
  percent: number
}

/** 章节对比结果 */
export interface ChapterComparisonResult {
  contentSimilarity: number
  styleSimilarity: number
  contentDiffs: ContentDiff[]
  styleA: string[]
  styleB: string[]
  styleAnalysis: string
  structureA: StructureSegment[]
  structureB: StructureSegment[]
  structureAnalysis: string
  emotionsA: EmotionDistribution[]
  emotionsB: EmotionDistribution[]
}