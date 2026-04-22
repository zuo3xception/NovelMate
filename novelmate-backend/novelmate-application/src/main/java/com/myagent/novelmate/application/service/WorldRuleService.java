package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.system.*;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.domain.worldrule.WorldRule;
import com.myagent.novelmate.infrastructure.repository.NovelRepository;
import com.myagent.novelmate.infrastructure.repository.WorldRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class WorldRuleService {

    private final WorldRuleRepository worldRuleRepository;
    private final NovelRepository novelRepository;

    @Transactional(readOnly = true)
    public List<WorldRuleResponse> listWorldRules(Long novelId) {
        return worldRuleRepository.findByNovelIdOrderByCreatedAtDesc(novelId)
                .stream()
                .map(WorldRuleResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<WorldRuleResponse> listWorldRulesByType(Long novelId, String ruleType) {
        return worldRuleRepository.findByNovelIdAndRuleType(novelId, ruleType)
                .stream()
                .map(WorldRuleResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public WorldRuleResponse getWorldRule(Long ruleId) {
        WorldRule rule = worldRuleRepository.findById(ruleId)
                .orElseThrow(() -> new ResourceNotFoundException("天道规则不存在: " + ruleId));
        return WorldRuleResponse.fromEntity(rule);
    }

    public WorldRuleResponse createWorldRule(Long novelId, WorldRuleCreateRequest request) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        WorldRule rule = WorldRule.builder()
                .novel(novel)
                .ruleName(request.ruleName())
                .ruleType(request.ruleType())
                .description(request.description())
                .constraints(request.constraints())
                .violationConsequences(request.violationConsequences())
                .build();

        WorldRule saved = worldRuleRepository.save(rule);
        log.info("WorldRule created for novel {}: {}", novelId, saved.getRuleName());

        return WorldRuleResponse.fromEntity(saved);
    }

    public WorldRuleResponse updateWorldRule(Long ruleId, WorldRuleUpdateRequest request) {
        WorldRule rule = worldRuleRepository.findById(ruleId)
                .orElseThrow(() -> new ResourceNotFoundException("天道规则不存在: " + ruleId));

        if (request.ruleName() != null) rule.setRuleName(request.ruleName());
        if (request.ruleType() != null) rule.setRuleType(request.ruleType());
        if (request.description() != null) rule.setDescription(request.description());
        if (request.constraints() != null) rule.setConstraints(request.constraints());
        if (request.violationConsequences() != null) rule.setViolationConsequences(request.violationConsequences());

        WorldRule updated = worldRuleRepository.save(rule);
        return WorldRuleResponse.fromEntity(updated);
    }

    public void deleteWorldRule(Long ruleId) {
        WorldRule rule = worldRuleRepository.findById(ruleId)
                .orElseThrow(() -> new ResourceNotFoundException("天道规则不存在: " + ruleId));
        worldRuleRepository.delete(rule);
        log.info("WorldRule deleted: {}", ruleId);
    }
}