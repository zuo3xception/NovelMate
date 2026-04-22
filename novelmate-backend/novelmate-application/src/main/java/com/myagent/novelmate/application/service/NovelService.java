package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.request.NovelCreateRequest;
import com.myagent.novelmate.application.dto.request.NovelUpdateRequest;
import com.myagent.novelmate.application.dto.response.NovelResponse;
import com.myagent.novelmate.application.dto.response.NovelStatsResponse;
import com.myagent.novelmate.application.dto.response.PageResponse;
import com.myagent.novelmate.common.exception.DuplicateResourceException;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.chapter.ChapterStatus;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.domain.novel.NovelStatus;
import com.myagent.novelmate.domain.user.User;
import com.myagent.novelmate.infrastructure.repository.ChapterRepository;
import com.myagent.novelmate.infrastructure.repository.NovelRepository;
import com.myagent.novelmate.infrastructure.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class NovelService {

    private final NovelRepository novelRepository;
    private final ChapterRepository chapterRepository;
    private final UserRepository userRepository;

    @CacheEvict(value = "novels", key = "#userId")
    public NovelResponse createNovel(Long userId, NovelCreateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在: " + userId));

        if (novelRepository.existsByUserIdAndTitle(userId, request.title())) {
            throw new DuplicateResourceException("小说标题已存在: " + request.title());
        }

        Novel novel = Novel.builder()
                .user(user)
                .title(request.title())
                .genre(request.genre())
                .synopsis(request.synopsis())
                .targetWordCount(request.targetWordCount())
                .status(request.status() != null ? request.status() : NovelStatus.DRAFT)
                .coverImage(request.coverImage())
                .currentWordCount(0)
                .build();

        novel = novelRepository.save(novel);
        log.info("Novel created: {} by user: {}", novel.getTitle(), userId);
        return NovelResponse.fromEntity(novel);
    }

    @Transactional(readOnly = true)
    public List<NovelResponse> getNovels(Long userId) {
        return novelRepository.findByUserIdOrderByUpdatedAtDesc(userId)
                .stream()
                .map(NovelResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PageResponse<NovelResponse> getNovelsPaginated(Long userId, Pageable pageable) {
        Page<Novel> page = novelRepository.findByUserIdOrderByUpdatedAtDesc(userId, pageable);
        List<NovelResponse> content = page.getContent()
                .stream()
                .map(NovelResponse::fromEntity)
                .collect(Collectors.toList());
        return PageResponse.of(content, page.getNumber(), page.getSize(), page.getTotalElements());
    }

    @Transactional(readOnly = true)
    public PageResponse<NovelResponse> getNovelsByStatusPaginated(Long userId, NovelStatus status, Pageable pageable) {
        Page<Novel> page = novelRepository.findByUserIdAndStatusOrderByUpdatedAtDesc(userId, status, pageable);
        List<NovelResponse> content = page.getContent()
                .stream()
                .map(NovelResponse::fromEntity)
                .collect(Collectors.toList());
        return PageResponse.of(content, page.getNumber(), page.getSize(), page.getTotalElements());
    }

    @Transactional(readOnly = true)
    public List<NovelResponse> getNovelsByStatus(Long userId, NovelStatus status) {
        return novelRepository.findByUserIdAndStatusOrderByUpdatedAtDesc(userId, status)
                .stream()
                .map(NovelResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<NovelResponse> searchNovels(Long userId, String title) {
        return novelRepository.findByUserIdAndTitleContaining(userId, title)
                .stream()
                .map(NovelResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "novels", key = "#userId + ':' + #novelId")
    @Transactional(readOnly = true)
    public NovelResponse getNovelById(Long userId, Long novelId) {
        Novel novel = novelRepository.findByIdAndUserId(novelId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));
        return NovelResponse.fromEntity(novel);
    }

    @CacheEvict(value = "novels", key = "#userId + ':' + #novelId")
    public NovelResponse updateNovel(Long userId, Long novelId, NovelUpdateRequest request) {
        Novel novel = novelRepository.findByIdAndUserId(novelId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        if (request.title() != null && !request.title().equals(novel.getTitle())) {
            if (novelRepository.existsByUserIdAndTitle(userId, request.title())) {
                throw new DuplicateResourceException("小说标题已存在: " + request.title());
            }
            novel.setTitle(request.title());
        }

        if (request.genre() != null) novel.setGenre(request.genre());
        if (request.synopsis() != null) novel.setSynopsis(request.synopsis());
        if (request.targetWordCount() != null) novel.setTargetWordCount(request.targetWordCount());
        if (request.status() != null) novel.setStatus(request.status());
        if (request.coverImage() != null) novel.setCoverImage(request.coverImage());

        novel = novelRepository.save(novel);
        log.info("Novel updated: {} by user: {}", novel.getTitle(), userId);
        return NovelResponse.fromEntity(novel);
    }

    @CacheEvict(value = "novels", allEntries = true)
    public void deleteNovel(Long userId, Long novelId) {
        Novel novel = novelRepository.findByIdAndUserId(novelId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        chapterRepository.deleteByNovelId(novelId);
        novelRepository.delete(novel);
        log.info("Novel deleted: {} by user: {}", novel.getTitle(), userId);
    }

    @Transactional(readOnly = true)
    public NovelStatsResponse getNovelStats(Long userId, Long novelId) {
        Novel novel = novelRepository.findByIdAndUserId(novelId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        List<Chapter> chapters = chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId);

        int totalChapters = chapters.size();
        int totalWords = chapters.stream()
                .mapToInt(c -> c.getWordCount() != null ? c.getWordCount() : 0)
                .sum();
        int draftChapters = (int) chapters.stream()
                .filter(c -> c.getStatus() == ChapterStatus.DRAFT)
                .count();
        int writtenChapters = (int) chapters.stream()
                .filter(c -> c.getStatus() == ChapterStatus.WRITTEN)
                .count();
        int revisedChapters = (int) chapters.stream()
                .filter(c -> c.getStatus() == ChapterStatus.REVISED)
                .count();

        return new NovelStatsResponse(
                totalChapters, totalWords, draftChapters, writtenChapters, revisedChapters,
                novel.getUpdatedAt()
        );
    }

    public void updateNovelWordCount(Long novelId) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        Long totalWords = chapterRepository.sumWordCountByNovelId(novelId);
        novel.setCurrentWordCount(totalWords != null ? totalWords.intValue() : 0);
        novelRepository.save(novel);
    }

    @Transactional(readOnly = true)
    public long getUserTotalNovels(Long userId) {
        return novelRepository.countByUserId(userId);
    }

    @Transactional(readOnly = true)
    public Long getUserTotalWords(Long userId) {
        Long total = novelRepository.sumWordCountByUserId(userId);
        return total != null ? total : 0L;
    }
}