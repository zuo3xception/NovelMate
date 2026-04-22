import request from '@/utils/request'
import type {
  ImportNovelResponse,
  ImportProgressResponse,
  StructureAnalysis,
  CharacterAnalysis,
  EmotionAnalysis,
  ConsistencyAnalysis,
  PlotAnalysisResult,
  StyleAnalysisResult,
  SimilarityComparison,
  BatchSimilarityResult,
  ValidationResult,
  ConsistencyCheckType,
  ConsistencyCheckResponse,
  ChapterCompareType,
  ChapterComparisonResult,
} from '@/types'

// 内容分析 API (基于导入的小说)
export const analysisApi = {
  // ==================== 小说导入 ====================

  /** 导入小说文件 */
  importNovel: (novelTitle: string, fileFormat: string, file: File) => {
    const formData = new FormData()
    formData.append('novel_title', novelTitle)
    formData.append('file_format', fileFormat)
    formData.append('file', file)
    return request.post<any, ImportNovelResponse>('/analysis/import', formData)
  },

  /** 获取导入进度 */
  getImportProgress: (importId: number) =>
    request.get<any, ImportProgressResponse>(`/analysis/import/${importId}/progress`),

  /** 获取导入记录列表 */
  listImports: () =>
    request.get<any, ImportNovelResponse[]>('/analysis/imports'),

  /** 删除导入记录 */
  deleteImport: (importId: number) =>
    request.delete(`/analysis/import/${importId}`),

  // ==================== 分析功能 ====================

  /** 结构分析 */
  structureAnalysis: (importId: number) =>
    request.get<any, StructureAnalysis>(`/analysis/${importId}/structure`),

  /** 角色分析 */
  characterAnalysis: (importId: number) =>
    request.get<any, CharacterAnalysis>(`/analysis/${importId}/characters`),

  /** 情感分析 */
  emotionAnalysis: (importId: number) =>
    request.get<any, EmotionAnalysis>(`/analysis/${importId}/emotions`),

  /** 一致性检查 */
  consistencyCheck: (importId: number) =>
    request.get<any, ConsistencyAnalysis>(`/analysis/${importId}/consistency`),

  /** 情节分析 */
  plotAnalysis: (importId: number) =>
    request.get<any, PlotAnalysisResult>(`/analysis/${importId}/plot`),

  /** 风格分析 */
  styleAnalysis: (importId: number) =>
    request.get<any, StyleAnalysisResult>(`/analysis/${importId}/style`),

  // ==================== 相似度对比 ====================

  /** 与参考作品对比 */
  compareWorks: (targetImportId: number, referenceImportId: number) =>
    request.post<any, SimilarityComparison>('/analysis/compare', null, {
      params: { target_import_id: targetImportId, reference_import_id: referenceImportId },
    }),

  /** 批量对比 */
  batchCompare: (targetImportId: number, referenceImportIds: number[]) =>
    request.post<any, BatchSimilarityResult>('/analysis/compare/batch', null, {
      params: { target_import_id: targetImportId, reference_import_ids: referenceImportIds.join(',') },
    }),

  // ==================== 章节校验 ====================

  /** 校验章节内容 */
  validateChapter: (novelId: number, chapterId: number, content: string) =>
    request.post<any, ValidationResult>(`/novels/${novelId}/chapters/${chapterId}/validate`, { content }),

  /** 一致性检查 */
  checkConsistency: (novelId: number, checkTypes: ConsistencyCheckType[]) =>
    request.post<any, ConsistencyCheckResponse>(`/novels/${novelId}/consistency-check`, { checkTypes }),

  /** 章节对比 */
  compareChapters: (novelId: number, chapterAId: number, chapterBId: number, compareTypes: ChapterCompareType[]) =>
    request.post<any, ChapterComparisonResult>(`/novels/${novelId}/chapters/compare`, null, {
      params: {
        chapter_a_id: chapterAId,
        chapter_b_id: chapterBId,
        compare_types: compareTypes.join(','),
      },
    }),
}