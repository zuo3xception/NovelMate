package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.level.*;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.level.CharacterLevel;
import com.myagent.novelmate.domain.level.LevelDefinition;
import com.myagent.novelmate.domain.level.LevelSystem;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class LevelService {

    private final LevelSystemRepository levelSystemRepository;
    private final LevelDefinitionRepository levelDefinitionRepository;
    private final CharacterLevelRepository characterLevelRepository;
    private final NovelRepository novelRepository;
    private final CharacterRepository characterRepository;

    // ==================== Level System Operations ====================

    @Transactional(readOnly = true)
    public List<LevelSystemResponse> listLevelSystems(Long novelId) {
        return levelSystemRepository.findByNovelIdOrderByCreatedAtDesc(novelId)
                .stream()
                .map(LevelSystemResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public LevelSystemResponse getLevelSystem(Long systemId) {
        LevelSystem system = levelSystemRepository.findById(systemId)
                .orElseThrow(() -> new ResourceNotFoundException("等级体系不存在: " + systemId));
        return LevelSystemResponse.fromEntity(system);
    }

    public LevelSystemResponse createLevelSystem(Long novelId, LevelSystemCreateRequest request) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        LevelSystem system = LevelSystem.builder()
                .novel(novel)
                .name(request.name())
                .description(request.description())
                .maxLevel(request.maxLevel())
                .baseExperience(request.baseExperience() != null ? request.baseExperience() : 100)
                .experienceGrowthFactor(request.experienceGrowthFactor() != null ? request.experienceGrowthFactor() : 1.5)
                .upgradeRules(request.upgradeRules())
                .build();

        LevelSystem saved = levelSystemRepository.save(system);
        log.info("LevelSystem created for novel {}: {}", novelId, saved.getName());

        return LevelSystemResponse.fromEntity(saved);
    }

    public void deleteLevelSystem(Long systemId) {
        LevelSystem system = levelSystemRepository.findById(systemId)
                .orElseThrow(() -> new ResourceNotFoundException("等级体系不存在: " + systemId));
        levelSystemRepository.delete(system);
        log.info("LevelSystem deleted: {}", systemId);
    }

    // ==================== Level Definition Operations ====================

    @Transactional(readOnly = true)
    public List<LevelDefinitionResponse> listLevelDefinitions(Long systemId) {
        return levelDefinitionRepository.findByLevelSystemIdOrderByLevelOrderAsc(systemId)
                .stream()
                .map(LevelDefinitionResponse::fromEntity)
                .toList();
    }

    public LevelDefinitionResponse createLevelDefinition(Long systemId, LevelDefinitionRequest request) {
        LevelSystem system = levelSystemRepository.findById(systemId)
                .orElseThrow(() -> new ResourceNotFoundException("等级体系不存在: " + systemId));

        // 验证等级顺序不超过最大等级
        if (request.levelOrder() > system.getMaxLevel()) {
            throw new IllegalArgumentException("等级顺序不能超过体系最大等级: " + system.getMaxLevel());
        }

        // 检查是否已存在相同顺序的等级
        if (levelDefinitionRepository.findByLevelSystemIdAndLevelOrder(systemId, request.levelOrder()).isPresent()) {
            throw new IllegalArgumentException("等级顺序 " + request.levelOrder() + " 已存在");
        }

        LevelDefinition level = LevelDefinition.builder()
                .levelSystem(system)
                .levelName(request.levelName())
                .levelOrder(request.levelOrder())
                .description(request.description())
                .requiredExperience(request.requiredExperience() != null ? request.requiredExperience() : 0L)
                .requiredResources(request.requiredResources())
                .upgradeConditions(request.upgradeConditions())
                .unlockedAbilities(request.unlockedAbilities())
                .attributeGrowthRules(request.attributeGrowthRules())
                .title(request.title())
                .iconUrl(request.iconUrl())
                .build();

        LevelDefinition saved = levelDefinitionRepository.save(level);
        log.info("LevelDefinition created for system {}: Level {} - {}", systemId, saved.getLevelOrder(), saved.getLevelName());

        return LevelDefinitionResponse.fromEntity(saved);
    }

    public void deleteLevelDefinition(Long levelId) {
        LevelDefinition level = levelDefinitionRepository.findById(levelId)
                .orElseThrow(() -> new ResourceNotFoundException("等级定义不存在: " + levelId));
        levelDefinitionRepository.delete(level);
        log.info("LevelDefinition deleted: {}", levelId);
    }

    // ==================== Character Level Operations ====================

    @Transactional(readOnly = true)
    public CharacterLevelResponse getCharacterLevel(Long characterId) {
        CharacterLevel characterLevel = characterLevelRepository.findByCharacterId(characterId)
                .orElseThrow(() -> new ResourceNotFoundException("角色等级状态不存在: " + characterId));
        return CharacterLevelResponse.fromEntity(characterLevel);
    }

    @Transactional(readOnly = true)
    public List<CharacterLevelResponse> getCharacterLevelsBySystem(Long systemId) {
        return characterLevelRepository.findByLevelSystemId(systemId)
                .stream()
                .map(CharacterLevelResponse::fromEntity)
                .toList();
    }

    public CharacterLevelResponse setCharacterLevelSystem(Long characterId, SetCharacterLevelRequest request) {
        Character character = characterRepository.findById(characterId)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + characterId));

        LevelSystem levelSystem = levelSystemRepository.findById(request.levelSystemId())
                .orElseThrow(() -> new ResourceNotFoundException("等级体系不存在: " + request.levelSystemId()));

        // 验证等级体系属于同一个小说
        if (!levelSystem.getNovel().getId().equals(character.getNovel().getId())) {
            throw new IllegalArgumentException("等级体系与角色不属于同一个小说");
        }

        // 删除旧的等级状态（如果存在）
        characterLevelRepository.deleteByCharacterIdAndLevelSystemId(characterId, request.levelSystemId());

        // 获取初始等级
        LevelDefinition initialLevel = null;
        if (request.initialLevelId() != null) {
            initialLevel = levelDefinitionRepository.findById(request.initialLevelId())
                    .orElseThrow(() -> new ResourceNotFoundException("初始等级不存在: " + request.initialLevelId()));
            if (!initialLevel.getLevelSystem().getId().equals(levelSystem.getId())) {
                throw new IllegalArgumentException("初始等级不属于指定的等级体系");
            }
        } else {
            // 默认使用最低等级
            initialLevel = levelDefinitionRepository.findFirstByLevelSystemIdOrderByLevelOrderAsc(levelSystem.getId());
        }

        CharacterLevel characterLevel = CharacterLevel.builder()
                .character(character)
                .levelSystem(levelSystem)
                .currentLevel(initialLevel)
                .currentExperience(0L)
                .totalExperience(0L)
                .build();

        CharacterLevel saved = characterLevelRepository.save(characterLevel);
        log.info("CharacterLevel set for character {}: system {}", characterId, request.levelSystemId());

        return CharacterLevelResponse.fromEntity(saved);
    }

    public CharacterLevelResponse addExperience(Long characterId, AddExperienceRequest request) {
        CharacterLevel characterLevel = characterLevelRepository.findByCharacterId(characterId)
                .orElseThrow(() -> new ResourceNotFoundException("角色等级状态不存在: " + characterId));

        // 添加经验值
        characterLevel.addExperience(request.experience());
        log.info("Experience added to character {}: {} exp (reason: {})",
                characterId, request.experience(), request.reason());

        // 检查是否可以自动升级
        checkAndAutoLevelUp(characterLevel);

        CharacterLevel saved = characterLevelRepository.save(characterLevel);
        return CharacterLevelResponse.fromEntity(saved);
    }

    /**
     * 检查并执行自动升级
     * FR-087: 自动计算升级进度
     */
    private void checkAndAutoLevelUp(CharacterLevel characterLevel) {
        while (characterLevel.canLevelUp()) {
            performLevelUp(characterLevel);
            log.info("Character {} auto leveled up to level {}",
                    characterLevel.getCharacter().getId(),
                    characterLevel.getCurrentLevel().getLevelOrder());
        }
    }

    /**
     * 执行升级操作
     * FR-085, FR-086: 升级条件判断和属性成长
     */
    private void performLevelUp(CharacterLevel characterLevel) {
        LevelSystem levelSystem = characterLevel.getLevelSystem();
        LevelDefinition currentLevel = characterLevel.getCurrentLevel();

        if (currentLevel == null || levelSystem == null) {
            return;
        }

        // 检查是否已达最高等级
        if (currentLevel.getLevelOrder() >= levelSystem.getMaxLevel()) {
            return;
        }

        // 获取下一级
        int nextOrder = currentLevel.getLevelOrder() + 1;
        LevelDefinition nextLevel = levelSystem.getLevels().stream()
                .filter(l -> l.getLevelOrder().equals(nextOrder))
                .findFirst()
                .orElse(null);

        if (nextLevel == null) {
            return;
        }

        // 检查经验是否足够
        if (characterLevel.getTotalExperience() < nextLevel.getRequiredExperience()) {
            return;
        }

        // 执行升级
        characterLevel.setCurrentLevel(nextLevel);
        log.info("Character {} leveled up from {} to {}",
                characterLevel.getCharacter().getId(),
                currentLevel.getLevelName(),
                nextLevel.getLevelName());

        // TODO: 应用属性成长规则 (FR-086)
        // 这里可以触发事件或调用其他服务来更新角色的属性
        // Map<String, Integer> attributeGrowth = nextLevel.getAttributeGrowthMap();
        // attributeService.applyAttributeGrowth(characterLevel.getCharacter().getId(), attributeGrowth);
    }

    /**
     * 手动升级（用于需要满足额外条件的情况）
     */
    public CharacterLevelResponse manualLevelUp(Long characterId) {
        CharacterLevel characterLevel = characterLevelRepository.findByCharacterId(characterId)
                .orElseThrow(() -> new ResourceNotFoundException("角色等级状态不存在: " + characterId));

        if (!characterLevel.canLevelUp()) {
            throw new IllegalStateException("角色当前无法升级，经验值不足或已达最高等级");
        }

        performLevelUp(characterLevel);
        CharacterLevel saved = characterLevelRepository.save(characterLevel);
        log.info("Manual level up performed for character {}", characterId);

        return CharacterLevelResponse.fromEntity(saved);
    }

    public void deleteCharacterLevel(Long characterId) {
        characterLevelRepository.deleteByCharacterId(characterId);
        log.info("CharacterLevel deleted for character {}", characterId);
    }
}