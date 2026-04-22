package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.knowledge.LearningPath;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LearningPathRepository extends JpaRepository<LearningPath, Long> {

    List<LearningPath> findAllByOrderByCreatedAtAsc();
}