package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.level.LevelDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LevelDefinitionRepository extends JpaRepository<LevelDefinition, Long> {

    List<LevelDefinition> findByLevelSystemIdOrderByLevelOrderAsc(Long levelSystemId);

    Optional<LevelDefinition> findByLevelSystemIdAndLevelOrder(Long levelSystemId, Integer levelOrder);

    LevelDefinition findFirstByLevelSystemIdOrderByLevelOrderAsc(Long levelSystemId);

    void deleteByLevelSystemId(Long levelSystemId);
}