import request from '@/utils/request'
import type {
  PlotConflictResponse,
  PlotConflictCreateRequest,
  ConflictStatus,
  ForeshadowingResponse,
  ForeshadowingCreateRequest,
  ForeshadowingMatrixResponse,
  TimelineResponse,
  TimelineCreateRequest,
  TimelineEventCreateRequest,
  InfoBoundaryResponse,
  InfoBoundaryCreateRequest,
  InterestResponse,
  InterestCreateRequest,
} from '@/types'

// 情节工具 API
export const plotApi = {
  // ==================== 冲突管理 ====================

  /** 获取冲突列表 */
  getConflicts: (novelId: number, status?: ConflictStatus) =>
    request.get<any, PlotConflictResponse[]>(`/novels/${novelId}/plot/conflicts`, {
      params: { status },
    }),

  /** 获取冲突详情 */
  getConflict: (novelId: number, conflictId: number) =>
    request.get<any, PlotConflictResponse>(`/novels/${novelId}/plot/conflicts/${conflictId}`),

  /** 创建冲突 */
  createConflict: (novelId: number, data: PlotConflictCreateRequest) =>
    request.post<any, PlotConflictResponse>(`/novels/${novelId}/plot/conflicts`, data),

  /** 更新冲突 */
  updateConflict: (novelId: number, conflictId: number, data: Partial<PlotConflictCreateRequest>) =>
    request.put<any, PlotConflictResponse>(`/novels/${novelId}/plot/conflicts/${conflictId}`, data),

  /** 删除冲突 */
  deleteConflict: (novelId: number, conflictId: number) =>
    request.delete(`/novels/${novelId}/plot/conflicts/${conflictId}`),

  // ==================== 伏笔管理 ====================

  /** 获取伏笔列表 */
  getForeshadowings: (novelId: number) =>
    request.get<any, ForeshadowingResponse[]>(`/novels/${novelId}/plot/foreshadowings`),

  /** 获取伏笔矩阵 */
  getForeshadowingMatrix: (novelId: number) =>
    request.get<any, ForeshadowingMatrixResponse>(`/novels/${novelId}/plot/foreshadowings/matrix`),

  /** 创建伏笔 */
  createForeshadowing: (novelId: number, data: ForeshadowingCreateRequest) =>
    request.post<any, ForeshadowingResponse>(`/novels/${novelId}/plot/foreshadowings`, data),

  /** 更新伏笔 */
  updateForeshadowing: (novelId: number, foreshadowingId: number, data: Partial<ForeshadowingCreateRequest>) =>
    request.put<any, ForeshadowingResponse>(
      `/novels/${novelId}/plot/foreshadowings/${foreshadowingId}`,
      data
    ),

  /** 删除伏笔 */
  deleteForeshadowing: (novelId: number, foreshadowingId: number) =>
    request.delete(`/novels/${novelId}/plot/foreshadowings/${foreshadowingId}`),

  // ==================== 时间线 ====================

  /** 获取时间线列表 */
  getTimelines: (novelId: number) =>
    request.get<any, TimelineResponse[]>(`/novels/${novelId}/plot/timelines`),

  /** 获取时间线详情 */
  getTimeline: (novelId: number, timelineId: number) =>
    request.get<any, TimelineResponse>(`/novels/${novelId}/plot/timelines/${timelineId}`),

  /** 创建时间线 */
  createTimeline: (novelId: number, data: TimelineCreateRequest) =>
    request.post<any, TimelineResponse>(`/novels/${novelId}/plot/timelines`, data),

  /** 添加时间线事件 */
  addTimelineEvent: (novelId: number, timelineId: number, data: TimelineEventCreateRequest) =>
    request.post<any, TimelineResponse>(`/novels/${novelId}/plot/timelines/${timelineId}/events`, data),

  /** 删除时间线 */
  deleteTimeline: (novelId: number, timelineId: number) =>
    request.delete(`/novels/${novelId}/plot/timelines/${timelineId}`),

  // ==================== 信息边界 ====================

  /** 获取信息边界列表 */
  getInfoBoundaries: (novelId: number) =>
    request.get<any, InfoBoundaryResponse[]>(`/novels/${novelId}/plot/info-boundaries`),

  /** 创建信息边界 */
  createInfoBoundary: (novelId: number, data: InfoBoundaryCreateRequest) =>
    request.post<any, InfoBoundaryResponse>(`/novels/${novelId}/plot/info-boundaries`, data),

  /** 删除信息边界 */
  deleteInfoBoundary: (novelId: number, boundaryId: number) =>
    request.delete(`/novels/${novelId}/plot/info-boundaries/${boundaryId}`),

  // ==================== 利益链 ====================

  /** 获取利益链列表 */
  getInterests: (novelId: number) =>
    request.get<any, InterestResponse[]>(`/novels/${novelId}/plot/interests`),

  /** 创建利益链 */
  createInterest: (novelId: number, data: InterestCreateRequest) =>
    request.post<any, InterestResponse>(`/novels/${novelId}/plot/interests`, data),

  /** 删除利益链 */
  deleteInterest: (novelId: number, interestId: number) =>
    request.delete(`/novels/${novelId}/plot/interests/${interestId}`),
}