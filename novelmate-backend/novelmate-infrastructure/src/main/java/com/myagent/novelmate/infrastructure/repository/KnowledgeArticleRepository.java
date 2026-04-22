package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.knowledge.KnowledgeArticle;
import com.myagent.novelmate.domain.knowledge.KnowledgeArticle.KnowledgeType;
import com.myagent.novelmate.domain.knowledge.KnowledgeArticle.KnowledgeLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KnowledgeArticleRepository extends JpaRepository<KnowledgeArticle, Long> {

    Page<KnowledgeArticle> findByKnowledgeTypeAndIsPublicTrueOrderByViewCountDesc(
        KnowledgeType type, Pageable pageable);

    Page<KnowledgeArticle> findByLevelAndIsPublicTrueOrderByViewCountDesc(
        KnowledgeLevel level, Pageable pageable);

    Page<KnowledgeArticle> findByIsPublicTrueOrderByViewCountDesc(Pageable pageable);

    List<KnowledgeArticle> findByIsPublicTrueOrderByViewCountDesc();

    List<KnowledgeArticle> findByKnowledgeTypeAndIsPublicTrue(KnowledgeType type);

    List<KnowledgeArticle> findByTagsContaining(String tag);
}