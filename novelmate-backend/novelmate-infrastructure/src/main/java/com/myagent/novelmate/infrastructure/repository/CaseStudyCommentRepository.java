package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.knowledge.CaseStudyComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CaseStudyCommentRepository extends JpaRepository<CaseStudyComment, Long> {

    List<CaseStudyComment> findByCaseStudyIdOrderByCreatedAtDesc(Long caseStudyId);

    List<CaseStudyComment> findByUserIdOrderByCreatedAtDesc(Long userId);
}