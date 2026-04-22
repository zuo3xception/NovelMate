package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.plot.*;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.conflict.*;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PlotConflictService {

    private final PlotConflictRepository conflictRepository;
    private final ConflictParticipantRepository participantRepository;
    private final ConflictChapterRepository conflictChapterRepository;
    private final NovelRepository novelRepository;
    private final CharacterRepository characterRepository;
    private final ChapterRepository chapterRepository;

    @Transactional(readOnly = true)
    public List<PlotConflictResponse> listConflicts(Long novelId) {
        return conflictRepository.findByNovelIdOrderByCreatedAtDesc(novelId)
                .stream()
                .map(PlotConflictResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PlotConflictResponse> listConflictsByStatus(Long novelId, ConflictStatus status) {
        return conflictRepository.findByNovelIdAndStatusOrderByCreatedAtDesc(novelId, status)
                .stream()
                .map(PlotConflictResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public PlotConflictResponse getConflict(Long conflictId) {
        PlotConflict conflict = conflictRepository.findById(conflictId)
                .orElseThrow(() -> new ResourceNotFoundException("冲突不存在: " + conflictId));
        return PlotConflictResponse.fromEntity(conflict);
    }

    public PlotConflictResponse createConflict(Long novelId, PlotConflictCreateRequest request) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        PlotConflict conflict = PlotConflict.builder()
                .novel(novel)
                .name(request.name())
                .conflictType(request.conflictType())
                .intensity(request.intensity() != null ? request.intensity() : IntensityLevel.MEDIUM)
                .scope(request.scope() != null ? request.scope() : ScopeLevel.LOCAL)
                .cause(request.cause())
                .development(request.development())
                .climax(request.climax())
                .resolution(request.resolution())
                .status(request.status() != null ? request.status() : ConflictStatus.ACTIVE)
                .build();

        PlotConflict saved = conflictRepository.save(conflict);
        log.info("PlotConflict created for novel {}: {}", novelId, saved.getName());

        return PlotConflictResponse.fromEntity(saved);
    }

    public PlotConflictResponse updateConflict(Long conflictId, PlotConflictUpdateRequest request) {
        PlotConflict conflict = conflictRepository.findById(conflictId)
                .orElseThrow(() -> new ResourceNotFoundException("冲突不存在: " + conflictId));

        if (request.name() != null) conflict.setName(request.name());
        if (request.conflictType() != null) conflict.setConflictType(request.conflictType());
        if (request.intensity() != null) conflict.setIntensity(request.intensity());
        if (request.scope() != null) conflict.setScope(request.scope());
        if (request.cause() != null) conflict.setCause(request.cause());
        if (request.development() != null) conflict.setDevelopment(request.development());
        if (request.climax() != null) conflict.setClimax(request.climax());
        if (request.resolution() != null) conflict.setResolution(request.resolution());
        if (request.status() != null) conflict.setStatus(request.status());

        PlotConflict updated = conflictRepository.save(conflict);
        return PlotConflictResponse.fromEntity(updated);
    }

    public void deleteConflict(Long conflictId) {
        PlotConflict conflict = conflictRepository.findById(conflictId)
                .orElseThrow(() -> new ResourceNotFoundException("冲突不存在: " + conflictId));
        conflictRepository.delete(conflict);
        log.info("PlotConflict deleted: {}", conflictId);
    }

    // 冲突参与方管理
    public ConflictParticipantResponse addParticipant(Long conflictId, Long characterId, ParticipantSide side) {
        PlotConflict conflict = conflictRepository.findById(conflictId)
                .orElseThrow(() -> new ResourceNotFoundException("冲突不存在: " + conflictId));

        Character character = characterRepository.findById(characterId)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + characterId));

        ConflictParticipant participant = ConflictParticipant.builder()
                .conflict(conflict)
                .character(character)
                .side(side)
                .build();

        ConflictParticipant saved = participantRepository.save(participant);
        log.info("Participant added to conflict {}: character {} as {}", conflictId, characterId, side);

        return ConflictParticipantResponse.fromEntity(saved);
    }

    public void removeParticipant(Long participantId) {
        participantRepository.deleteById(participantId);
    }

    @Transactional(readOnly = true)
    public List<ConflictParticipantResponse> listParticipants(Long conflictId) {
        return participantRepository.findByConflictId(conflictId)
                .stream()
                .map(ConflictParticipantResponse::fromEntity)
                .toList();
    }

    // 冲突章节关联管理
    public ConflictChapterResponse linkChapter(Long conflictId, Long chapterId, ConflictPhase phase) {
        PlotConflict conflict = conflictRepository.findById(conflictId)
                .orElseThrow(() -> new ResourceNotFoundException("冲突不存在: " + conflictId));

        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        ConflictChapter cc = ConflictChapter.builder()
                .conflict(conflict)
                .chapter(chapter)
                .phase(phase)
                .build();

        ConflictChapter saved = conflictChapterRepository.save(cc);
        log.info("Chapter linked to conflict {}: chapter {} phase {}", conflictId, chapterId, phase);

        return ConflictChapterResponse.fromEntity(saved);
    }

    public void unlinkChapter(Long conflictChapterId) {
        conflictChapterRepository.deleteById(conflictChapterId);
    }

    @Transactional(readOnly = true)
    public List<ConflictChapterResponse> listLinkedChapters(Long conflictId) {
        return conflictChapterRepository.findByConflictIdOrderByPhase(conflictId)
                .stream()
                .map(ConflictChapterResponse::fromEntity)
                .toList();
    }

    // 冲突图谱
    @Transactional(readOnly = true)
    public Map<String, Object> getConflictGraph(Long novelId) {
        List<PlotConflict> conflicts = conflictRepository.findByNovelIdOrderByCreatedAtDesc(novelId);
        List<Long> conflictIds = conflicts.stream().map(PlotConflict::getId).toList();

        List<ConflictParticipant> participants = conflictIds.isEmpty() ?
                List.of() : participantRepository.findByConflictIdIn(conflictIds);

        List<Map<String, Object>> nodes = new ArrayList<>();
        List<Map<String, Object>> links = new ArrayList<>();
        Set<Long> addedCharacters = new HashSet<>();

        for (PlotConflict conflict : conflicts) {
            Map<String, Object> node = new HashMap<>();
            node.put("id", "conflict_" + conflict.getId());
            node.put("name", conflict.getName());
            node.put("type", "conflict");
            node.put("intensity", conflict.getIntensity().name());
            node.put("status", conflict.getStatus().name());
            nodes.add(node);
        }

        for (ConflictParticipant participant : participants) {
            Long charId = participant.getCharacter().getId();
            if (!addedCharacters.contains(charId)) {
                Map<String, Object> charNode = new HashMap<>();
                charNode.put("id", "character_" + charId);
                charNode.put("name", participant.getCharacter().getName());
                charNode.put("type", "character");
                nodes.add(charNode);
                addedCharacters.add(charId);
            }

            Map<String, Object> link = new HashMap<>();
            link.put("source", "conflict_" + participant.getConflict().getId());
            link.put("target", "character_" + charId);
            link.put("relation", participant.getSide().name());
            links.add(link);
        }

        Map<String, Object> graph = new HashMap<>();
        graph.put("novelId", novelId);
        graph.put("nodes", nodes);
        graph.put("links", links);
        return graph;
    }
}