import request from '@/utils/request'
import type {
  ChapterResponse,
  ChapterCreateRequest,
  ChapterUpdateRequest,
  ChapterVersionResponse,
  DiffResponse,
  AutoSaveStatus,
  ChapterStatus,
} from '@/types'

// 章节 API
export const chapterApi = {
  /** 获取章节列表 */
  list: (novelId: number) =>
    request.get<any, ChapterResponse[]>(`/novels/${novelId}/chapters`),

  /** 获取章节详情 */
  get: (novelId: number, chapterId: number) =>
    request.get<any, ChapterResponse>(`/chapters/${chapterId}`, { params: { novelId } }),

  /** 创建章节 */
  create: (novelId: number, data: ChapterCreateRequest) =>
    request.post<any, ChapterResponse>(`/novels/${novelId}/chapters`, data),

  /** 更新章节 */
  update: (novelId: number, chapterId: number, data: ChapterUpdateRequest) =>
    request.put<any, ChapterResponse>(`/chapters/${chapterId}`, data, { params: { novelId } }),

  /** 删除章节 */
  delete: (novelId: number, chapterId: number) =>
    request.delete(`/chapters/${chapterId}`, { params: { novelId } }),

  /** 移动章节顺序 */
  move: (novelId: number, chapterId: number, newPosition: number) =>
    request.put<any, ChapterResponse>(`/chapters/${chapterId}/move`, null, {
      params: { novelId, newPosition },
    }),

  /** 更新章节状态 */
  updateStatus: (novelId: number, chapterId: number, status: ChapterStatus) =>
    request.put<any, ChapterResponse>(`/chapters/${chapterId}/status`, null, {
      params: { novelId, status },
    }),

  /** 获取版本历史 */
  versions: (novelId: number, chapterId: number) =>
    request.get<any, ChapterVersionResponse[]>(`/chapters/${chapterId}/versions`, {
      params: { novelId },
    }),

  /** 获取特定版本 */
  getVersion: (novelId: number, chapterId: number, versionId: number) =>
    request.get<any, ChapterVersionResponse>(`/chapters/${chapterId}/versions/${versionId}`, {
      params: { novelId },
    }),

  /** 回滚到指定版本 */
  rollback: (novelId: number, chapterId: number, versionId: number) =>
    request.post<any, ChapterResponse>(`/chapters/${chapterId}/versions/${versionId}/rollback`, null, {
      params: { novelId },
    }),

  /** 对比两个版本 */
  diff: (novelId: number, chapterId: number, versionId1: number, versionId2: number) =>
    request.get<any, DiffResponse>(`/chapters/${chapterId}/versions/diff`, {
      params: { novelId, versionId1, versionId2 },
    }),

  /** 注册自动保存内容 */
  registerAutoSave: (chapterId: number, content: string) =>
    request.post(`/chapters/${chapterId}/autosave/register`, content),

  /** 获取自动保存状态 */
  getAutoSaveStatus: (chapterId: number) =>
    request.get<any, AutoSaveStatus>(`/chapters/${chapterId}/autosave/status`),

  /** 清除自动保存内容 */
  clearAutoSave: (chapterId: number) =>
    request.delete(`/chapters/${chapterId}/autosave`),
}