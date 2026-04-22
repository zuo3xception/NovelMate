package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.response.DailyWordCount;
import com.myagent.novelmate.application.dto.response.WritingStatsResponse;
import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.chapter.ChapterVersion;
import com.myagent.novelmate.infrastructure.repository.ChapterRepository;
import com.myagent.novelmate.infrastructure.repository.ChapterVersionRepository;
import com.myagent.novelmate.infrastructure.repository.NovelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 写作统计服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WritingStatsService {

    private final NovelRepository novelRepository;
    private final ChapterRepository chapterRepository;
    private final ChapterVersionRepository chapterVersionRepository;

    /**
     * 获取用户写作统计概览
     */
    public WritingStatsResponse getWritingStats(Long userId) {
        long totalNovels = novelRepository.countByUserId(userId);
        Long totalWords = novelRepository.sumWordCountByUserId(userId);
        totalWords = totalWords != null ? totalWords : 0L;

        // 获取过去一年的每日字数数据
        LocalDate startDate = LocalDate.now().minusYears(1);
        LocalDate endDate = LocalDate.now();
        List<DailyWordCount> heatmapData = getHeatmapData(userId, startDate, endDate);

        // 计算写作天数（有字数记录的天数）
        int writingDays = heatmapData.stream()
                .filter(d -> d.wordCount() > 0)
                .mapToInt(d -> 1)
                .sum();

        // 计算日均字数（基于写作天数）
        double dailyAverage = writingDays > 0 ? (double) getTotalWordsInPeriod(heatmapData) / writingDays : 0.0;

        return WritingStatsResponse.of(
                totalWords,
                totalNovels,
                Math.round(dailyAverage * 100.0) / 100.0, // 保留两位小数
                writingDays,
                heatmapData
        );
    }

    /**
     * 获取日历热力图数据
     */
    public List<DailyWordCount> getHeatmapData(Long userId, LocalDate startDate, LocalDate endDate) {
        // 获取用户所有小说的章节
        List<Long> novelIds = novelRepository.findByUserIdOrderByUpdatedAtDesc(userId)
                .stream()
                .map(n -> n.getId())
                .collect(Collectors.toList());

        if (novelIds.isEmpty()) {
            return generateEmptyHeatmap(startDate, endDate);
        }

        // 获取所有章节
        List<Chapter> chapters = new ArrayList<>();
        for (Long novelId : novelIds) {
            chapters.addAll(chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId));
        }

        // 获取章节版本记录来追踪每日写作情况
        Map<LocalDate, Integer> dailyWordCounts = new HashMap<>();

        for (Chapter chapter : chapters) {
            // 获取章节的版本历史
            List<ChapterVersion> versions = chapterVersionRepository.findByChapterIdOrderByVersionNumberDesc(chapter.getId());

            for (ChapterVersion version : versions) {
                LocalDate versionDate = version.getCreatedAt()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate();

                if (!versionDate.isBefore(startDate) && !versionDate.isAfter(endDate)) {
                    int wordCount = version.getWordCount() != null ? version.getWordCount() : 0;
                    dailyWordCounts.merge(versionDate, wordCount, Math::max); // 取当天最大字数版本
                }
            }

            // 也考虑章节创建时间
            LocalDate chapterCreatedDate = chapter.getCreatedAt()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();

            if (!chapterCreatedDate.isBefore(startDate) && !chapterCreatedDate.isAfter(endDate)) {
                int wordCount = chapter.getWordCount() != null ? chapter.getWordCount() : 0;
                dailyWordCounts.merge(chapterCreatedDate, wordCount, (existing, newVal) -> existing + newVal);
            }
        }

        // 构建完整的日历数据（包括没有写作的日期）
        return buildCompleteHeatmap(startDate, endDate, dailyWordCounts);
    }

    /**
     * 获取指定日期范围的日历热力图数据
     */
    public List<DailyWordCount> getHeatmapDataForRange(Long userId, LocalDate startDate, LocalDate endDate) {
        return getHeatmapData(userId, startDate, endDate);
    }

    /**
     * 构建完整的热力图数据（填充无写作的日期）
     */
    private List<DailyWordCount> buildCompleteHeatmap(LocalDate startDate, LocalDate endDate, Map<LocalDate, Integer> dailyWordCounts) {
        List<DailyWordCount> result = new ArrayList<>();
        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate) + 1;

        for (int i = 0; i <= daysBetween; i++) {
            LocalDate date = startDate.plusDays(i);
            int wordCount = dailyWordCounts.getOrDefault(date, 0);
            result.add(DailyWordCount.of(date, wordCount));
        }

        return result;
    }

    /**
     * 生成空的热力图数据
     */
    private List<DailyWordCount> generateEmptyHeatmap(LocalDate startDate, LocalDate endDate) {
        List<DailyWordCount> result = new ArrayList<>();
        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate) + 1;

        for (int i = 0; i <= daysBetween; i++) {
            LocalDate date = startDate.plusDays(i);
            result.add(DailyWordCount.of(date, 0));
        }

        return result;
    }

    /**
     * 计算指定时期内的总字数
     */
    private int getTotalWordsInPeriod(List<DailyWordCount> heatmapData) {
        return heatmapData.stream()
                .mapToInt(DailyWordCount::wordCount)
                .sum();
    }
}