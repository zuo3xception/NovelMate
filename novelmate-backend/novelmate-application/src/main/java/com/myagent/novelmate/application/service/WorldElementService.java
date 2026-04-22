package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.world.*;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.common.exception.UnauthorizedAccessException;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.domain.world.WorldElement;
import com.myagent.novelmate.domain.world.WorldElementType;
import com.myagent.novelmate.infrastructure.repository.NovelRepository;
import com.myagent.novelmate.infrastructure.repository.WorldElementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class WorldElementService {

    private final WorldElementRepository worldElementRepository;
    private final NovelRepository novelRepository;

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
     * 验证世界观元素所有权
     */
    private WorldElement validateWorldElementOwnership(Long elementId, Long userId) {
        WorldElement element = worldElementRepository.findById(elementId)
                .orElseThrow(() -> new ResourceNotFoundException("世界观元素不存在: " + elementId));

        if (!element.getNovel().getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("无权访问该世界观元素");
        }
        return element;
    }

    @Transactional(readOnly = true)
    public List<WorldElementResponse> listWorldElements(Long userId, Long novelId) {
        validateNovelOwnership(novelId, userId);
        return worldElementRepository.findByNovelIdOrdered(novelId)
                .stream()
                .map(WorldElementResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<WorldElementResponse> listWorldElementsByType(Long userId, Long novelId, WorldElementType type) {
        validateNovelOwnership(novelId, userId);
        return worldElementRepository.findByNovelIdAndTypeOrderByCreatedAtDesc(novelId, type)
                .stream()
                .map(WorldElementResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public WorldElementResponse getWorldElement(Long userId, Long elementId) {
        WorldElement element = validateWorldElementOwnership(elementId, userId);
        return WorldElementResponse.fromEntity(element);
    }

    public WorldElementResponse createWorldElement(Long userId, Long novelId, WorldElementCreateRequest request) {
        Novel novel = validateNovelOwnership(novelId, userId);

        WorldElement element = WorldElement.builder()
                .novel(novel)
                .type(request.type() != null ? request.type() : WorldElementType.OTHER)
                .name(request.name())
                .description(request.description())
                .metadata(request.metadata())
                .imageUrl(request.imageUrl())
                .build();

        WorldElement saved = worldElementRepository.save(element);
        log.info("WorldElement created for novel {}: {} by user {}", novelId, saved.getName(), userId);

        return WorldElementResponse.fromEntity(saved);
    }

    public WorldElementResponse updateWorldElement(Long userId, Long elementId, WorldElementUpdateRequest request) {
        WorldElement element = validateWorldElementOwnership(elementId, userId);

        if (request.type() != null) element.setType(request.type());
        if (request.name() != null) element.setName(request.name());
        if (request.description() != null) element.setDescription(request.description());
        if (request.metadata() != null) element.setMetadata(request.metadata());
        if (request.imageUrl() != null) element.setImageUrl(request.imageUrl());

        WorldElement updated = worldElementRepository.save(element);
        log.info("WorldElement updated: {} by user {}", elementId, userId);
        return WorldElementResponse.fromEntity(updated);
    }

    public void deleteWorldElement(Long userId, Long elementId) {
        validateWorldElementOwnership(elementId, userId);
        worldElementRepository.deleteById(elementId);
        log.info("WorldElement deleted: {} by user {}", elementId, userId);
    }
}