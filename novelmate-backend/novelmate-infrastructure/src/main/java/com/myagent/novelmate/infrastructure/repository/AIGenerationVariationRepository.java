package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.ai.AIGenerationVariation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AIGenerationVariationRepository extends JpaRepository<AIGenerationVariation, Long> {

    List<AIGenerationVariation> findByChapterIdOrderByCreatedAtDesc(Long chapterId);

    List<AIGenerationVariation> findByChapterIdAndIsAppliedTrue(Long chapterId);
}