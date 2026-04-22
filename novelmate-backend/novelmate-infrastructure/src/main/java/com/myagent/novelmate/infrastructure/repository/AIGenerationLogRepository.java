package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.ai.AIGenerationLog;
import com.myagent.novelmate.domain.ai.AiGenerationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface AIGenerationLogRepository extends JpaRepository<AIGenerationLog, Long> {

    List<AIGenerationLog> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<AIGenerationLog> findByChapterIdOrderByCreatedAtDesc(Long chapterId);

    List<AIGenerationLog> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    List<AIGenerationLog> findByGenerationTypeOrderByCreatedAtDesc(AiGenerationType type);

    @Query("SELECT g FROM AIGenerationLog g WHERE g.generationType = :type AND g.createdAt >= :startDate ORDER BY g.createdAt DESC")
    List<AIGenerationLog> findByTypeAndDateRange(@Param("type") AiGenerationType type, @Param("startDate") Instant startDate);
}