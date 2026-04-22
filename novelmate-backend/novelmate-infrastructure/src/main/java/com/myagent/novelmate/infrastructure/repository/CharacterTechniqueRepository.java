package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.cultivation.CharacterTechnique;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CharacterTechniqueRepository extends JpaRepository<CharacterTechnique, Long> {

    List<CharacterTechnique> findByCharacterIdOrderByIsPrimaryDescMasteryLevelDesc(Long characterId);

    Optional<CharacterTechnique> findByCharacterIdAndTechniqueId(Long characterId, Long techniqueId);

    List<CharacterTechnique> findByCharacterIdAndIsPrimaryTrue(Long characterId);

    void deleteByCharacterId(Long characterId);
}