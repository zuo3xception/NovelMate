package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.knowledge.WritingTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WritingTemplateRepository extends JpaRepository<WritingTemplate, Long> {

    Page<WritingTemplate> findByCategoryAndIsPublicTrueOrderByPopularityDesc(
        String category, Pageable pageable);

    Page<WritingTemplate> findByGenreAndIsPublicTrueOrderByPopularityDesc(
        String genre, Pageable pageable);

    Page<WritingTemplate> findByDifficultyAndIsPublicTrueOrderByPopularityDesc(
        String difficulty, Pageable pageable);

    Page<WritingTemplate> findByIsPublicTrueOrderByPopularityDesc(Pageable pageable);

    List<WritingTemplate> findByIsPublicTrueOrderByPopularityDesc();

    @Query("SELECT t FROM WritingTemplate t WHERE t.isPublic = true AND " +
           "(LOWER(t.name) LIKE LOWER(:keywords) OR LOWER(t.description) LIKE LOWER(:keywords))")
    List<WritingTemplate> searchByKeywords(@Param("keywords") String keywords);

    List<WritingTemplate> findByCreatedBy(Long createdBy);
}