package com.myagent.novelmate.application.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.myagent.novelmate.application.dto.validation.*;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.domain.analysis.AIAnalysisResult;
import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.character.CharacterRelationship;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.domain.outline.Outline;
import com.myagent.novelmate.domain.world.WorldElement;
import com.myagent.novelmate.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ValidationService {

    private final LlmClient llmClient;
    private final ObjectMapper objectMapper;
    private final NovelRepository novelRepository;
    private final ChapterRepository chapterRepository;
    private final CharacterRepository characterRepository;
    private final CharacterRelationshipRepository relationshipRepository;
    private final OutlineRepository outlineRepository;
    private final WorldElementRepository worldElementRepository;
    private final AIAnalysisResultRepository analysisResultRepository;

    // ==================== FR-065: 章节大纲校验 ====================

    @Transactional
    public ValidationResultResponse validateChapterOutline(Long novelId, Long chapterId) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        List<Outline> outlines = outlineRepository.findByNovelIdOrderBySortOrderAsc(novelId);

        String prompt = buildOutlineValidationPrompt(novel, chapter, outlines);
        String result = llmClient.generate(prompt, LlmClient.GenerationOptions.jsonOutput());

        saveAnalysisResult(novelId, chapterId, "CHAPTER_OUTLINE_VALIDATE", prompt, result);

        return parseValidationResult(novelId, chapterId, "CHAPTER_OUTLINE", result);
    }

    private String buildOutlineValidationPrompt(Novel novel, Chapter chapter, List<Outline> outlines) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请校验以下章节内容是否与大纲设定一致：\n\n");

        prompt.append("【小说信息】\n");
        prompt.append("标题：").append(novel.getTitle()).append("\n");
        prompt.append("类型：").append(novel.getGenre() != null ? novel.getGenre() : "未分类").append("\n\n");

        prompt.append("【章节信息】\n");
        prompt.append("章节号：第").append(chapter.getChapterNumber()).append("章\n");
        prompt.append("标题：").append(chapter.getTitle()).append("\n");
        String content = chapter.getContent();
        prompt.append("内容摘要：\n");
        prompt.append(content != null && content.length() > 2000 ? content.substring(0, 2000) : (content != null ? content : "无内容"));
        prompt.append("\n\n");

        prompt.append("【大纲设定】\n");
        for (Outline o : outlines) {
            prompt.append("- ").append(o.getTitle()).append("\n");
            if (o.getContent() != null) {
                prompt.append("  内容：").append(o.getContent()).append("\n");
            }
            if (o.getStartChapterNumber() != null && o.getEndChapterNumber() != null) {
                prompt.append("  章节范围：第").append(o.getStartChapterNumber()).append("章 - 第").append(o.getEndChapterNumber()).append("章\n");
            }
        }

        prompt.append("\n【校验要求】\n");
        prompt.append("请检查章节内容：\n");
        prompt.append("1. 是否符合对应大纲的情节发展方向\n");
        prompt.append("2. 是否遗漏大纲设定的关键情节\n");
        prompt.append("3. 是否有超出大纲的额外情节（是否合理）\n");
        prompt.append("4. 角色行为是否符合大纲设定\n\n");

        prompt.append("【输出格式】JSON\n");
        prompt.append("{\"overallScore\": 0-100分数, \"passed\": true/false, ");
        prompt.append("\"issues\": [{\"issueType\": \"OUTLINE_DEVIATION/MISSING_ELEMENT/PLOT_HOLE等\", ");
        prompt.append("\"severity\": \"low/medium/high\", \"description\": \"问题描述\", ");
        prompt.append("\"location\": \"位置\", \"affectedCharacter\": \"相关角色\", ");
        prompt.append("\"evidence\": \"原文依据\", \"suggestion\": \"修改建议\"}], ");
        prompt.append("\"summary\": \"整体评价\"}\n");

        return prompt.toString();
    }

    // ==================== FR-066: 章节角色一致性校验 ====================

    @Transactional
    public ValidationResultResponse validateChapterCharacterConsistency(Long novelId, Long chapterId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        List<Character> characters = characterRepository.findByNovelIdOrderByCreatedAtDesc(novelId);
        List<CharacterRelationship> relationships = characters.stream()
                .flatMap(c -> relationshipRepository.findByCharacterId(c.getId()).stream())
                .toList();

        String prompt = buildCharacterValidationPrompt(chapter, characters, relationships);
        String result = llmClient.generate(prompt, LlmClient.GenerationOptions.jsonOutput());

        saveAnalysisResult(novelId, chapterId, "CHAPTER_CHARACTER_VALIDATE", prompt, result);

        return parseValidationResult(novelId, chapterId, "CHAPTER_CHARACTER", result);
    }

    private String buildCharacterValidationPrompt(Chapter chapter, List<Character> characters, List<CharacterRelationship> relationships) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请校验以下章节中角色的一致性：\n\n");

        prompt.append("【章节内容】\n");
        String content = chapter.getContent();
        prompt.append("章节号：第").append(chapter.getChapterNumber()).append("章《").append(chapter.getTitle()).append("》\n");
        prompt.append(content != null && content.length() > 3000 ? content.substring(0, 3000) : (content != null ? content : "无内容"));
        prompt.append("\n\n");

        prompt.append("【角色设定】\n");
        for (Character c : characters) {
            prompt.append("- 姓名：").append(c.getName()).append("\n");
            if (c.getIdentity() != null) prompt.append("  身份：").append(c.getIdentity()).append("\n");
            if (c.getPersonality() != null) prompt.append("  性格：").append(c.getPersonality()).append("\n");
            if (c.getAppearance() != null) prompt.append("  外貌：").append(c.getAppearance()).append("\n");
            if (c.getBackground() != null) prompt.append("  背景：").append(c.getBackground()).append("\n");
        }

        if (!relationships.isEmpty()) {
            prompt.append("\n【角色关系】\n");
            for (CharacterRelationship r : relationships.stream().limit(10).toList()) {
                prompt.append("- ").append(r.getCharacter().getName())
                        .append(" 与 ").append(r.getRelatedCharacter().getName())
                        .append("：").append(r.getRelationshipType()).append("\n");
            }
        }

        prompt.append("\n【校验要求】\n");
        prompt.append("请检查章节中的角色表现：\n");
        prompt.append("1. 角色名称是否一致（有无改名、昵称变化）\n");
        prompt.append("2. 角色性格是否符合设定（有无性格突变）\n");
        prompt.append("3. 角色关系是否符合设定\n");
        prompt.append("4. 角色能力是否合理（有无突然获得/失去能力）\n");
        prompt.append("5. 角色外貌描述是否一致\n\n");

        prompt.append("【输出格式】JSON\n");
        prompt.append("{\"overallScore\": 0-100分数, \"passed\": true/false, ");
        prompt.append("\"issues\": [{\"issueType\": \"NAME_INCONSISTENCY/PERSONALITY_SHIFT/RELATIONSHIP_CHANGE/ABILITY_CHANGE等\", ");
        prompt.append("\"severity\": \"low/medium/high\", \"description\": \"问题描述\", ");
        prompt.append("\"location\": \"位置\", \"affectedCharacter\": \"角色名\", ");
        prompt.append("\"evidence\": \"原文依据\", \"suggestion\": \"修改建议\"}], ");
        prompt.append("\"summary\": \"整体评价\"}\n");

        return prompt.toString();
    }

    // ==================== FR-067: 全书一致性校验 ====================

    @Transactional
    public ValidationResultResponse validateNovelConsistency(Long novelId, String validationType) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        List<Chapter> chapters = chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId);
        List<Character> characters = characterRepository.findByNovelIdOrderByCreatedAtDesc(novelId);
        List<Outline> outlines = outlineRepository.findByNovelIdOrderBySortOrderAsc(novelId);
        List<WorldElement> worldElements = worldElementRepository.findByNovelIdOrderByCreatedAtDesc(novelId);

        String prompt = buildNovelValidationPrompt(novel, chapters, characters, outlines, worldElements, validationType);
        String result = llmClient.generate(prompt, LlmClient.GenerationOptions.jsonOutput());

        saveAnalysisResult(novelId, null, "NOVEL_" + validationType.toUpperCase() + "_VALIDATE", prompt, result);

        return parseValidationResult(novelId, null, "NOVEL_" + validationType.toUpperCase(), result);
    }

    private String buildNovelValidationPrompt(Novel novel, List<Chapter> chapters, List<Character> characters,
                                              List<Outline> outlines, List<WorldElement> worldElements, String validationType) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请对以下小说进行全面一致性校验：\n\n");

        prompt.append("【小说信息】\n");
        prompt.append("标题：").append(novel.getTitle()).append("\n");
        prompt.append("类型：").append(novel.getGenre() != null ? novel.getGenre() : "未分类").append("\n");
        prompt.append("简介：").append(novel.getSynopsis() != null ? novel.getSynopsis() : "无").append("\n");
        prompt.append("总字数：").append(novel.getCurrentWordCount()).append("\n");
        prompt.append("章节数：").append(chapters.size()).append("\n\n");

        // 章节摘要（取前5章和后5章的关键内容）
        prompt.append("【章节概要】\n");
        int maxChapters = Math.min(10, chapters.size());
        for (int i = 0; i < maxChapters; i++) {
            Chapter ch = chapters.get(i < 5 ? i : chapters.size() - maxChapters + i);
            String summary = summarizeContent(ch.getContent(), 300);
            prompt.append("第").append(ch.getChapterNumber()).append("章《").append(ch.getTitle()).append("》：").append(summary).append("\n");
        }

        prompt.append("\n【角色设定】\n");
        for (Character c : characters.stream().limit(10).toList()) {
            prompt.append("- ").append(c.getName()).append("（").append(c.getIdentity() != null ? c.getIdentity() : "未知").append("）\n");
        }

        if (!worldElements.isEmpty()) {
            prompt.append("\n【世界观设定】\n");
            for (WorldElement w : worldElements.stream().limit(10).toList()) {
                prompt.append("- ").append(w.getName()).append("（").append(w.getType()).append("）\n");
            }
        }

        prompt.append("\n【校验类型】").append(validationType).append("\n");
        prompt.append("\n【校验要求】\n");

        switch (validationType.toLowerCase()) {
            case "character":
                prompt.append("检查全书角色一致性：\n");
                prompt.append("1. 角色性格是否前后一致\n");
                prompt.append("2. 角色发展是否合理\n");
                prompt.append("3. 角色关系变化是否合理\n");
                prompt.append("4. 角色能力成长是否合理\n");
                break;
            case "plot":
                prompt.append("检查全书情节一致性：\n");
                prompt.append("1. 主线情节是否连贯\n");
                prompt.append("2. 伏笔是否正确揭示\n");
                prompt.append("3. 情节转折是否合理\n");
                prompt.append("4. 是否有情节漏洞\n");
                break;
            case "world":
                prompt.append("检查全书世界观一致性：\n");
                prompt.append("1. 世界设定是否统一\n");
                prompt.append("2. 规则是否被违反\n");
                prompt.append("3. 地理/时间设定是否合理\n");
                break;
            case "timeline":
                prompt.append("检查全书时间线一致性：\n");
                prompt.append("1. 时间推进是否合理\n");
                prompt.append("2. 角色年龄变化是否合理\n");
                prompt.append("3. 事件先后顺序是否正确\n");
                break;
            default:
                prompt.append("进行全面一致性检查\n");
        }

        prompt.append("\n【输出格式】JSON\n");
        prompt.append("{\"overallScore\": 0-100分数, \"passed\": true/false, ");
        prompt.append("\"issues\": [{\"issueType\": \"问题类型\", ");
        prompt.append("\"severity\": \"low/medium/high\", \"description\": \"问题描述\", ");
        prompt.append("\"location\": \"位置（章节号或位置描述）\", \"affectedCharacter\": \"相关角色\", ");
        prompt.append("\"affectedElement\": \"相关设定元素\", \"evidence\": \"原文依据\", \"suggestion\": \"修改建议\"}], ");
        prompt.append("\"summary\": \"整体评价\"}\n");

        return prompt.toString();
    }

    // ==================== FR-068: 章节综合校验 ====================

    @Transactional
    public ChapterValidationResponse validateChapter(Long novelId, ChapterValidationRequest request) {
        Chapter chapter = chapterRepository.findById(request.chapterId())
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + request.chapterId()));

        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        List<Character> characters = characterRepository.findByNovelIdOrderByCreatedAtDesc(novelId);
        List<Outline> outlines = outlineRepository.findByNovelIdOrderBySortOrderAsc(novelId);
        List<WorldElement> worldElements = worldElementRepository.findByNovelIdOrderByCreatedAtDesc(novelId);
        List<Chapter> allChapters = chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId);

        String prompt = buildChapterValidationPrompt(novel, chapter, characters, outlines, worldElements, allChapters, request);
        String result = llmClient.generate(prompt, LlmClient.GenerationOptions.jsonOutput());

        saveAnalysisResult(novelId, request.chapterId(), "CHAPTER_FULL_VALIDATE", prompt, result);

        return parseChapterValidationResponse(novelId, chapter, result);
    }

    private String buildChapterValidationPrompt(Novel novel, Chapter chapter, List<Character> characters,
                                                List<Outline> outlines, List<WorldElement> worldElements,
                                                List<Chapter> previousChapters, ChapterValidationRequest request) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请对以下章节进行全面校验：\n\n");

        prompt.append("【小说信息】\n");
        prompt.append("标题：").append(novel.getTitle()).append("\n");
        prompt.append("类型：").append(novel.getGenre() != null ? novel.getGenre() : "未分类").append("\n\n");

        prompt.append("【章节信息】\n");
        prompt.append("章节号：第").append(chapter.getChapterNumber()).append("章\n");
        prompt.append("标题：").append(chapter.getTitle()).append("\n");
        prompt.append("字数：").append(chapter.getWordCount()).append("\n");
        prompt.append("内容：\n");
        String content = chapter.getContent();
        prompt.append(content != null && content.length() > 3000 ? content.substring(0, 3000) : (content != null ? content : "无内容"));
        prompt.append("\n\n");

        // 前一章摘要（用于情节连贯性检查）
        if (!previousChapters.isEmpty()) {
            Chapter prevChapter = previousChapters.stream()
                    .filter(c -> c.getChapterNumber() == chapter.getChapterNumber() - 1)
                    .findFirst()
                    .orElse(null);
            if (prevChapter != null) {
                prompt.append("【前一章概要】\n");
                prompt.append("第").append(prevChapter.getChapterNumber()).append("章《").append(prevChapter.getTitle()).append("》：\n");
                prompt.append(summarizeContent(prevChapter.getContent(), 500)).append("\n\n");
            }
        }

        // 大纲设定
        prompt.append("【大纲设定】\n");
        for (Outline o : outlines.stream()
                .filter(o -> o.getStartChapterNumber() != null && o.getEndChapterNumber() != null &&
                        chapter.getChapterNumber() >= o.getStartChapterNumber() &&
                        chapter.getChapterNumber() <= o.getEndChapterNumber())
                .toList()) {
            prompt.append("- ").append(o.getTitle()).append("：").append(o.getContent() != null ? o.getContent() : "").append("\n");
        }

        // 角色设定
        prompt.append("\n【角色设定】\n");
        for (Character c : characters) {
            prompt.append("- ").append(c.getName()).append("\n");
            if (c.getIdentity() != null) prompt.append("  身份：").append(c.getIdentity()).append("\n");
            if (c.getPersonality() != null) prompt.append("  性格：").append(c.getPersonality()).append("\n");
        }

        // 世界观设定
        if (!worldElements.isEmpty()) {
            prompt.append("\n【世界观设定】\n");
            for (WorldElement w : worldElements.stream().limit(5).toList()) {
                prompt.append("- ").append(w.getName()).append("（").append(w.getType()).append("）：").append(w.getDescription() != null ? w.getDescription() : "").append("\n");
            }
        }

        prompt.append("\n【校验选项】\n");
        prompt.append("大纲匹配校验：").append(request.checkOutline() ? "开启" : "关闭").append("\n");
        prompt.append("角色一致性校验：").append(request.checkCharacter() ? "开启" : "关闭").append("\n");
        prompt.append("世界观一致性校验：").append(request.checkWorld() ? "开启" : "关闭").append("\n");
        prompt.append("时间线校验：").append(request.checkTimeline() ? "开启" : "关闭").append("\n");
        prompt.append("情节连贯性校验：").append(request.checkPlot() ? "开启" : "关闭").append("\n");

        if (request.customPrompt() != null && !request.customPrompt().isEmpty()) {
            prompt.append("\n【自定义要求】").append(request.customPrompt()).append("\n");
        }

        prompt.append("\n【输出格式】JSON\n");
        prompt.append("{\n");
        prompt.append("  \"overallScore\": 0-100分数,\n");
        prompt.append("  \"passed\": true/false,\n");
        prompt.append("  \"outlineMatch\": {\"matchScore\": 0-100, \"matchesOutline\": true/false, ");
        prompt.append("\"deviations\": [], \"missingElements\": [], \"extraElements\": [], \"suggestion\": \"\"},\n");
        prompt.append("  \"characterConsistency\": {\"consistencyScore\": 0-100, \"characterIssues\": [], ");
        prompt.append("\"appearingCharacters\": [], \"missingExpectedCharacters\": [], \"overallAnalysis\": \"\"},\n");
        prompt.append("  \"worldConsistency\": {\"consistencyScore\": 0-100, \"worldIssues\": [], ");
        prompt.append("\"violatedRules\": [], \"referencedElements\": [], \"overallAnalysis\": \"\"},\n");
        prompt.append("  \"timelineConsistency\": {\"consistencyScore\": 0-100, \"timelineIssues\": [], ");
        prompt.append("\"estimatedTimeInStory\": \"\", \"inconsistencies\": [], \"overallAnalysis\": \"\"},\n");
        prompt.append("  \"plotCoherence\": {\"coherenceScore\": 0-100, \"plotIssues\": [], ");
        prompt.append("\"unresolvedThreads\": [], \"weakConnections\": [], \"overallAnalysis\": \"\"},\n");
        prompt.append("  \"allIssues\": [],\n");
        prompt.append("  \"summary\": \"整体评价\"\n");
        prompt.append("}\n");

        return prompt.toString();
    }

    private ChapterValidationResponse parseChapterValidationResponse(Long novelId, Chapter chapter, String result) {
        try {
            String json = extractJson(result);
            JsonNode data = objectMapper.readTree(json);

            // 解析大纲匹配结果
            ChapterValidationResponse.OutlineMatchResult outlineMatch = null;
            if (data.has("outlineMatch")) {
                JsonNode om = data.get("outlineMatch");
                outlineMatch = new ChapterValidationResponse.OutlineMatchResult(
                        om.has("matchScore") ? om.get("matchScore").asDouble() : 0,
                        om.has("matchesOutline") && om.get("matchesOutline").asBoolean(),
                        null, // outlineReference - 不在这里设置
                        parseStringList(om, "deviations"),
                        parseStringList(om, "missingElements"),
                        parseStringList(om, "extraElements"),
                        om.has("suggestion") ? om.get("suggestion").asText() : ""
                );
            }

            // 解析角色一致性结果
            ChapterValidationResponse.CharacterConsistencyResult characterConsistency = null;
            if (data.has("characterConsistency")) {
                JsonNode cc = data.get("characterConsistency");
                characterConsistency = new ChapterValidationResponse.CharacterConsistencyResult(
                        cc.has("consistencyScore") ? cc.get("consistencyScore").asDouble() : 0,
                        parseCharacterIssues(cc, "characterIssues"),
                        parseStringList(cc, "appearingCharacters"),
                        parseStringList(cc, "missingExpectedCharacters"),
                        cc.has("overallAnalysis") ? cc.get("overallAnalysis").asText() : ""
                );
            }

            // 解析世界观一致性结果
            ChapterValidationResponse.WorldConsistencyResult worldConsistency = null;
            if (data.has("worldConsistency")) {
                JsonNode wc = data.get("worldConsistency");
                worldConsistency = new ChapterValidationResponse.WorldConsistencyResult(
                        wc.has("consistencyScore") ? wc.get("consistencyScore").asDouble() : 0,
                        parseWorldIssues(wc, "worldIssues"),
                        parseStringList(wc, "violatedRules"),
                        parseStringList(wc, "referencedElements"),
                        wc.has("overallAnalysis") ? wc.get("overallAnalysis").asText() : ""
                );
            }

            // 解析时间线一致性结果
            ChapterValidationResponse.TimelineConsistencyResult timelineConsistency = null;
            if (data.has("timelineConsistency")) {
                JsonNode tc = data.get("timelineConsistency");
                timelineConsistency = new ChapterValidationResponse.TimelineConsistencyResult(
                        tc.has("consistencyScore") ? tc.get("consistencyScore").asDouble() : 0,
                        parseTimelineIssues(tc, "timelineIssues"),
                        tc.has("estimatedTimeInStory") ? tc.get("estimatedTimeInStory").asText() : "",
                        parseStringList(tc, "inconsistencies"),
                        tc.has("overallAnalysis") ? tc.get("overallAnalysis").asText() : ""
                );
            }

            // 解析情节连贯性结果
            ChapterValidationResponse.PlotCoherenceResult plotCoherence = null;
            if (data.has("plotCoherence")) {
                JsonNode pc = data.get("plotCoherence");
                plotCoherence = new ChapterValidationResponse.PlotCoherenceResult(
                        pc.has("coherenceScore") ? pc.get("coherenceScore").asDouble() : 0,
                        parsePlotIssues(pc, "plotIssues"),
                        parseStringList(pc, "unresolvedThreads"),
                        parseStringList(pc, "weakConnections"),
                        pc.has("overallAnalysis") ? pc.get("overallAnalysis").asText() : ""
                );
            }

            // 解析所有问题
            List<ValidationIssue> allIssues = parseValidationIssues(data, "allIssues");

            return new ChapterValidationResponse(
                    novelId,
                    chapter.getId(),
                    chapter.getChapterNumber(),
                    chapter.getTitle(),
                    outlineMatch,
                    characterConsistency,
                    worldConsistency,
                    timelineConsistency,
                    plotCoherence,
                    data.has("overallScore") ? data.get("overallScore").asDouble() : 0,
                    data.has("passed") && data.get("passed").asBoolean(),
                    allIssues,
                    data.has("summary") ? data.get("summary").asText() : "",
                    llmClient.getModelName(),
                    llmClient.estimateTokens(result),
                    Instant.now()
            );

        } catch (Exception e) {
            log.error("Failed to parse chapter validation response: {}", e.getMessage());
            return createEmptyChapterValidationResponse(novelId, chapter);
        }
    }

    private ChapterValidationResponse createEmptyChapterValidationResponse(Long novelId, Chapter chapter) {
        return new ChapterValidationResponse(
                novelId,
                chapter.getId(),
                chapter.getChapterNumber(),
                chapter.getTitle(),
                null,
                null,
                null,
                null,
                null,
                0,
                false,
                List.of(),
                "校验失败，请稍后重试",
                llmClient.getModelName(),
                0,
                Instant.now()
        );
    }

    // ==================== FR-069: 与知识库案例对比 ====================

    @Transactional
    public ComparisonResponse compareWithKnowledgeCases(Long novelId, ComparisonRequest request) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        List<Chapter> chapters = chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId);
        List<Character> characters = characterRepository.findByNovelIdOrderByCreatedAtDesc(novelId);

        String prompt = buildComparisonPrompt(novel, chapters, characters, request, "KNOWLEDGE_CASE");
        String result = llmClient.generate(prompt, LlmClient.GenerationOptions.jsonOutput());

        saveAnalysisResult(novelId, null, "KNOWLEDGE_CASE_COMPARE", prompt, result);

        return parseComparisonResponse(novelId, result);
    }

    // ==================== FR-070: 与热门作品对比 ====================

    @Transactional
    public ComparisonResponse compareWithTrendingWorks(Long novelId, ComparisonRequest request) {
        Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        List<Chapter> chapters = chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId);
        List<Character> characters = characterRepository.findByNovelIdOrderByCreatedAtDesc(novelId);

        String prompt = buildComparisonPrompt(novel, chapters, characters, request, "TRENDING_WORK");
        String result = llmClient.generate(prompt, LlmClient.GenerationOptions.jsonOutput());

        saveAnalysisResult(novelId, null, "TRENDING_WORK_COMPARE", prompt, result);

        return parseComparisonResponse(novelId, result);
    }

    private String buildComparisonPrompt(Novel novel, List<Chapter> chapters, List<Character> characters,
                                         ComparisonRequest request, String comparisonType) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请将以下小说与").append(comparisonType.equals("KNOWLEDGE_CASE") ? "知识库经典案例" : "当前热门作品").append("进行对比分析：\n\n");

        prompt.append("【小说信息】\n");
        prompt.append("标题：").append(novel.getTitle()).append("\n");
        prompt.append("类型：").append(novel.getGenre() != null ? novel.getGenre() : "未分类").append("\n");
        prompt.append("简介：").append(novel.getSynopsis() != null ? novel.getSynopsis() : "无").append("\n");
        prompt.append("章节数：").append(chapters.size()).append("\n");
        prompt.append("字数：").append(novel.getCurrentWordCount()).append("\n\n");

        // 章节概要
        prompt.append("【章节概要】\n");
        int maxAnalyze = request.maxChaptersToAnalyze() != null ? Math.min(request.maxChaptersToAnalyze(), chapters.size()) : Math.min(5, chapters.size());
        for (int i = 0; i < maxAnalyze; i++) {
            Chapter ch = chapters.get(i);
            prompt.append("第").append(ch.getChapterNumber()).append("章《").append(ch.getTitle()).append("》：\n");
            prompt.append(summarizeContent(ch.getContent(), 500)).append("\n");
        }

        // 角色信息
        prompt.append("\n【主要角色】\n");
        for (Character c : characters.stream().limit(5).toList()) {
            prompt.append("- ").append(c.getName()).append("（").append(c.getIdentity() != null ? c.getIdentity() : "未知").append("）\n");
        }

        // 分析维度
        prompt.append("\n【分析维度】\n");
        if (request.dimensions() != null && !request.dimensions().isEmpty()) {
            for (String dim : request.dimensions()) {
                prompt.append("- ").append(dim).append("\n");
            }
        } else {
            prompt.append("- 情节(plot)\n");
            prompt.append("- 角色(character)\n");
            prompt.append("- 风格(style)\n");
            prompt.append("- 结构(structure)\n");
        }

        prompt.append("\n【输出格式】JSON\n");
        prompt.append("{\n");
        prompt.append("  \"comparisons\": [{\"caseId\": 案例ID或null, \"caseTitle\": \"案例名称\", ");
        prompt.append("\"caseAuthor\": \"作者\", \"caseGenre\": \"类型\", \"similarityScore\": 0-100, ");
        prompt.append("\"dimensionScores\": [{\"dimension\": \"\", \"yourScore\": 0, \"referenceScore\": 0, \"gap\": 0, \"analysis\": \"\"}], ");
        prompt.append("\"strengths\": [], \"weaknesses\": [], \"keyDifferences\": []}],\n");
        prompt.append("  \"overallAnalysis\": {\n");
        prompt.append("    \"plot\": {\"coherenceScore\": 0, \"tensionScore\": 0, \"pacingScore\": 0, \"originalityScore\": 0, ");
        prompt.append("\"plotStrengths\": [], \"plotWeaknesses\": []},\n");
        prompt.append("    \"character\": {\"depthScore\": 0, \"consistencyScore\": 0, \"developmentScore\": 0, \"relationScore\": 0, ");
        prompt.append("\"characterStrengths\": [], \"characterWeaknesses\": []},\n");
        prompt.append("    \"style\": {\"languageScore\": 0, \"descriptionScore\": 0, \"dialogueScore\": 0, \"emotionScore\": 0, ");
        prompt.append("\"styleStrengths\": [], \"styleWeaknesses\": []},\n");
        prompt.append("    \"structure\": {\"openingScore\": 0, \"middleScore\": 0, \"climaxScore\": 0, \"endingScore\": 0, ");
        prompt.append("\"structureStrengths\": [], \"structureWeaknesses\": []},\n");
        prompt.append("    \"overallSummary\": \"\", \"overallRating\": 0\n");
        prompt.append("  },\n");
        prompt.append("  \"suggestions\": [{\"dimension\": \"\", \"priority\": \"high/medium/low\", ");
        prompt.append("\"issueDescription\": \"\", \"suggestion\": \"\", \"actionItems\": [], \"referenceExample\": \"\"}]\n");
        prompt.append("}\n");

        return prompt.toString();
    }

    private ComparisonResponse parseComparisonResponse(Long novelId, String result) {
        try {
            String json = extractJson(result);
            JsonNode data = objectMapper.readTree(json);

            // 解析对比项
            List<ComparisonResponse.ComparisonItem> comparisons = new ArrayList<>();
            JsonNode comparisonsNode = data.get("comparisons");
            if (comparisonsNode != null && comparisonsNode.isArray()) {
                for (JsonNode c : comparisonsNode) {
                    List<ComparisonResponse.DimensionScore> dimensionScores = new ArrayList<>();
                    JsonNode dsNode = c.get("dimensionScores");
                    if (dsNode != null && dsNode.isArray()) {
                        for (JsonNode ds : dsNode) {
                            dimensionScores.add(new ComparisonResponse.DimensionScore(
                                    ds.has("dimension") ? ds.get("dimension").asText() : "",
                                    ds.has("yourScore") ? ds.get("yourScore").asDouble() : 0,
                                    ds.has("referenceScore") ? ds.get("referenceScore").asDouble() : 0,
                                    ds.has("gap") ? ds.get("gap").asDouble() : 0,
                                    ds.has("analysis") ? ds.get("analysis").asText() : ""
                            ));
                        }
                    }

                    comparisons.add(new ComparisonResponse.ComparisonItem(
                            c.has("caseId") && !c.get("caseId").isNull() ? c.get("caseId").asLong() : null,
                            c.has("caseTitle") ? c.get("caseTitle").asText() : "",
                            c.has("caseAuthor") ? c.get("caseAuthor").asText() : "",
                            c.has("caseGenre") ? c.get("caseGenre").asText() : "",
                            c.has("similarityScore") ? c.get("similarityScore").asDouble() : 0,
                            dimensionScores,
                            parseStringList(c, "strengths"),
                            parseStringList(c, "weaknesses"),
                            parseStringList(c, "keyDifferences")
                    ));
                }
            }

            // 解析多维度分析
            ComparisonResponse.MultiDimensionAnalysis overallAnalysis = null;
            JsonNode oaNode = data.get("overallAnalysis");
            if (oaNode != null) {
                ComparisonResponse.PlotAnalysis plot = null;
                JsonNode plotNode = oaNode.get("plot");
                if (plotNode != null) {
                    plot = new ComparisonResponse.PlotAnalysis(
                            plotNode.has("coherenceScore") ? plotNode.get("coherenceScore").asDouble() : 0,
                            plotNode.has("tensionScore") ? plotNode.get("tensionScore").asDouble() : 0,
                            plotNode.has("pacingScore") ? plotNode.get("pacingScore").asDouble() : 0,
                            plotNode.has("originalityScore") ? plotNode.get("originalityScore").asDouble() : 0,
                            parseStringList(plotNode, "plotStrengths"),
                            parseStringList(plotNode, "plotWeaknesses")
                    );
                }

                ComparisonResponse.CharacterAnalysis character = null;
                JsonNode charNode = oaNode.get("character");
                if (charNode != null) {
                    character = new ComparisonResponse.CharacterAnalysis(
                            charNode.has("depthScore") ? charNode.get("depthScore").asDouble() : 0,
                            charNode.has("consistencyScore") ? charNode.get("consistencyScore").asDouble() : 0,
                            charNode.has("developmentScore") ? charNode.get("developmentScore").asDouble() : 0,
                            charNode.has("relationScore") ? charNode.get("relationScore").asDouble() : 0,
                            parseStringList(charNode, "characterStrengths"),
                            parseStringList(charNode, "characterWeaknesses")
                    );
                }

                ComparisonResponse.StyleAnalysis style = null;
                JsonNode styleNode = oaNode.get("style");
                if (styleNode != null) {
                    style = new ComparisonResponse.StyleAnalysis(
                            styleNode.has("languageScore") ? styleNode.get("languageScore").asDouble() : 0,
                            styleNode.has("descriptionScore") ? styleNode.get("descriptionScore").asDouble() : 0,
                            styleNode.has("dialogueScore") ? styleNode.get("dialogueScore").asDouble() : 0,
                            styleNode.has("emotionScore") ? styleNode.get("emotionScore").asDouble() : 0,
                            parseStringList(styleNode, "styleStrengths"),
                            parseStringList(styleNode, "styleWeaknesses")
                    );
                }

                ComparisonResponse.StructureAnalysis structure = null;
                JsonNode structNode = oaNode.get("structure");
                if (structNode != null) {
                    structure = new ComparisonResponse.StructureAnalysis(
                            structNode.has("openingScore") ? structNode.get("openingScore").asDouble() : 0,
                            structNode.has("middleScore") ? structNode.get("middleScore").asDouble() : 0,
                            structNode.has("climaxScore") ? structNode.get("climaxScore").asDouble() : 0,
                            structNode.has("endingScore") ? structNode.get("endingScore").asDouble() : 0,
                            parseStringList(structNode, "structureStrengths"),
                            parseStringList(structNode, "structureWeaknesses")
                    );
                }

                overallAnalysis = new ComparisonResponse.MultiDimensionAnalysis(
                        plot,
                        character,
                        style,
                        structure,
                        oaNode.has("overallSummary") ? oaNode.get("overallSummary").asText() : "",
                        oaNode.has("overallRating") ? oaNode.get("overallRating").asDouble() : 0
                );
            }

            // 解析改进建议
            List<ComparisonResponse.ImprovementSuggestion> suggestions = new ArrayList<>();
            JsonNode suggestionsNode = data.get("suggestions");
            if (suggestionsNode != null && suggestionsNode.isArray()) {
                for (JsonNode s : suggestionsNode) {
                    suggestions.add(new ComparisonResponse.ImprovementSuggestion(
                            s.has("dimension") ? s.get("dimension").asText() : "",
                            s.has("priority") ? s.get("priority").asText() : "medium",
                            s.has("issueDescription") ? s.get("issueDescription").asText() : "",
                            s.has("suggestion") ? s.get("suggestion").asText() : "",
                            parseStringList(s, "actionItems"),
                            s.has("referenceExample") ? s.get("referenceExample").asText() : ""
                    ));
                }
            }

            return new ComparisonResponse(
                    novelId,
                    "COMPARISON",
                    comparisons,
                    overallAnalysis,
                    suggestions,
                    llmClient.getModelName(),
                    llmClient.estimateTokens(result),
                    Instant.now()
            );

        } catch (Exception e) {
            log.error("Failed to parse comparison response: {}", e.getMessage());
            return createEmptyComparisonResponse(novelId);
        }
    }

    private ComparisonResponse createEmptyComparisonResponse(Long novelId) {
        return new ComparisonResponse(
                novelId,
                "COMPARISON",
                List.of(),
                null,
                List.of(),
                llmClient.getModelName(),
                0,
                Instant.now()
        );
    }

    // ==================== 辅助方法 ====================

    private String summarizeContent(String content, int maxLength) {
        if (content == null || content.isEmpty()) return "无内容";
        return content.length() > maxLength ? content.substring(0, maxLength) + "..." : content;
    }

    private String extractJson(String result) {
        int start = result.indexOf('{');
        int end = result.lastIndexOf('}');
        int arrayStart = result.indexOf('[');
        int arrayEnd = result.lastIndexOf(']');

        if (arrayStart >= 0 && arrayEnd > arrayStart && start < 0) {
            return result.substring(arrayStart, arrayEnd + 1);
        }
        if (start >= 0 && end > start) {
            return result.substring(start, end + 1);
        }
        return result;
    }

    private void saveAnalysisResult(Long novelId, Long chapterId, String type, String input, String result) {
        AIAnalysisResult analysis = AIAnalysisResult.builder()
                .novelId(novelId)
                .chapterId(chapterId)
                .analysisType(type)
                .inputJson(input != null && input.length() > 5000 ? input.substring(0, 5000) : input)
                .resultJson(result)
                .modelName(llmClient.getModelName())
                .tokensUsed(llmClient.estimateTokens((input != null ? input : "") + (result != null ? result : "")))
                .build();
        analysisResultRepository.save(analysis);
    }

    private ValidationResultResponse parseValidationResult(Long novelId, Long chapterId, String validationType, String result) {
        try {
            String json = extractJson(result);
            JsonNode data = objectMapper.readTree(json);

            List<ValidationIssue> issues = parseValidationIssues(data, "issues");

            return new ValidationResultResponse(
                    novelId,
                    chapterId,
                    validationType,
                    data.has("overallScore") ? data.get("overallScore").asDouble() : 0,
                    data.has("passed") && data.get("passed").asBoolean(),
                    issues,
                    data.has("summary") ? data.get("summary").asText() : "",
                    llmClient.getModelName(),
                    llmClient.estimateTokens(result),
                    Instant.now()
            );

        } catch (Exception e) {
            log.error("Failed to parse validation result: {}", e.getMessage());
            return new ValidationResultResponse(
                    novelId,
                    chapterId,
                    validationType,
                    0,
                    false,
                    List.of(),
                    "校验失败，请稍后重试",
                    llmClient.getModelName(),
                    0,
                    Instant.now()
            );
        }
    }

    private List<ValidationIssue> parseValidationIssues(JsonNode parent, String fieldName) {
        List<ValidationIssue> issues = new ArrayList<>();
        JsonNode issuesNode = parent.get(fieldName);
        if (issuesNode != null && issuesNode.isArray()) {
            for (JsonNode issue : issuesNode) {
                issues.add(new ValidationIssue(
                        issue.has("issueType") ? issue.get("issueType").asText() : "",
                        issue.has("severity") ? issue.get("severity").asText() : "medium",
                        issue.has("description") ? issue.get("description").asText() : "",
                        issue.has("location") ? issue.get("location").asText() : "",
                        issue.has("affectedCharacter") ? issue.get("affectedCharacter").asText() : "",
                        issue.has("affectedElement") ? issue.get("affectedElement").asText() : "",
                        issue.has("evidence") ? issue.get("evidence").asText() : "",
                        issue.has("suggestion") ? issue.get("suggestion").asText() : ""
                ));
            }
        }
        return issues;
    }

    private List<String> parseStringList(JsonNode parent, String fieldName) {
        List<String> list = new ArrayList<>();
        JsonNode node = parent.get(fieldName);
        if (node != null && node.isArray()) {
            for (JsonNode item : node) {
                list.add(item.asText());
            }
        }
        return list;
    }

    private List<ChapterValidationResponse.CharacterIssue> parseCharacterIssues(JsonNode parent, String fieldName) {
        List<ChapterValidationResponse.CharacterIssue> issues = new ArrayList<>();
        JsonNode node = parent.get(fieldName);
        if (node != null && node.isArray()) {
            for (JsonNode item : node) {
                issues.add(new ChapterValidationResponse.CharacterIssue(
                        item.has("characterId") ? item.get("characterId").asLong() : null,
                        item.has("characterName") ? item.get("characterName").asText() : "",
                        item.has("issueType") ? item.get("issueType").asText() : "",
                        item.has("severity") ? item.get("severity").asText() : "medium",
                        item.has("description") ? item.get("description").asText() : "",
                        item.has("evidence") ? item.get("evidence").asText() : "",
                        item.has("suggestion") ? item.get("suggestion").asText() : ""
                ));
            }
        }
        return issues;
    }

    private List<ChapterValidationResponse.WorldIssue> parseWorldIssues(JsonNode parent, String fieldName) {
        List<ChapterValidationResponse.WorldIssue> issues = new ArrayList<>();
        JsonNode node = parent.get(fieldName);
        if (node != null && node.isArray()) {
            for (JsonNode item : node) {
                issues.add(new ChapterValidationResponse.WorldIssue(
                        item.has("elementId") ? item.get("elementId").asLong() : null,
                        item.has("elementType") ? item.get("elementType").asText() : "",
                        item.has("elementName") ? item.get("elementName").asText() : "",
                        item.has("issueType") ? item.get("issueType").asText() : "",
                        item.has("severity") ? item.get("severity").asText() : "medium",
                        item.has("description") ? item.get("description").asText() : "",
                        item.has("suggestion") ? item.get("suggestion").asText() : ""
                ));
            }
        }
        return issues;
    }

    private List<ChapterValidationResponse.TimelineIssue> parseTimelineIssues(JsonNode parent, String fieldName) {
        List<ChapterValidationResponse.TimelineIssue> issues = new ArrayList<>();
        JsonNode node = parent.get(fieldName);
        if (node != null && node.isArray()) {
            for (JsonNode item : node) {
                issues.add(new ChapterValidationResponse.TimelineIssue(
                        item.has("issueType") ? item.get("issueType").asText() : "",
                        item.has("severity") ? item.get("severity").asText() : "medium",
                        item.has("description") ? item.get("description").asText() : "",
                        item.has("evidence") ? item.get("evidence").asText() : "",
                        item.has("affectedCharacters") ? item.get("affectedCharacters").asText() : "",
                        item.has("suggestion") ? item.get("suggestion").asText() : ""
                ));
            }
        }
        return issues;
    }

    private List<ChapterValidationResponse.PlotIssue> parsePlotIssues(JsonNode parent, String fieldName) {
        List<ChapterValidationResponse.PlotIssue> issues = new ArrayList<>();
        JsonNode node = parent.get(fieldName);
        if (node != null && node.isArray()) {
            for (JsonNode item : node) {
                issues.add(new ChapterValidationResponse.PlotIssue(
                        item.has("issueType") ? item.get("issueType").asText() : "",
                        item.has("severity") ? item.get("severity").asText() : "medium",
                        item.has("description") ? item.get("description").asText() : "",
                        item.has("location") ? item.get("location").asText() : "",
                        item.has("relatedForeshadowing") ? item.get("relatedForeshadowing").asText() : "",
                        item.has("suggestion") ? item.get("suggestion").asText() : ""
                ));
            }
        }
        return issues;
    }
}