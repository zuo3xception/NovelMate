package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.worldrule.WorldRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorldRuleRepository extends JpaRepository<WorldRule, Long> {

    List<WorldRule> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    List<WorldRule> findByNovelIdAndRuleType(Long novelId, String ruleType);
}