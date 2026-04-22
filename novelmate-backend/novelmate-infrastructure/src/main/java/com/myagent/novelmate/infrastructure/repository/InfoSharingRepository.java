package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.infoboundary.InfoSharing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InfoSharingRepository extends JpaRepository<InfoSharing, Long> {

    List<InfoSharing> findByFromCharacterId(Long fromCharacterId);

    List<InfoSharing> findByToCharacterId(Long toCharacterId);

    List<InfoSharing> findByInfoBoundaryId(Long infoBoundaryId);

    List<InfoSharing> findByFromCharacterIdAndToCharacterId(Long fromId, Long toId);
}