import request from '@/utils/request'
import type {
  MarketTrendResponse,
  HotWorkResponse,
  KeywordCloudResponse,
  MarketTrendSummary,
  StoryTropeResponse,
  TropeAnalysisResult,
  TropeAnalysisRequest,
  ReaderProfileResponse,
  ReaderInsightResponse,
  WorkComparisonResult,
} from '@/types'

// 市场洞察 API
export const marketApi = {
  // ==================== 基础市场洞察 ====================

  /** 获取市场趋势 */
  getMarketTrends: (genre?: string, limit?: number) =>
    request.get<any, MarketTrendResponse[]>('/market/trends', {
      params: { genre, limit },
    }),

  /** 获取热门作品 */
  getHotWorks: (genre?: string, limit?: number) =>
    request.get<any, HotWorkResponse[]>('/market/hot-works', {
      params: { genre, limit },
    }),

  /** 获取关键词云 */
  getKeywordCloud: (genre?: string) =>
    request.get<any, KeywordCloudResponse>('/market/keywords', {
      params: { genre },
    }),

  /** 获取市场概览 */
  getMarketSummary: () =>
    request.get<any, MarketTrendSummary>('/market/summary'),

  /** 填充模拟数据（开发环境） */
  seedMockData: () =>
    request.post<any, { message: string }>('/market/seed-data'),

  // ==================== 热门套路 ====================

  /** 获取热门套路 */
  getPopularTropes: (genre?: string, limit?: number) =>
    request.get<any, StoryTropeResponse[]>('/market/tropes', {
      params: { genre, limit },
    }),

  /** 分析内容套路 */
  analyzeTropes: (content: string, genre?: string) =>
    request.post<any, TropeAnalysisResult>('/market/tropes/analyze', {
      content,
      genre,
    } as TropeAnalysisRequest),

  // ==================== 读者画像 ====================

  /** 获取读者画像 */
  getReaderProfiles: (genre?: string, limit?: number) =>
    request.get<any, ReaderProfileResponse[]>('/market/readers', {
      params: { genre, limit },
    }),

  /** 获取读者洞察 */
  getReaderInsights: (genre: string) =>
    request.get<any, ReaderInsightResponse>('/market/readers/insights', {
      params: { genre },
    }),

  // ==================== 作品对比 ====================

  /** 对比两部作品 */
  compareWorks: (workId1: number, workId2: number) =>
    request.post<any, WorkComparisonResult>('/market/works/compare', null, {
      params: { work_id_1: workId1, work_id_2: workId2 },
    }),

  /** 获取相似作品 */
  getSimilarWorks: (workId: number, limit?: number) =>
    request.get<any, { id: number; title: string; similarity: number }[]>(`/market/works/${workId}/similar`, {
      params: { limit },
    }),
}