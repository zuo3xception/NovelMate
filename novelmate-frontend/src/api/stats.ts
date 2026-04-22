import request from '@/utils/request'

export interface WritingStatsResponse {
  totalWords: number
  totalNovels: number
  totalChapters: number
  writingDays: number
  dailyAverage: number
  weeklyAverage: number
  monthlyAverage: number
}

export interface DailyWordCount {
  date: string
  wordCount: number
  chapterCount: number
}

export interface ExportResponse {
  downloadUrl: string
  fileName: string
  fileSize: number
}

// 写作统计与导出 API
export const statsApi = {
  /** 获取写作统计 (FR-149~150) */
  getWritingStats: () =>
    request.get<any, WritingStatsResponse>('/user/writing-stats'),

  /** 获取日历热力图数据 (FR-151) */
  getHeatmapData: (year: number, month?: number) =>
    request.get<any, DailyWordCount[]>('/user/writing-stats/heatmap', {
      params: { year, month },
    }),

  /** 导出小说为 TXT (FR-163) */
  exportTxt: (novelId: number) =>
    request.get<any, ExportResponse>(`/novels/${novelId}/export/txt`),

  /** 导出小说为 EPUB (FR-164) */
  exportEpub: (novelId: number) =>
    request.get<any, ExportResponse>(`/novels/${novelId}/export/epub`),
}