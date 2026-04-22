package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.character.*;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.common.exception.UnauthorizedAccessException;
import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.character.CharacterAppearance;
import com.myagent.novelmate.domain.character.CharacterRelationship;
import com.myagent.novelmate.domain.character.Gender;
import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.infrastructure.repository.CharacterAppearanceRepository;
import com.myagent.novelmate.infrastructure.repository.CharacterRelationshipRepository;
import com.myagent.novelmate.infrastructure.repository.CharacterRepository;
import com.myagent.novelmate.infrastructure.repository.ChapterRepository;
import com.myagent.novelmate.infrastructure.repository.NovelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CharacterService {

    private final CharacterRepository characterRepository;
    private final CharacterRelationshipRepository relationshipRepository;
    private final NovelRepository novelRepository;
    private final CharacterAppearanceRepository appearanceRepository;
    private final ChapterRepository chapterRepository;

    /**
     * 验证小说所有权
     */
    private Novel validateNovelOwnership(Long novelId, Long userId) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        if (!novel.getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("无权访问该小说");
        }
        return novel;
    }

    /**
     * 验证角色所有权（通过角色所属小说）
     */
    private Character validateCharacterOwnership(Long characterId, Long userId) {
        Character character = characterRepository.findById(characterId)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + characterId));

        if (!character.getNovel().getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("无权访问该角色");
        }
        return character;
    }

    @Transactional(readOnly = true)
    public List<CharacterResponse> listCharacters(Long userId, Long novelId) {
        validateNovelOwnership(novelId, userId);
        return characterRepository.findByNovelIdOrdered(novelId)
                .stream()
                .map(CharacterResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public CharacterResponse getCharacter(Long userId, Long characterId) {
        Character character = validateCharacterOwnership(characterId, userId);
        return CharacterResponse.fromEntity(character);
    }

    public CharacterResponse createCharacter(Long userId, Long novelId, CharacterCreateRequest request) {
        Novel novel = validateNovelOwnership(novelId, userId);

        Character character = Character.builder()
                .novel(novel)
                .name(request.name())
                .age(request.age())
                .gender(request.gender() != null ? request.gender() : Gender.UNKNOWN)
                .identity(request.identity())
                .personality(request.personality())
                .appearance(request.appearance())
                .background(request.background())
                .avatar(request.avatar())
                .build();

        Character saved = characterRepository.save(character);
        log.info("Character created for novel {}: {} by user {}", novelId, saved.getName(), userId);

        return CharacterResponse.fromEntity(saved);
    }

    public CharacterResponse updateCharacter(Long userId, Long characterId, CharacterUpdateRequest request) {
        Character character = validateCharacterOwnership(characterId, userId);

        if (request.name() != null) character.setName(request.name());
        if (request.age() != null) character.setAge(request.age());
        if (request.gender() != null) character.setGender(request.gender());
        if (request.identity() != null) character.setIdentity(request.identity());
        if (request.personality() != null) character.setPersonality(request.personality());
        if (request.appearance() != null) character.setAppearance(request.appearance());
        if (request.background() != null) character.setBackground(request.background());
        if (request.avatar() != null) character.setAvatar(request.avatar());

        Character updated = characterRepository.save(character);
        log.info("Character updated: {} by user {}", characterId, userId);
        return CharacterResponse.fromEntity(updated);
    }

    public void deleteCharacter(Long userId, Long characterId) {
        validateCharacterOwnership(characterId, userId);
        relationshipRepository.deleteByCharacterId(characterId);
        characterRepository.deleteById(characterId);
        log.info("Character deleted: {} by user {}", characterId, userId);
    }

    // Relationships
    @Transactional(readOnly = true)
    public List<CharacterRelationshipResponse> getRelationships(Long userId, Long characterId) {
        validateCharacterOwnership(characterId, userId);
        return relationshipRepository.findByCharacterId(characterId)
                .stream()
                .map(CharacterRelationshipResponse::fromEntity)
                .toList();
    }

    public CharacterRelationshipResponse addRelationship(Long userId, Long characterId, CharacterRelationshipRequest request) {
        Character character = validateCharacterOwnership(characterId, userId);

        Character relatedCharacter = characterRepository.findById(request.relatedCharacterId())
                .orElseThrow(() -> new ResourceNotFoundException("关联角色不存在: " + request.relatedCharacterId()));

        // 验证关联角色也属于同一小说
        if (!relatedCharacter.getNovel().getId().equals(character.getNovel().getId())) {
            throw new UnauthorizedAccessException("关联角色不属于同一小说");
        }

        CharacterRelationship relationship = CharacterRelationship.builder()
                .character(character)
                .relatedCharacter(relatedCharacter)
                .relationshipType(request.relationshipType())
                .description(request.description())
                .build();

        CharacterRelationship saved = relationshipRepository.save(relationship);
        log.info("Relationship added: {} -> {} ({}) by user {}", characterId, request.relatedCharacterId(), request.relationshipType(), userId);

        return CharacterRelationshipResponse.fromEntity(saved);
    }

    public void removeRelationship(Long userId, Long relationshipId) {
        CharacterRelationship relationship = relationshipRepository.findById(relationshipId)
                .orElseThrow(() -> new ResourceNotFoundException("关系不存在: " + relationshipId));

        // 验证所有权
        if (!relationship.getCharacter().getNovel().getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("无权删除该关系");
        }

        relationshipRepository.deleteById(relationshipId);
        log.info("Relationship removed: {} by user {}", relationshipId, userId);
    }

    // ==================== 角色出场记录 ====================

    @Transactional(readOnly = true)
    public List<CharacterAppearanceResponse> getCharacterAppearances(Long userId, Long characterId) {
        validateCharacterOwnership(characterId, userId);
        return appearanceRepository.findByCharacterIdOrderByChapterId(characterId)
                .stream()
                .map(CharacterAppearanceResponse::fromEntity)
                .toList();
    }

    public CharacterAppearanceResponse recordAppearance(Long userId, Long characterId, AppearanceCreateRequest request) {
        Character character = validateCharacterOwnership(characterId, userId);

        Chapter chapter = chapterRepository.findById(request.chapterId())
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + request.chapterId()));

        // 检查是否已存在
        Optional<CharacterAppearance> existing = appearanceRepository.findByCharacterIdAndChapterId(characterId, request.chapterId());
        if (existing.isPresent()) {
            // 更新现有记录
            CharacterAppearance ca = existing.get();
            if (request.appearanceType() != null) ca.setAppearanceType(request.appearanceType());
            if (request.plotSummary() != null) ca.setPlotSummary(request.plotSummary());
            if (request.appearanceCount() != null) ca.setAppearanceCount(request.appearanceCount());
            if (request.keyActions() != null) ca.setKeyActions(request.keyActions());
            return CharacterAppearanceResponse.fromEntity(appearanceRepository.save(ca));
        }

        CharacterAppearance appearance = CharacterAppearance.builder()
                .character(character)
                .chapter(chapter)
                .appearanceType(request.appearanceType() != null ? request.appearanceType() : "SUPPORTING")
                .plotSummary(request.plotSummary())
                .appearanceCount(request.appearanceCount())
                .keyActions(request.keyActions())
                .build();

        CharacterAppearance saved = appearanceRepository.save(appearance);
        log.info("Character appearance recorded: {} in chapter {}", characterId, request.chapterId());

        return CharacterAppearanceResponse.fromEntity(saved);
    }

    public void removeAppearance(Long userId, Long appearanceId) {
        CharacterAppearance appearance = appearanceRepository.findById(appearanceId)
                .orElseThrow(() -> new ResourceNotFoundException("出场记录不存在: " + appearanceId));

        if (!appearance.getCharacter().getNovel().getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("无权删除该记录");
        }

        appearanceRepository.delete(appearance);
        log.info("Character appearance removed: {} by user {}", appearanceId, userId);
    }
}