package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.combat.*;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.domain.ai.AiGenerationType;
import com.myagent.novelmate.domain.ai.AIGenerationLog;
import com.myagent.novelmate.domain.combat.*;
import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CombatService {

    private final BattleSystemRepository battleSystemRepository;
    private final SkillRepository skillRepository;
    private final CharacterSkillRepository characterSkillRepository;
    private final NovelRepository novelRepository;
    private final CharacterRepository characterRepository;
    private final AIGenerationLogRepository generationLogRepository;
    private final LlmClient llmClient;

    // ==================== Battle System operations ====================

    @Transactional(readOnly = true)
    public List<BattleSystemResponse> listBattleSystems(Long novelId) {
        return battleSystemRepository.findByNovelIdOrderByCreatedAtDesc(novelId)
                .stream()
                .map(BattleSystemResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public BattleSystemResponse getBattleSystem(Long systemId) {
        BattleSystem system = battleSystemRepository.findById(systemId)
                .orElseThrow(() -> new ResourceNotFoundException("战斗体系不存在: " + systemId));
        return BattleSystemResponse.fromEntity(system);
    }

    public BattleSystemResponse createBattleSystem(Long novelId, BattleSystemCreateRequest request) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        BattleSystem system = BattleSystem.builder()
                .novel(novel)
                .name(request.name())
                .battleType(request.battleType())
                .description(request.description())
                .damageFormula(request.damageFormula())
                .battleFlowRules(request.battleFlowRules())
                .turnTimeLimit(request.turnTimeLimit() != null ? request.turnTimeLimit() : 0)
                .maxTurns(request.maxTurns() != null ? request.maxTurns() : 100)
                .enableEvasion(request.enableEvasion() != null ? request.enableEvasion() : true)
                .enableCriticalHit(request.enableCriticalHit() != null ? request.enableCriticalHit() : true)
                .enableCounterAttack(request.enableCounterAttack() != null ? request.enableCounterAttack() : false)
                .build();

        BattleSystem saved = battleSystemRepository.save(system);
        log.info("BattleSystem created for novel {}: {}", novelId, saved.getName());

        return BattleSystemResponse.fromEntity(saved);
    }

    public void deleteBattleSystem(Long systemId) {
        BattleSystem system = battleSystemRepository.findById(systemId)
                .orElseThrow(() -> new ResourceNotFoundException("战斗体系不存在: " + systemId));
        battleSystemRepository.delete(system);
        log.info("BattleSystem deleted: {}", systemId);
    }

    // ==================== Skill operations ====================

    @Transactional(readOnly = true)
    public List<SkillResponse> listSkills(Long battleSystemId) {
        return skillRepository.findByBattleSystemIdOrderByCreatedAtDesc(battleSystemId)
                .stream()
                .map(SkillResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SkillResponse> listSkillsByType(Long battleSystemId, SkillType skillType) {
        return skillRepository.findByBattleSystemIdAndSkillType(battleSystemId, skillType)
                .stream()
                .map(SkillResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SkillResponse> listNovelSkills(Long novelId) {
        return skillRepository.findByNovelIdOrderByCreatedAtDesc(novelId)
                .stream()
                .map(SkillResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SkillResponse> listNovelSkillsByType(Long novelId, SkillType skillType) {
        return skillRepository.findByNovelIdAndSkillType(novelId, skillType)
                .stream()
                .map(SkillResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public SkillResponse getSkill(Long skillId) {
        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("技能不存在: " + skillId));
        return SkillResponse.fromEntity(skill);
    }

    public SkillResponse createSkill(Long battleSystemId, SkillCreateRequest request) {
        BattleSystem system = battleSystemRepository.findById(battleSystemId)
                .orElseThrow(() -> new ResourceNotFoundException("战斗体系不存在: " + battleSystemId));

        Skill skill = Skill.builder()
                .battleSystem(system)
                .name(request.name())
                .skillType(request.skillType())
                .level(request.level())
                .effects(request.effects())
                .damageParams(request.damageParams())
                .cost(request.cost() != null ? request.cost() : 0)
                .costType(request.costType() != null ? request.costType() : "灵力")
                .cooldown(request.cooldown() != null ? request.cooldown() : 0)
                .skillRange(request.range() != null ? request.range() : 0)
                .areaOfEffect(request.areaOfEffect() != null ? request.areaOfEffect() : 1)
                .learningConditions(request.learningConditions())
                .description(request.description())
                .build();

        Skill saved = skillRepository.save(skill);
        log.info("Skill created for battle system {}: {}", battleSystemId, saved.getName());

        return SkillResponse.fromEntity(saved);
    }

    public void deleteSkill(Long skillId) {
        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("技能不存在: " + skillId));
        skillRepository.delete(skill);
        log.info("Skill deleted: {}", skillId);
    }

    // ==================== Character Skill operations ====================

    @Transactional(readOnly = true)
    public List<CharacterSkillResponse> listCharacterSkills(Long characterId) {
        return characterSkillRepository.findByCharacterIdOrderByCreatedAtDesc(characterId)
                .stream()
                .map(CharacterSkillResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CharacterSkillResponse> listCharacterPrimarySkills(Long characterId) {
        return characterSkillRepository.findByCharacterIdAndIsPrimaryTrue(characterId)
                .stream()
                .map(CharacterSkillResponse::fromEntity)
                .toList();
    }

    public CharacterSkillResponse assignSkillToCharacter(Long characterId, CharacterSkillAssignRequest request) {
        Character character = characterRepository.findById(characterId)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + characterId));

        Skill skill = skillRepository.findById(request.skillId())
                .orElseThrow(() -> new ResourceNotFoundException("技能不存在: " + request.skillId()));

        // Check if the character already has this skill
        if (characterSkillRepository.existsByCharacterIdAndSkillId(characterId, request.skillId())) {
            throw new IllegalStateException("角色已学会该技能");
        }

        CharacterSkill characterSkill = CharacterSkill.builder()
                .character(character)
                .skill(skill)
                .proficiencyLevel(request.proficiencyLevel() != null ? request.proficiencyLevel() : 1)
                .proficiencyProgress(0)
                .isPrimary(request.isPrimary() != null ? request.isPrimary() : false)
                .usageCount(0)
                .learningNotes(request.learningNotes())
                .build();

        CharacterSkill saved = characterSkillRepository.save(characterSkill);
        log.info("Skill {} assigned to character {}", request.skillId(), characterId);

        return CharacterSkillResponse.fromEntity(saved);
    }

    public void removeSkillFromCharacter(Long characterId, Long skillId) {
        if (!characterSkillRepository.existsByCharacterIdAndSkillId(characterId, skillId)) {
            throw new ResourceNotFoundException("角色未学会该技能");
        }
        characterSkillRepository.deleteByCharacterIdAndSkillId(characterId, skillId);
        log.info("Skill {} removed from character {}", skillId, characterId);
    }

    public CharacterSkillResponse updateProficiency(Long characterId, Long skillId,
            Integer proficiencyLevel, Integer proficiencyProgress) {
        CharacterSkill characterSkill = characterSkillRepository
                .findByCharacterIdAndSkillId(characterId, skillId)
                .orElseThrow(() -> new ResourceNotFoundException("角色未学会该技能"));

        if (proficiencyLevel != null) {
            characterSkill.setProficiencyLevel(proficiencyLevel);
        }
        if (proficiencyProgress != null) {
            characterSkill.setProficiencyProgress(proficiencyProgress);
        }

        CharacterSkill saved = characterSkillRepository.save(characterSkill);
        log.info("Proficiency updated for character {} skill {}", characterId, skillId);

        return CharacterSkillResponse.fromEntity(saved);
    }

    public CharacterSkillResponse recordSkillUsage(Long characterId, Long skillId) {
        CharacterSkill characterSkill = characterSkillRepository
                .findByCharacterIdAndSkillId(characterId, skillId)
                .orElseThrow(() -> new ResourceNotFoundException("角色未学会该技能"));

        characterSkill.setUsageCount(characterSkill.getUsageCount() + 1);
        characterSkill.setLastUsedAt(java.time.Instant.now());

        CharacterSkill saved = characterSkillRepository.save(characterSkill);
        log.info("Skill usage recorded for character {} skill {}", characterId, skillId);

        return CharacterSkillResponse.fromEntity(saved);
    }

    // ==================== AI Battle Scene Generation ====================

    @Transactional
    public CompletableFuture<BattleSceneGenerateResponse> generateBattleScene(
            Long novelId, BattleSceneGenerateRequest request) {

        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        BattleSystem battleSystem = battleSystemRepository.findById(request.battleSystemId())
                .orElseThrow(() -> new ResourceNotFoundException("战斗体系不存在: " + request.battleSystemId()));

        // Get involved skills if specified
        List<Skill> involvedSkills = new ArrayList<>();
        if (request.involvedSkillIds() != null && !request.involvedSkillIds().isEmpty()) {
            for (String skillIdStr : request.involvedSkillIds()) {
                try {
                    Long skillId = Long.parseLong(skillIdStr);
                    skillRepository.findById(skillId).ifPresent(involvedSkills::add);
                } catch (NumberFormatException ignored) {
                    // Skip invalid skill ID
                }
            }
        }

        String prompt = buildBattleScenePrompt(novel, battleSystem, request, involvedSkills);

        return llmClient.generateAsync(prompt, LlmClient.GenerationOptions.defaultOptions())
                .thenApply(generated -> {
                    // Save generation log
                    AIGenerationLog log = saveGenerationLog(novelId, null, null,
                            AiGenerationType.CONTINUE, prompt, generated, null);

                    List<String> usedSkillNames = involvedSkills.stream()
                            .map(Skill::getName)
                            .toList();

                    return new BattleSceneGenerateResponse(
                            log.getId(),
                            novelId,
                            generated,
                            battleSystem.getBattleType().getDisplayName(),
                            llmClient.getModelName(),
                            llmClient.estimateTokens(generated),
                            usedSkillNames,
                            log.getCreatedAt()
                    );
                });
    }

    private String buildBattleScenePrompt(Novel novel, BattleSystem battleSystem,
            BattleSceneGenerateRequest request, List<Skill> involvedSkills) {

        StringBuilder prompt = new StringBuilder();
        prompt.append("请根据以下战斗体系设定，生成一场战斗场景描述，目标字数约")
              .append(request.targetWordCount()).append("字：\n\n");

        prompt.append("【小说信息】\n");
        prompt.append("标题：").append(novel.getTitle()).append("\n");
        if (novel.getGenre() != null) {
            prompt.append("类型：").append(novel.getGenre()).append("\n");
        }
        prompt.append("\n");

        prompt.append("【战斗体系】\n");
        prompt.append("名称：").append(battleSystem.getName()).append("\n");
        prompt.append("类型：").append(battleSystem.getBattleType().getDisplayName()).append("\n");
        prompt.append("描述：").append(battleSystem.getBattleType().getDescription()).append("\n");

        if (battleSystem.getDescription() != null) {
            prompt.append("体系说明：").append(battleSystem.getDescription()).append("\n");
        }
        if (battleSystem.getDamageFormula() != null) {
            prompt.append("伤害公式：").append(battleSystem.getDamageFormula()).append("\n");
        }
        if (battleSystem.getBattleFlowRules() != null) {
            prompt.append("战斗流程：").append(battleSystem.getBattleFlowRules()).append("\n");
        }
        prompt.append("\n");

        prompt.append("【战斗设定】\n");
        prompt.append("战斗类型：").append(request.battleType()).append("\n");
        prompt.append("参与者：").append(request.participants()).append("\n");

        if (request.environment() != null) {
            prompt.append("战斗环境：").append(request.environment()).append("\n");
        }
        if (request.battleContext() != null) {
            prompt.append("战斗背景：").append(request.battleContext()).append("\n");
        }
        if (request.intensityLevel() != null) {
            prompt.append("激烈程度：").append(request.intensityLevel()).append("\n");
        }
        prompt.append("\n");

        if (!involvedSkills.isEmpty()) {
            prompt.append("【涉及技能】\n");
            for (Skill skill : involvedSkills) {
                prompt.append("- ").append(skill.getName()).append("（")
                      .append(skill.getSkillType().getDisplayName()).append("）\n");
                if (skill.getEffects() != null) {
                    prompt.append("  效果：").append(skill.getEffects()).append("\n");
                }
                if (skill.getDescription() != null) {
                    prompt.append("  描述：").append(skill.getDescription()).append("\n");
                }
            }
            prompt.append("\n");
        }

        prompt.append("【写作要求】\n");
        prompt.append("1. 符合战斗体系的规则和风格\n");
        prompt.append("2. 战斗过程生动、有张力\n");
        prompt.append("3. 技能使用合理，体现技能特点\n");
        prompt.append("4. 角色行动符合设定\n");
        prompt.append("5. 字数控制在").append(request.targetWordCount()).append("字左右\n");

        if (request.stylePreference() != null) {
            prompt.append("6. 风格偏好：").append(request.stylePreference()).append("\n");
        }

        prompt.append("\n请开始生成战斗场景：");

        return prompt.toString();
    }

    private AIGenerationLog saveGenerationLog(Long novelId, Long chapterId, Long userId,
            AiGenerationType type, String prompt, String generated, String params) {

        AIGenerationLog log = AIGenerationLog.builder()
                .userId(userId != null ? userId : 1L) // Default user ID for now
                .novelId(novelId)
                .chapterId(chapterId)
                .generationType(type)
                .promptText(prompt.length() > 5000 ? prompt.substring(0, 5000) : prompt)
                .generatedContent(generated)
                .modelName(llmClient.getModelName())
                .tokensUsed(llmClient.estimateTokens(generated))
                .generationParams(params)
                .isAccepted(false)
                .build();

        return generationLogRepository.save(log);
    }
}