package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.system.*;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.domain.system.SystemAttribute;
import com.myagent.novelmate.infrastructure.repository.NovelRepository;
import com.myagent.novelmate.infrastructure.repository.SystemAttributeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class SystemAttributeService {

    private final SystemAttributeRepository attributeRepository;
    private final NovelRepository novelRepository;

    @Transactional(readOnly = true)
    public List<SystemAttributeResponse> listAttributes(Long novelId) {
        return attributeRepository.findByNovelIdOrderByCreatedAtDesc(novelId)
                .stream()
                .map(SystemAttributeResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public SystemAttributeResponse getAttribute(Long attributeId) {
        SystemAttribute attribute = attributeRepository.findById(attributeId)
                .orElseThrow(() -> new ResourceNotFoundException("数值属性不存在: " + attributeId));
        return SystemAttributeResponse.fromEntity(attribute);
    }

    public SystemAttributeResponse createAttribute(Long novelId, SystemAttributeCreateRequest request) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        SystemAttribute attribute = SystemAttribute.builder()
                .novel(novel)
                .name(request.name())
                .description(request.description())
                .baseValue(request.baseValue() != null ? request.baseValue() : BigDecimal.ZERO)
                .maxValue(request.maxValue())
                .growthFormula(request.growthFormula())
                .displayUnit(request.displayUnit())
                .build();

        SystemAttribute saved = attributeRepository.save(attribute);
        log.info("SystemAttribute created for novel {}: {}", novelId, saved.getName());

        return SystemAttributeResponse.fromEntity(saved);
    }

    public SystemAttributeResponse updateAttribute(Long attributeId, SystemAttributeUpdateRequest request) {
        SystemAttribute attribute = attributeRepository.findById(attributeId)
                .orElseThrow(() -> new ResourceNotFoundException("数值属性不存在: " + attributeId));

        if (request.name() != null) attribute.setName(request.name());
        if (request.description() != null) attribute.setDescription(request.description());
        if (request.baseValue() != null) attribute.setBaseValue(request.baseValue());
        if (request.maxValue() != null) attribute.setMaxValue(request.maxValue());
        if (request.growthFormula() != null) attribute.setGrowthFormula(request.growthFormula());
        if (request.displayUnit() != null) attribute.setDisplayUnit(request.displayUnit());

        SystemAttribute updated = attributeRepository.save(attribute);
        return SystemAttributeResponse.fromEntity(updated);
    }

    public void deleteAttribute(Long attributeId) {
        SystemAttribute attribute = attributeRepository.findById(attributeId)
                .orElseThrow(() -> new ResourceNotFoundException("数值属性不存在: " + attributeId));
        attributeRepository.delete(attribute);
        log.info("SystemAttribute deleted: {}", attributeId);
    }
}