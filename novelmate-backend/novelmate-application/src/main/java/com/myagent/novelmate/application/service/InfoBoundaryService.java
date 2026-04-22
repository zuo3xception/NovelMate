package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.plot.*;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.infoboundary.*;
import com.myagent.novelmate.infrastructure.repository.CharacterRepository;
import com.myagent.novelmate.infrastructure.repository.ChapterRepository;
import com.myagent.novelmate.infrastructure.repository.InfoBoundaryRepository;
import com.myagent.novelmate.infrastructure.repository.InfoSharingRepository;
import com.myagent.novelmate.infrastructure.repository.InfoLeakEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class InfoBoundaryService {

    private final InfoBoundaryRepository boundaryRepository;
    private final InfoSharingRepository sharingRepository;
    private final InfoLeakEventRepository leakEventRepository;
    private final CharacterRepository characterRepository;
    private final ChapterRepository chapterRepository;

    // 信息边界管理
    @Transactional(readOnly = true)
    public List<InfoBoundaryResponse> listBoundaries(Long characterId) {
        return boundaryRepository.findByCharacterIdOrderByCreatedAtDesc(characterId)
                .stream()
                .map(InfoBoundaryResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public InfoBoundaryResponse getBoundary(Long boundaryId) {
        CharacterInfoBoundary boundary = boundaryRepository.findById(boundaryId)
                .orElseThrow(() -> new ResourceNotFoundException("信息边界不存在: " + boundaryId));
        return InfoBoundaryResponse.fromEntity(boundary);
    }

    public InfoBoundaryResponse createBoundary(Long characterId, InfoBoundaryCreateRequest request) {
        Character character = characterRepository.findById(characterId)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + characterId));

        CharacterInfoBoundary boundary = CharacterInfoBoundary.builder()
                .character(character)
                .infoType(request.infoType())
                .infoContent(request.infoContent())
                .infoStatus(request.infoStatus())
                .acquiredAt(request.acquiredAt())
                .source(request.source())
                .build();

        CharacterInfoBoundary saved = boundaryRepository.save(boundary);
        log.info("InfoBoundary created for character {}: {}", characterId, saved.getInfoType());

        return InfoBoundaryResponse.fromEntity(saved);
    }

    public void deleteBoundary(Long boundaryId) {
        CharacterInfoBoundary boundary = boundaryRepository.findById(boundaryId)
                .orElseThrow(() -> new ResourceNotFoundException("信息边界不存在: " + boundaryId));
        boundaryRepository.delete(boundary);
        log.info("InfoBoundary deleted: {}", boundaryId);
    }

    // 信息共享管理
    @Transactional(readOnly = true)
    public List<InfoSharingResponse> listSharingsByFrom(Long characterId) {
        return sharingRepository.findByFromCharacterId(characterId)
                .stream()
                .map(InfoSharingResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InfoSharingResponse> listSharingsByTo(Long characterId) {
        return sharingRepository.findByToCharacterId(characterId)
                .stream()
                .map(InfoSharingResponse::fromEntity)
                .toList();
    }

    public InfoSharingResponse shareInfo(InfoSharingCreateRequest request) {
        Character fromCharacter = characterRepository.findById(request.fromCharacterId())
                .orElseThrow(() -> new ResourceNotFoundException("来源角色不存在: " + request.fromCharacterId()));

        Character toCharacter = characterRepository.findById(request.toCharacterId())
                .orElseThrow(() -> new ResourceNotFoundException("目标角色不存在: " + request.toCharacterId()));

        CharacterInfoBoundary boundary = boundaryRepository.findById(request.infoBoundaryId())
                .orElseThrow(() -> new ResourceNotFoundException("信息边界不存在: " + request.infoBoundaryId()));

        InfoSharing sharing = InfoSharing.builder()
                .fromCharacter(fromCharacter)
                .toCharacter(toCharacter)
                .infoBoundary(boundary)
                .sharedAt(request.sharedAt())
                .method(request.method())
                .build();

        InfoSharing saved = sharingRepository.save(sharing);
        log.info("InfoSharing created: {} -> {}", fromCharacter.getName(), toCharacter.getName());

        return InfoSharingResponse.fromEntity(saved);
    }

    public void deleteSharing(Long sharingId) {
        sharingRepository.deleteById(sharingId);
        log.info("InfoSharing deleted: {}", sharingId);
    }

    // 信息泄露事件管理
    public void recordLeak(Long boundaryId, Long chapterId, Long leakedToCharacterId, String consequences) {
        CharacterInfoBoundary boundary = boundaryRepository.findById(boundaryId)
                .orElseThrow(() -> new ResourceNotFoundException("信息边界不存在: " + boundaryId));

        Chapter chapter = chapterId != null ?
                chapterRepository.findById(chapterId)
                        .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId)) : null;

        Character leakedTo = leakedToCharacterId != null ?
                characterRepository.findById(leakedToCharacterId)
                        .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + leakedToCharacterId)) : null;

        InfoLeakEvent leak = InfoLeakEvent.builder()
                .infoBoundary(boundary)
                .leakChapter(chapter)
                .leakedToCharacter(leakedTo)
                .consequences(consequences)
                .build();

        leakEventRepository.save(leak);
        log.info("InfoLeakEvent recorded for boundary: {}", boundaryId);
    }

    @Transactional(readOnly = true)
    public List<InfoLeakEvent> listLeaksByBoundary(Long boundaryId) {
        return leakEventRepository.findByInfoBoundaryId(boundaryId);
    }
}