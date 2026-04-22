package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.conflict.ConflictParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConflictParticipantRepository extends JpaRepository<ConflictParticipant, Long> {

    List<ConflictParticipant> findByConflictId(Long conflictId);

    List<ConflictParticipant> findByConflictIdIn(List<Long> conflictIds);

    void deleteByConflictId(Long conflictId);
}