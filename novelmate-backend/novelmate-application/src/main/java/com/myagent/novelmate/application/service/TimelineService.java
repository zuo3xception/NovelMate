package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.plot.*;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.domain.timeline.*;
import com.myagent.novelmate.infrastructure.repository.ChapterRepository;
import com.myagent.novelmate.infrastructure.repository.CharacterRepository;
import com.myagent.novelmate.infrastructure.repository.NovelRepository;
import com.myagent.novelmate.infrastructure.repository.TimelineEventRepository;
import com.myagent.novelmate.infrastructure.repository.TimelineRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class TimelineService {

    private final TimelineRepository timelineRepository;
    private final TimelineEventRepository eventRepository;
    private final NovelRepository novelRepository;
    private final CharacterRepository characterRepository;
    private final ChapterRepository chapterRepository;

    @Transactional(readOnly = true)
    public List<TimelineResponse> listTimelines(Long novelId) {
        return timelineRepository.findByNovelIdOrderByCreatedAtDesc(novelId)
                .stream()
                .map(TimelineResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public TimelineResponse getTimeline(Long timelineId) {
        Timeline timeline = timelineRepository.findById(timelineId)
                .orElseThrow(() -> new ResourceNotFoundException("时间线不存在: " + timelineId));
        return TimelineResponse.fromEntity(timeline);
    }

    public TimelineResponse createTimeline(Long novelId, TimelineCreateRequest request) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        Timeline timeline = Timeline.builder()
                .novel(novel)
                .name(request.name())
                .timelineType(request.timelineType())
                .description(request.description())
                .build();

        // 设置角色关联（仅角色时间线）
        if (request.characterId() != null) {
            Character character = characterRepository.findById(request.characterId())
                    .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + request.characterId()));
            timeline.setCharacter(character);
        }

        Timeline saved = timelineRepository.save(timeline);
        log.info("Timeline created for novel {}: {}", novelId, saved.getName());

        return TimelineResponse.fromEntity(saved);
    }

    public void deleteTimeline(Long timelineId) {
        Timeline timeline = timelineRepository.findById(timelineId)
                .orElseThrow(() -> new ResourceNotFoundException("时间线不存在: " + timelineId));
        timelineRepository.delete(timeline);
        log.info("Timeline deleted: {}", timelineId);
    }

    // 时间事件管理
    @Transactional(readOnly = true)
    public List<TimelineEventResponse> listEvents(Long timelineId) {
        return eventRepository.findByTimelineIdOrderBySortOrder(timelineId)
                .stream()
                .map(TimelineEventResponse::fromEntity)
                .toList();
    }

    public TimelineEventResponse createEvent(Long timelineId, TimelineEventCreateRequest request) {
        Timeline timeline = timelineRepository.findById(timelineId)
                .orElseThrow(() -> new ResourceNotFoundException("时间线不存在: " + timelineId));

        TimelineEvent event = TimelineEvent.builder()
                .timeline(timeline)
                .title(request.title())
                .description(request.description())
                .timeType(request.timeType())
                .absoluteTime(request.absoluteTime())
                .relativeTimeDescription(request.relativeTimeDescription())
                .sortOrder(request.sortOrder() != null ? request.sortOrder() : 0)
                .build();

        // 设置章节关联
        if (request.chapterId() != null) {
            Chapter chapter = chapterRepository.findById(request.chapterId())
                    .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + request.chapterId()));
            event.setChapter(chapter);
        }

        TimelineEvent saved = eventRepository.save(event);
        log.info("TimelineEvent created for timeline {}: {}", timelineId, saved.getTitle());

        return TimelineEventResponse.fromEntity(saved);
    }

    public void deleteEvent(Long eventId) {
        eventRepository.deleteById(eventId);
        log.info("TimelineEvent deleted: {}", eventId);
    }

    // 时间线校验
    @Transactional(readOnly = true)
    public List<String> validateTimeline(Long timelineId) {
        Timeline timeline = timelineRepository.findById(timelineId)
                .orElseThrow(() -> new ResourceNotFoundException("时间线不存在: " + timelineId));

        List<TimelineEvent> events = eventRepository.findByTimelineIdOrderBySortOrder(timelineId);
        List<String> issues = new ArrayList<>();

        for (int i = 0; i < events.size() - 1; i++) {
            TimelineEvent current = events.get(i);
            TimelineEvent next = events.get(i + 1);

            if (current.getTimeType() == TimeType.ABSOLUTE && next.getTimeType() == TimeType.ABSOLUTE) {
                if (current.getAbsoluteTime() != null && next.getAbsoluteTime() != null) {
                    if (current.getAbsoluteTime().isAfter(next.getAbsoluteTime())) {
                        issues.add(String.format("时间顺序错误：%s 晚于 %s", current.getTitle(), next.getTitle()));
                    }
                }
            }
        }

        return issues;
    }

    // 时间线可视化数据
    @Transactional(readOnly = true)
    public List<TimelineEventResponse> getVisualizationData(Long novelId) {
        List<Timeline> timelines = timelineRepository.findByNovelIdOrderByCreatedAtDesc(novelId);
        List<Long> timelineIds = timelines.stream().map(Timeline::getId).toList();

        if (timelineIds.isEmpty()) {
            return List.of();
        }

        return eventRepository.findByTimelineIdIn(timelineIds)
                .stream()
                .map(TimelineEventResponse::fromEntity)
                .toList();
    }
}