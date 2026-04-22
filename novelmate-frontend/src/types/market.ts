// 市场洞察相关类型

/** 市场趋势响应 */
export interface MarketTrendResponse {
  id: number
  genre: string
  trend: 'RISING' | 'STABLE' | 'DECLINING'
  popularity: number
  growthRate: number
  keywords: string[]
  topWorks: { title: string; author: string; platform: string }[]
  updatedAt: string
}

/** 市场概览 */
export interface MarketTrendSummary {
  totalGenres: number
  risingGenres: string[]
  decliningGenres: string[]
  hottestGenre: string
  avgGrowthRate: number
  topKeywords: string[]
  updatedAt: string
}

/** 热门作品响应 */
export interface HotWorkResponse {
  id: number
  title: string
  author: string
  platform: string
  genre: string
  wordCount: number
  readers: number
  rating: number
  trending: boolean
  tags: string[]
  summary: string
  updatedAt: string
}

/** 关键词云响应 */
export interface KeywordCloudResponse {
  genre: string
  keywords: KeywordCloudItem[]
  updatedAt: string
}

/** 关键词云项 */
export interface KeywordCloudItem {
  keyword: string
  frequency: number
  trend: 'RISING' | 'STABLE' | 'DECLINING'
  relatedGenres: string[]
  examples: string[]
}

/** 热门套路响应 */
export interface StoryTropeResponse {
  id: number
  name: string
  genre: string
  description: string
  popularity: number
  usageCount: number
  effectivenessRating: number
  examples: string[]
  variations: string[]
  combinations: string[]
  avoidPatterns: string[]
}

/** 套路分析请求 */
export interface TropeAnalysisRequest {
  content: string
  genre?: string
}

/** 套路分析结果 */
export interface TropeAnalysisResult {
  detectedTropes: {
    name: string
    frequency: number
    effectiveness: number
    suggestions: string[]
  }[]
  overallScore: number
  recommendations: string[]
  overusedTropes: string[]
  suggestedVariations: string[]
}

/** 读者画像响应 */
export interface ReaderProfileResponse {
  id: number
  genre: string
  ageDistribution: { range: string; percentage: number }[]
  genderDistribution: { gender: string; percentage: number }[]
  preferredThemes: string[]
  readingTimePreference: string
  priceSensitivity: string
  platformPreference: string[]
  topKeywords: string[]
  averageCompletionRate: number
  preferredLength: string
  avgReadingSpeed: number
  preferredUpdateFrequency: string
}

/** 读者洞察响应 */
export interface ReaderInsightResponse {
  genre: string
  totalReaders: number
  demographics: {
    primaryAgeGroup: string
    primaryGender: string
    topRegions: string[]
  }
  preferences: {
    topThemes: string[]
    topTropes: string[]
    dislikedElements: string[]
    preferredPacing: string
    preferredPOV: string
  }
  behavior: {
    avgReadingTimePerDay: number
    avgSessionLength: number
    peakReadingHours: number[]
    preferredDevice: string
    completionRateByGenre: Record<string, number>
  }
  monetization: {
    willingToPay: boolean
    avgSpendingPerMonth: number
    preferredPaymentModel: string
    priceThreshold: number
  }
  recommendations: string[]
}

/** 作品对比结果 */
export interface WorkComparisonResult {
  work1: {
    id: number
    title: string
    author: string
    genre: string
    wordCount: number
  }
  work2: {
    id: number
    title: string
    author: string
    genre: string
    wordCount: number
  }
  similarities: {
    aspect: string
    description: string
    score: number
  }[]
  differences: {
    aspect: string
    work1Value: string
    work2Value: string
    impact: string
  }[]
  overallSimilarityScore: number
  recommendations: string[]
}