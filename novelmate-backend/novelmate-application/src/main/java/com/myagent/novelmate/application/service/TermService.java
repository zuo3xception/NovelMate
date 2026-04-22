package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.knowledge.*;
import com.myagent.novelmate.common.exception.DuplicateResourceException;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.common.util.JsonUtils;
import com.myagent.novelmate.domain.knowledge.TermDefinition;
import com.myagent.novelmate.infrastructure.repository.TermDefinitionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class TermService {

    private final TermDefinitionRepository termRepository;

    @Cacheable(value = "terms", key = "#term")
    @Transactional(readOnly = true)
    public TermDefinitionResponse getTerm(String term) {
        TermDefinition definition = termRepository.findByTermIgnoreCase(term)
            .orElseThrow(() -> new ResourceNotFoundException("术语不存在: " + term));
        return TermDefinitionResponse.fromEntity(definition);
    }

    @Transactional(readOnly = true)
    public List<TermDefinitionResponse> searchTerms(String query) {
        return termRepository.findByTermContainingIgnoreCase(query)
            .stream()
            .map(TermDefinitionResponse::fromEntity)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<TermDefinitionResponse> getTermsByCategory(String category) {
        return termRepository.findByCategoryOrderByTerm(category)
            .stream()
            .map(TermDefinitionResponse::fromEntity)
            .toList();
    }

    @Cacheable(value = "terms-all", key = "'all'")
    @Transactional(readOnly = true)
    public List<TermDefinitionResponse> getAllTerms() {
        return termRepository.findAllByOrderByTermAsc()
            .stream()
            .map(TermDefinitionResponse::fromEntity)
            .toList();
    }

    @Cacheable(value = "term-categories", key = "'all'")
    @Transactional(readOnly = true)
    public List<String> getAllCategories() {
        return List.of("角色", "情节", "技巧", "设定", "流派", "风格", "结构");
    }

    public TermDefinitionResponse createTerm(TermCreateRequest request) {
        if (termRepository.existsByTermIgnoreCase(request.term())) {
            throw new DuplicateResourceException("术语已存在: " + request.term());
        }

        TermDefinition term = TermDefinition.builder()
            .term(request.term())
            .definition(request.definition())
            .example(request.example())
            .relatedTerms(toJsonArray(request.relatedTerms()))
            .category(request.category())
            .build();

        term = termRepository.save(term);
        log.info("Term created: {}", term.getTerm());
        return TermDefinitionResponse.fromEntity(term);
    }

    public TermDefinitionResponse updateTerm(String termStr, String definition, String example, List<String> relatedTerms) {
        TermDefinition term = termRepository.findByTermIgnoreCase(termStr)
            .orElseThrow(() -> new ResourceNotFoundException("术语不存在: " + termStr));

        if (definition != null) term.setDefinition(definition);
        if (example != null) term.setExample(example);
        if (relatedTerms != null) term.setRelatedTerms(toJsonArray(relatedTerms));

        term = termRepository.save(term);
        log.info("Term updated: {}", term.getTerm());
        return TermDefinitionResponse.fromEntity(term);
    }

    private String toJsonArray(List<String> list) {
        return JsonUtils.toJsonArray(list);
    }
}