package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.system.CharacterStat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CharacterStatRepository extends JpaRepository<CharacterStat, Long> {

    List<CharacterStat> findByCharacterId(Long characterId);

    Optional<CharacterStat> findByCharacterIdAndAttributeId(Long characterId, Long attributeId);

    void deleteByCharacterIdAndAttributeId(Long characterId, Long attributeId);
}