import request from '@/utils/request'
import type {
  SystemAttributeResponse,
  SystemAttributeCreateRequest,
  CultivationSystemResponse,
  CultivationSystemCreateRequest,
  CultivationRealmResponse,
  CultivationRealmCreateRequest,
  ArtifactSystemResponse,
  ArtifactResponse,
  ArtifactCreateRequest,
  WorldRuleResponse,
  WorldRuleCreateRequest,
  TechniqueResponse,
  TechniqueCreateRequest,
  CharacterTechniqueResponse,
  AssignTechniqueRequest,
  BattleSystemResponse,
  BattleSystemCreateRequest,
  SkillResponse,
  SkillCreateRequest,
  LevelSystemResponse,
  LevelSystemCreateRequest,
  LevelDefinitionResponse,
  CharacterLevelResponse,
} from '@/types/system'

// 体系设定 API
export const systemApi = {
  // ==================== 系统属性 ====================

  /** 获取系统属性列表 */
  getAttributes: (novelId: number) =>
    request.get<any, SystemAttributeResponse[]>(`/novels/${novelId}/systems/attributes`),

  /** 创建系统属性 */
  createAttribute: (novelId: number, data: SystemAttributeCreateRequest) =>
    request.post<any, SystemAttributeResponse>(`/novels/${novelId}/systems/attributes`, data),

  /** 更新系统属性 */
  updateAttribute: (novelId: number, attributeId: number, data: Partial<SystemAttributeCreateRequest>) =>
    request.put<any, SystemAttributeResponse>(
      `/novels/${novelId}/systems/attributes/${attributeId}`,
      data
    ),

  /** 删除系统属性 */
  deleteAttribute: (novelId: number, attributeId: number) =>
    request.delete(`/novels/${novelId}/systems/attributes/${attributeId}`),

  // ==================== 修炼体系 ====================

  /** 获取修炼体系列表 */
  getCultivationSystems: (novelId: number) =>
    request.get<any, CultivationSystemResponse[]>(`/novels/${novelId}/systems/cultivation`),

  /** 获取修炼体系详情 */
  getCultivationSystem: (novelId: number, systemId: number) =>
    request.get<any, CultivationSystemResponse>(`/novels/${novelId}/systems/cultivation/${systemId}`),

  /** 创建修炼体系 */
  createCultivationSystem: (novelId: number, data: CultivationSystemCreateRequest) =>
    request.post<any, CultivationSystemResponse>(`/novels/${novelId}/systems/cultivation`, data),

  /** 删除修炼体系 */
  deleteCultivationSystem: (novelId: number, systemId: number) =>
    request.delete(`/novels/${novelId}/systems/cultivation/${systemId}`),

  // 修炼境界
  /** 创建修炼境界 */
  createCultivationRealm: (novelId: number, systemId: number, data: CultivationRealmCreateRequest) =>
    request.post<any, CultivationRealmResponse>(`/novels/${novelId}/systems/cultivation/${systemId}/realms`, data),

  /** 更新修炼境界 */
  updateCultivationRealm: (novelId: number, realmId: number, data: Partial<CultivationRealmCreateRequest>) =>
    request.put<any, CultivationRealmResponse>(`/novels/${novelId}/systems/realms/${realmId}`, data),

  /** 删除修炼境界 */
  deleteCultivationRealm: (novelId: number, realmId: number) =>
    request.delete(`/novels/${novelId}/systems/realms/${realmId}`),

  // ==================== 法宝体系 ====================

  /** 获取法宝体系列表 */
  getArtifactSystems: (novelId: number) =>
    request.get<any, ArtifactSystemResponse[]>(`/novels/${novelId}/systems/artifacts`),

  /** 获取法宝列表 */
  getArtifacts: (novelId: number, systemId?: number) =>
    request.get<any, ArtifactResponse[]>(`/novels/${novelId}/systems/artifacts/items`, {
      params: { systemId },
    }),

  /** 创建法宝 */
  createArtifact: (novelId: number, data: ArtifactCreateRequest) =>
    request.post<any, ArtifactResponse>(`/novels/${novelId}/systems/artifacts/items`, data),

  /** 删除法宝 */
  deleteArtifact: (novelId: number, artifactId: number) =>
    request.delete(`/novels/${novelId}/systems/artifacts/items/${artifactId}`),

  // ==================== 世界规则 ====================

  /** 获取世界规则列表 */
  getWorldRules: (novelId: number) =>
    request.get<any, WorldRuleResponse[]>(`/novels/${novelId}/systems/rules`),

  /** 创建世界规则 */
  createWorldRule: (novelId: number, data: WorldRuleCreateRequest) =>
    request.post<any, WorldRuleResponse>(`/novels/${novelId}/systems/rules`, data),

  /** 更新世界规则 */
  updateWorldRule: (novelId: number, ruleId: number, data: Partial<WorldRuleCreateRequest>) =>
    request.put<any, WorldRuleResponse>(`/novels/${novelId}/systems/rules/${ruleId}`, data),

  /** 删除世界规则 */
  deleteWorldRule: (novelId: number, ruleId: number) =>
    request.delete(`/novels/${novelId}/systems/rules/${ruleId}`),

  // ==================== 功法库 (FR-091) ====================

  /** 获取功法列表 */
  getTechniques: (novelId: number, systemId: number) =>
    request.get<any, TechniqueResponse[]>(`/novels/${novelId}/system/cultivation/${systemId}/techniques`),

  /** 获取可用功法（按境界筛选） */
  getAvailableTechniques: (novelId: number, systemId: number, realmLevel: number) =>
    request.get<any, TechniqueResponse[]>(`/novels/${novelId}/system/cultivation/${systemId}/techniques/available`, {
      params: { realmLevel },
    }),

  /** 创建功法 */
  createTechnique: (novelId: number, systemId: number, data: TechniqueCreateRequest) =>
    request.post<any, TechniqueResponse>(`/novels/${novelId}/system/cultivation/${systemId}/techniques`, data),

  /** 删除功法 */
  deleteTechnique: (novelId: number, techniqueId: number) =>
    request.delete(`/novels/${novelId}/system/cultivation/techniques/${techniqueId}`),

  /** 获取角色功法 */
  getCharacterTechniques: (novelId: number, characterId: number) =>
    request.get<any, CharacterTechniqueResponse[]>(`/novels/${novelId}/system/cultivation/characters/${characterId}/techniques`),

  /** 为角色分配功法 */
  assignTechnique: (novelId: number, characterId: number, data: AssignTechniqueRequest) =>
    request.post<any, CharacterTechniqueResponse>(`/novels/${novelId}/system/cultivation/characters/${characterId}/techniques`, data),

  /** 更新角色功法进度 */
  updateTechniqueProgress: (novelId: number, characterId: number, techniqueId: number, masteryLevel?: number, masteryProgress?: number) =>
    request.put<any, CharacterTechniqueResponse>(
      `/novels/${novelId}/system/cultivation/characters/${characterId}/techniques/${techniqueId}/progress`,
      null,
      { params: { masteryLevel, masteryProgress } }
    ),

  /** 移除角色功法 */
  removeTechnique: (novelId: number, characterId: number, techniqueId: number) =>
    request.delete(`/novels/${novelId}/system/cultivation/characters/${characterId}/techniques/${techniqueId}`),

  // ==================== 战斗体系 (FR-079~083) ====================

  /** 获取战斗体系列表 */
  getBattleSystems: (novelId: number) =>
    request.get<any, BattleSystemResponse[]>(`/novels/${novelId}/combat/systems`),

  /** 创建战斗体系 */
  createBattleSystem: (novelId: number, data: BattleSystemCreateRequest) =>
    request.post<any, BattleSystemResponse>(`/novels/${novelId}/combat/systems`, data),

  /** 删除战斗体系 */
  deleteBattleSystem: (novelId: number, systemId: number) =>
    request.delete(`/novels/${novelId}/combat/systems/${systemId}`),

  /** 获取技能列表 */
  getSkills: (novelId: number, systemId?: number) =>
    request.get<any, SkillResponse[]>(`/novels/${novelId}/combat/skills`, { params: { systemId } }),

  /** 创建技能 */
  createSkill: (novelId: number, data: SkillCreateRequest) =>
    request.post<any, SkillResponse>(`/novels/${novelId}/combat/skills`, data),

  /** 为角色分配技能 */
  assignSkill: (characterId: number, skillId: number) =>
    request.post<any, any>(`/characters/${characterId}/skills`, null, { params: { skillId } }),

  /** 删除技能 */
  deleteSkill: (novelId: number, skillId: number) =>
    request.delete(`/novels/${novelId}/combat/skills/${skillId}`),

  // ==================== 升级体系 (FR-084~087) ====================

  /** 获取等级体系列表 */
  getLevelSystems: (novelId: number) =>
    request.get<any, LevelSystemResponse[]>(`/novels/${novelId}/level-systems`),

  /** 创建等级体系 */
  createLevelSystem: (novelId: number, data: LevelSystemCreateRequest) =>
    request.post<any, LevelSystemResponse>(`/novels/${novelId}/level-systems`, data),

  /** 获取等级定义 */
  getLevelDefinitions: (novelId: number, systemId: number) =>
    request.get<any, LevelDefinitionResponse[]>(`/novels/${novelId}/level-systems/${systemId}/levels`),

  /** 创建等级定义 */
  createLevelDefinition: (novelId: number, systemId: number, data: Partial<LevelDefinitionResponse>) =>
    request.post<any, LevelDefinitionResponse>(`/novels/${novelId}/level-systems/${systemId}/levels`, data),

  /** 获取角色等级 */
  getCharacterLevel: (characterId: number) =>
    request.get<any, CharacterLevelResponse>(`/characters/${characterId}/level`),

  /** 为角色增加经验 */
  addExperience: (characterId: number, experience: number) =>
    request.post<any, CharacterLevelResponse>(`/characters/${characterId}/level/add-exp`, null, { params: { experience } }),
}