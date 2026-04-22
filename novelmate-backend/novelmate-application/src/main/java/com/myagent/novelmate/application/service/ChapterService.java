package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.request.ChapterCreateRequest;
import com.myagent.novelmate.application.dto.request.ChapterUpdateRequest;
import com.myagent.novelmate.application.dto.response.ChapterResponse;
import com.myagent.novelmate.application.dto.response.ChapterVersionResponse;
import com.myagent.novelmate.application.dto.response.DiffResponse;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.chapter.ChapterStatus;
import com.myagent.novelmate.domain.chapter.ChapterVersion;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.domain.volume.Volume;
import com.myagent.novelmate.infrastructure.repository.ChapterRepository;
import com.myagent.novelmate.infrastructure.repository.ChapterVersionRepository;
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
public class ChapterService {

    private final ChapterRepository chapterRepository;
    private final ChapterVersionRepository versionRepository;
    private final NovelRepository novelRepository;
    private final VolumeRepository volumeRepository;
    private final NovelService novelService;

    public ChapterResponse createChapter(Long userId, Long novelId, ChapterCreateRequest request) {
        Novel novel = novelRepository.findByIdAndUserId(novelId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        Integer maxNumber = chapterRepository.findMaxChapterNumber(novelId);
        int nextNumber = maxNumber != null ? maxNumber + 1 : 1;

        // 查找卷（如果指定了 volumeId）
        Volume volume = null;
        if (request.volumeId() != null) {
            volume = volumeRepository.findByIdAndNovelId(request.volumeId(), novelId)
                    .orElseThrow(() -> new ResourceNotFoundException("卷不存在: " + request.volumeId()));
        }

        Chapter chapter = Chapter.builder()
                .novel(novel)
                .volume(volume)
                .chapterNumber(nextNumber)
                .title(request.title())
                .content(request.content())
                .status(ChapterStatus.DRAFT)
                .build();

        chapter.updateWordCount();
        chapter = chapterRepository.save(chapter);

        createVersion(chapter, "初始版本");
        novelService.updateNovelWordCount(novelId);

        log.info("Chapter created: {} in novel: {} by user: {}", chapter.getTitle(), novelId, userId);
        return ChapterResponse.fromEntity(chapter);
    }

    @Transactional(readOnly = true)
    public List<ChapterResponse> getChapters(Long userId, Long novelId) {
        if (!novelRepository.existsByIdAndUserId(novelId, userId)) {
            throw new ResourceNotFoundException("小说不存在: " + novelId);
        }

        return chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId)
                .stream()
                .map(ChapterResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ChapterResponse getChapterById(Long userId, Long novelId, Long chapterId) {
        Chapter chapter = chapterRepository.findByIdAndNovelId(chapterId, novelId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        if (!novelRepository.existsByIdAndUserId(novelId, userId)) {
            throw new ResourceNotFoundException("小说不存在: " + novelId);
        }

        return ChapterResponse.fromEntity(chapter);
    }

    public ChapterResponse updateChapter(Long userId, Long novelId, Long chapterId, ChapterUpdateRequest request) {
        if (!novelRepository.existsByIdAndUserId(novelId, userId)) {
            throw new ResourceNotFoundException("小说不存在: " + novelId);
        }

        Chapter chapter = chapterRepository.findByIdAndNovelId(chapterId, novelId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        if (request.createVersion() == null || request.createVersion()) {
            createVersion(chapter, request.changeSummary() != null ? request.changeSummary() : "内容更新");
        }

        if (request.title() != null) chapter.setTitle(request.title());
        if (request.content() != null) {
            chapter.setContent(request.content());
            chapter.updateWordCount();
        }

        chapter = chapterRepository.save(chapter);
        novelService.updateNovelWordCount(novelId);

        log.info("Chapter updated: {} in novel: {} by user: {}", chapter.getTitle(), novelId, userId);
        return ChapterResponse.fromEntity(chapter);
    }

    public void deleteChapter(Long userId, Long novelId, Long chapterId) {
        if (!novelRepository.existsByIdAndUserId(novelId, userId)) {
            throw new ResourceNotFoundException("小说不存在: " + novelId);
        }

        Chapter chapter = chapterRepository.findByIdAndNovelId(chapterId, novelId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        versionRepository.deleteByChapterId(chapterId);
        chapterRepository.delete(chapter);
        novelService.updateNovelWordCount(novelId);
        reorderChapters(novelId);

        log.info("Chapter deleted: {} from novel: {} by user: {}", chapterId, novelId, userId);
    }

    public void reorderChapters(Long novelId) {
        List<Chapter> chapters = chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId);
        for (int i = 0; i < chapters.size(); i++) {
            chapters.get(i).setChapterNumber(i + 1);
        }
        chapterRepository.saveAll(chapters);
    }

    public ChapterResponse moveChapter(Long userId, Long novelId, Long chapterId, int newPosition) {
        if (!novelRepository.existsByIdAndUserId(novelId, userId)) {
            throw new ResourceNotFoundException("小说不存在: " + novelId);
        }

        Chapter chapter = chapterRepository.findByIdAndNovelId(chapterId, novelId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        List<Chapter> chapters = chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId);
        chapters.remove(chapter);

        if (newPosition > chapters.size()) newPosition = chapters.size();
        chapters.add(newPosition - 1, chapter);

        for (int i = 0; i < chapters.size(); i++) {
            chapters.get(i).setChapterNumber(i + 1);
        }

        chapterRepository.saveAll(chapters);
        log.info("Chapter moved: {} to position {} in novel: {}", chapterId, newPosition, novelId);

        return ChapterResponse.fromEntity(chapter);
    }

    @Transactional(readOnly = true)
    public List<ChapterVersionResponse> getVersionHistory(Long userId, Long novelId, Long chapterId) {
        if (!novelRepository.existsByIdAndUserId(novelId, userId)) {
            throw new ResourceNotFoundException("小说不存在: " + novelId);
        }

        chapterRepository.findByIdAndNovelId(chapterId, novelId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        return versionRepository.findByChapterIdOrderByVersionNumberDesc(chapterId)
                .stream()
                .map(ChapterVersionResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ChapterVersionResponse getVersion(Long userId, Long novelId, Long chapterId, Long versionId) {
        if (!novelRepository.existsByIdAndUserId(novelId, userId)) {
            throw new ResourceNotFoundException("小说不存在: " + novelId);
        }

        ChapterVersion version = versionRepository.findByIdAndChapterId(versionId, chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("版本不存在: " + versionId));

        return ChapterVersionResponse.fromEntity(version);
    }

    public ChapterResponse rollbackToVersion(Long userId, Long novelId, Long chapterId, Long versionId) {
        if (!novelRepository.existsByIdAndUserId(novelId, userId)) {
            throw new ResourceNotFoundException("小说不存在: " + novelId);
        }

        Chapter chapter = chapterRepository.findByIdAndNovelId(chapterId, novelId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        ChapterVersion version = versionRepository.findByIdAndChapterId(versionId, chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("版本不存在: " + versionId));

        createVersion(chapter, "回滚前快照");

        chapter.setContent(version.getContentSnapshot());
        chapter.setWordCount(version.getWordCount());
        chapter = chapterRepository.save(chapter);
        novelService.updateNovelWordCount(novelId);

        log.info("Chapter rolled back: {} to version {} in novel: {}", chapterId, versionId, novelId);
        return ChapterResponse.fromEntity(chapter);
    }

    @Transactional(readOnly = true)
    public DiffResponse compareVersions(Long userId, Long novelId, Long chapterId, Long versionId1, Long versionId2) {
        if (!novelRepository.existsByIdAndUserId(novelId, userId)) {
            throw new ResourceNotFoundException("小说不存在: " + novelId);
        }

        ChapterVersion version1 = versionRepository.findByIdAndChapterId(versionId1, chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("版本不存在: " + versionId1));

        ChapterVersion version2 = versionRepository.findByIdAndChapterId(versionId2, chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("版本不存在: " + versionId2));

        return computeDiff(version1.getContentSnapshot(), version2.getContentSnapshot());
    }

    private void createVersion(Chapter chapter, String changeSummary) {
        Integer maxVersion = versionRepository.findMaxVersionNumber(chapter.getId());
        int nextVersion = maxVersion != null ? maxVersion + 1 : 1;

        ChapterVersion version = ChapterVersion.builder()
                .chapter(chapter)
                .versionNumber(nextVersion)
                .title(chapter.getTitle())
                .contentSnapshot(chapter.getContent())
                .wordCount(chapter.getWordCount())
                .note(changeSummary)
                .build();

        versionRepository.save(version);
        log.debug("Version {} created for chapter: {}", nextVersion, chapter.getId());
    }

    private DiffResponse computeDiff(String oldContent, String newContent) {
        if (oldContent == null) oldContent = "";
        if (newContent == null) newContent = "";

        int[][] dp = new int[oldContent.length() + 1][newContent.length() + 1];

        for (int i = 0; i <= oldContent.length(); i++) {
            for (int j = 0; j <= newContent.length(); j++) {
                if (i == 0 || j == 0) {
                    dp[i][j] = 0;
                } else if (oldContent.charAt(i - 1) == newContent.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }

        int unchanged = dp[oldContent.length()][newContent.length()];
        int removed = oldContent.length() - unchanged;
        int added = newContent.length() - unchanged;

        StringBuilder diffHtml = new StringBuilder();
        int i = oldContent.length(), j = newContent.length();

        while (i > 0 || j > 0) {
            if (i > 0 && j > 0 && oldContent.charAt(i - 1) == newContent.charAt(j - 1)) {
                diffHtml.insert(0, oldContent.charAt(i - 1));
                i--;
                j--;
            } else if (j > 0 && (i == 0 || dp[i][j - 1] >= dp[i - 1][j])) {
                diffHtml.insert(0, "<ins>" + newContent.charAt(j - 1) + "</ins>");
                j--;
            } else if (i > 0) {
                diffHtml.insert(0, "<del>" + oldContent.charAt(i - 1) + "</del>");
                i--;
            }
        }

        return new DiffResponse(added, removed, unchanged, diffHtml.toString());
    }

    public ChapterResponse updateStatus(Long userId, Long novelId, Long chapterId, ChapterStatus status) {
        if (!novelRepository.existsByIdAndUserId(novelId, userId)) {
            throw new ResourceNotFoundException("小说不存在: " + novelId);
        }

        Chapter chapter = chapterRepository.findByIdAndNovelId(chapterId, novelId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        chapter.setStatus(status);
        chapter = chapterRepository.save(chapter);

        log.info("Chapter status updated: {} to {} in novel: {}", chapterId, status, novelId);
        return ChapterResponse.fromEntity(chapter);
    }
}