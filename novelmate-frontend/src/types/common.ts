// Common types
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

export interface PageResult<T = any> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

export interface User {
  id: number
  username: string
  email: string
  role: string
  createdAt: string
}

export interface Novel {
  id: number
  title: string
  genre: string
  status: string
  wordCount: number
  chapterCount?: number
  description?: string
  createdAt: string
  updatedAt: string
}

export interface Chapter {
  id: number
  novelId: number
  title: string
  content: string
  wordCount: number
  order: number
  createdAt: string
  updatedAt: string
}