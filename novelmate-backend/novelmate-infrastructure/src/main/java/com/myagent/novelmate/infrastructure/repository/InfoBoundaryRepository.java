package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.infoboundary.CharacterInfoBoundary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InfoBoundaryRepository extends JpaRepository<CharacterInfoBoundary, Long> {

    List<CharacterInfoBoundary> findByCharacterIdOrderByCreatedAtDesc(Long characterId);

    List<CharacterInfoBoundary> findByCharacterIdIn(List<Long> characterIds);
}