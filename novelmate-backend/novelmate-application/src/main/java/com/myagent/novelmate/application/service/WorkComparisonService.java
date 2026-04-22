package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.market.WorkComparisonResult;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.infrastructure.repository.ChapterRepository;
import com.myagent.novelmate.infrastructure.repository.NovelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 作品对比服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WorkComparisonService {

    private final NovelRepository novelRepository;
    private final ChapterRepository chapterRepository;

    /**
     * 对比两部作品
     */
    public WorkComparisonResult compareWorks(Long workId1, Long workId2) {
        Map<String, Object> comparison = new HashMap<>();

        Optional<Novel> novel1Opt = novelRepository.findById(workId1);
        Optional<Novel> novel2Opt = novelRepository.findById(workId2);

        if (novel1Opt.isEmpty() || novel2Opt.isEmpty()) {
            comparison.put("error", "One or both works not found");
            return new WorkComparisonResult(workId1, workId2, comparison);
        }

        Novel novel1 = novel1Opt.get();
        Novel novel2 = novel2Opt.get();

        // 基本信息对比
        comparison.put("work1Title", novel1.getTitle());
        comparison.put("work2Title", novel2.getTitle());

        // 字数对比
        comparison.put("work1WordCount", novel1.getCurrentWordCount());
        comparison.put("work2WordCount", novel2.getCurrentWordCount());
        comparison.put("wordCountDiff", Math.abs(
            (novel1.getCurrentWordCount() != null ? novel1.getCurrentWordCount() : 0) -
            (novel2.getCurrentWordCount() != null ? novel2.getCurrentWordCount() : 0)
        ));

        // 章节数对比
        long chapters1 = chapterRepository.countByNovelId(workId1);
        long chapters2 = chapterRepository.countByNovelId(workId2);
        comparison.put("work1ChapterCount", chapters1);
        comparison.put("work2ChapterCount", chapters2);

        // 题材对比
        comparison.put("work1Genre", novel1.getGenre());
        comparison.put("work2Genre", novel2.getGenre());
        comparison.put("sameGenre", Objects.equals(novel1.getGenre(), novel2.getGenre()));

        // 状态对比
        comparison.put("work1Status", novel1.getStatus());
        comparison.put("work2Status", novel2.getStatus());

        // 平均章节字数
        comparison.put("work1AvgChapterLength", chapters1 > 0 ?
            (novel1.getCurrentWordCount() != null ? novel1.getCurrentWordCount() : 0) / chapters1 : 0);
        comparison.put("work2AvgChapterLength", chapters2 > 0 ?
            (novel2.getCurrentWordCount() != null ? novel2.getCurrentWordCount() : 0) / chapters2 : 0);

        return new WorkComparisonResult(workId1, workId2, comparison);
    }

    /**
     * 获取相似作品
     */
    public List<Map<String, Object>> getSimilarWorks(Long workId, int limit) {
        Optional<Novel> novelOpt = novelRepository.findById(workId);
        if (novelOpt.isEmpty()) {
            return List.of();
        }

        Novel novel = novelOpt.get();
        String genre = novel.getGenre();

        // 查找同题材的其他作品
        List<Novel> similarWorks = novelRepository.findByGenreAndIdNot(genre, workId);

        return similarWorks.stream()
            .limit(limit)
            .map(n -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", n.getId());
                map.put("title", n.getTitle());
                map.put("genre", n.getGenre());
                map.put("wordCount", n.getCurrentWordCount());
                map.put("status", n.getStatus());
                return map;
            })
            .toList();
    }
}