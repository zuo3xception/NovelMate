// 角色相关类型

/** 性别 */
export enum Gender {
  MALE = 'MALE',
  FEMALE = 'FEMALE',
  OTHER = 'OTHER',
  UNKNOWN = 'UNKNOWN',
}

/** 角色响应 */
export interface CharacterResponse {
  id: number
  novelId: number
  name: string
  age: string
  gender: Gender
  identity: string
  personality: string
  appearance: string
  background: string
  avatar: string | null
  createdAt: string
  updatedAt: string
}

/** 角色关系响应 */
export interface CharacterRelationshipResponse {
  id: number
  characterId: number
  relatedCharacterId: number
  relatedCharacterName: string
  relationshipType: string
  description: string
  createdAt: string
}

/** 创建角色请求 */
export interface CharacterCreateRequest {
  name: string
  age?: string
  gender?: Gender
  identity?: string
  personality?: string
  appearance?: string
  background?: string
  avatar?: string
}

/** 更新角色请求 */
export interface CharacterUpdateRequest {
  name?: string
  age?: string
  gender?: Gender
  identity?: string
  personality?: string
  appearance?: string
  background?: string
  avatar?: string
}

/** 创建角色关系请求 */
export interface CharacterRelationshipRequest {
  relatedCharacterId: number
  relationshipType: string
  description?: string
}