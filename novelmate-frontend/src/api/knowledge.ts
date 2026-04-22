import request from '@/utils/request'
import type {
  KnowledgeArticleResponse,
  KnowledgeArticleCreateRequest,
  KnowledgeType,
  KnowledgeLevel,
  TermDefinitionResponse,
  TermCreateRequest,
  CaseStudyResponse,
  CaseStudyCreateRequest,
  CaseStudyCommentResponse,
  CaseStudyCommentCreateRequest,
  WritingTemplateResponse,
  WritingTemplateCreateRequest,
  UserTemplateCollectionResponse,
  TemplateCollectRequest,
  LearningPathResponse,
  QARequest,
  QAResponse,
  QARecordResponse,
  QARatingRequest,
  PageResponse,
} from '@/types'

// 知识中心 API
export const knowledgeApi = {
  // ==================== 知识文章 ====================

  /** 获取知识文章列表 */
  getArticles: (params?: { type?: KnowledgeType; level?: KnowledgeLevel; page?: number; size?: number }) =>
    request.get<any, PageResponse<KnowledgeArticleResponse>>('/knowledge/articles', { params }),

  /** 获取知识文章详情 */
  getArticle: (articleId: number) =>
    request.get<any, KnowledgeArticleResponse>(`/knowledge/articles/${articleId}`),

  /** 创建知识文章 */
  createArticle: (data: KnowledgeArticleCreateRequest) =>
    request.post<any, KnowledgeArticleResponse>('/knowledge/articles', data),

  /** 更新知识文章 */
  updateArticle: (articleId: number, data: Partial<KnowledgeArticleCreateRequest>) =>
    request.put<any, KnowledgeArticleResponse>(`/knowledge/articles/${articleId}`, data),

  /** 删除知识文章 */
  deleteArticle: (articleId: number) =>
    request.delete(`/knowledge/articles/${articleId}`),

  // ==================== 术语词典 ====================

  /** 获取术语列表 */
  getTerms: (params?: { q?: string; category?: string }) =>
    request.get<any, TermDefinitionResponse[]>('/knowledge/terms', { params }),

  /** 获取术语分类 */
  getTermCategories: () =>
    request.get<any, string[]>('/knowledge/terms/categories'),

  /** 获取单个术语 */
  getTerm: (term: string) =>
    request.get<any, TermDefinitionResponse>(`/knowledge/terms/${encodeURIComponent(term)}`),

  /** 创建术语 */
  createTerm: (data: TermCreateRequest) =>
    request.post<any, TermDefinitionResponse>('/knowledge/terms', data),

  // ==================== 案例研究 ====================

  /** 获取案例研究列表 */
  getCaseStudies: (params?: {
    genre?: string
    analysisType?: string
    difficulty?: string
    page?: number
    size?: number
  }) =>
    request.get<any, PageResponse<CaseStudyResponse>>('/knowledge/case-studies', { params }),

  /** 获取案例研究详情 */
  getCaseStudy: (caseId: number) =>
    request.get<any, CaseStudyResponse>(`/knowledge/case-studies/${caseId}`),

  /** 创建案例研究 */
  createCaseStudy: (data: CaseStudyCreateRequest) =>
    request.post<any, CaseStudyResponse>('/knowledge/case-studies', data),

  /** 获取案例评论 */
  getCaseStudyComments: (caseId: number) =>
    request.get<any, CaseStudyCommentResponse[]>(`/knowledge/case-studies/${caseId}/comments`),

  /** 添加案例评论 */
  addCaseStudyComment: (caseId: number, data: CaseStudyCommentCreateRequest) =>
    request.post<any, CaseStudyCommentResponse>(`/knowledge/case-studies/${caseId}/comments`, data),

  // ==================== 写作模板 ====================

  /** 获取写作模板列表 */
  getTemplates: (params?: {
    category?: string
    genre?: string
    difficulty?: string
    page?: number
    size?: number
  }) =>
    request.get<any, PageResponse<WritingTemplateResponse>>('/knowledge/templates', { params }),

  /** 获取写作模板详情 */
  getTemplate: (templateId: number) =>
    request.get<any, WritingTemplateResponse>(`/knowledge/templates/${templateId}`),

  /** 创建写作模板 */
  createTemplate: (data: WritingTemplateCreateRequest) =>
    request.post<any, WritingTemplateResponse>('/knowledge/templates', data),

  /** 搜索写作模板 */
  searchTemplates: (keywords: string) =>
    request.get<any, WritingTemplateResponse[]>('/knowledge/templates/search', {
      params: { keywords },
    }),

  /** 收藏模板 */
  collectTemplate: (templateId: number, data?: TemplateCollectRequest) =>
    request.post<any, UserTemplateCollectionResponse>(
      `/knowledge/templates/${templateId}/collect`,
      data
    ),

  /** 取消收藏模板 */
  uncollectTemplate: (templateId: number) =>
    request.delete(`/knowledge/templates/${templateId}/collect`),

  /** 获取用户收藏的模板 */
  getUserCollections: () =>
    request.get<any, UserTemplateCollectionResponse[]>('/knowledge/templates/collections'),

  // ==================== 学习路径 ====================

  /** 获取学习路径列表 */
  getLearningPaths: () =>
    request.get<any, LearningPathResponse[]>('/knowledge/learning-paths'),

  /** 获取学习路径详情 */
  getLearningPath: (pathId: number) =>
    request.get<any, LearningPathResponse>(`/knowledge/learning-paths/${pathId}`),

  // ==================== AI 问答 ====================

  /** AI 问答 */
  askQuestion: (data: QARequest) =>
    request.post<any, QAResponse>('/knowledge/qa', data),

  /** 获取问答历史 */
  getQAHistory: (params?: { page?: number; size?: number }) =>
    request.get<any, PageResponse<QARecordResponse>>('/knowledge/qa/history', { params }),

  /** 为问答记录评分 */
  rateQARecord: (recordId: number, data: QARatingRequest) =>
    request.post(`/knowledge/qa/${recordId}/rate`, data),
}