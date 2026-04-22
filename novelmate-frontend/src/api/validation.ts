import request from '@/utils/request'

export interface ValidationResult {
  isValid: boolean
  issues: ValidationIssue[]
  suggestions: string[]
}

export interface ValidationIssue {
  type: string
  severity: 'ERROR' | 'WARNING' | 'INFO'
  location: string
  description: string
  suggestion: string
}

export interface ComparisonResult {
  overallSimilarity: number
  dimensions: {
    plot: number
    character: number
    style: number
    pacing: number
  }
  analysis: string
  suggestions: string[]
}

// 校验对比 API
export const validationApi = {
  /** 校验章节 (FR-065~068) */
  validateChapter: (novelId: number, chapterId: number) =>
    request.post<any, ValidationResult>(`/novels/${novelId}/validate/chapter/${chapterId}`),

  /** 校验整部小说 (FR-067) */
  validateNovel: (novelId: number) =>
    request.post<any, ValidationResult>(`/novels/${novelId}/validate/novel`),

  /** 与知识库案例对比 (FR-069) */
  compareWithCases: (novelId: number, caseIds: number[]) =>
    request.post<any, ComparisonResult>(`/novels/${novelId}/compare/cases`, { caseIds }),

  /** 与热门作品对比 (FR-070) */
  compareWithTrending: (novelId: number, workIds: number[]) =>
    request.post<any, ComparisonResult>(`/novels/${novelId}/compare/trending`, { workIds }),

  // ==================== 体系校验 (FR-102~106) ====================

  /** 校验章节与体系设定 (FR-102) */
  validateChapterSystem: (novelId: number, chapterId: number) =>
    request.post<any, ValidationResult>(`/novels/${novelId}/system/validate/chapter/${chapterId}`),

  /** 校验战斗场景 (FR-103) */
  validateCombat: (novelId: number, data: { chapterId: number; combatDescription: string }) =>
    request.post<any, ValidationResult>(`/novels/${novelId}/system/validate/combat`, data),

  /** 校验修炼突破 (FR-104) */
  validateCultivation: (novelId: number, data: { characterId: number; targetRealmId: number }) =>
    request.post<any, ValidationResult>(`/novels/${novelId}/system/validate/cultivation`, data),

  /** 获取角色完整属性面板 (FR-106) */
  getCharacterAttributePanel: (characterId: number) =>
    request.get<any, any>(`/characters/${characterId}/attribute-panel`),
}