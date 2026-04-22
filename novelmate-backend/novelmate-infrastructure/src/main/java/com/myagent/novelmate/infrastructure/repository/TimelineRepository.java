package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.timeline.Timeline;
import com.myagent.novelmate.domain.timeline.TimelineType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TimelineRepository extends JpaRepository<Timeline, Long> {

    List<Timeline> findByNovelIdOrderByCreatedAtDesc(Long novelId);

    List<Timeline> findByNovelIdAndTimelineType(Long novelId, TimelineType type);

    List<Timeline> findByCharacterIdIn(List<Long> characterIds);
}