package com.myagent.novelmate.interfaces.controller;

import com.myagent.novelmate.application.dto.plot.*;
import com.myagent.novelmate.application.service.TimelineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/novels/{novelId}/timelines")
@RequiredArgsConstructor
public class TimelineController {

    private final TimelineService timelineService;

    @GetMapping
    public ResponseEntity<List<TimelineResponse>> listTimelines(@PathVariable Long novelId) {
        return ResponseEntity.ok(timelineService.listTimelines(novelId));
    }

    @GetMapping("/visualize")
    public ResponseEntity<List<TimelineEventResponse>> getVisualizationData(@PathVariable Long novelId) {
        return ResponseEntity.ok(timelineService.getVisualizationData(novelId));
    }

    @GetMapping("/{timelineId}")
    public ResponseEntity<TimelineResponse> getTimeline(@PathVariable Long timelineId) {
        return ResponseEntity.ok(timelineService.getTimeline(timelineId));
    }

    @PostMapping
    public ResponseEntity<TimelineResponse> createTimeline(
            @PathVariable Long novelId,
            @Valid @RequestBody TimelineCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(timelineService.createTimeline(novelId, request));
    }

    @DeleteMapping("/{timelineId}")
    public ResponseEntity<Void> deleteTimeline(@PathVariable Long timelineId) {
        timelineService.deleteTimeline(timelineId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{timelineId}/events")
    public ResponseEntity<List<TimelineEventResponse>> listEvents(@PathVariable Long timelineId) {
        return ResponseEntity.ok(timelineService.listEvents(timelineId));
    }

    @PostMapping("/{timelineId}/events")
    public ResponseEntity<TimelineEventResponse> createEvent(
            @PathVariable Long timelineId,
            @Valid @RequestBody TimelineEventCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(timelineService.createEvent(timelineId, request));
    }

    @DeleteMapping("/{timelineId}/events/{eventId}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long eventId) {
        timelineService.deleteEvent(eventId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{timelineId}/validate")
    public ResponseEntity<List<String>> validateTimeline(@PathVariable Long timelineId) {
        return ResponseEntity.ok(timelineService.validateTimeline(timelineId));
    }
}