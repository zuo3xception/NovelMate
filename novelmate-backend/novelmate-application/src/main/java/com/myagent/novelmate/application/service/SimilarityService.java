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
import java.util.stream.Collectors;

/**
 * 相似度对比服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SimilarityService {

    private final ImportedNovelRepository importedNovelRepository;
    private final ChapterRepository chapterRepository;

    // 情节关键词
    private static final List<String> PLOT_KEYWORDS = List.of(
        "战斗", "冒险", "成长", "爱情", "复仇", "修仙", "穿越", "重生", "升级", "逆袭"
    );

    // 题材关键词
    private static final Map<String, List<String>> THEME_WORDS = Map.of(
        "玄幻", List.of("修炼", "灵力", "丹药", "宗门", "境界", "元婴", "金丹"),
        "都市", List.of("公司", "职场", "金钱", "商业", "总裁", "豪门", "都市"),
        "言情", List.of("爱情", "婚姻", "恋爱", "情感", "甜蜜", "心动", "表白"),
        "悬疑", List.of("侦探", "案件", "线索", "真相", "凶手", "谜团", "推理")
    );

    // 常见套路
    private static final Map<String, List<String>> TROPES = Map.of(
        "废柴流", List.of("废柴", "退婚", "羞辱", "逆袭", "天才", "觉醒"),
        "系统流", List.of("系统", "任务", "奖励", "升级", "积分", "兑换"),
        "重生流", List.of("重生", "回到", "前世", "重来", "记忆", "改变"),
        "无敌流", List.of("无敌", "最强", "第一", "至尊", "霸主", "碾压")
    );

    /**
     * 对比两部作品
     */
    public SimilarityComparison compareWorks(Long targetImportId, Long referenceImportId) {
        ImportedNovel target = importedNovelRepository.findById(targetImportId)
            .orElseThrow(() -> new IllegalArgumentException("Target import not found"));
        ImportedNovel reference = importedNovelRepository.findById(referenceImportId)
            .orElseThrow(() -> new IllegalArgumentException("Reference import not found"));

        String targetContent = getFullContent(target.getTargetNovel() != null ? target.getTargetNovel().getId() : null);
        String referenceContent = getFullContent(reference.getTargetNovel() != null ? reference.getTargetNovel().getId() : null);

        double styleSim = calculateStyleSimilarity(targetContent, referenceContent);
        double plotSim = calculatePlotSimilarity(targetContent, referenceContent);
        double themeSim = calculateThemeSimilarity(targetContent, referenceContent);
        double overall = styleSim * 0.4 + plotSim * 0.3 + themeSim * 0.3;

        List<String> similarElements = identifySimilarElements(targetContent, referenceContent);

        Long targetWorkId = target.getTargetNovel() != null ? target.getTargetNovel().getId() : null;
        Long referenceWorkId = reference.getTargetNovel() != null ? reference.getTargetNovel().getId() : null;

        return new SimilarityComparison(
            targetWorkId,
            referenceWorkId,
            Math.round(overall * 1000.0) / 1000.0,
            Math.round(styleSim * 1000.0) / 1000.0,
            Math.round(plotSim * 1000.0) / 1000.0,
            Math.round(themeSim * 1000.0) / 1000.0,
            similarElements.subList(0, Math.min(20, similarElements.size())),
            List.of()
        );
    }

    /**
     * 批量对比
     */
    public BatchSimilarityResult batchCompare(Long targetImportId, List<Long> referenceImportIds) {
        List<SimilarityComparison> comparisons = referenceImportIds.stream()
            .map(refId -> compareWorks(targetImportId, refId))
            .toList();

        Optional<SimilarityComparison> mostSimilar = comparisons.stream()
            .max(Comparator.comparingDouble(SimilarityComparison::overallSimilarity));

        List<Map<String, Object>> ranking = comparisons.stream()
            .sorted(Comparator.comparingDouble(SimilarityComparison::overallSimilarity).reversed())
            .map(c -> Map.<String, Object>of(
                "workId", c.referenceWorkId() != null ? c.referenceWorkId() : 0L,
                "similarity", c.overallSimilarity()
            ))
            .collect(Collectors.toList());

        ImportedNovel target = importedNovelRepository.findById(targetImportId).orElse(null);
        Long targetWorkId = target != null && target.getTargetNovel() != null ? target.getTargetNovel().getId() : null;

        return new BatchSimilarityResult(
            targetWorkId,
            comparisons,
            mostSimilar.map(SimilarityComparison::referenceWorkId).orElse(null),
            ranking
        );
    }

    // ========== 计算方法 ==========

    private String getFullContent(Long novelId) {
        if (novelId == null) return "";
        return chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId).stream()
            .map(ch -> ch.getContent() != null ? ch.getContent() : "")
            .collect(Collectors.joining());
    }

    /**
     * 计算风格相似度
     */
    private double calculateStyleSimilarity(String content1, String content2) {
        if (content1.isEmpty() || content2.isEmpty()) return 0;

        // 句长相似度
        String[] sentences1 = content1.split("[。！？!.!?]");
        String[] sentences2 = content2.split("[。！？!.!?]");

        double avgLen1 = Arrays.stream(sentences1).filter(s -> !s.trim().isEmpty())
            .mapToInt(String::length).average().orElse(0);
        double avgLen2 = Arrays.stream(sentences2).filter(s -> !s.trim().isEmpty())
            .mapToInt(String::length).average().orElse(0);

        double lenDiff = Math.abs(avgLen1 - avgLen2) / Math.max(avgLen1, avgLen2);
        double lenSim = Math.max(0, 1 - lenDiff);

        //词汇重叠度
        Set<String> vocab1 = extractVocabulary(content1);
        Set<String> vocab2 = extractVocabulary(content2);

        Set<String> intersection = new HashSet<>(vocab1);
        intersection.retainAll(vocab2);

        Set<String> union = new HashSet<>(vocab1);
        union.addAll(vocab2);

        double vocabSim = union.isEmpty() ? 0 : (double) intersection.size() / union.size();

        return lenSim * 0.5 + vocabSim * 0.5;
    }

    /**
     * 计算情节相似度
     */
    private double calculatePlotSimilarity(String content1, String content2) {
        if (content1.isEmpty() || content2.isEmpty()) return 0;

        double[] counts1 = PLOT_KEYWORDS.stream()
            .mapToDouble(kw -> countOccurrences(content1, kw))
            .toArray();
        double[] counts2 = PLOT_KEYWORDS.stream()
            .mapToDouble(kw -> countOccurrences(content2, kw))
            .toArray();

        // 计算余弦相似度
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < counts1.length; i++) {
            dot += counts1[i] * counts2[i];
            norm1 += counts1[i] * counts1[i];
            norm2 += counts2[i] * counts2[i];
        }

        if (norm1 == 0 || norm2 == 0) return 0;
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /**
     * 计算题材相似度
     */
    private double calculateThemeSimilarity(String content1, String content2) {
        if (content1.isEmpty() || content2.isEmpty()) return 0;

        double[] vec1 = THEME_WORDS.values().stream()
            .mapToDouble(words -> words.stream().mapToDouble(kw -> countOccurrences(content1, kw)).sum())
            .toArray();
        double[] vec2 = THEME_WORDS.values().stream()
            .mapToDouble(words -> words.stream().mapToDouble(kw -> countOccurrences(content2, kw)).sum())
            .toArray();

        double sum1 = Arrays.stream(vec1).sum();
        double sum2 = Arrays.stream(vec2).sum();

        if (sum1 > 0) {
            vec1 = Arrays.stream(vec1).map(x -> x / sum1).toArray();
        }
        if (sum2 > 0) {
            vec2 = Arrays.stream(vec2).map(x -> x / sum2).toArray();
        }

        // 计算 Manhattan 距离的补集
        double distance = 0;
        for (int i = 0; i < vec1.length; i++) {
            distance += Math.abs(vec1[i] - vec2[i]);
        }

        return 1 - distance / 2;
    }

    /**
     * 识别相似元素
     */
    private List<String> identifySimilarElements(String content1, String content2) {
        List<String> similar = new ArrayList<>();

        for (Map.Entry<String, List<String>> trope : TROPES.entrySet()) {
            long count1 = trope.getValue().stream().mapToLong(kw -> countOccurrences(content1, kw)).sum();
            long count2 = trope.getValue().stream().mapToLong(kw -> countOccurrences(content2, kw)).sum();

            if (count1 > 3 && count2 > 3) {
                similar.add(trope.getKey());
            }
        }

        // 检查相似题材
        for (Map.Entry<String, List<String>> theme : THEME_WORDS.entrySet()) {
            long count1 = theme.getValue().stream().mapToLong(kw -> countOccurrences(content1, kw)).sum();
            long count2 = theme.getValue().stream().mapToLong(kw -> countOccurrences(content2, kw)).sum();

            if (count1 > 5 && count2 > 5) {
                similar.add(theme.getKey() + "题材");
            }
        }

        return similar;
    }

    // ========== 辅助方法 ==========

    private Set<String> extractVocabulary(String content) {
        // 提取前1000字符中的词汇
        String sample = content.substring(0, Math.min(1000, content.length()));
        Set<String> vocab = new HashSet<>();
        for (int len = 2; len <= 4; len++) {
            for (int i = 0; i <= sample.length() - len; i++) {
                String word = sample.substring(i, i + len);
                if (word.matches("[\\u4e00-\\u9fa5]+")) {
                    vocab.add(word);
                }
            }
        }
        return vocab;
    }

    private long countOccurrences(String content, String keyword) {
        long count = 0;
        int idx = 0;
        while ((idx = content.indexOf(keyword, idx)) != -1) {
            count++;
            idx += keyword.length();
        }
        return count;
    }
}