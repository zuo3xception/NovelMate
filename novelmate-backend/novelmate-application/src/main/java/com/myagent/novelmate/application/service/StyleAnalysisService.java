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
 * 风格分析服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StyleAnalysisService {

    private final ImportedNovelRepository importedNovelRepository;
    private final ChapterRepository chapterRepository;

    // 正式用词
    private static final List<String> FORMAL_WORDS = List.of("之", "乎", "者", "也", "矣", "乃", "其", "此", "彼", "何");
    // 正面词汇
    private static final List<String> POSITIVE_WORDS = List.of("快乐", "高兴", "幸福", "爱", "希望", "成功", "喜悦", "欢笑", "温馨", "美好");
    // 负面词汇
    private static final List<String> NEGATIVE_WORDS = List.of("悲伤", "痛苦", "恨", "绝望", "失败", "死亡", "哭泣", "愤怒", "恐惧", "黑暗");

    /**
     * 分析风格
     */
    public StyleAnalysisResult analyzeStyle(Long importId) {
        ImportedNovel imported = importedNovelRepository.findById(importId)
            .orElseThrow(() -> new IllegalArgumentException("Import " + importId + " not found"));

        Long novelId = imported.getTargetNovel() != null ? imported.getTargetNovel().getId() : null;
        if (novelId == null) {
            return new StyleAnalysisResult(
                new WritingStyleFeatures(0, 0, 0, 0, 0, 0, List.of()),
                new LanguageStyle("informal", "serious", "third", "linear"),
                new AuthorFingerprint(List.of(), List.of(), List.of()),
                List.of(),
                List.of()
            );
        }

        List<Chapter> chapters = chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId);
        String fullContent = chapters.stream()
            .map(ch -> ch.getContent() != null ? ch.getContent() : "")
            .collect(Collectors.joining());

        WritingStyleFeatures features = analyzeWritingFeatures(fullContent);
        LanguageStyle languageStyle = analyzeLanguageStyle(fullContent);
        AuthorFingerprint fingerprint = analyzeAuthorFingerprint(fullContent);
        List<String> styleTags = generateStyleTags(features, languageStyle);

        return new StyleAnalysisResult(
            features,
            languageStyle,
            fingerprint,
            styleTags,
            List.of() // TODO: 基于向量相似度计算相似作者
        );
    }

    /**
     * 分析写作特征
     */
    private WritingStyleFeatures analyzeWritingFeatures(String content) {
        if (content.isEmpty()) {
            return new WritingStyleFeatures(0, 0, 0, 0, 0, 0, List.of());
        }

        // 句子分析
        String[] sentences = content.split("[。！？!.!?]");
        List<String> sentenceList = Arrays.stream(sentences)
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .toList();

        double avgSentence = sentenceList.isEmpty() ? 0 :
            sentenceList.stream().mapToInt(String::length).average().orElse(0);

        // 段落分析
        String[] paragraphs = content.split("\n");
        List<Integer> paraLengths = Arrays.stream(paragraphs)
            .map(String::trim)
            .filter(p -> !p.isEmpty())
            .map(String::length)
            .toList();

        double avgParaLen = paraLengths.isEmpty() ? 0 : paraLengths.stream().mapToInt(Integer::intValue).average().orElse(0);
        double paraVariance = paraLengths.isEmpty() ? 0 : paraLengths.stream()
            .mapToDouble(l -> Math.pow(l - avgParaLen, 2))
            .average()
            .orElse(0);

        // 对话比例
        double dialogueRatio = calculateDialogueRatio(content);

        // 词性统计（简化实现）
        long adjCount = estimateAdjectives(content);
        long verbCount = estimateVerbs(content);

        return new WritingStyleFeatures(
            Math.round(avgSentence * 100.0) / 100.0,
            Math.round(paraVariance * 100.0) / 100.0,
            Math.round(dialogueRatio * 1000.0) / 1000.0,
            Math.round((1.0 - dialogueRatio) * 1000.0) / 1000.0,
            content.isEmpty() ? 0 : Math.round((adjCount / (double) content.length()) * 1000.0) / 1000.0,
            content.isEmpty() ? 0 : Math.round((verbCount / (double) content.length()) * 1000.0) / 1000.0,
            detectRhetoricalDevices(content)
        );
    }

    /**
     * 分析语言风格
     */
    private LanguageStyle analyzeLanguageStyle(String content) {
        if (content.isEmpty()) {
            return new LanguageStyle("informal", "serious", "third", "linear");
        }

        // 正式度分析
        long formalCount = FORMAL_WORDS.stream().mapToLong(word -> countOccurrences(content, word)).sum();
        double formalRatio = formalCount / (double) content.length();
        String formality = formalRatio > 0.01 ? "formal" : "informal";

        // 基调分析
        long posCount = POSITIVE_WORDS.stream().mapToLong(word -> countOccurrences(content, word)).sum();
        long negCount = NEGATIVE_WORDS.stream().mapToLong(word -> countOccurrences(content, word)).sum();

        String tone;
        if (negCount > posCount * 1.5) {
            tone = "dark";
        } else if (posCount > negCount * 1.5) {
            tone = "optimistic";
        } else {
            tone = "serious";
        }

        // 视角分析
        long firstPerson = countOccurrences(content, "我") + countOccurrences(content, "我们");
        long thirdPerson = countOccurrences(content, "他") + countOccurrences(content, "她") + countOccurrences(content, "它");
        String narrativePerspective = firstPerson > thirdPerson ? "first" : "third";

        // 时间流分析
        long nonLinearCount = countOccurrences(content, "突然") + countOccurrences(content, "回忆") + countOccurrences(content, "曾经");
        String temporalFlow = nonLinearCount > 10 ? "non-linear" : "linear";

        return new LanguageStyle(formality, tone, narrativePerspective, temporalFlow);
    }

    /**
     * 分析作者指纹
     */
    private AuthorFingerprint analyzeAuthorFingerprint(String content) {
        if (content.isEmpty()) {
            return new AuthorFingerprint(List.of(), List.of(), List.of());
        }

        // 统计高频短语（简化实现：统计2-4字词组）
        Map<String, Integer> phraseFreq = new HashMap<>();
        for (int len = 2; len <= 4; len++) {
            for (int i = 0; i <= content.length() - len; i++) {
                String phrase = content.substring(i, i + len);
                if (isValidPhrase(phrase)) {
                    phraseFreq.merge(phrase, 1, Integer::sum);
                }
            }
        }

        // 签名短语（高频且非普通词）
        List<String> signaturePhrases = phraseFreq.entrySet().stream()
            .filter(e -> e.getValue() > 10)
            .filter(e -> !isCommonPhrase(e.getKey()))
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(20)
            .map(Map.Entry::getKey)
            .toList();

        // 独特表达（低频但独特的）
        List<String> uniqueExpressions = phraseFreq.entrySet().stream()
            .filter(e -> e.getValue() == 1)
            .filter(e -> e.getKey().length() >= 3)
            .filter(e -> !isCommonPhrase(e.getKey()))
            .limit(20)
            .map(Map.Entry::getKey)
            .toList();

        return new AuthorFingerprint(uniqueExpressions, List.of(), signaturePhrases);
    }

    /**
     * 生成风格标签
     */
    private List<String> generateStyleTags(WritingStyleFeatures features, LanguageStyle languageStyle) {
        List<String> tags = new ArrayList<>();

        if (features.avgSentenceLength() > 50) {
            tags.add("长句");
        } else if (features.avgSentenceLength() < 20) {
            tags.add("短句");
        }

        if (features.dialogueRatio() > 0.6) {
            tags.add("对话驱动");
        } else if (features.descriptionRatio() > 0.7) {
            tags.add("描写细腻");
        }

        tags.add(languageStyle.tone().equals("dark") ? "暗黑风格" :
                 languageStyle.tone().equals("optimistic") ? "轻松风格" : "严肃风格");

        tags.add(languageStyle.formality().equals("formal") ? "古典风格" : "现代风格");

        tags.add(languageStyle.narrativePerspective().equals("first") ? "第一人称" : "第三人称");

        return tags;
    }

    // ========== 辅助方法 ==========

    private double calculateDialogueRatio(String content) {
        Pattern pattern = Pattern.compile("\"[^\"]*\"|「[^」]*」|『[^』]*』");
        var matcher = pattern.matcher(content);
        int dialogueLen = 0;
        while (matcher.find()) {
            dialogueLen += matcher.group().length();
        }
        return content.isEmpty() ? 0 : (double) dialogueLen / content.length();
    }

    private List<String> detectRhetoricalDevices(String content) {
        List<String> devices = new ArrayList<>();

        // 比喻
        if (Pattern.compile("像.*一样|如同|仿佛|似的").matcher(content).find()) {
            devices.add("比喻");
        }
        // 排比
        if (Pattern.compile("(.)\\1{2,}").matcher(content).find()) {
            devices.add("排比");
        }
        // 反问
        if (Pattern.compile("难道.*[?？]|岂不").matcher(content).find()) {
            devices.add("反问");
        }
        // 夸张
        if (Pattern.compile("千万|无数|极其|无比|惊天动地").matcher(content).find()) {
            devices.add("夸张");
        }

        return devices;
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

    private long estimateAdjectives(String content) {
        // 简化实现：统计常见形容词后缀
        String[] adjSuffixes = {"的", "之", "美", "好", "大", "小", "强", "弱"};
        return Arrays.stream(adjSuffixes)
            .mapToLong(suffix -> countOccurrences(content, suffix))
            .sum() / 2;
    }

    private long estimateVerbs(String content) {
        // 简化实现：统计常见动词
        String[] verbs = {"是", "有", "做", "说", "看", "听", "走", "来", "去", "想"};
        return Arrays.stream(verbs)
            .mapToLong(verb -> countOccurrences(content, verb))
            .sum();
    }

    private boolean isValidPhrase(String phrase) {
        // 过滤纯数字、纯标点
        return phrase.matches("[\\u4e00-\\u9fa5]+");
    }

    private boolean isCommonPhrase(String phrase) {
        Set<String> commonPhrases = Set.of(
            "不是", "没有", "可以", "就是", "这样", "那个", "这个", "什么", "怎么",
            "他们", "我们", "自己", "一些", "一样", "一个", "那种", "这种"
        );
        return commonPhrases.contains(phrase);
    }
}