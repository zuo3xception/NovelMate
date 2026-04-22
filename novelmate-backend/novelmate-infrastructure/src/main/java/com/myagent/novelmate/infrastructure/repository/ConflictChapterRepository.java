package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.conflict.ConflictChapter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConflictChapterRepository extends JpaRepository<ConflictChapter, Long> {

    List<ConflictChapter> findByConflictIdOrderByPhase(Long conflictId);

    List<ConflictChapter> findByConflictIdIn(List<Long> conflictIds);

    void deleteByConflictId(Long conflictId);
}