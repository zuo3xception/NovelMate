package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.knowledge.CaseStudy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CaseStudyRepository extends JpaRepository<CaseStudy, Long> {

    Page<CaseStudy> findByGenreOrderByEducationalValueDesc(String genre, Pageable pageable);

    Page<CaseStudy> findByAnalysisTypeOrderByEducationalValueDesc(String analysisType, Pageable pageable);

    Page<CaseStudy> findByDifficultyLevelOrderByEducationalValueDesc(String difficultyLevel, Pageable pageable);

    Page<CaseStudy> findAllByOrderByEducationalValueDesc(Pageable pageable);

    List<CaseStudy> findByGenre(String genre);

    List<CaseStudy> findByAnalysisType(String analysisType);
}