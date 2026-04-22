package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.analysis.*;
import com.myagent.novelmate.domain.analysis.ImportedNovel;
import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.infrastructure.repository.ChapterRepository;
import com.myagent.novelmate.infrastructure.repository.ImportedNovelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 情节分析服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlotAnalysisService {

    private final ImportedNovelRepository importedNovelRepository;
    private final ChapterRepository chapterRepository;

    // 冲突类型关键词
    private static final Map<String, List<String>> CONFLICT_KEYWORDS = Map.of(
        "人物冲突", List.of("争吵", "对决", "对抗", "矛盾", "冲突", "战斗", "打架", "恩怨"),
        "环境冲突", List.of("灾难", "危机", "困境", "危险", "威胁", "风暴", "地震", "洪水"),
        "内心冲突", List.of("犹豫", "挣扎", "矛盾", "纠结", "困惑", "徘徊", "动摇", "彷徨")
    );

    // 转折关键词
    private static final List<String> TURN_KEYWORDS = List.of(
        "然而", "但是", "却", "突然", "没想到", "原来", "竟然", "居然", "意想不到"
    );

    /**
     * 分析情节
     */
    public PlotAnalysisResult analyzePlot(Long importId) {
        ImportedNovel imported = importedNovelRepository.findById(importId)
            .orElseThrow(() -> new IllegalArgumentException("Import " + importId + " not found"));

        Long novelId = imported.getTargetNovel() != null ? imported.getTargetNovel().getId() : null;
        if (novelId == null) {
            return new PlotAnalysisResult(0, List.of(), 0, List.of(), Map.of(), null, List.of());
        }

        List<Chapter> chapters = chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId);

        List<ConflictEvent> conflicts = analyzeConflicts(chapters);
        List<PlotTurn> plotTurns = analyzePlotTurns(chapters);
        Map<String, Integer> pacing = analyzePacing(chapters);
        PlotStructure plotStructure = analyzePlotStructure(chapters);
        List<Double> tensionCurve = calculateTensionCurve(conflicts, plotTurns, chapters.size());

        return new PlotAnalysisResult(
            conflicts.size(),
            conflicts,
            plotTurns.size(),
            plotTurns,
            pacing,
            plotStructure,
            tensionCurve
        );
    }

    /**
     * 分析冲突事件
     */
    private List<ConflictEvent> analyzeConflicts(List<Chapter> chapters) {
        List<ConflictEvent> conflicts = new ArrayList<>();

        for (Chapter ch : chapters) {
            if (ch.getContent() == null) continue;

            for (Map.Entry<String, List<String>> entry : CONFLICT_KEYWORDS.entrySet()) {
                String conflictType = entry.getKey();
                for (String keyword : entry.getValue()) {
                    int count = countOccurrences(ch.getContent(), keyword);
                    if (count > 0) {
                        conflicts.add(new ConflictEvent(
                            ch.getChapterNumber(),
                            ch.getTitle() != null ? ch.getTitle() : "",
                            conflictType,
                            "检测到" + keyword + "相关的" + conflictType,
                            Math.min(10, count * 2),
                            List.of()
                        ));
                    }
                }
            }
        }

        return conflicts;
    }

    /**
     * 分析情节转折点
     */
    private List<PlotTurn> analyzePlotTurns(List<Chapter> chapters) {
        List<PlotTurn> turns = new ArrayList<>();

        for (Chapter ch : chapters) {
            if (ch.getContent() == null) continue;

            int turnCount = TURN_KEYWORDS.stream()
                .mapToInt(kw -> countOccurrences(ch.getContent(), kw))
                .sum();

            if (turnCount >= 3) {
                turns.add(new PlotTurn(
                    ch.getChapterNumber(),
                    ch.getTitle() != null ? ch.getTitle() : "",
                    "转折",
                    "检测到" + turnCount + "个转折词",
                    Math.min(10, turnCount)
                ));
            }
        }

        return turns;
    }

    /**
     * 分析节奏分布
     */
    private Map<String, Integer> analyzePacing(List<Chapter> chapters) {
        Map<String, Integer> distribution = new HashMap<>();
        distribution.put("快节奏", 0);
        distribution.put("中速", 0);
        distribution.put("慢节奏", 0);

        for (Chapter ch : chapters) {
            if (ch.getContent() == null) continue;

            int wordCount = ch.getContent().length();
            double dialogueRatio = calculateDialogueRatio(ch.getContent());

            if (wordCount < 2000 && dialogueRatio > 0.5) {
                distribution.merge("快节奏", 1, Integer::sum);
            } else if (wordCount > 4000 || dialogueRatio < 0.2) {
                distribution.merge("慢节奏", 1, Integer::sum);
            } else {
                distribution.merge("中速", 1, Integer::sum);
            }
        }

        return distribution;
    }

    /**
     * 分析情节结构（五幕结构）
     */
    private PlotStructure analyzePlotStructure(List<Chapter> chapters) {
        if (chapters.size() < 5) {
            return null;
        }

        int total = chapters.size();
        return new PlotStructure(
            getChapterNumbers(chapters.subList(0, (int) (total * 0.2))),
            getChapterNumbers(chapters.subList((int) (total * 0.2), (int) (total * 0.4))),
            getChapterNumbers(chapters.subList((int) (total * 0.4), (int) (total * 0.6))),
            getChapterNumbers(chapters.subList((int) (total * 0.6), (int) (total * 0.8))),
            getChapterNumbers(chapters.subList((int) (total * 0.8), total))
        );
    }

    /**
     * 计算张力曲线
     */
    private List<Double> calculateTensionCurve(List<ConflictEvent> conflicts, List<PlotTurn> plotTurns, int numChapters) {
        Map<Integer, Integer> conflictCounts = conflicts.stream()
            .collect(Collectors.groupingBy(ConflictEvent::chapterIndex, Collectors.summingInt(ConflictEvent::intensity)));

        Map<Integer, Integer> turnCounts = plotTurns.stream()
            .collect(Collectors.groupingBy(PlotTurn::chapterIndex, Collectors.summingInt(PlotTurn::impactScore)));

        List<Double> curve = new ArrayList<>();
        for (int i = 1; i <= numChapters; i++) {
            double tension = conflictCounts.getOrDefault(i, 0) * 0.6 + turnCounts.getOrDefault(i, 0) * 0.4;
            curve.add(Math.min(10.0, Math.round(tension * 100.0) / 100.0));
        }

        return curve;
    }

    // ========== 辅助方法 ==========

    private int countOccurrences(String content, String keyword) {
        int count = 0;
        int idx = 0;
        while ((idx = content.indexOf(keyword, idx)) != -1) {
            count++;
            idx += keyword.length();
        }
        return count;
    }

    private double calculateDialogueRatio(String content) {
        Pattern pattern = Pattern.compile("\"[^\"]*\"|「[^」]*」|『[^』]*』");
        var matcher = pattern.matcher(content);
        int dialogueLen = 0;
        while (matcher.find()) {
            dialogueLen += matcher.group().length();
        }
        return content.isEmpty() ? 0 : (double) dialogueLen / content.length();
    }

    private List<Integer> getChapterNumbers(List<Chapter> chapters) {
        return chapters.stream().map(Chapter::getChapterNumber).toList();
    }
}