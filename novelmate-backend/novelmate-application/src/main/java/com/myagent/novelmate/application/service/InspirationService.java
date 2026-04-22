package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.inspiration.*;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.common.exception.UnauthorizedAccessException;
import com.myagent.novelmate.domain.inspiration.Inspiration;
import com.myagent.novelmate.domain.inspiration.InspirationType;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.infrastructure.repository.InspirationRepository;
import com.myagent.novelmate.infrastructure.repository.NovelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class InspirationService {

    private final InspirationRepository inspirationRepository;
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
     * 验证灵感所有权
     */
    private Inspiration validateInspirationOwnership(Long inspirationId, Long userId) {
        Inspiration inspiration = inspirationRepository.findById(inspirationId)
                .orElseThrow(() -> new ResourceNotFoundException("灵感不存在: " + inspirationId));

        if (!inspiration.getNovel().getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("无权访问该灵感");
        }
        return inspiration;
    }

    @Transactional(readOnly = true)
    public List<InspirationResponse> listInspirations(Long userId, Long novelId) {
        validateNovelOwnership(novelId, userId);
        return inspirationRepository.findByNovelIdOrderByCreatedAtDesc(novelId)
                .stream()
                .map(InspirationResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InspirationResponse> listInspirationsByType(Long userId, Long novelId, InspirationType type) {
        validateNovelOwnership(novelId, userId);
        return inspirationRepository.findByNovelIdAndTypeOrderByCreatedAtDesc(novelId, type)
                .stream()
                .map(InspirationResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InspirationResponse> listInspirationsByArchived(Long userId, Long novelId, Boolean archived) {
        validateNovelOwnership(novelId, userId);
        return inspirationRepository.findByNovelIdAndArchivedOrderByCreatedAtDesc(novelId, archived)
                .stream()
                .map(InspirationResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public InspirationResponse getInspiration(Long userId, Long inspirationId) {
        Inspiration inspiration = validateInspirationOwnership(inspirationId, userId);
        return InspirationResponse.fromEntity(inspiration);
    }

    public InspirationResponse createInspiration(Long userId, Long novelId, InspirationCreateRequest request) {
        Novel novel = validateNovelOwnership(novelId, userId);

        Inspiration inspiration = Inspiration.builder()
                .novel(novel)
                .type(request.type() != null ? request.type() : InspirationType.OTHER)
                .source(request.source())
                .title(request.title())
                .content(request.content())
                .tags(request.tags())
                .metadata(request.metadata())
                .imageUrl(request.imageUrl())
                .referenceUrl(request.referenceUrl())
                .archived(false)
                .build();

        Inspiration saved = inspirationRepository.save(inspiration);
        log.info("Inspiration created for novel {}: {} by user {}", novelId, saved.getTitle(), userId);

        return InspirationResponse.fromEntity(saved);
    }

    public InspirationResponse updateInspiration(Long userId, Long inspirationId, InspirationUpdateRequest request) {
        Inspiration inspiration = validateInspirationOwnership(inspirationId, userId);

        if (request.type() != null) inspiration.setType(request.type());
        if (request.source() != null) inspiration.setSource(request.source());
        if (request.title() != null) inspiration.setTitle(request.title());
        if (request.content() != null) inspiration.setContent(request.content());
        if (request.tags() != null) inspiration.setTags(request.tags());
        if (request.metadata() != null) inspiration.setMetadata(request.metadata());
        if (request.imageUrl() != null) inspiration.setImageUrl(request.imageUrl());
        if (request.referenceUrl() != null) inspiration.setReferenceUrl(request.referenceUrl());
        if (request.archived() != null) inspiration.setArchived(request.archived());

        Inspiration updated = inspirationRepository.save(inspiration);
        log.info("Inspiration updated: {} by user {}", inspirationId, userId);
        return InspirationResponse.fromEntity(updated);
    }

    public void deleteInspiration(Long userId, Long inspirationId) {
        validateInspirationOwnership(inspirationId, userId);
        inspirationRepository.deleteById(inspirationId);
        log.info("Inspiration deleted: {} by user {}", inspirationId, userId);
    }
}