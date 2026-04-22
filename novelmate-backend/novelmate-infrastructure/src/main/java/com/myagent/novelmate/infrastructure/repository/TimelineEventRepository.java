package com.myagent.novelmate.infrastructure.repository;

import com.myagent.novelmate.domain.timeline.TimelineEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TimelineEventRepository extends JpaRepository<TimelineEvent, Long> {

    List<TimelineEvent> findByTimelineIdOrderBySortOrder(Long timelineId);

    List<TimelineEvent> findByTimelineIdIn(List<Long> timelineIds);
}