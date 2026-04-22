package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.infoboundary.InfoLeakEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InfoLeakEventRepository extends JpaRepository<InfoLeakEvent, Long> {

    List<InfoLeakEvent> findByInfoBoundaryId(Long infoBoundaryId);

    List<InfoLeakEvent> findByLeakedToCharacterId(Long characterId);
}