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
 * 文本分析服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TextAnalysisService {

    private final ImportedNovelRepository importedNovelRepository;
    private final ChapterRepository chapterRepository;

    // 情感词典（简化版）
    private static final Set<String> POSITIVE_WORDS = Set.of(
        "快乐", "高兴", "幸福", "爱", "希望", "成功", "喜悦", "欢笑", "温馨", "美好"
    );
    private static final Set<String> NEGATIVE_WORDS = Set.of(
        "悲伤", "痛苦", "恨", "绝望", "失败", "死亡", "哭泣", "愤怒", "恐惧", "黑暗"
    );

    /**
     * 结构分析
     */
    public StructureAnalysis analyzeStructure(Long importId) {
        ImportedNovel imported = importedNovelRepository.findById(importId)
            .orElseThrow(() -> new IllegalArgumentException("Import " + importId + " not found"));

        Long novelId = imported.getTargetNovel() != null ? imported.getTargetNovel().getId() : null;
        if (novelId == null) {
            return new StructureAnalysis(0, 0, 0.0, List.of());
        }

        List<Chapter> chapters = chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId);

        List<Map<String, Object>> chapterData = new ArrayList<>();
        int totalWords = 0;

        for (Chapter ch : chapters) {
            int wordCount = ch.getContent() != null ? ch.getContent().length() : 0;
            totalWords += wordCount;
            chapterData.add(Map.of(
                "chapterNumber", ch.getChapterNumber(),
                "title", ch.getTitle() != null ? ch.getTitle() : "",
                "wordCount", wordCount
            ));
        }

        double avgLength = chapters.isEmpty() ? 0.0 : (double) totalWords / chapters.size();

        return new StructureAnalysis(
            chapters.size(),
            totalWords,
            Math.round(avgLength * 100.0) / 100.0,
            chapterData
        );
    }

    /**
     * 角色分析
     */
    public CharacterAnalysis analyzeCharacters(Long importId) {
        ImportedNovel imported = importedNovelRepository.findById(importId)
            .orElseThrow(() -> new IllegalArgumentException("Import " + importId + " not found"));

        Long novelId = imported.getTargetNovel() != null ? imported.getTargetNovel().getId() : null;
        if (novelId == null) {
            return new CharacterAnalysis(0, List.of(), List.of());
        }

        List<Chapter> chapters = chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId);

        // 统计角色提及（简化实现：使用常见姓氏+名字模式）
        Map<String, Integer> characterMentions = new HashMap<>();
        Map<String, Integer> characterFirstChapter = new HashMap<>();
        Map<String, Integer> characterLastChapter = new HashMap<>();

        for (int idx = 0; idx < chapters.size(); idx++) {
            Chapter ch = chapters.get(idx);
            if (ch.getContent() == null) continue;

            // 模拟角色识别：查找2-4字的中文词（实际应使用NLP分词）
            List<String> potentialNames = extractPotentialNames(ch.getContent());
            for (String name : potentialNames) {
                characterMentions.merge(name, 1, Integer::sum);
                characterFirstChapter.putIfAbsent(name, idx + 1);
                characterLastChapter.put(name, idx + 1);
            }
        }

        // 构建主要角色列表（按提及次数排序，取前20）
        List<CharacterAnalysisItem> mainCharacters = characterMentions.entrySet().stream()
            .filter(e -> e.getValue() >= 3) // 至少提及3次
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(20)
            .map(entry -> new CharacterAnalysisItem(
                entry.getKey(),
                entry.getValue(),
                characterFirstChapter.getOrDefault(entry.getKey(), 0),
                characterLastChapter.getOrDefault(entry.getKey(), 0),
                List.of(),
                null
            ))
            .collect(Collectors.toList());

        return new CharacterAnalysis(
            characterMentions.size(),
            mainCharacters,
            List.of() // TODO: 分析角色关系
        );
    }

    /**
     * 情感分析
     */
    public EmotionAnalysis analyzeEmotions(Long importId) {
        ImportedNovel imported = importedNovelRepository.findById(importId)
            .orElseThrow(() -> new IllegalArgumentException("Import " + importId + " not found"));

        Long novelId = imported.getTargetNovel() != null ? imported.getTargetNovel().getId() : null;
        if (novelId == null) {
            return new EmotionAnalysis(List.of(), 0.0, 0, 0, "neutral");
        }

        List<Chapter> chapters = chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId);

        List<EmotionPoint> emotionCurve = new ArrayList<>();
        double totalScore = 0;
        int maxPositiveIdx = 0;
        double maxPositiveScore = -2;
        int maxNegativeIdx = 0;
        double maxNegativeScore = 2;

        for (int idx = 0; idx < chapters.size(); idx++) {
            Chapter ch = chapters.get(idx);
            if (ch.getContent() == null) continue;

            String content = ch.getContent();
            long posCount = countEmotionWords(content, POSITIVE_WORDS);
            long negCount = countEmotionWords(content, NEGATIVE_WORDS);

            double score = (posCount + negCount) > 0
                ? (double) (posCount - negCount) / (posCount + negCount)
                : 0;

            totalScore += score;

            if (score > maxPositiveScore) {
                maxPositiveScore = score;
                maxPositiveIdx = idx + 1;
            }
            if (score < maxNegativeScore) {
                maxNegativeScore = score;
                maxNegativeIdx = idx + 1;
            }

            String emotionType = score > 0.3 ? "positive" : score < -0.3 ? "negative" : "neutral";

            emotionCurve.add(new EmotionPoint(
                ch.getChapterNumber(),
                ch.getTitle() != null ? ch.getTitle() : "",
                Math.round(score * 1000.0) / 1000.0,
                emotionType,
                Math.abs(score)
            ));
        }

        double avgEmotion = emotionCurve.isEmpty() ? 0 : totalScore / emotionCurve.size();

        return new EmotionAnalysis(
            emotionCurve,
            Math.round(avgEmotion * 1000.0) / 1000.0,
            maxPositiveIdx,
            maxNegativeIdx,
            avgEmotion > 0.1 ? "positive" : avgEmotion < -0.1 ? "negative" : "neutral"
        );
    }

    /**
     * 一致性检查
     */
    public ConsistencyAnalysis checkConsistency(Long importId) {
        ImportedNovel imported = importedNovelRepository.findById(importId)
            .orElseThrow(() -> new IllegalArgumentException("Import " + importId + " not found"));

        Long novelId = imported.getTargetNovel() != null ? imported.getTargetNovel().getId() : null;
        if (novelId == null) {
            return new ConsistencyAnalysis(List.of(), 100.0, true);
        }

        List<Chapter> chapters = chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId);
        List<ConsistencyIssue> issues = new ArrayList<>();

        // 检查1: 章节字数差异过大
        if (!chapters.isEmpty()) {
            List<Integer> chapterLengths = chapters.stream()
                .map(ch -> ch.getContent() != null ? ch.getContent().length() : 0)
                .toList();

            double avgLen = chapterLengths.stream().mapToInt(Integer::intValue).average().orElse(0);

            for (int idx = 0; idx < chapterLengths.size(); idx++) {
                int length = chapterLengths.get(idx);
                if (length > 0 && avgLen > 0 && Math.abs(length - avgLen) > avgLen * 0.5) {
                    issues.add(new ConsistencyIssue(
                        "chapter_length_variance",
                        "low",
                        "第" + (idx + 1) + "章字数 (" + length + ") 与平均值 (" + String.format("%.0f", avgLen) + ") 差异超过 50%",
                        "第" + (idx + 1) + "章",
                        "考虑调整章节长度以保持一致的阅读体验"
                    ));
                }
            }
        }

        // 检查2: 标题格式不一致
        if (!chapters.isEmpty()) {
            Set<String> titleFormats = chapters.stream()
                .map(ch -> ch.getTitle() != null ? ch.getTitle() : "")
                .filter(title -> !title.isEmpty())
                .map(this::extractTitleFormat)
                .collect(Collectors.toSet());

            if (titleFormats.size() > 1) {
                issues.add(new ConsistencyIssue(
                    "title_format_inconsistency",
                    "low",
                    "章节标题格式不一致，发现多种格式: " + titleFormats,
                    "全部章节",
                    "统一章节标题格式"
                ));
            }
        }

        double overallScore = Math.max(0, 100 - (issues.size() * 10));
        boolean passed = overallScore >= 60;

        return new ConsistencyAnalysis(issues, overallScore, passed);
    }

    // ========== 辅助方法 ==========

    /**
     * 提取潜在角色名（简化实现）
     */
    private List<String> extractPotentialNames(String content) {
        // 简单规则：查找"某某说"、"某某道"等模式中的名字
        java.util.List<String> names = new java.util.ArrayList<>();
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
            "([\\u4e00-\\u9fa5]{2,4})(说|道|问|答|笑|哭|怒|惊)"
        );
        java.util.regex.Matcher matcher = pattern.matcher(content);
        while (matcher.find()) {
            String name = matcher.group(1);
            if (!isCommonWord(name)) {
                names.add(name);
            }
        }
        return names;
    }

    /**
     * 判断是否为常见词汇（非名字）
     */
    private boolean isCommonWord(String word) {
        Set<String> commonWords = Set.of(
            "众人", "有人", "那人", "此人", "老人", "少年", "少女", "男子", "女子",
            "突然", "忽然", "果然", "居然", "竟然", "显然", "虽然"
        );
        return commonWords.contains(word);
    }

    /**
     * 计算情感词出现次数
     */
    private long countEmotionWords(String content, Set<String> words) {
        return words.stream()
            .mapToLong(word -> countOccurrences(content, word))
            .sum();
    }

    /**
     * 计算关键词出现次数
     */
    private long countOccurrences(String content, String keyword) {
        long count = 0;
        int idx = 0;
        while ((idx = content.indexOf(keyword, idx)) != -1) {
            count++;
            idx += keyword.length();
        }
        return count;
    }

    /**
     * 提取标题格式
     */
    private String extractTitleFormat(String title) {
        if (title.matches("第[\\d]+章.*")) return "数字章节";
        if (title.matches("第[零一二三四五六七八九十百]+章.*")) return "中文数字章节";
        if (title.matches("[\\d]+.*")) return "纯数字";
        return "其他格式";
    }
}