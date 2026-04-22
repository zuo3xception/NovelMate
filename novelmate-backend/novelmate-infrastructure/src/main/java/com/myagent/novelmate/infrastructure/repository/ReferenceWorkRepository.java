package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.ai.ReferenceWork;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReferenceWorkRepository extends JpaRepository<ReferenceWork, Long> {

    List<ReferenceWork> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<ReferenceWork> findByUserIdAndGenre(Long userId, String genre);

    List<ReferenceWork> findByUserIdAndIsPublicTrue(Long userId);

    List<ReferenceWork> findByGenre(String genre);

    List<ReferenceWork> findByIsPublicTrueOrderByCreatedAtDesc();
}