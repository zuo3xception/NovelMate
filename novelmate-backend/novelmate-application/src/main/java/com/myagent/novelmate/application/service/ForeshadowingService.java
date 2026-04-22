package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.plot.*;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.foreshadowing.*;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.infrastructure.repository.ChapterRepository;
import com.myagent.novelmate.infrastructure.repository.ForeshadowingRepository;
import com.myagent.novelmate.infrastructure.repository.NovelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ForeshadowingService {

    private final ForeshadowingRepository foreshadowingRepository;
    private final NovelRepository novelRepository;
    private final ChapterRepository chapterRepository;

    @Transactional(readOnly = true)
    public List<ForeshadowingResponse> listForeshadowings(Long novelId) {
        return foreshadowingRepository.findByNovelIdOrderByCreatedAtDesc(novelId)
                .stream()
                .map(ForeshadowingResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ForeshadowingResponse> listForeshadowingsByStatus(Long novelId, ForeshadowingStatus status) {
        return foreshadowingRepository.findByNovelIdAndStatusOrderByCreatedAtDesc(novelId, status)
                .stream()
                .map(ForeshadowingResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ForeshadowingResponse getForeshadowing(Long foreshadowingId) {
        Foreshadowing fw = foreshadowingRepository.findById(foreshadowingId)
                .orElseThrow(() -> new ResourceNotFoundException("伏笔不存在: " + foreshadowingId));
        return ForeshadowingResponse.fromEntity(fw);
    }

    public ForeshadowingResponse createForeshadowing(Long novelId, ForeshadowingCreateRequest request) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        Foreshadowing fw = Foreshadowing.builder()
                .novel(novel)
                .name(request.name())
                .foreshadowingType(request.foreshadowingType())
                .content(request.content())
                .status(request.status() != null ? request.status() : ForeshadowingStatus.PENDING)
                .importance(request.importance() != null ? request.importance() : ImportanceLevel.MEDIUM)
                .reminderThresholdChapter(request.reminderThresholdChapter())
                .notes(request.notes())
                .build();

        // 设置章节关联
        if (request.plantedChapterId() != null) {
            Chapter chapter = chapterRepository.findById(request.plantedChapterId())
                    .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + request.plantedChapterId()));
            fw.setPlantedChapter(chapter);
        }
        if (request.expectedRevealChapterId() != null) {
            Chapter chapter = chapterRepository.findById(request.expectedRevealChapterId())
                    .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + request.expectedRevealChapterId()));
            fw.setExpectedRevealChapter(chapter);
        }

        Foreshadowing saved = foreshadowingRepository.save(fw);
        log.info("Foreshadowing created for novel {}: {}", novelId, saved.getName());

        return ForeshadowingResponse.fromEntity(saved);
    }

    public ForeshadowingResponse updateForeshadowing(Long foreshadowingId, ForeshadowingUpdateRequest request) {
        Foreshadowing fw = foreshadowingRepository.findById(foreshadowingId)
                .orElseThrow(() -> new ResourceNotFoundException("伏笔不存在: " + foreshadowingId));

        if (request.name() != null) fw.setName(request.name());
        if (request.foreshadowingType() != null) fw.setForeshadowingType(request.foreshadowingType());
        if (request.content() != null) fw.setContent(request.content());
        if (request.status() != null) fw.setStatus(request.status());
        if (request.importance() != null) fw.setImportance(request.importance());
        if (request.reminderThresholdChapter() != null) fw.setReminderThresholdChapter(request.reminderThresholdChapter());
        if (request.notes() != null) fw.setNotes(request.notes());

        // 更新章节关联
        if (request.plantedChapterId() != null) {
            Chapter chapter = chapterRepository.findById(request.plantedChapterId())
                    .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + request.plantedChapterId()));
            fw.setPlantedChapter(chapter);
        }
        if (request.expectedRevealChapterId() != null) {
            Chapter chapter = chapterRepository.findById(request.expectedRevealChapterId())
                    .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + request.expectedRevealChapterId()));
            fw.setExpectedRevealChapter(chapter);
        }
        if (request.actualRevealChapterId() != null) {
            Chapter chapter = chapterRepository.findById(request.actualRevealChapterId())
                    .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + request.actualRevealChapterId()));
            fw.setActualRevealChapter(chapter);
        }

        Foreshadowing updated = foreshadowingRepository.save(fw);
        return ForeshadowingResponse.fromEntity(updated);
    }

    public void deleteForeshadowing(Long foreshadowingId) {
        Foreshadowing fw = foreshadowingRepository.findById(foreshadowingId)
                .orElseThrow(() -> new ResourceNotFoundException("伏笔不存在: " + foreshadowingId));
        foreshadowingRepository.delete(fw);
        log.info("Foreshadowing deleted: {}", foreshadowingId);
    }

    // 埋设伏笔
    public ForeshadowingResponse plantForeshadowing(Long foreshadowingId, Long chapterId) {
        Foreshadowing fw = foreshadowingRepository.findById(foreshadowingId)
                .orElseThrow(() -> new ResourceNotFoundException("伏笔不存在: " + foreshadowingId));

        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        fw.setStatus(ForeshadowingStatus.PLANTED);
        fw.setPlantedChapter(chapter);

        Foreshadowing updated = foreshadowingRepository.save(fw);
        log.info("Foreshadowing planted: {} in chapter {}", foreshadowingId, chapterId);

        return ForeshadowingResponse.fromEntity(updated);
    }

    // 揭示伏笔
    public ForeshadowingResponse revealForeshadowing(Long foreshadowingId, Long chapterId) {
        Foreshadowing fw = foreshadowingRepository.findById(foreshadowingId)
                .orElseThrow(() -> new ResourceNotFoundException("伏笔不存在: " + foreshadowingId));

        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        fw.setStatus(ForeshadowingStatus.REVEALED);
        fw.setActualRevealChapter(chapter);

        Foreshadowing updated = foreshadowingRepository.save(fw);
        log.info("Foreshadowing revealed: {} in chapter {}", foreshadowingId, chapterId);

        return ForeshadowingResponse.fromEntity(updated);
    }

    // 获取伏笔矩阵
    @Transactional(readOnly = true)
    public ForeshadowingMatrixResponse getForeshadowingMatrix(Long novelId) {
        List<Foreshadowing> foreshadowings = foreshadowingRepository.findByNovelIdOrderByImportanceDesc(novelId);

        List<ForeshadowingMatrixResponse.ForeshadowingMatrixItem> items = foreshadowings.stream()
                .map(fw -> new ForeshadowingMatrixResponse.ForeshadowingMatrixItem(
                        fw.getId(),
                        fw.getName(),
                        fw.getForeshadowingType(),
                        fw.getStatus(),
                        fw.getImportance(),
                        fw.getPlantedChapter() != null ? fw.getPlantedChapter().getTitle() : null,
                        fw.getExpectedRevealChapter() != null ? fw.getExpectedRevealChapter().getTitle() : null,
                        fw.getActualRevealChapter() != null ? fw.getActualRevealChapter().getTitle() : null,
                        false // TODO: 实现逾期检测
                ))
                .collect(Collectors.toList());

        Map<String, Integer> summary = new HashMap<>();
        summary.put("pending", (int) foreshadowings.stream().filter(f -> f.getStatus() == ForeshadowingStatus.PENDING).count());
        summary.put("planted", (int) foreshadowings.stream().filter(f -> f.getStatus() == ForeshadowingStatus.PLANTED).count());
        summary.put("revealed", (int) foreshadowings.stream().filter(f -> f.getStatus() == ForeshadowingStatus.REVEALED).count());
        summary.put("abandoned", (int) foreshadowings.stream().filter(f -> f.getStatus() == ForeshadowingStatus.ABANDONED).count());

        return new ForeshadowingMatrixResponse(novelId, items, summary);
    }

    // 检测未揭示的伏笔
    @Transactional(readOnly = true)
    public List<ForeshadowingResponse> detectUnrevealedForeshadowings(Long novelId) {
        return foreshadowingRepository.findByNovelIdAndStatusOrderByImportanceDesc(novelId, ForeshadowingStatus.PLANTED)
                .stream()
                .map(ForeshadowingResponse::fromEntity)
                .toList();
    }
}