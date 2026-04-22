package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.analysis.CharacterArcAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CharacterArcAnalysisRepository extends JpaRepository<CharacterArcAnalysis, Long> {

    Optional<CharacterArcAnalysis> findByCharacterId(Long characterId);

    void deleteByCharacterId(Long characterId);
}