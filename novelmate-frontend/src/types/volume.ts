// 卷相关类型

/** 卷响应 */
export interface VolumeResponse {
  id: number
  novelId: number
  volumeNumber: number
  title: string
  description?: string
  chapterCount: number
  wordCount: number
  createdAt: string
  updatedAt: string
}

/** 创建卷请求 */
export interface VolumeCreateRequest {
  title: string
  description?: string
}

/** 更新卷请求 */
export interface VolumeUpdateRequest {
  title?: string
  description?: string
  volumeNumber?: number
}