package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.ai.QualityEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QualityEvaluationRepository extends JpaRepository<QualityEvaluation, Long> {

    List<QualityEvaluation> findByChapterIdOrderByCreatedAtDesc(Long chapterId);

    Optional<QualityEvaluation> findFirstByChapterIdOrderByCreatedAtDesc(Long chapterId);

    List<QualityEvaluation> findByUserIdOrderByCreatedAtDesc(Long userId);
}