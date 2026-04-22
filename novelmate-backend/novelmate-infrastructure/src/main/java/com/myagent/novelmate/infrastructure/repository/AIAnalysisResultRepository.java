package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.analysis.AIAnalysisResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AIAnalysisResultRepository extends JpaRepository<AIAnalysisResult, Long> {

    List<AIAnalysisResult> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    List<AIAnalysisResult> findByNovelIdAndAnalysisTypeOrderByCreatedAtDesc(Long novelId, String analysisType);

    List<AIAnalysisResult> findByChapterIdOrderByCreatedAtDesc(Long chapterId);
}