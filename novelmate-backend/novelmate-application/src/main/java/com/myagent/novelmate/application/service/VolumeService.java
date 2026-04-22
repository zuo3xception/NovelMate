package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.request.VolumeCreateRequest;
import com.myagent.novelmate.application.dto.request.VolumeUpdateRequest;
import com.myagent.novelmate.application.dto.response.VolumeResponse;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.domain.volume.Volume;
import com.myagent.novelmate.infrastructure.repository.ChapterRepository;
import com.myagent.novelmate.infrastructure.repository.NovelRepository;
import com.myagent.novelmate.infrastructure.repository.VolumeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class VolumeService {

    private final VolumeRepository volumeRepository;
    private final NovelRepository novelRepository;
    private final ChapterRepository chapterRepository;

    public VolumeResponse createVolume(Long userId, Long novelId, VolumeCreateRequest request) {
        Novel novel = novelRepository.findByIdAndUserId(novelId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        Integer maxNumber = volumeRepository.findMaxVolumeNumber(novelId);
        int nextNumber = maxNumber != null ? maxNumber + 1 : 1;

        Volume volume = Volume.builder()
                .novel(novel)
                .volumeNumber(nextNumber)
                .title(request.title())
                .description(request.description())
                .build();

        volume = volumeRepository.save(volume);
        log.info("Volume created: {} in novel: {} by user: {}", volume.getTitle(), novelId, userId);
        return buildVolumeResponse(volume);
    }

    @Transactional(readOnly = true)
    public List<VolumeResponse> getVolumes(Long userId, Long novelId) {
        if (!novelRepository.existsByIdAndUserId(novelId, userId)) {
            throw new ResourceNotFoundException("小说不存在: " + novelId);
        }

        return volumeRepository.findByNovelIdOrderByVolumeNumberAsc(novelId)
                .stream()
                .map(this::buildVolumeResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public VolumeResponse getVolumeById(Long userId, Long novelId, Long volumeId) {
        if (!novelRepository.existsByIdAndUserId(novelId, userId)) {
            throw new ResourceNotFoundException("小说不存在: " + novelId);
        }

        Volume volume = volumeRepository.findByIdAndNovelId(volumeId, novelId)
                .orElseThrow(() -> new ResourceNotFoundException("卷不存在: " + volumeId));
        return buildVolumeResponse(volume);
    }

    public VolumeResponse updateVolume(Long userId, Long novelId, Long volumeId, VolumeUpdateRequest request) {
        if (!novelRepository.existsByIdAndUserId(novelId, userId)) {
            throw new ResourceNotFoundException("小说不存在: " + novelId);
        }

        Volume volume = volumeRepository.findByIdAndNovelId(volumeId, novelId)
                .orElseThrow(() -> new ResourceNotFoundException("卷不存在: " + volumeId));

        if (request.title() != null) volume.setTitle(request.title());
        if (request.description() != null) volume.setDescription(request.description());
        if (request.volumeNumber() != null) {
            if (volumeRepository.existsByNovelIdAndVolumeNumber(novelId, request.volumeNumber()) &&
                !volume.getVolumeNumber().equals(request.volumeNumber())) {
                throw new IllegalArgumentException("卷序号已存在: " + request.volumeNumber());
            }
            volume.setVolumeNumber(request.volumeNumber());
        }

        volume = volumeRepository.save(volume);
        log.info("Volume updated: {} in novel: {} by user: {}", volume.getTitle(), novelId, userId);
        return buildVolumeResponse(volume);
    }

    public void deleteVolume(Long userId, Long novelId, Long volumeId) {
        if (!novelRepository.existsByIdAndUserId(novelId, userId)) {
            throw new ResourceNotFoundException("小说不存在: " + novelId);
        }

        Volume volume = volumeRepository.findByIdAndNovelId(volumeId, novelId)
                .orElseThrow(() -> new ResourceNotFoundException("卷不存在: " + volumeId));

        // 将章节移到默认区域（volume设为null）
        List<Chapter> chapters = chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId);
        chapters.stream()
                .filter(c -> c.getVolume() != null && c.getVolume().getId().equals(volumeId))
                .forEach(c -> c.setVolume(null));
        chapterRepository.saveAll(chapters);

        volumeRepository.delete(volume);
        log.info("Volume deleted: {} from novel: {} by user: {}", volumeId, novelId, userId);
    }

    public void moveChapterToVolume(Long userId, Long novelId, Long chapterId, Long volumeId) {
        if (!novelRepository.existsByIdAndUserId(novelId, userId)) {
            throw new ResourceNotFoundException("小说不存在: " + novelId);
        }

        Chapter chapter = chapterRepository.findByIdAndNovelId(chapterId, novelId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        if (volumeId != null) {
            Volume volume = volumeRepository.findByIdAndNovelId(volumeId, novelId)
                    .orElseThrow(() -> new ResourceNotFoundException("卷不存在: " + volumeId));
            chapter.setVolume(volume);
        } else {
            chapter.setVolume(null);
        }

        chapterRepository.save(chapter);
        log.info("Chapter {} moved to volume {} in novel: {}", chapterId, volumeId, novelId);
    }

    private VolumeResponse buildVolumeResponse(Volume volume) {
        Long wordCount = volumeRepository.sumWordCountByVolumeId(volume.getId());
        Long chapterCount = volumeRepository.countChaptersByVolumeId(volume.getId());

        return new VolumeResponse(
                volume.getId(),
                volume.getNovel() != null ? volume.getNovel().getId() : null,
                volume.getVolumeNumber(),
                volume.getTitle(),
                volume.getDescription(),
                chapterCount != null ? chapterCount.intValue() : 0,
                wordCount != null ? wordCount.intValue() : 0,
                volume.getCreatedAt(),
                volume.getUpdatedAt()
        );
    }
}