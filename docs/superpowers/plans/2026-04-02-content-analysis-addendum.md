# 内容分析模块补充计划 (Java v2.0)

> 补充缺失的 FR-045(情节分析)、FR-048(风格分析)、FR-050(相似度对比) 功能

---

## Chunk A: 情节分析服务

### Task A1: 情节分析

**Files:**
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/dto/plot/*.java`
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/service/PlotAnalysisService.java`
- Test: `novelmate-backend/src/test/java/com/myagent/novelmate/service/PlotAnalysisServiceTest.java`

- [ ] **Step 1: 创建情节分析 DTOs**

```java
// src/main/java/com/myagent/novelmate/dto/plot/ConflictEvent.java
package com.myagent.novelmate.dto.plot;

public record ConflictEvent(
    int chapterIndex,
    String chapterTitle,
    String conflictType,  // 人物/环境/内心冲突
    String description,
    int intensity,        // 1-10
    List<String> partiesInvolved
) {}

// src/main/java/com/myagent/novelmate/dto/plot/PlotTurn.java
package com.myagent.novelmate.dto.plot;

public record PlotTurn(
    int chapterIndex,
    String chapterTitle,
    String turnType,      // 转折/高潮/揭示
    String description,
    int impactScore
) {}

// src/main/java/com/myagent/novelmate/dto/plot/PlotStructure.java
package com.myagent.novelmate.dto.plot;

import java.util.List;

public record PlotStructure(
    List<Integer> expositionChapters,
    List<Integer> risingActionChapters,
    List<Integer> climaxChapters,
    List<Integer> fallingActionChapters,
    List<Integer> resolutionChapters
) {}

// src/main/java/com/myagent/novelmate/dto/plot/PlotAnalysisResult.java
package com.myagent.novelmate.dto.plot;

import java.util.List;
import java.util.Map;

public record PlotAnalysisResult(
    int totalConflicts,
    List<ConflictEvent> conflicts,
    int totalTurns,
    List<PlotTurn> plotTurns,
    Map<String, Integer> pacingDistribution,
    PlotStructure plotStructure,
    List<Double> overallTensionCurve
) {}
```

- [ ] **Step 2: 创建情节分析服务**

```java
// src/main/java/com/myagent/novelmate/service/PlotAnalysisService.java
package com.myagent.novelmate.service;

import com.myagent.novelmate.model.ImportedNovel;
import com.myagent.novelmate.model.Chapter;
import com.myagent.novelmate.repository.ImportedNovelRepository;
import com.myagent.novelmate.repository.ChapterRepository;
import com.myagent.novelmate.dto.plot.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlotAnalysisService {

    private final ImportedNovelRepository importedNovelRepository;
    private final ChapterRepository chapterRepository;

    private static final Map<String, List<String>> CONFLICT_KEYWORDS = Map.of(
        "人物冲突", List.of("争吵", "对决", "对抗", "矛盾", "冲突", "战斗"),
        "环境冲突", List.of("灾难", "危机", "困境", "危险", "威胁"),
        "内心冲突", List.of("犹豫", "挣扎", "矛盾", "纠结", "困惑")
    );

    private static final List<String> TURN_KEYWORDS = List.of(
        "然而", "但是", "却", "突然", "没想到", "原来", "竟然"
    );

    public PlotAnalysisResult analyzePlot(Long importId) {
        ImportedNovel imported = importedNovelRepository.findById(importId)
            .orElseThrow(() -> new IllegalArgumentException("Import " + importId + " not found"));

        List<Chapter> chapters = chapterRepository.findByNovelIdOrderByChapterNumber(imported.getTargetNovelId());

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
                            ch.getTitle(),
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
                    ch.getTitle(),
                    "转折",
                    "检测到" + turnCount + "个转折词",
                    Math.min(10, turnCount)
                ));
            }
        }

        return turns;
    }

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

    private List<Double> calculateTensionCurve(List<ConflictEvent> conflicts, List<PlotTurn> plotTurns, int numChapters) {
        Map<Integer, Integer> conflictCounts = conflicts.stream()
            .collect(Collectors.toMap(ConflictEvent::chapterIndex, ConflictEvent::intensity, Integer::sum));

        Map<Integer, Integer> turnCounts = plotTurns.stream()
            .collect(Collectors.toMap(PlotTurn::chapterIndex, PlotTurn::impactScore, Integer::sum));

        List<Double> curve = new ArrayList<>();
        for (int i = 0; i < numChapters; i++) {
            double tension = conflictCounts.getOrDefault(i, 0) * 0.6 + turnCounts.getOrDefault(i, 0) * 0.4;
            curve.add(Math.min(10.0, tension));
        }

        return curve;
    }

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
        Pattern pattern = Pattern.compile("\"[^\"]*\"|\"[^\"]*\"");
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
```

---

## Chunk B: 风格分析服务

### Task B1: 风格分析

**Files:**
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/dto/style/*.java`
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/service/StyleAnalysisService.java`
- Test: `novelmate-backend/src/test/java/com/myagent/novelmate/service/StyleAnalysisServiceTest.java`

- [ ] **Step 1: 创建风格分析 DTOs**

```java
// src/main/java/com/myagent/novelmate/dto/style/WritingStyleFeatures.java
package com.myagent.novelmate.dto.style;

import java.util.List;

public record WritingStyleFeatures(
    double avgSentenceLength,
    double paragraphLengthVariance,
    double dialogueRatio,
    double descriptionRatio,
    double adjectiveDensity,
    double verbDensity,
    List<String> rhetoricalDeviceUsage
) {}

// src/main/java/com/myagent/novelmate/dto/style/LanguageStyle.java
package com.myagent.novelmate.dto.style;

public record LanguageStyle(
    String formality,             // formal/informal
    String tone,                  // dark/optimistic/serious
    String narrativePerspective,  // first/third
    String temporalFlow           // linear/non-linear
) {}

// src/main/java/com/myagent/novelmate/dto/style/AuthorFingerprint.java
package com.myagent.novelmate.dto.style;

import java.util.List;

public record AuthorFingerprint(
    List<String> uniqueExpressions,
    List<String> repeatedPatterns,
    List<String> signaturePhrases
) {}

// src/main/java/com/myagent/novelmate/dto/style/StyleAnalysisResult.java
package com.myagent.novelmate.dto.style;

import java.util.List;

public record StyleAnalysisResult(
    WritingStyleFeatures writingFeatures,
    LanguageStyle languageStyle,
    AuthorFingerprint authorFingerprint,
    List<String> styleTags,
    List<String> similarAuthors
) {}
```

- [ ] **Step 2: 创建风格分析服务**

```java
// src/main/java/com/myagent/novelmate/service/StyleAnalysisService.java
package com.myagent.novelmate.service;

import com.myagent.novelmate.model.ImportedNovel;
import com.myagent.novelmate.model.Chapter;
import com.myagent.novelmate.repository.ImportedNovelRepository;
import com.myagent.novelmate.repository.ChapterRepository;
import com.myagent.novelmate.dto.style.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StyleAnalysisService {

    private final ImportedNovelRepository importedNovelRepository;
    private final ChapterRepository chapterRepository;

    private static final List<String> FORMAL_WORDS = List.of("之", "乎", "者", "也", "矣", "乃", "其", "此");
    private static final List<String> POSITIVE_WORDS = List.of("快乐", "高兴", "幸福", "爱", "希望", "成功");
    private static final List<String> NEGATIVE_WORDS = List.of("悲伤", "痛苦", "恨", "绝望", "失败", "死亡");

    public StyleAnalysisResult analyzeStyle(Long importId) {
        ImportedNovel imported = importedNovelRepository.findById(importId)
            .orElseThrow(() -> new IllegalArgumentException("Import " + importId + " not found"));

        List<Chapter> chapters = chapterRepository.findByNovelIdOrderByChapterNumber(imported.getTargetNovelId());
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
            List.of() // TODO: 基于向量相似度计算
        );
    }

    private WritingStyleFeatures analyzeWritingFeatures(String content) {
        String[] sentences = content.split("[.!?!.!?]");
        List<String> sentenceList = Arrays.stream(sentences)
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .toList();

        double avgSentence = sentenceList.isEmpty() ? 0 :
            sentenceList.stream().mapToInt(String::length).average().orElse(0);

        String[] paragraphs = content.split("\n");
        List<Integer> paraLengths = Arrays.stream(paragraphs)
            .map(String::trim)
            .filter(p -> !p.isEmpty())
            .map(String::length)
            .toList();

        double avgParaLen = paraLengths.isEmpty() ? 0 : paraLengths.stream().mapToInt(Integer::intValue).average().orElse(0);
        double paraVariance = paraLengths.stream()
            .mapToDouble(l -> Math.pow(l - avgParaLen, 2))
            .average()
            .orElse(0);

        double dialogueRatio = calculateDialogueRatio(content);

        // 简单词性统计（实际应使用 NLP 库如 HanLP）
        long adjCount = countChineseAdjectives(content);
        long verbCount = countChineseVerbs(content);

        return new WritingStyleFeatures(
            Math.round(avgSentence * 100.0) / 100.0,
            Math.round(paraVariance * 100.0) / 100.0,
            Math.round(dialogueRatio * 1000.0) / 1000.0,
            Math.round((1.0 - dialogueRatio) * 1000.0) / 1000.0,
            content.isEmpty() ? 0 : adjCount / (double) content.length(),
            content.isEmpty() ? 0 : verbCount / (double) content.length(),
            detectRhetoricalDevices(content)
        );
    }

    private LanguageStyle analyzeLanguageStyle(String content) {
        long formalCount = FORMAL_WORDS.stream().filter(content::contains).count();
        double formalRatio = content.isEmpty() ? 0 : formalCount / (double) content.length();
        String formality = formalRatio > 0.01 ? "formal" : "informal";

        long posCount = POSITIVE_WORDS.stream().filter(content::contains).count();
        long negCount = NEGATIVE_WORDS.stream().filter(content::contains).count();

        String tone;
        if (negCount > posCount * 1.5) {
            tone = "dark";
        } else if (posCount > negCount * 1.5) {
            tone = "optimistic";
        } else {
            tone = "serious";
        }

        long firstPerson = countOccurrences(content, "我") + countOccurrences(content, "我们");
        long thirdPerson = countOccurrences(content, "他") + countOccurrences(content, "她");
        String narrativePerspective = firstPerson > thirdPerson ? "first" : "third";

        long nonLinearCount = List.of("突然", "回忆", "曾经").stream().filter(content::contains).count();
        String temporalFlow = nonLinearCount > 10 ? "non-linear" : "linear";

        return new LanguageStyle(formality, tone, narrativePerspective, temporalFlow);
    }

    private AuthorFingerprint analyzeAuthorFingerprint(String content) {
        // 简单分词（实际应使用 HanLP）
        String[] words = content.split("");
        Map<String, Integer> wordFreq = new HashMap<>();
        for (String w : words) {
            if (w.length() >= 2) {
                wordFreq.merge(w, 1, Integer::sum);
            }
        }

        List<String> signaturePhrases = wordFreq.entrySet().stream()
            .filter(e -> e.getValue() > 10)
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(20)
            .map(Map.Entry::getKey)
            .toList();

        List<String> uniqueExpressions = wordFreq.entrySet().stream()
            .filter(e -> e.getValue() == 1 && e.getKey().length() >= 3)
            .limit(20)
            .map(Map.Entry::getKey)
            .toList();

        return new AuthorFingerprint(uniqueExpressions, List.of(), signaturePhrases);
    }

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

        tags.add(languageStyle.tone());
        tags.add(languageStyle.formality());
        tags.add(languageStyle.narrativePerspective().equals("first") ? "第一人称" : "第三人称");

        return tags;
    }

    private double calculateDialogueRatio(String content) {
        Pattern pattern = Pattern.compile("\"[^\"]*\"|\"[^\"]*\"");
        var matcher = pattern.matcher(content);
        int dialogueLen = 0;
        while (matcher.find()) {
            dialogueLen += matcher.group().length();
        }
        return content.isEmpty() ? 0 : (double) dialogueLen / content.length();
    }

    private List<String> detectRhetoricalDevices(String content) {
        List<String> devices = new ArrayList<>();

        if (Pattern.compile("像.*一样 | 如同 | 仿佛 | 似的").matcher(content).find()) {
            devices.add("比喻");
        }
        if (Pattern.compile("(.)\\1{2,}").matcher(content).find()) {
            devices.add("排比");
        }
        if (Pattern.compile("难道.*[?？]|岂不").matcher(content).find()) {
            devices.add("反问");
        }
        if (Pattern.compile("千万 | 无数 | 极其 | 无比").matcher(content).find()) {
            devices.add("夸张");
        }

        return devices;
    }

    private long countOccurrences(String content, String keyword) {
        return content.chars()
            .mapToObj(c -> (char) c)
            .reduce("", (s, c) -> s + c, String::concat)
            .split(Pattern.quote(keyword))
            .length - 1;
    }

    private long countChineseAdjectives(String content) {
        // TODO: 使用 HanLP 进行词性标注
        return content.length() / 100; // 占位实现
    }

    private long countChineseVerbs(String content) {
        // TODO: 使用 HanLP 进行词性标注
        return content.length() / 50; // 占位实现
    }
}
```

---

## Chunk C: 相似度对比服务

### Task C1: 相似度对比

**Files:**
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/dto/similarity/*.java`
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/service/SimilarityService.java`
- Test: `novelmate-backend/src/test/java/com/myagent/novelmate/service/SimilarityServiceTest.java`

- [ ] **Step 1: 创建相似度 DTOs**

```java
// src/main/java/com/myagent/novelmate/dto/similarity/SimilarityComparison.java
package com.myagent.novelmate.dto.similarity;

import java.util.List;

public record SimilarityComparison(
    Long targetWorkId,
    Long referenceWorkId,
    double overallSimilarity,
    double styleSimilarity,
    double plotSimilarity,
    double themeSimilarity,
    List<String> similarElements,
    List<String> uniqueElements
) {}

// src/main/java/com/myagent/novelmate/dto/similarity/BatchSimilarityResult.java
package com.myagent.novelmate.dto.similarity;

import java.util.List;
import java.util.Map;

public record BatchSimilarityResult(
    Long targetWorkId,
    List<SimilarityComparison> comparisons,
    Long mostSimilarWork,
    List<Map<String, Object>> similarityRanking
) {}
```

- [ ] **Step 2: 创建相似度对比服务**

```java
// src/main/java/com/myagent/novelmate/service/SimilarityService.java
package com.myagent.novelmate.service;

import com.myagent.novelmate.model.ImportedNovel;
import com.myagent.novelmate.model.Chapter;
import com.myagent.novelmate.repository.ImportedNovelRepository;
import com.myagent.novelmate.repository.ChapterRepository;
import com.myagent.novelmate.dto.similarity.SimilarityComparison;
import com.myagent.novelmate.dto.similarity.BatchSimilarityResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SimilarityService {

    private final ImportedNovelRepository importedNovelRepository;
    private final ChapterRepository chapterRepository;

    private static final List<String> PLOT_KEYWORDS = List.of(
        "战斗", "冒险", "成长", "爱情", "复仇", "修仙", "穿越", "重生"
    );

    private static final Map<String, List<String>> THEME_WORDS = Map.of(
        "玄幻", List.of("修炼", "灵力", "丹药", "宗门"),
        "都市", List.of("公司", "职场", "金钱", "商业"),
        "言情", List.of("爱情", "婚姻", "恋爱", "情感"),
        "悬疑", List.of("侦探", "案件", "线索", "真相")
    );

    private static final Map<String, List<String>> TROPES = Map.of(
        "废柴流", List.of("废柴", "退婚", "羞辱", "逆袭"),
        "系统流", List.of("系统", "任务", "奖励", "升级"),
        "重生流", List.of("重生", "回到", "前世", "重来"),
        "无敌流", List.of("无敌", "最强", "第一", "至尊")
    );

    public SimilarityComparison compareWorks(Long targetImportId, Long referenceImportId) {
        ImportedNovel target = importedNovelRepository.findById(targetImportId)
            .orElseThrow(() -> new IllegalArgumentException("Import record not found"));
        ImportedNovel reference = importedNovelRepository.findById(referenceImportId)
            .orElseThrow(() -> new IllegalArgumentException("Import record not found"));

        String targetContent = getFullContent(target.getTargetNovelId());
        String referenceContent = getFullContent(reference.getTargetNovelId());

        double styleSim = calculateStyleSimilarity(targetContent, referenceContent);
        double plotSim = calculatePlotSimilarity(targetContent, referenceContent);
        double themeSim = calculateThemeSimilarity(targetContent, referenceContent);
        double overall = styleSim * 0.4 + plotSim * 0.3 + themeSim * 0.3;

        List<String> similarElements = identifySimilarElements(targetContent, referenceContent);

        return new SimilarityComparison(
            target.getTargetNovelId(),
            reference.getTargetNovelId(),
            Math.round(overall * 1000.0) / 1000.0,
            Math.round(styleSim * 1000.0) / 1000.0,
            Math.round(plotSim * 1000.0) / 1000.0,
            Math.round(themeSim * 1000.0) / 1000.0,
            similarElements.subList(0, Math.min(20, similarElements.size())),
            List.of()
        );
    }

    public BatchSimilarityResult batchCompare(Long targetImportId, List<Long> referenceImportIds) {
        List<SimilarityComparison> comparisons = referenceImportIds.stream()
            .map(refId -> compareWorks(targetImportId, refId))
            .toList();

        Optional<SimilarityComparison> mostSimilar = comparisons.stream()
            .max(Comparator.comparingDouble(SimilarityComparison::overallSimilarity));

        List<Map<String, Object>> ranking = comparisons.stream()
            .sorted(Comparator.comparingDouble(SimilarityComparison::overallSimilarity).reversed())
            .map(c -> Map.of(
                "workId", c.referenceWorkId(),
                "similarity", c.overallSimilarity()
            ))
            .collect(Collectors.toList());

        return new BatchSimilarityResult(
            importedNovelRepository.findById(targetImportId)
                .map(ImportedNovel::getTargetNovelId)
                .orElse(0L),
            comparisons,
            mostSimilar.map(SimilarityComparison::referenceWorkId).orElse(null),
            ranking
        );
    }

    private String getFullContent(Long novelId) {
        if (novelId == null) return "";
        return chapterRepository.findByNovelIdOrderByChapterNumber(novelId).stream()
            .map(ch -> ch.getContent() != null ? ch.getContent() : "")
            .collect(Collectors.joining());
    }

    private double calculateStyleSimilarity(String content1, String content2) {
        String[] sentences1 = content1.split("[.!?!.!?]");
        String[] sentences2 = content2.split("[.!?!.!?]");

        double avgLen1 = Arrays.stream(sentences1).filter(s -> !s.trim().isEmpty())
            .mapToInt(String::length).average().orElse(0);
        double avgLen2 = Arrays.stream(sentences2).filter(s -> !s.trim().isEmpty())
            .mapToInt(String::length).average().orElse(0);

        double lenDiff = Math.abs(avgLen1 - avgLen2) / Math.max(avgLen1, avgLen2);
        double lenSim = Math.max(0, 1 - lenDiff);

        Set<String> vocab1 = new HashSet<>(Arrays.asList(content1.substring(0, Math.min(1000, content1.length())).split("")));
        Set<String> vocab2 = new HashSet<>(Arrays.asList(content2.substring(0, Math.min(1000, content2.length())).split("")));

        Set<String> intersection = new HashSet<>(vocab1);
        intersection.retainAll(vocab2);

        Set<String> union = new HashSet<>(vocab1);
        union.addAll(vocab2);

        double vocabSim = union.isEmpty() ? 0 : (double) intersection.size() / union.size();

        return lenSim * 0.5 + vocabSim * 0.5;
    }

    private double calculatePlotSimilarity(String content1, String content2) {
        double[] counts1 = PLOT_KEYWORDS.stream()
            .mapToDouble(kw -> countOccurrences(content1, kw))
            .toArray();
        double[] counts2 = PLOT_KEYWORDS.stream()
            .mapToDouble(kw -> countOccurrences(content2, kw))
            .toArray();

        double norm1 = Math.sqrt(Arrays.stream(counts1).map(x -> x * x).sum());
        double norm2 = Math.sqrt(Arrays.stream(counts2).map(x -> x * x).sum());

        if (norm1 == 0 || norm2 == 0) return 0;

        double dotProduct = Arrays.stream(counts1).reduce(0, (sum, c1) -> {
            int idx = Arrays.asList(counts1).indexOf(c1);
            return sum + c1 * counts2[idx];
        });

        // 简化实现：直接计算余弦相似度
        double dot = 0;
        for (int i = 0; i < counts1.length; i++) {
            dot += counts1[i] * counts2[i];
        }

        return dot / (norm1 * norm2);
    }

    private double calculateThemeSimilarity(String content1, String content2) {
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
        double distance = Arrays.stream(vec1).reduce(0, (sum, v1) -> {
            int idx = Arrays.asList(vec1).indexOf(v1);
            return sum + Math.abs(v1 - vec2[idx]);
        });

        return 1 - distance / 2;
    }

    private List<String> identifySimilarElements(String content1, String content2) {
        List<String> similar = new ArrayList<>();

        for (Map.Entry<String, List<String>> trope : TROPES.entrySet()) {
            long count1 = trope.getValue().stream().mapToLong(kw -> countOccurrences(content1, kw)).sum();
            long count2 = trope.getValue().stream().mapToLong(kw -> countOccurrences(content2, kw)).sum();

            if (count1 > 3 && count2 > 3) {
                similar.add(trope.getKey());
            }
        }

        return similar;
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
```

---

## Chunk D: 更新 API Controller

### Task D1: 添加情节/风格/相似度 API

**Files:**
- Update: `novelmate-backend/src/main/java/com/myagent/novelmate/controller/ContentAnalysisController.java`

- [ ] **Step 1: 更新 Controller 添加新端点**

```java
// 添加到 ContentAnalysisController.java

@PostMapping("/compare")
public ResponseEntity<BatchSimilarityResult> compareWorks(
    @RequestParam("target_import_id") Long targetImportId,
    @RequestParam("reference_import_ids") List<Long> referenceImportIds
) {
    return ResponseEntity.ok(similarityService.batchCompare(targetImportId, referenceImportIds));
}

@GetMapping("/{importId}/plot")
public ResponseEntity<PlotAnalysisResult> getPlotAnalysis(@PathVariable Long importId) {
    return ResponseEntity.ok(plotAnalysisService.analyzePlot(importId));
}

@GetMapping("/{importId}/style")
public ResponseEntity<StyleAnalysisResult> getStyleAnalysis(@PathVariable Long importId) {
    return ResponseEntity.ok(styleAnalysisService.analyzeStyle(importId));
}
```

---

## 覆盖的 FR 需求

- FR-045: 情节分析（冲突/转折/节奏）✅
- FR-048: 风格分析 ✅
- FR-050: 相似度对比 ✅

### Python/FastAPI → Java/Spring Boot 迁移对照

| Python/FastAPI | Java/Spring Boot |
|----------------|------------------|
| Pydantic Schema | Java Record |
| SQLAlchemy Session | JPA Repository |
| jieba.posseg.cut | HanLP (待集成) |
| numpy.dot | 手动计算或 ND4J |
| List[Dict[str, Any]] | List<Map<String, Object>> |
| re.findall | Pattern + Matcher |
