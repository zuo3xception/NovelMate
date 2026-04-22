package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.interest.CharacterInterest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterestRepository extends JpaRepository<CharacterInterest, Long> {

    List<CharacterInterest> findByCharacterIdOrderByPriorityDesc(Long characterId);

    List<CharacterInterest> findByCharacterIdIn(List<Long> characterIds);
}