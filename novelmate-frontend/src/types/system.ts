// 体系设定相关类型

/** 系统属性响应 */
export interface SystemAttributeResponse {
  id: number
  novelId: number
  name: string
  displayName: string
  description: string
  minValue: number
  maxValue: number
  defaultValue: number
  unit: string
  sortOrder: number
  type?: 'NUMBER' | 'PERCENTAGE' | 'CALCULATED'
  baseValue?: number
  growthFormula?: string
}

/** 创建系统属性请求 */
export interface SystemAttributeCreateRequest {
  name: string
  displayName: string
  description?: string
  minValue?: number
  maxValue?: number
  defaultValue?: number
  unit?: string
  sortOrder?: number
}

/** 修炼体系响应 */
export interface CultivationSystemResponse {
  id: number
  novelId: number
  name: string
  description: string
  realms: CultivationRealmResponse[]
}

/** 修炼境界响应 */
export interface CultivationRealmResponse {
  id: number
  systemId: number
  name: string
  level: number
  description: string
  powerRange: string
  breakthroughConditions: string
}

/** 创建修炼体系请求 */
export interface CultivationSystemCreateRequest {
  name: string
  description?: string
  realms?: CultivationRealmCreateRequest[]
}

/** 创建修炼境界请求 */
export interface CultivationRealmCreateRequest {
  name: string
  level: number
  description?: string
  powerRange?: string
  breakthroughConditions?: string
}

/** 法宝体系响应 */
export interface ArtifactSystemResponse {
  id: number
  novelId: number
  name: string
  description: string
  grades: string[]
}

/** 法宝响应 */
export interface ArtifactResponse {
  id: number
  novelId: number
  systemId: number
  name: string
  grade: string
  description: string
  abilities: string[]
  origin: string
  currentOwner: string | null
}

/** 世界规则响应 */
export interface WorldRuleResponse {
  id: number
  novelId: number
  name: string
  category: string
  description: string
  exceptions: string
  examples: string
  priority: number
}

/** 创建世界规则请求 */
export interface WorldRuleCreateRequest {
  name: string
  category: string
  description?: string
  exceptions?: string
  examples?: string
  priority?: number
}

/** 创建法宝请求 */
export interface ArtifactCreateRequest {
  systemId: number
  name: string
  grade: string
  description?: string
  abilities?: string[]
  origin?: string
  currentOwner?: string
}

// ==================== 功法库类型 (FR-091) ====================

export type TechniqueType = 'ATTACK' | 'DEFENSE' | 'SUPPORT' | 'MOVEMENT' | 'SPECIAL'

/** 功法响应 */
export interface TechniqueResponse {
  id: number
  systemId: number
  systemName: string
  name: string
  grade: string
  type: TechniqueType
  effect: string
  requirements: string
  cultivationMethod: string
  minRealmLevel: number
  maxRealmLevel: number
  resourceRequirements: string
  specialEffects: string
  isPublic: boolean
}

/** 创建功法请求 */
export interface TechniqueCreateRequest {
  systemId: number
  name: string
  grade?: string
  type?: TechniqueType
  effect?: string
  requirements?: string
  cultivationMethod?: string
  minRealmLevel?: number
  maxRealmLevel?: number
  resourceRequirements?: string
  specialEffects?: string
  isPublic?: boolean
}

/** 角色功法响应 */
export interface CharacterTechniqueResponse {
  id: number
  characterId: number
  techniqueId: number
  techniqueName: string
  techniqueGrade: string
  techniqueType: TechniqueType
  masteryLevel: number
  masteryProgress: number
  isPrimary: boolean
  startTime: string
  notes: string
}

/** 分配功法请求 */
export interface AssignTechniqueRequest {
  techniqueId: number
  isPrimary?: boolean
  notes?: string
}

// ==================== 战斗体系类型 (FR-079~083) ====================

export type BattleType = 'TURN_BASED' | 'REAL_TIME' | 'POWER_COMPARISON'

/** 战斗体系响应 */
export interface BattleSystemResponse {
  id: number
  novelId: number
  name: string
  battleType: BattleType
  description: string
  damageFormula: string
  turnOrder: string
}

/** 创建战斗体系请求 */
export interface BattleSystemCreateRequest {
  name: string
  battleType: BattleType
  description?: string
  damageFormula?: string
  turnOrder?: string
}

/** 技能响应 */
export interface SkillResponse {
  id: number
  novelId: number
  systemId: number
  name: string
  type: string
  level: number
  effect: string
  cost: string
  cooldown: number
  requirements: string
}

/** 创建技能请求 */
export interface SkillCreateRequest {
  systemId: number
  name: string
  type: string
  level?: number
  effect?: string
  cost?: string
  cooldown?: number
  requirements?: string
}

// ==================== 升级体系类型 (FR-084~087) ====================

/** 等级体系响应 */
export interface LevelSystemResponse {
  id: number
  novelId: number
  name: string
  description: string
  maxLevel: number
  baseExpFormula: string
}

/** 创建等级体系请求 */
export interface LevelSystemCreateRequest {
  name: string
  description?: string
  maxLevel?: number
  baseExpFormula?: string
}

/** 等级定义响应 */
export interface LevelDefinitionResponse {
  id: number
  systemId: number
  level: number
  name: string
  expRequired: number
  attributeBonuses: Record<string, number>
  unlocks: string[]
}

/** 角色等级响应 */
export interface CharacterLevelResponse {
  id: number
  characterId: number
  systemId: number
  currentLevel: number
  currentExp: number
  expToNextLevel: number
  levelName: string
}