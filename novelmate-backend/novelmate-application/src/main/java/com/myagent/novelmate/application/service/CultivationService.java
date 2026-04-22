package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.system.*;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.domain.cultivation.*;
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
public class CultivationService {

    private final CultivationSystemRepository cultivationSystemRepository;
    private final CultivationRealmRepository cultivationRealmRepository;
    private final CharacterCultivationRepository characterCultivationRepository;
    private final CultivationTechniqueRepository techniqueRepository;
    private final CharacterTechniqueRepository characterTechniqueRepository;
    private final NovelRepository novelRepository;

    @Transactional(readOnly = true)
    public List<CultivationSystemResponse> listCultivationSystems(Long novelId) {
        return cultivationSystemRepository.findByNovelIdOrderByCreatedAtDesc(novelId)
                .stream()
                .map(CultivationSystemResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public CultivationSystemResponse getCultivationSystem(Long systemId) {
        CultivationSystem system = cultivationSystemRepository.findById(systemId)
                .orElseThrow(() -> new ResourceNotFoundException("修炼体系不存在: " + systemId));
        return CultivationSystemResponse.fromEntity(system);
    }

    public CultivationSystemResponse createCultivationSystem(Long novelId, CultivationSystemCreateRequest request) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        CultivationSystem system = CultivationSystem.builder()
                .novel(novel)
                .name(request.name())
                .description(request.description())
                .build();

        CultivationSystem saved = cultivationSystemRepository.save(system);
        log.info("CultivationSystem created for novel {}: {}", novelId, saved.getName());

        return CultivationSystemResponse.fromEntity(saved);
    }

    public void deleteCultivationSystem(Long systemId) {
        CultivationSystem system = cultivationSystemRepository.findById(systemId)
                .orElseThrow(() -> new ResourceNotFoundException("修炼体系不存在: " + systemId));
        cultivationSystemRepository.delete(system);
        log.info("CultivationSystem deleted: {}", systemId);
    }

    // Realm operations
    @Transactional(readOnly = true)
    public List<CultivationRealmResponse> listRealms(Long systemId) {
        return cultivationRealmRepository.findByCultivationSystemIdOrderByRealmOrderAsc(systemId)
                .stream()
                .map(CultivationRealmResponse::fromEntity)
                .toList();
    }

    public CultivationRealmResponse createRealm(Long systemId, CultivationRealmCreateRequest request) {
        CultivationSystem system = cultivationSystemRepository.findById(systemId)
                .orElseThrow(() -> new ResourceNotFoundException("修炼体系不存在: " + systemId));

        CultivationRealm realm = CultivationRealm.builder()
                .cultivationSystem(system)
                .realmName(request.realmName())
                .realmOrder(request.realmOrder())
                .description(request.description())
                .requirements(request.requirements())
                .abilities(request.abilities())
                .lifespanBonus(request.lifespanBonus() != null ? request.lifespanBonus() : 0)
                .build();

        CultivationRealm saved = cultivationRealmRepository.save(realm);
        log.info("CultivationRealm created for system {}: {}", systemId, saved.getRealmName());

        return CultivationRealmResponse.fromEntity(saved);
    }

    public void deleteRealm(Long realmId) {
        CultivationRealm realm = cultivationRealmRepository.findById(realmId)
                .orElseThrow(() -> new ResourceNotFoundException("境界不存在: " + realmId));
        cultivationRealmRepository.delete(realm);
        log.info("CultivationRealm deleted: {}", realmId);
    }

    // ==================== 功法库 (FR-091) ====================

    @Transactional(readOnly = true)
    public List<TechniqueResponse> listTechniques(Long systemId) {
        return techniqueRepository.findBySystemIdOrderByGradeAscNameAsc(systemId)
                .stream()
                .map(TechniqueResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TechniqueResponse> listTechniquesByNovel(Long novelId) {
        return techniqueRepository.findByNovelId(novelId)
                .stream()
                .map(TechniqueResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TechniqueResponse> listAvailableTechniques(Long systemId, Integer realmLevel) {
        return techniqueRepository.findAvailableForRealm(systemId, realmLevel)
                .stream()
                .map(TechniqueResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public TechniqueResponse getTechnique(Long techniqueId) {
        CultivationTechnique technique = techniqueRepository.findById(techniqueId)
                .orElseThrow(() -> new ResourceNotFoundException("功法不存在: " + techniqueId));
        return TechniqueResponse.fromEntity(technique);
    }

    public TechniqueResponse createTechnique(Long systemId, TechniqueCreateRequest request) {
        CultivationSystem system = cultivationSystemRepository.findById(systemId)
                .orElseThrow(() -> new ResourceNotFoundException("修炼体系不存在: " + systemId));

        CultivationTechnique technique = CultivationTechnique.builder()
                .system(system)
                .name(request.name())
                .grade(request.grade())
                .type(request.type())
                .effect(request.effect())
                .requirements(request.requirements())
                .cultivationMethod(request.cultivationMethod())
                .minRealmLevel(request.minRealmLevel())
                .maxRealmLevel(request.maxRealmLevel())
                .resourceRequirements(request.resourceRequirements())
                .specialEffects(request.specialEffects())
                .isPublic(request.isPublic() != null ? request.isPublic() : true)
                .build();

        CultivationTechnique saved = techniqueRepository.save(technique);
        log.info("CultivationTechnique created: {} for system {}", saved.getName(), systemId);

        return TechniqueResponse.fromEntity(saved);
    }

    public void deleteTechnique(Long techniqueId) {
        CultivationTechnique technique = techniqueRepository.findById(techniqueId)
                .orElseThrow(() -> new ResourceNotFoundException("功法不存在: " + techniqueId));
        techniqueRepository.delete(technique);
        log.info("CultivationTechnique deleted: {}", techniqueId);
    }

    // ==================== 角色功法分配 (FR-092) ====================

    @Transactional(readOnly = true)
    public List<CharacterTechniqueResponse> listCharacterTechniques(Long characterId) {
        return characterTechniqueRepository.findByCharacterIdOrderByIsPrimaryDescMasteryLevelDesc(characterId)
                .stream()
                .map(CharacterTechniqueResponse::fromEntity)
                .toList();
    }

    public CharacterTechniqueResponse assignTechnique(Long characterId, AssignTechniqueRequest request) {
        CultivationTechnique technique = techniqueRepository.findById(request.techniqueId())
                .orElseThrow(() -> new ResourceNotFoundException("功法不存在: " + request.techniqueId()));

        // Check if already assigned
        var existing = characterTechniqueRepository.findByCharacterIdAndTechniqueId(characterId, request.techniqueId());
        if (existing.isPresent()) {
            // Update existing
            CharacterTechnique ct = existing.get();
            if (request.isPrimary() != null) ct.setIsPrimary(request.isPrimary());
            if (request.notes() != null) ct.setNotes(request.notes());
            return CharacterTechniqueResponse.fromEntity(characterTechniqueRepository.save(ct));
        }

        // Create new assignment
        CharacterTechnique ct = CharacterTechnique.builder()
                .characterId(characterId)
                .technique(technique)
                .isPrimary(request.isPrimary() != null ? request.isPrimary() : false)
                .notes(request.notes())
                .masteryLevel(1)
                .masteryProgress(0)
                .build();

        CharacterTechnique saved = characterTechniqueRepository.save(ct);
        log.info("Technique {} assigned to character {}", request.techniqueId(), characterId);

        return CharacterTechniqueResponse.fromEntity(saved);
    }

    public CharacterTechniqueResponse updateTechniqueProgress(Long characterId, Long techniqueId, Integer masteryLevel, Integer masteryProgress) {
        CharacterTechnique ct = characterTechniqueRepository.findByCharacterIdAndTechniqueId(characterId, techniqueId)
                .orElseThrow(() -> new ResourceNotFoundException("角色未学习此功法"));

        if (masteryLevel != null) ct.setMasteryLevel(masteryLevel);
        if (masteryProgress != null) ct.setMasteryProgress(masteryProgress);

        return CharacterTechniqueResponse.fromEntity(characterTechniqueRepository.save(ct));
    }

    public void removeTechnique(Long characterId, Long techniqueId) {
        CharacterTechnique ct = characterTechniqueRepository.findByCharacterIdAndTechniqueId(characterId, techniqueId)
                .orElseThrow(() -> new ResourceNotFoundException("角色未学习此功法"));
        characterTechniqueRepository.delete(ct);
        log.info("Technique {} removed from character {}", techniqueId, characterId);
    }
}