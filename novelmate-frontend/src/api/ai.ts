import request from '@/utils/request'
import type {
  GenerationResponse,
  ContinueWritingRequest,
  ExpandRequest,
  EnhancementRequest,
  ImitateRequest,
  VariationsRequest,
  ChatRequest,
  ChatResponse,
  QualityEvaluationResponse,
  ReferenceWorkResponse,
  ReferenceWorkCreateRequest,
} from '@/types'
import type { OutlineNodeSuggestionRequest, OutlineNodeSuggestionResponse } from '@/types/outline'

// AI 生成 API
export const aiApi = {
  // ==================== AI 续写 ====================

  /** AI 续写 */
  continueWriting: (novelId: number, chapterId: number, data: ContinueWritingRequest) =>
    request.post<any, GenerationResponse>(
      `/ai/novels/${novelId}/chapters/${chapterId}/continue`,
      data
    ),

  // ==================== AI 扩写 ====================

  /** AI 扩写 */
  expand: (chapterId: number, data: ExpandRequest) =>
    request.post<any, GenerationResponse>(`/ai/chapters/${chapterId}/expand`, data),

  // ==================== 智能增强 ====================

  /** 智能增强 */
  enhance: (chapterId: number, data: EnhancementRequest) =>
    request.post<any, GenerationResponse>(`/ai/chapters/${chapterId}/enhance`, data),

  // ==================== 仿写 ====================

  /** 仿写 */
  imitate: (chapterId: number, data: ImitateRequest) =>
    request.post<any, GenerationResponse>(`/ai/chapters/${chapterId}/imitate`, data),

  // ==================== 多版本生成 ====================

  /** 多版本生成 */
  variations: (chapterId: number, data: VariationsRequest) =>
    request.post<any, GenerationResponse[]>(`/ai/chapters/${chapterId}/variations`, data),

  // ==================== 角色对话 ====================

  /** 角色对话 */
  chat: (data: ChatRequest) =>
    request.post<any, ChatResponse>('/ai/chat', data),

  /** 清空对话历史 */
  clearChatHistory: (novelId: number, characterId?: number) =>
    request.delete(`/ai/novels/${novelId}/chat-history`, {
      params: { characterId },
    }),

  // ==================== 质量评估 ====================

  /** 质量评估 */
  evaluateQuality: (chapterId: number) =>
    request.post<any, QualityEvaluationResponse>(`/ai/chapters/${chapterId}/evaluate`),

  // ==================== 参考作品 ====================

  /** 获取参考作品列表 */
  listReferenceWorks: () =>
    request.get<any, ReferenceWorkResponse[]>('/ai/reference-works'),

  /** 创建参考作品 */
  createReferenceWork: (data: ReferenceWorkCreateRequest) =>
    request.post<any, ReferenceWorkResponse>('/ai/reference-works', data),

  /** 删除参考作品 */
  deleteReferenceWork: (workId: number) =>
    request.delete(`/ai/reference-works/${workId}`),

  // ==================== 大纲建议 ====================

  /** 大纲节点AI建议 */
  suggestOutlineNode: (novelId: number, data: OutlineNodeSuggestionRequest) =>
    request.post<any, OutlineNodeSuggestionResponse>(
      `/novels/${novelId}/ai-analysis/outline/node-suggest`,
      data
    ),
}