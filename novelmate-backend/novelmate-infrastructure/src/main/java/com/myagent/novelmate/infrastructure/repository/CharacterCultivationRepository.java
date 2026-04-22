package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.cultivation.CharacterCultivation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CharacterCultivationRepository extends JpaRepository<CharacterCultivation, Long> {

    Optional<CharacterCultivation> findByCharacterId(Long characterId);

    void deleteByCharacterId(Long characterId);
}