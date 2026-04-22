package com.myagent.novelmate.application.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.myagent.novelmate.application.dto.analysis.*;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.domain.ai.AIGenerationLog;
import com.myagent.novelmate.domain.ai.AiGenerationType;
import com.myagent.novelmate.domain.analysis.AIAnalysisResult;
import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.foreshadowing.Foreshadowing;
import com.myagent.novelmate.domain.foreshadowing.ForeshadowingStatus;
import com.myagent.novelmate.domain.infoboundary.CharacterInfoBoundary;
import com.myagent.novelmate.domain.outline.Outline;
import com.myagent.novelmate.domain.volume.Volume;
import com.myagent.novelmate.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AIAnalysisService {

    private final LlmClient llmClient;
    private final ObjectMapper objectMapper;
    private final ForeshadowingRepository foreshadowingRepository;
    private final ChapterRepository chapterRepository;
    private final NovelRepository novelRepository;
    private final CharacterRepository characterRepository;
    private final InfoBoundaryRepository infoBoundaryRepository;
    private final AIAnalysisResultRepository analysisResultRepository;
    private final VolumeRepository volumeRepository;
    private final OutlineRepository outlineRepository;
    private final AIGenerationLogRepository generationLogRepository;

    // ==================== P0: 伏笔检测 ====================

    @Transactional
    public List<ForeshadowingAlertResponse> detectUnrevealedForeshadowings(
            Long novelId,
            Long userId,
            DetectForeshadowingRequest request) {

        // 1. 获取所有 PLANTED 状态的伏笔
        List<Foreshadowing> planted = foreshadowingRepository
                .findByNovelIdAndStatusOrderByCreatedAtDesc(novelId, ForeshadowingStatus.PLANTED);

        if (planted.isEmpty()) {
            return List.of();
        }

        // 2. 获取最新章节内容
        List<Chapter> recentChapters = chapterRepository
                .findTopNByNovelIdOrderByNumberDesc(novelId, request.analyzeChapterCount());

        // 3. 获取当前最大章节号
        Integer maxChapterNumber = chapterRepository.findMaxChapterNumber(novelId);

        // 4. 构建 AI prompt 并调用
        String prompt = buildForeshadowingDetectionPrompt(planted, recentChapters, maxChapterNumber);
        String result = llmClient.generate(prompt, LlmClient.GenerationOptions.jsonOutput());

        // 5. 保存生成日志
        saveGenerationLog(novelId, null, userId, AiGenerationType.FORESHADOWING_DETECT, prompt, result);

        // 6. 解析结果
        return parseForeshadowingAlerts(result, planted, maxChapterNumber);
    }

    private String buildForeshadowingDetectionPrompt(
            List<Foreshadowing> foreshadowings,
            List<Chapter> chapters,
            Integer currentChapterNumber) {

        StringBuilder prompt = new StringBuilder();
        prompt.append("请分析以下伏笔在当前情节发展中的揭示时机：\n\n");

        prompt.append("【已埋设伏笔列表】\n");
        for (Foreshadowing fw : foreshadowings) {
            prompt.append("- ID: ").append(fw.getId())
                    .append(", 名称: ").append(fw.getName())
                    .append(", 类型: ").append(fw.getForeshadowingType())
                    .append(", 重要程度: ").append(fw.getImportance());
            if (fw.getPlantedChapter() != null) {
                prompt.append(", 埋设章节: 第").append(fw.getPlantedChapter().getChapterNumber()).append("章");
            }
            prompt.append(", 内容: ").append(fw.getContent()).append("\n");
        }

        prompt.append("\n【近期章节情节概要】\n");
        for (Chapter ch : chapters) {
            String summary = summarizeChapter(ch.getContent(), 300);
            prompt.append("第").append(ch.getChapterNumber()).append("章《")
                    .append(ch.getTitle()).append("》：")
                    .append(summary).append("\n");
        }

        prompt.append("\n当前最新章节：第").append(currentChapterNumber).append("章\n");

        prompt.append("\n【分析要求】\n");
        prompt.append("请判断每个伏笔：\n");
        prompt.append("1. 是否已经超过合理揭示时间（距离埋设超过10章且未出现揭示迹象）\n");
        prompt.append("2. 当前情节是否适合揭示\n");
        prompt.append("3. 建议的揭示方式\n\n");

        prompt.append("【输出格式】JSON数组\n");
        prompt.append("[{\"id\": 伏笔ID, \"alertLevel\": \"high/medium/low\", ");
        prompt.append("\"reason\": \"原因\", \"suggestedChapter\": 建议章节号, ");
        prompt.append("\"revealSuggestion\": \"揭示方式建议\"}]\n");

        return prompt.toString();
    }

    private List<ForeshadowingAlertResponse> parseForeshadowingAlerts(
            String result,
            List<Foreshadowing> foreshadowings,
            Integer currentChapterNumber) {

        try {
            String json = extractJson(result);
            JsonNode array = objectMapper.readTree(json);

            Map<Long, Foreshadowing> fwMap = foreshadowings.stream()
                    .collect(Collectors.toMap(Foreshadowing::getId, f -> f));

            List<ForeshadowingAlertResponse> alerts = new ArrayList<>();

            for (JsonNode item : array) {
                Long id = item.get("id").asLong();
                Foreshadowing fw = fwMap.get(id);
                if (fw == null) continue;

                int chaptersSincePlanted = currentChapterNumber != null ? currentChapterNumber : 0;
                if (fw.getPlantedChapter() != null && currentChapterNumber != null) {
                    chaptersSincePlanted = currentChapterNumber - fw.getPlantedChapter().getChapterNumber();
                }

                alerts.add(new ForeshadowingAlertResponse(
                        id,
                        fw.getName(),
                        item.get("alertLevel").asText(),
                        item.get("reason").asText(),
                        item.has("suggestedChapter") ? item.get("suggestedChapter").asInt() : null,
                        item.get("revealSuggestion").asText(),
                        chaptersSincePlanted
                ));
            }

            return alerts;

        } catch (Exception e) {
            log.error("Failed to parse foreshadowing alerts: {}", e.getMessage());
            return List.of();
        }
    }

    // ==================== P0: 信息边界校验 ====================

    @Transactional
    public List<InfoBoundaryViolationResponse> validateCharacterBehavior(
            Long novelId,
            Long userId,
            ValidateBehaviorRequest request) {

        // 1. 获取章节内容
        Chapter chapter = chapterRepository.findById(request.chapterId())
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + request.chapterId()));

        // 2. 获取章节中出现角色的信息边界
        List<Character> characters = characterRepository.findByNovelIdOrderByCreatedAtDesc(novelId);
        Map<Long, List<CharacterInfoBoundary>> boundaries = new HashMap<>();

        for (Character c : characters) {
            List<CharacterInfoBoundary> bounds = infoBoundaryRepository.findByCharacterIdOrderByCreatedAtDesc(c.getId());
            if (!bounds.isEmpty()) {
                boundaries.put(c.getId(), bounds);
            }
        }

        if (boundaries.isEmpty()) {
            return characters.stream()
                    .map(c -> new InfoBoundaryViolationResponse(c.getId(), c.getName(), List.of(), false))
                    .toList();
        }

        // 3. 构建 prompt 并调用 AI
        String prompt = buildBehaviorValidationPrompt(chapter, boundaries, characters);
        String result = llmClient.generate(prompt, LlmClient.GenerationOptions.jsonOutput());

        // 4. 保存生成日志
        saveGenerationLog(novelId, request.chapterId(), userId, AiGenerationType.BEHAVIOR_VALIDATE, prompt, result);

        // 5. 解析违规列表
        return parseBehaviorViolations(result, characters);
    }

    private String buildBehaviorValidationPrompt(
            Chapter chapter,
            Map<Long, List<CharacterInfoBoundary>> boundaries,
            List<Character> characters) {

        StringBuilder prompt = new StringBuilder();
        prompt.append("请分析以下章节内容中，角色行为是否符合其信息认知边界：\n\n");

        String content = chapter.getContent();
        prompt.append("【章节内容】\n");
        prompt.append(content != null && content.length() > 2000 ? content.substring(0, 2000) : (content != null ? content : "无内容"));
        prompt.append("\n\n");

        prompt.append("【角色信息边界设定】\n");
        Map<Long, Character> charMap = characters.stream()
                .collect(Collectors.toMap(Character::getId, c -> c));

        for (Map.Entry<Long, List<CharacterInfoBoundary>> entry : boundaries.entrySet()) {
            Character character = charMap.get(entry.getKey());
            if (character == null) continue;

            prompt.append("角色：").append(character.getName()).append("\n");
            for (CharacterInfoBoundary b : entry.getValue()) {
                prompt.append("  - ").append(b.getInfoType())
                        .append(": ").append(b.getInfoContent())
                        .append(" [状态: ").append(b.getInfoStatus()).append("]\n");
            }
        }

        prompt.append("\n【分析要求】\n");
        prompt.append("检查每个角色在章节中的行为、决策、对话是否：\n");
        prompt.append("1. 使用了其「未知」信息（违规）\n");
        prompt.append("2. 未使用其「已知」信息但本应使用（遗漏）\n");
        prompt.append("3. 行为合理符合信息边界（正常）\n\n");

        prompt.append("【输出格式】JSON数组\n");
        prompt.append("[{\"characterId\": ID, \"characterName\": \"姓名\", ");
        prompt.append("\"violations\": [{\"type\": \"used_unknown/missed_known\", ");
        prompt.append("\"infoType\": \"信息类型\", \"description\": \"具体描述\", ");
        prompt.append("\"suggestion\": \"修改建议\"}]}]\n");

        return prompt.toString();
    }

    private List<InfoBoundaryViolationResponse> parseBehaviorViolations(
            String result,
            List<Character> characters) {

        try {
            String json = extractJson(result);
            JsonNode array = objectMapper.readTree(json);

            Map<Long, String> charNameMap = characters.stream()
                    .collect(Collectors.toMap(Character::getId, Character::getName));

            List<InfoBoundaryViolationResponse> responses = new ArrayList<>();

            for (JsonNode item : array) {
                Long characterId = item.get("characterId").asLong();
                String characterName = item.get("characterName").asText();

                List<ViolationDetail> violations = new ArrayList<>();
                JsonNode violationsNode = item.get("violations");
                if (violationsNode != null && violationsNode.isArray()) {
                    for (JsonNode v : violationsNode) {
                        violations.add(new ViolationDetail(
                                v.get("type").asText(),
                                v.get("infoType").asText(),
                                v.get("description").asText(),
                                v.get("suggestion").asText()
                        ));
                    }
                }

                responses.add(new InfoBoundaryViolationResponse(
                        characterId,
                        characterName,
                        violations,
                        !violations.isEmpty()
                ));
            }

            return responses;

        } catch (Exception e) {
            log.error("Failed to parse behavior violations: {}", e.getMessage());
            return characters.stream()
                    .map(c -> new InfoBoundaryViolationResponse(c.getId(), c.getName(), List.of(), false))
                    .toList();
        }
    }

    // ==================== 辅助方法 ====================

    private String summarizeChapter(String content, int maxLength) {
        if (content == null || content.isEmpty()) return "无内容";
        return content.length() > maxLength ? content.substring(0, maxLength) + "..." : content;
    }

    private String extractJson(String result) {
        int start = result.indexOf('{');
        int end = result.lastIndexOf('}');
        int arrayStart = result.indexOf('[');
        int arrayEnd = result.lastIndexOf(']');

        if (arrayStart >= 0 && arrayEnd > arrayStart) {
            return result.substring(arrayStart, arrayEnd + 1);
        }
        if (start >= 0 && end > start) {
            return result.substring(start, end + 1);
        }
        return result;
    }

    // ==================== P1: AI 提取角色信息 ====================

    @Transactional
    public List<ExtractedCharacterResponse> extractCharactersFromChapter(Long novelId, Long userId, Long chapterId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        List<Character> existingCharacters = characterRepository.findByNovelIdOrderByCreatedAtDesc(novelId);

        String prompt = buildCharacterExtractionPrompt(chapter, existingCharacters);
        String result = llmClient.generate(prompt, LlmClient.GenerationOptions.jsonOutput());

        saveGenerationLog(novelId, chapterId, userId, AiGenerationType.CHARACTER_EXTRACT, prompt, result);

        return parseExtractedCharacters(result);
    }

    private String buildCharacterExtractionPrompt(Chapter chapter, List<Character> existing) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请从以下章节内容中提取角色信息：\n\n");

        prompt.append("【章节内容】\n");
        String content = chapter.getContent();
        prompt.append(content != null && content.length() > 3000 ? content.substring(0, 3000) : (content != null ? content : "无内容"));

        prompt.append("\n\n【已存在角色】\n");
        for (Character c : existing) {
            prompt.append("- ").append(c.getName())
                    .append("（").append(c.getIdentity() != null ? c.getIdentity() : "未知身份").append("）\n");
        }

        prompt.append("\n【提取要求】\n");
        prompt.append("1. 提取出现的主要角色（有台词或重要行为）\n");
        prompt.append("2. 跳过已存在角色，只提取新角色\n");
        prompt.append("3. 尽可能提取：姓名、年龄、性别、身份、性格特点、外貌特征、背景信息\n\n");

        prompt.append("【输出格式】JSON数组\n");
        prompt.append("[{\"name\": \"姓名\", \"age\": 年龄, \"gender\": \"MALE/FEMALE/UNKNOWN\", ");
        prompt.append("\"identity\": \"身份\", \"personality\": \"性格\", ");
        prompt.append("\"appearance\": \"外貌\", \"background\": \"背景\", ");
        prompt.append("\"evidence\": \"提取依据（原文片段）\"}]\n");

        return prompt.toString();
    }

    private List<ExtractedCharacterResponse> parseExtractedCharacters(String result) {
        try {
            String json = extractJson(result);
            JsonNode array = objectMapper.readTree(json);

            List<ExtractedCharacterResponse> characters = new ArrayList<>();
            for (JsonNode item : array) {
                characters.add(new ExtractedCharacterResponse(
                        item.get("name").asText(),
                        item.has("age") && !item.get("age").isNull() ? item.get("age").asInt() : null,
                        item.has("gender") ? item.get("gender").asText() : "UNKNOWN",
                        item.has("identity") ? item.get("identity").asText() : null,
                        item.has("personality") ? item.get("personality").asText() : null,
                        item.has("appearance") ? item.get("appearance").asText() : null,
                        item.has("background") ? item.get("background").asText() : null,
                        item.has("evidence") ? item.get("evidence").asText() : null
                ));
            }
            return characters;

        } catch (Exception e) {
            log.error("Failed to parse extracted characters: {}", e.getMessage());
            return List.of();
        }
    }

    // ==================== P1: 大纲建议与优化 ====================

    @Transactional
    public OutlineSuggestionResponse generateOutlineSuggestion(Long novelId, Long userId, OutlineSuggestionRequest request) {
        com.myagent.novelmate.domain.novel.Novel novel = novelRepository.findById(novelId)
                .orElseThrow(() -> new ResourceNotFoundException("小说不存在: " + novelId));

        List<Character> characters = characterRepository.findByNovelIdOrderByCreatedAtDesc(novelId);

        String prompt = buildOutlineSuggestionPrompt(novel, characters, request);
        String result = llmClient.generate(prompt, LlmClient.GenerationOptions.jsonOutput());

        saveGenerationLog(novelId, null, userId, AiGenerationType.OUTLINE_SUGGEST, prompt, result);

        return parseOutlineSuggestion(result);
    }

    private String buildOutlineSuggestionPrompt(com.myagent.novelmate.domain.novel.Novel novel, List<Character> characters, OutlineSuggestionRequest request) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请为以下小说生成大纲框架建议：\n\n");

        prompt.append("【小说信息】\n");
        prompt.append("标题：").append(novel.getTitle()).append("\n");
        prompt.append("类型：").append(novel.getGenre() != null ? novel.getGenre() : "未分类").append("\n");
        prompt.append("简介：").append(novel.getSynopsis() != null ? novel.getSynopsis() : "无").append("\n");
        prompt.append("目标字数：").append(novel.getTargetWordCount() != null ? novel.getTargetWordCount() : "未设定").append("\n\n");

        if (!characters.isEmpty()) {
            prompt.append("【主要角色】\n");
            for (Character c : characters.stream().limit(5).toList()) {
                prompt.append("- ").append(c.getName())
                        .append("（").append(c.getIdentity() != null ? c.getIdentity() : "未知身份").append("）\n");
            }
            prompt.append("\n");
        }

        prompt.append("【生成要求】\n");
        prompt.append("大纲类型：").append(request.outlineType() != null ? request.outlineType() : "全书大纲").append("\n");
        prompt.append("预计卷数：").append(request.estimatedVolumes() != null ? request.estimatedVolumes() : 3).append("\n");
        prompt.append("风格偏好：").append(request.stylePreference() != null ? request.stylePreference() : "标准网文节奏").append("\n\n");

        prompt.append("【输出格式】JSON\n");
        prompt.append("{\n");
        prompt.append("  \"volumes\": [{\"title\": \"卷名\", \"summary\": \"卷概要\", ");
        prompt.append("\"chapters\": [{\"number\": 1, \"title\": \"章节名\", \"summary\": \"章节概要\", \"keyPlot\": \"关键情节\"}]}],\n");
        prompt.append("  \"mainArc\": \"主线剧情描述\",\n");
        prompt.append("  \"suggestions\": \"整体建议\"\n");
        prompt.append("}\n");

        return prompt.toString();
    }

    private OutlineSuggestionResponse parseOutlineSuggestion(String result) {
        try {
            String json = extractJson(result);
            JsonNode data = objectMapper.readTree(json);

            List<OutlineSuggestionResponse.VolumeSuggestion> volumes = new ArrayList<>();
            JsonNode volumesNode = data.get("volumes");
            if (volumesNode != null && volumesNode.isArray()) {
                for (JsonNode v : volumesNode) {
                    List<OutlineSuggestionResponse.ChapterSuggestion> chapters = new ArrayList<>();
                    JsonNode chaptersNode = v.get("chapters");
                    if (chaptersNode != null && chaptersNode.isArray()) {
                        for (JsonNode c : chaptersNode) {
                            chapters.add(new OutlineSuggestionResponse.ChapterSuggestion(
                                    c.has("number") ? c.get("number").asInt() : null,
                                    c.has("title") ? c.get("title").asText() : "",
                                    c.has("summary") ? c.get("summary").asText() : "",
                                    c.has("keyPlot") ? c.get("keyPlot").asText() : ""
                            ));
                        }
                    }
                    volumes.add(new OutlineSuggestionResponse.VolumeSuggestion(
                            v.has("title") ? v.get("title").asText() : "",
                            v.has("summary") ? v.get("summary").asText() : "",
                            chapters
                    ));
                }
            }

            return new OutlineSuggestionResponse(
                    volumes,
                    data.has("mainArc") ? data.get("mainArc").asText() : "",
                    data.has("suggestions") ? data.get("suggestions").asText() : ""
            );
        } catch (Exception e) {
            log.error("Failed to parse outline suggestion: {}", e.getMessage());
            return new OutlineSuggestionResponse(List.of(), "", "解析失败");
        }
    }

    // ==================== P1: 战斗场景与突破场景 ====================

    @Transactional
    public BattleSceneResponse generateBattleScene(Long novelId, Long userId, BattleSceneRequest request) {
        List<Character> participants = request.participantIds().stream()
                .map(id -> characterRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + id)))
                .toList();

        String prompt = buildBattleScenePrompt(participants, request);
        String result = llmClient.generate(prompt);

        AIGenerationLog log = saveGenerationLog(novelId, null, userId, AiGenerationType.BATTLE_SCENE, prompt, result);

        return new BattleSceneResponse(
                log.getId(),
                result,
                participants.stream().map(Character::getName).toList(),
                request.sceneType(),
                llmClient.getModelName(),
                llmClient.estimateTokens(prompt + result),
                log.getCreatedAt()
        );
    }

    @Transactional
    public BreakthroughSceneResponse generateBreakthroughScene(Long novelId, Long userId, BreakthroughSceneRequest request) {
        Character character = characterRepository.findById(request.characterId())
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + request.characterId()));

        String prompt = buildBreakthroughScenePrompt(character, request);
        String result = llmClient.generate(prompt);

        AIGenerationLog log = saveGenerationLog(novelId, null, userId, AiGenerationType.BREAKTHROUGH_SCENE, prompt, result);

        return new BreakthroughSceneResponse(
                log.getId(),
                result,
                character.getName(),
                request.fromRealm(),
                request.toRealm(),
                request.breakthroughType(),
                llmClient.getModelName(),
                llmClient.estimateTokens(prompt + result),
                log.getCreatedAt()
        );
    }

    private String buildBattleScenePrompt(List<Character> participants, BattleSceneRequest request) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请根据战斗体系设定，生成一场精彩的战斗场景：\n\n");

        prompt.append("【参战角色】\n");
        for (Character c : participants) {
            prompt.append("- ").append(c.getName())
                    .append("（").append(c.getIdentity() != null ? c.getIdentity() : "未知身份").append("）\n");
        }

        prompt.append("\n【战斗设定】\n");
        prompt.append("场景类型：").append(request.sceneType() != null ? request.sceneType() : "单挑").append("\n");
        prompt.append("战斗强度：").append(request.intensity() != null ? request.intensity() : "medium").append("\n");
        prompt.append("战斗背景：").append(request.context() != null ? request.context() : "无特殊背景").append("\n");
        prompt.append("目标字数：").append(request.targetWordCount() != null ? request.targetWordCount() : 800).append("\n\n");

        prompt.append("【生成要求】\n");
        prompt.append("1. 战斗过程要符合角色能力设定\n");
        prompt.append("2. 战斗描写要有层次感：起因、交锋、高潮、结果\n");
        prompt.append("3. 融入战斗体系的技能和数值规则\n");
        prompt.append("4. 场面要生动，让读者有代入感\n\n");

        prompt.append("请开始描写战斗场景：");

        return prompt.toString();
    }

    private String buildBreakthroughScenePrompt(Character character, BreakthroughSceneRequest request) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请根据修炼体系设定，生成一个角色境界突破的场景：\n\n");

        prompt.append("【角色信息】\n");
        prompt.append("姓名：").append(character.getName()).append("\n");
        prompt.append("身份：").append(character.getIdentity() != null ? character.getIdentity() : "未知").append("\n\n");

        prompt.append("【突破设定】\n");
        prompt.append("当前境界：").append(request.fromRealm() != null ? request.fromRealm() : "未知").append("\n");
        prompt.append("目标境界：").append(request.toRealm() != null ? request.toRealm() : "未知").append("\n");
        prompt.append("突破类型：").append(request.breakthroughType() != null ? request.breakthroughType() : "冲关").append("\n");
        prompt.append("背景：").append(request.context() != null ? request.context() : "无特殊背景").append("\n");
        prompt.append("目标字数：").append(request.targetWordCount() != null ? request.targetWordCount() : 1000).append("\n\n");

        prompt.append("【生成要求】\n");
        prompt.append("1. 突破过程要有紧张感和仪式感\n");
        prompt.append("2. 描写境界变化带来的力量提升感受\n");
        prompt.append("3. 符合修炼体系的设定规则\n");
        prompt.append("4. 场景要生动，有画面感\n\n");

        prompt.append("请开始描写突破场景：");

        return prompt.toString();
    }

    // ==================== P1: 冲突检测、揭示建议、利益分析 ====================

    @Transactional
    public ConflictDetectionResponse detectPotentialConflicts(Long novelId, Long userId, Long chapterId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        String prompt = buildConflictDetectionPrompt(chapter);
        String result = llmClient.generate(prompt, LlmClient.GenerationOptions.jsonOutput());

        saveGenerationLog(novelId, chapterId, userId, AiGenerationType.CONFLICT_DETECT, prompt, result);

        return parseConflictDetection(result);
    }

    private String buildConflictDetectionPrompt(Chapter chapter) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请分析以下章节内容中的潜在冲突点：\n\n");
        prompt.append("【章节内容】\n");
        String content = chapter.getContent();
        prompt.append(content != null && content.length() > 3000 ? content.substring(0, 3000) : (content != null ? content : "无内容"));
        prompt.append("\n\n【分析要求】\n");
        prompt.append("识别章节中的冲突类型：人际冲突、环境冲突、内心冲突、社会冲突\n");
        prompt.append("分析冲突的激烈程度、参与方、潜在发展方向\n\n");
        prompt.append("【输出格式】JSON\n");
        prompt.append("{\"conflicts\": [{\"conflictName\": \"\", \"conflictType\": \"\", \"description\": \"\", ");
        prompt.append("\"participants\": [], \"intensity\": \"\", \"potentialDevelopment\": \"\"}], ");
        prompt.append("\"analysisSummary\": \"整体分析\"}\n");

        return prompt.toString();
    }

    private ConflictDetectionResponse parseConflictDetection(String result) {
        try {
            String json = extractJson(result);
            JsonNode data = objectMapper.readTree(json);

            List<ConflictDetectionResponse.ConflictItem> conflicts = new ArrayList<>();
            JsonNode conflictsNode = data.get("conflicts");
            if (conflictsNode != null && conflictsNode.isArray()) {
                for (JsonNode c : conflictsNode) {
                    List<String> participants = new ArrayList<>();
                    JsonNode pNode = c.get("participants");
                    if (pNode != null && pNode.isArray()) {
                        for (JsonNode p : pNode) participants.add(p.asText());
                    }
                    conflicts.add(new ConflictDetectionResponse.ConflictItem(
                            c.has("conflictName") ? c.get("conflictName").asText() : "",
                            c.has("conflictType") ? c.get("conflictType").asText() : "",
                            c.has("description") ? c.get("description").asText() : "",
                            participants,
                            c.has("intensity") ? c.get("intensity").asText() : "medium",
                            c.has("potentialDevelopment") ? c.get("potentialDevelopment").asText() : ""
                    ));
                }
            }

            return new ConflictDetectionResponse(conflicts, data.has("analysisSummary") ? data.get("analysisSummary").asText() : "");
        } catch (Exception e) {
            log.error("Failed to parse conflict detection: {}", e.getMessage());
            return new ConflictDetectionResponse(List.of(), "解析失败");
        }
    }

    @Transactional
    public ForeshadowingRevealSuggestionResponse suggestForeshadowingReveal(Long novelId, Long userId, Long foreshadowingId) {
        Foreshadowing fw = foreshadowingRepository.findById(foreshadowingId)
                .orElseThrow(() -> new ResourceNotFoundException("伏笔不存在: " + foreshadowingId));

        String prompt = buildRevealSuggestionPrompt(fw);
        String result = llmClient.generate(prompt, LlmClient.GenerationOptions.jsonOutput());

        saveGenerationLog(novelId, null, userId, AiGenerationType.REVEAL_SUGGEST, prompt, result);

        return parseRevealSuggestion(foreshadowingId, fw.getName(), fw.getStatus().name(), result);
    }

    private String buildRevealSuggestionPrompt(Foreshadowing fw) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请为以下伏笔提供揭示建议：\n\n");
        prompt.append("【伏笔信息】\n");
        prompt.append("名称：").append(fw.getName()).append("\n");
        prompt.append("类型：").append(fw.getForeshadowingType()).append("\n");
        prompt.append("内容：").append(fw.getContent()).append("\n");
        prompt.append("重要程度：").append(fw.getImportance()).append("\n");
        prompt.append("当前状态：").append(fw.getStatus()).append("\n\n");

        prompt.append("【输出格式】JSON\n");
        prompt.append("{\"revealOptions\": [{\"method\": \"揭示方式\", \"description\": \"描述\", ");
        prompt.append("\"suggestedChapter\": 章节号, \"pros\": \"优点\"}], ");
        prompt.append("\"bestTiming\": \"最佳时机\", \"detailedSuggestion\": \"详细建议\"}\n");

        return prompt.toString();
    }

    private ForeshadowingRevealSuggestionResponse parseRevealSuggestion(Long id, String name, String status, String result) {
        try {
            String json = extractJson(result);
            JsonNode data = objectMapper.readTree(json);

            List<ForeshadowingRevealSuggestionResponse.RevealOption> options = new ArrayList<>();
            JsonNode optionsNode = data.get("revealOptions");
            if (optionsNode != null && optionsNode.isArray()) {
                for (JsonNode o : optionsNode) {
                    options.add(new ForeshadowingRevealSuggestionResponse.RevealOption(
                            o.has("method") ? o.get("method").asText() : "",
                            o.has("description") ? o.get("description").asText() : "",
                            o.has("suggestedChapter") ? o.get("suggestedChapter").asInt() : null,
                            o.has("pros") ? o.get("pros").asText() : ""
                    ));
                }
            }

            return new ForeshadowingRevealSuggestionResponse(
                    id, name, status, options,
                    data.has("bestTiming") ? data.get("bestTiming").asText() : "",
                    data.has("detailedSuggestion") ? data.get("detailedSuggestion").asText() : ""
            );
        } catch (Exception e) {
            log.error("Failed to parse reveal suggestion: {}", e.getMessage());
            return new ForeshadowingRevealSuggestionResponse(id, name, status, List.of(), "", "解析失败");
        }
    }

    @Transactional
    public List<InterestAnalysisResponse> analyzeCharacterInterestAlignment(Long novelId, Long userId, Long chapterId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        List<Character> characters = characterRepository.findByNovelIdOrderByCreatedAtDesc(novelId);

        String prompt = buildInterestAnalysisPrompt(chapter, characters);
        String result = llmClient.generate(prompt, LlmClient.GenerationOptions.jsonOutput());

        saveGenerationLog(novelId, chapterId, userId, AiGenerationType.INTEREST_ANALYSIS, prompt, result);

        return parseInterestAnalysis(result, characters);
    }

    private String buildInterestAnalysisPrompt(Chapter chapter, List<Character> characters) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请分析章节中角色行为是否符合其利益诉求：\n\n");
        prompt.append("【章节内容】\n");
        String content = chapter.getContent();
        prompt.append(content != null && content.length() > 2000 ? content.substring(0, 2000) : (content != null ? content : "无内容"));
        prompt.append("\n\n【角色列表】\n");
        for (Character c : characters.stream().limit(5).toList()) {
            prompt.append("- ").append(c.getName()).append("\n");
        }
        prompt.append("\n【输出格式】JSON数组\n");
        prompt.append("[{\"characterId\": ID, \"characterName\": \"姓名\", \"alignments\": ");
        prompt.append("[{\"interestType\": \"\", \"characterGoal\": \"\", \"observedBehavior\": \"\", ");
        prompt.append("\"alignmentStatus\": \"aligned/misaligned/neutral\", \"suggestion\": \"\"}], ");
        prompt.append("\"overallAnalysis\": \"\", \"hasIssue\": true/false}]\n");

        return prompt.toString();
    }

    private List<InterestAnalysisResponse> parseInterestAnalysis(String result, List<Character> characters) {
        try {
            String json = extractJson(result);
            JsonNode array = objectMapper.readTree(json);

            List<InterestAnalysisResponse> responses = new ArrayList<>();
            for (JsonNode item : array) {
                List<InterestAnalysisResponse.InterestAlignment> alignments = new ArrayList<>();
                JsonNode alignmentsNode = item.get("alignments");
                if (alignmentsNode != null && alignmentsNode.isArray()) {
                    for (JsonNode a : alignmentsNode) {
                        alignments.add(new InterestAnalysisResponse.InterestAlignment(
                                a.has("interestType") ? a.get("interestType").asText() : "",
                                a.has("characterGoal") ? a.get("characterGoal").asText() : "",
                                a.has("observedBehavior") ? a.get("observedBehavior").asText() : "",
                                a.has("alignmentStatus") ? a.get("alignmentStatus").asText() : "neutral",
                                a.has("suggestion") ? a.get("suggestion").asText() : ""
                        ));
                    }
                }
                responses.add(new InterestAnalysisResponse(
                        item.has("characterId") ? item.get("characterId").asLong() : 0L,
                        item.has("characterName") ? item.get("characterName").asText() : "",
                        alignments,
                        item.has("overallAnalysis") ? item.get("overallAnalysis").asText() : "",
                        item.has("hasIssue") && item.get("hasIssue").asBoolean()
                ));
            }
            return responses;
        } catch (Exception e) {
            log.error("Failed to parse interest analysis: {}", e.getMessage());
            return characters.stream().map(c -> new InterestAnalysisResponse(c.getId(), c.getName(), List.of(), "", false)).toList();
        }
    }

    // ==================== 大纲节点AI建议 ====================

    @Transactional
    public OutlineNodeSuggestionResponse suggestOutlineNode(Long novelId, Long userId, OutlineNodeSuggestionRequest request) {
        // 获取卷信息
        Volume volume = null;
        if (request.volumeId() != null) {
            volume = volumeRepository.findById(request.volumeId())
                    .orElse(null);
        }

        // 获取参与角色信息
        List<Character> characters = new ArrayList<>();
        if (request.characterIds() != null && !request.characterIds().isEmpty()) {
            for (Long charId : request.characterIds()) {
                Character c = characterRepository.findById(charId).orElse(null);
                if (c != null) characters.add(c);
            }
        }

        // 构建 prompt
        String prompt = buildOutlineNodeSuggestionPrompt(volume, request, characters);
        String result = llmClient.generate(prompt, LlmClient.GenerationOptions.jsonOutput());

        // 保存生成日志
        saveGenerationLog(novelId, null, userId, AiGenerationType.OUTLINE_NODE_SUGGEST, prompt, result);

        return parseOutlineNodeSuggestion(result);
    }

    private String buildOutlineNodeSuggestionPrompt(
            Volume volume,
            OutlineNodeSuggestionRequest request,
            List<Character> characters) {

        StringBuilder prompt = new StringBuilder();
        prompt.append("请为以下大纲节点提供剧情发展建议：\n\n");

        // 卷信息
        if (volume != null) {
            prompt.append("【所属卷信息】\n");
            prompt.append("卷名：").append(volume.getTitle()).append("\n");
            if (volume.getDescription() != null && !volume.getDescription().isEmpty()) {
                prompt.append("简介：").append(volume.getDescription()).append("\n");
            }
            prompt.append("\n");
        }

        // 当前大纲节点信息
        prompt.append("【当前大纲节点】\n");
        prompt.append("标题：").append(request.currentTitle() != null ? request.currentTitle() : "待填写").append("\n");
        if (request.currentContent() != null && !request.currentContent().isEmpty()) {
            prompt.append("内容梗概：").append(request.currentContent()).append("\n");
        }
        if (request.startChapter() != null && request.endChapter() != null) {
            prompt.append("章节范围：第").append(request.startChapter())
                    .append("-").append(request.endChapter()).append("章\n");
        }

        // 参与角色
        if (!characters.isEmpty()) {
            prompt.append("参与角色：");
            for (Character c : characters) {
                prompt.append(c.getName());
                if (c.getIdentity() != null) {
                    prompt.append("（").append(c.getIdentity()).append("）");
                }
                prompt.append("、");
            }
            prompt.append("\n");
        }
        prompt.append("\n");

        // 同卷其他大纲节点
        if (request.siblingOutlines() != null && !request.siblingOutlines().isEmpty()) {
            prompt.append("【同卷其他大纲节点】\n");
            for (OutlineNodeSuggestionRequest.SiblingOutline sibling : request.siblingOutlines()) {
                prompt.append("- ").append(sibling.title());
                if (sibling.startChapter() != null && sibling.endChapter() != null) {
                    prompt.append(" [第").append(sibling.startChapter())
                            .append("-").append(sibling.endChapter()).append("章]");
                }
                if (sibling.content() != null && !sibling.content().isEmpty()) {
                    prompt.append("\n  内容：").append(sibling.content());
                }
                prompt.append("\n");
            }
            prompt.append("\n");
        }

        // 生成要求
        prompt.append("【生成要求】\n");
        prompt.append("请基于以上信息，为当前大纲节点提供以下类型的建议：\n");
        prompt.append("1. 剧情建议：如何推进情节发展\n");
        prompt.append("2. 角色互动：参与角色之间可以发生什么互动\n");
        prompt.append("3. 冲突设计：可以引入什么冲突或悬念\n");
        prompt.append("4. 节奏调整：章节节奏的建议\n\n");

        prompt.append("【输出格式】JSON数组\n");
        prompt.append("[{\"type\": \"建议类型\", \"title\": \"建议标题\", \"description\": \"详细描述\", \"reason\": \"建议理由\"}]\n");

        return prompt.toString();
    }

    private OutlineNodeSuggestionResponse parseOutlineNodeSuggestion(String result) {
        try {
            String json = extractJson(result);
            JsonNode array = objectMapper.readTree(json);

            List<OutlineNodeSuggestionResponse.Suggestion> suggestions = new ArrayList<>();
            for (JsonNode item : array) {
                suggestions.add(new OutlineNodeSuggestionResponse.Suggestion(
                        item.has("type") ? item.get("type").asText() : "剧情建议",
                        item.has("title") ? item.get("title").asText() : "",
                        item.has("description") ? item.get("description").asText() : "",
                        item.has("reason") ? item.get("reason").asText() : ""
                ));
            }
            return new OutlineNodeSuggestionResponse(suggestions);
        } catch (Exception e) {
            log.error("Failed to parse outline node suggestion: {}", e.getMessage());
            return new OutlineNodeSuggestionResponse(List.of());
        }
    }

    // ==================== 辅助方法 ====================

    private AIGenerationLog saveGenerationLog(Long novelId, Long chapterId, Long userId,
            AiGenerationType type, String prompt, String generated) {

        AIGenerationLog log = AIGenerationLog.builder()
                .userId(userId)
                .novelId(novelId)
                .chapterId(chapterId)
                .generationType(type)
                .promptText(prompt != null && prompt.length() > 5000 ? prompt.substring(0, 5000) : prompt)
                .generatedContent(generated)
                .modelName(llmClient.getModelName())
                .tokensUsed(llmClient.estimateTokens((prompt != null ? prompt : "") + (generated != null ? generated : "")))
                .isAccepted(false)
                .build();

        return generationLogRepository.save(log);
    }
}