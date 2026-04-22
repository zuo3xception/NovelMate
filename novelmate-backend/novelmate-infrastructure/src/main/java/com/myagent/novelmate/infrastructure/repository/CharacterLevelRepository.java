package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.level.CharacterLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CharacterLevelRepository extends JpaRepository<CharacterLevel, Long> {

    Optional<CharacterLevel> findByCharacterId(Long characterId);

    Optional<CharacterLevel> findByCharacterIdAndLevelSystemId(Long characterId, Long levelSystemId);

    List<CharacterLevel> findByLevelSystemId(Long levelSystemId);

    List<CharacterLevel> findByCharacterIdIn(List<Long> characterIds);

    void deleteByCharacterId(Long characterId);

    void deleteByCharacterIdAndLevelSystemId(Long characterId, Long levelSystemId);
}