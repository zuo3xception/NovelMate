package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.analysis.ChapterInstantAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChapterInstantAnalysisRepository extends JpaRepository<ChapterInstantAnalysis, Long> {

    Optional<ChapterInstantAnalysis> findByChapterId(Long chapterId);

    void deleteByChapterId(Long chapterId);
}