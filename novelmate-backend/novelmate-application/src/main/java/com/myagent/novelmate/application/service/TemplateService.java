package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.knowledge.*;
import com.myagent.novelmate.application.dto.response.PageResponse;
import com.myagent.novelmate.common.exception.DuplicateResourceException;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.common.util.JsonUtils;
import com.myagent.novelmate.domain.knowledge.WritingTemplate;
import com.myagent.novelmate.domain.knowledge.UserTemplateCollection;
import com.myagent.novelmate.infrastructure.repository.WritingTemplateRepository;
import com.myagent.novelmate.infrastructure.repository.UserTemplateCollectionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class TemplateService {

    private final WritingTemplateRepository templateRepository;
    private final UserTemplateCollectionRepository collectionRepository;

    public WritingTemplateResponse createTemplate(Long userId, WritingTemplateCreateRequest request) {
        WritingTemplate template = WritingTemplate.builder()
            .name(request.name())
            .category(request.category())
            .genre(request.genre())
            .description(request.description())
            .templateStructure(JsonUtils.toJsonString(request.templateStructure()))
            .usageGuide(request.usageGuide())
            .example(request.example())
            .tips(JsonUtils.toJsonArray(request.tips()))
            .difficulty(request.difficulty() != null ? request.difficulty() : "intermediate")
            .estimatedTime(request.estimatedTime())
            .createdBy(userId)
            .isPublic(true)
            .popularity(0)
            .build();

        template = templateRepository.save(template);
        log.info("Template created: {} by user {}", template.getName(), userId);
        return WritingTemplateResponse.fromEntity(template);
    }

    @Transactional(readOnly = true)
    public PageResponse<WritingTemplateResponse> getTemplates(
        String category,
        String genre,
        String difficulty,
        int page,
        int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<WritingTemplate> pageResult;

        if (category != null) {
            pageResult = templateRepository.findByCategoryAndIsPublicTrueOrderByPopularityDesc(category, pageable);
        } else if (genre != null) {
            pageResult = templateRepository.findByGenreAndIsPublicTrueOrderByPopularityDesc(genre, pageable);
        } else if (difficulty != null) {
            pageResult = templateRepository.findByDifficultyAndIsPublicTrueOrderByPopularityDesc(difficulty, pageable);
        } else {
            pageResult = templateRepository.findByIsPublicTrueOrderByPopularityDesc(pageable);
        }

        List<WritingTemplateResponse> content = pageResult.getContent()
            .stream()
            .map(WritingTemplateResponse::fromEntity)
            .toList();

        return PageResponse.of(content, pageResult.getNumber(), pageResult.getSize(), pageResult.getTotalElements());
    }

    @Transactional(readOnly = true)
    public WritingTemplateResponse getTemplateById(Long templateId) {
        WritingTemplate template = templateRepository.findById(templateId)
            .orElseThrow(() -> new ResourceNotFoundException("模板不存在: " + templateId));
        return WritingTemplateResponse.fromEntity(template);
    }

    /**
     * 增加模板使用热度
     */
    public void incrementPopularity(Long templateId) {
        templateRepository.findById(templateId).ifPresent(template -> {
            template.setPopularity(template.getPopularity() + 1);
            templateRepository.save(template);
        });
    }

    @Transactional(readOnly = true)
    public List<WritingTemplateResponse> searchTemplates(String keywords) {
        return templateRepository.searchByKeywords(keywords)
            .stream()
            .map(WritingTemplateResponse::fromEntity)
            .toList();
    }

    public UserTemplateCollectionResponse addToCollection(Long userId, Long templateId, String notes) {
        if (collectionRepository.existsByUserIdAndTemplateId(userId, templateId)) {
            throw new DuplicateResourceException("模板已在收藏中");
        }

        WritingTemplate template = templateRepository.findById(templateId)
            .orElseThrow(() -> new ResourceNotFoundException("模板不存在: " + templateId));

        UserTemplateCollection collection = UserTemplateCollection.builder()
            .userId(userId)
            .templateId(templateId)
            .notes(notes)
            .build();

        collection = collectionRepository.save(collection);
        log.info("Template {} added to collection by user {}", templateId, userId);
        return UserTemplateCollectionResponse.fromEntity(collection);
    }

    @Transactional(readOnly = true)
    public List<UserTemplateCollectionResponse> getUserCollections(Long userId) {
        return collectionRepository.findByUserIdOrderByCreatedAtDesc(userId)
            .stream()
            .map(UserTemplateCollectionResponse::fromEntity)
            .toList();
    }

    public void removeFromCollection(Long userId, Long templateId) {
        if (!collectionRepository.existsByUserIdAndTemplateId(userId, templateId)) {
            throw new ResourceNotFoundException("收藏不存在");
        }
        collectionRepository.deleteByUserIdAndTemplateId(userId, templateId);
        log.info("Template {} removed from collection by user {}", templateId, userId);
    }
}