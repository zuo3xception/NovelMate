package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.interest.CharacterInterestRelation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterestRelationRepository extends JpaRepository<CharacterInterestRelation, Long> {

    List<CharacterInterestRelation> findByCharacter1Id(Long characterId);

    List<CharacterInterestRelation> findByCharacter2Id(Long characterId);

    List<CharacterInterestRelation> findByCharacter1IdOrCharacter2Id(Long character1Id, Long character2Id);

    List<CharacterInterestRelation> findByConflictId(Long conflictId);
}