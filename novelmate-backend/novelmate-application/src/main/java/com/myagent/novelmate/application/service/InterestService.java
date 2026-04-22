package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.plot.*;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.conflict.PlotConflict;
import com.myagent.novelmate.domain.interest.*;
import com.myagent.novelmate.infrastructure.repository.CharacterRepository;
import com.myagent.novelmate.infrastructure.repository.InterestRepository;
import com.myagent.novelmate.infrastructure.repository.InterestRelationRepository;
import com.myagent.novelmate.infrastructure.repository.PlotConflictRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class InterestService {

    private final InterestRepository interestRepository;
    private final InterestRelationRepository relationRepository;
    private final CharacterRepository characterRepository;
    private final PlotConflictRepository conflictRepository;

    // 利益诉求管理
    @Transactional(readOnly = true)
    public List<InterestResponse> listInterests(Long characterId) {
        return interestRepository.findByCharacterIdOrderByPriorityDesc(characterId)
                .stream()
                .map(InterestResponse::fromEntity)
                .toList();
    }

    public InterestResponse createInterest(Long characterId, InterestCreateRequest request) {
        Character character = characterRepository.findById(characterId)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + characterId));

        CharacterInterest interest = CharacterInterest.builder()
                .character(character)
                .interestType(request.interestType())
                .name(request.name())
                .description(request.description())
                .priority(request.priority() != null ? request.priority() : 5)
                .isAchieved(false)
                .build();

        CharacterInterest saved = interestRepository.save(interest);
        log.info("Interest created for character {}: {}", characterId, saved.getName());

        return InterestResponse.fromEntity(saved);
    }

    public InterestResponse updateInterestAchieved(Long interestId, Boolean isAchieved) {
        CharacterInterest interest = interestRepository.findById(interestId)
                .orElseThrow(() -> new ResourceNotFoundException("利益诉求不存在: " + interestId));

        interest.setIsAchieved(isAchieved);
        CharacterInterest updated = interestRepository.save(interest);

        return InterestResponse.fromEntity(updated);
    }

    public void deleteInterest(Long interestId) {
        interestRepository.deleteById(interestId);
        log.info("Interest deleted: {}", interestId);
    }

    // 利益关系管理
    @Transactional(readOnly = true)
    public List<InterestRelationResponse> listRelationsByCharacter(Long characterId) {
        return relationRepository.findByCharacter1IdOrCharacter2Id(characterId, characterId)
                .stream()
                .map(InterestRelationResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InterestRelationResponse> listRelationsByConflict(Long conflictId) {
        return relationRepository.findByConflictId(conflictId)
                .stream()
                .map(InterestRelationResponse::fromEntity)
                .toList();
    }

    public InterestRelationResponse createRelation(InterestRelationCreateRequest request) {
        Character character1 = characterRepository.findById(request.character1Id())
                .orElseThrow(() -> new ResourceNotFoundException("角色1不存在: " + request.character1Id()));

        Character character2 = characterRepository.findById(request.character2Id())
                .orElseThrow(() -> new ResourceNotFoundException("角色2不存在: " + request.character2Id()));

        PlotConflict conflict = null;
        if (request.conflictId() != null) {
            conflict = conflictRepository.findById(request.conflictId())
                    .orElseThrow(() -> new ResourceNotFoundException("冲突不存在: " + request.conflictId()));
        }

        CharacterInterestRelation relation = CharacterInterestRelation.builder()
                .character1(character1)
                .character2(character2)
                .relationType(request.relationType())
                .strength(request.strength() != null ? request.strength() : StrengthLevel.MEDIUM)
                .stability(request.stability() != null ? request.stability() : StabilityLevel.STABLE)
                .description(request.description())
                .conflict(conflict)
                .build();

        CharacterInterestRelation saved = relationRepository.save(relation);
        log.info("InterestRelation created: {} <-> {}", character1.getName(), character2.getName());

        return InterestRelationResponse.fromEntity(saved);
    }

    public void deleteRelation(Long relationId) {
        relationRepository.deleteById(relationId);
        log.info("InterestRelation deleted: {}", relationId);
    }

    // 利益关系图谱
    @Transactional(readOnly = true)
    public Map<String, Object> getInterestGraph(Long novelId) {
        // 获取小说所有角色的ID
        List<Character> characters = characterRepository.findByNovelIdOrderByCreatedAtDesc(novelId);
        List<Long> characterIds = characters.stream().map(Character::getId).toList();

        if (characterIds.isEmpty()) {
            Map<String, Object> empty = new HashMap<>();
            empty.put("novelId", novelId);
            empty.put("nodes", List.of());
            empty.put("links", List.of());
            return empty;
        }

        // 获取所有利益诉求
        List<CharacterInterest> interests = interestRepository.findByCharacterIdIn(characterIds);

        // 获取所有利益关系
        List<CharacterInterestRelation> relations = new ArrayList<>();
        for (Long charId : characterIds) {
            relations.addAll(relationRepository.findByCharacter1IdOrCharacter2Id(charId, charId));
        }
        // 去重
        Set<Long> addedRelationIds = new HashSet<>();
        List<CharacterInterestRelation> uniqueRelations = new ArrayList<>();
        for (CharacterInterestRelation r : relations) {
            if (addedRelationIds.add(r.getId())) {
                uniqueRelations.add(r);
            }
        }

        // 构建节点
        List<Map<String, Object>> nodes = new ArrayList<>();
        for (Character character : characters) {
            Map<String, Object> node = new HashMap<>();
            node.put("id", "character_" + character.getId());
            node.put("name", character.getName());
            node.put("type", "character");

            // 添加利益诉求
            List<Map<String, Object>> charInterests = interests.stream()
                    .filter(i -> i.getCharacter().getId().equals(character.getId()))
                    .map(i -> {
                        Map<String, Object> interest = new HashMap<>();
                        interest.put("type", i.getInterestType().name());
                        interest.put("name", i.getName());
                        interest.put("priority", i.getPriority());
                        interest.put("achieved", i.getIsAchieved());
                        return interest;
                    })
                    .toList();
            node.put("interests", charInterests);

            nodes.add(node);
        }

        // 构建链接
        List<Map<String, Object>> links = new ArrayList<>();
        for (CharacterInterestRelation relation : uniqueRelations) {
            Map<String, Object> link = new HashMap<>();
            link.put("source", "character_" + relation.getCharacter1().getId());
            link.put("target", "character_" + relation.getCharacter2().getId());
            link.put("relation", relation.getRelationType().name());
            link.put("strength", relation.getStrength().name());
            link.put("stability", relation.getStability().name());
            links.add(link);
        }

        Map<String, Object> graph = new HashMap<>();
        graph.put("novelId", novelId);
        graph.put("nodes", nodes);
        graph.put("links", links);
        return graph;
    }
}