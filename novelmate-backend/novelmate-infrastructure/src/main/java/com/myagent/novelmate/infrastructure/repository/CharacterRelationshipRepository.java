package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.character.CharacterRelationship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CharacterRelationshipRepository extends JpaRepository<CharacterRelationship, Long> {

    List<CharacterRelationship> findByCharacterId(Long characterId);

    List<CharacterRelationship> findByRelatedCharacterId(Long relatedCharacterId);

    void deleteByCharacterId(Long characterId);
}