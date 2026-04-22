package com.myagent.novelmate.application.service;

import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.infrastructure.repository.ChapterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class AutoSaveService {

    private final ChapterRepository chapterRepository;

    private final Map<Long, PendingContent> pendingChanges = new ConcurrentHashMap<>();

    public void registerPendingContent(Long chapterId, String content, Long userId) {
        pendingChanges.put(chapterId, new PendingContent(content, userId, Instant.now()));
        log.debug("Pending content registered for chapter: {}", chapterId);
    }

    public PendingContent getPendingContent(Long chapterId) {
        return pendingChanges.get(chapterId);
    }

    public void clearPendingContent(Long chapterId) {
        pendingChanges.remove(chapterId);
        log.debug("Pending content cleared for chapter: {}", chapterId);
    }

    @Scheduled(fixedRate = 30000)
    public void autoSavePendingChanges() {
        Instant threshold = Instant.now().minusSeconds(30);

        // Create a snapshot of entries to process to avoid concurrent modification
        Map<Long, PendingContent> toProcess = new ConcurrentHashMap<>();
        pendingChanges.forEach((chapterId, pending) -> {
            if (pending.timestamp().isBefore(threshold)) {
                toProcess.put(chapterId, pending);
            }
        });

        toProcess.forEach((chapterId, pending) -> {
            try {
                autoSaveChapter(chapterId, pending);
                pendingChanges.remove(chapterId);
                log.info("Auto-saved chapter: {}", chapterId);
            } catch (Exception e) {
                log.error("Auto-save failed for chapter: {}", chapterId, e);
            }
        });
    }

    private void autoSaveChapter(Long chapterId, PendingContent pending) {
        Chapter chapter = chapterRepository.findById(chapterId).orElse(null);
        if (chapter == null) {
            log.warn("Chapter not found for auto-save: {}", chapterId);
            return;
        }

        if (pending.content != null && !pending.content.equals(chapter.getContent())) {
            chapter.setContent(pending.content);
            chapter.updateWordCount();
            chapterRepository.save(chapter);

            if (chapter.getNovel() != null) {
                log.debug("Novel word count update triggered for novel: {}", chapter.getNovel().getId());
            }

            log.info("Auto-save completed for chapter: {} ({} chars)", chapterId, pending.content.length());
        }
    }

    public int getPendingChangesCount() {
        return pendingChanges.size();
    }

    public record PendingContent(String content, Long userId, Instant timestamp) {}
}