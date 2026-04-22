package com.myagent.novelmate.application.service;

import com.myagent.novelmate.application.dto.ai.*;
import com.myagent.novelmate.common.exception.ResourceNotFoundException;
import com.myagent.novelmate.domain.ai.*;
import com.myagent.novelmate.domain.chapter.Chapter;
import com.myagent.novelmate.domain.character.Character;
import com.myagent.novelmate.domain.novel.Novel;
import com.myagent.novelmate.infrastructure.repository.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AIGenerationService {

    private final LlmClient llmClient;
    private final ChapterRepository chapterRepository;
    private final NovelRepository novelRepository;
    private final CharacterRepository characterRepository;
    private final AIGenerationLogRepository generationLogRepository;
    private final ReferenceWorkRepository referenceWorkRepository;
    private final CharacterChatHistoryRepository chatHistoryRepository;
    private final QualityEvaluationRepository qualityEvaluationRepository;
    private final AIGenerationVariationRepository variationRepository;
    private final ObjectMapper objectMapper;
    private final AIPromptBuilder promptBuilder;

    // ==================== AI 续写 ====================

    @Transactional
    public CompletableFuture<GenerationResponse> continueWriting(Long novelId, Long chapterId,
            ContinueWritingRequest request, Long userId) {

        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        // 使用完整的提示词构建器，传入用户指定的角色和剧情梗概
        String prompt = promptBuilder.buildContinuePrompt(
                novelId,
                chapterId,
                request.targetWordCount(),
                request.stylePreference(),
                request.participatingCharacterIds(),
                request.plotSummary()
        );

        log.info("Generated continue writing prompt for novel={}, chapter={}, prompt length={}",
                novelId, chapterId, prompt.length());

        return llmClient.generateAsync(prompt, LlmClient.GenerationOptions.defaultOptions())
                .thenApply(generated -> {
                    // 保存日志
                    AIGenerationLog log = saveGenerationLog(novelId, chapterId, userId,
                            AiGenerationType.CONTINUE, prompt, generated, null);

                    return new GenerationResponse(
                            log.getId(),
                            chapterId,
                            generated,
                            AiGenerationType.CONTINUE,
                            llmClient.getModelName(),
                            llmClient.estimateTokens(generated),
                            null,
                            false,
                            null,
                            null,
                            log.getCreatedAt()
                    );
                });
    }

    // ==================== 智能增强 ====================

    @Transactional
    public CompletableFuture<GenerationResponse> expandParagraph(Long chapterId,
            ExpandRequest request, Long userId) {

        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        // 使用完整的提示词构建器
        String prompt = promptBuilder.buildExpandPrompt(
                chapterId,
                request.paragraphText(),
                request.targetWordCount(),
                request.expansionDirection()
        );

        log.info("Generated expand prompt for chapter={}, prompt length={}",
                chapterId, prompt.length());

        return llmClient.generateAsync(prompt)
                .thenApply(generated -> {
                    AIGenerationLog log = saveGenerationLog(chapter.getNovel().getId(), chapterId, userId,
                            AiGenerationType.EXPAND, prompt, generated, null);

                    return new GenerationResponse(
                            log.getId(),
                            chapterId,
                            generated,
                            AiGenerationType.EXPAND,
                            llmClient.getModelName(),
                            llmClient.estimateTokens(generated),
                            null,
                            false,
                            null,
                            null,
                            log.getCreatedAt()
                    );
                });
    }

    // ==================== 智能增强 ====================

    @Transactional
    public CompletableFuture<GenerationResponse> enhanceGeneration(Long chapterId,
            EnhancementRequest request, Long userId) {

        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        String prompt = buildEnhancePrompt(chapter, request);

        return llmClient.generateAsync(prompt)
                .thenApply(generated -> {
                    AIGenerationLog log = saveGenerationLog(chapter.getNovel().getId(), chapterId, userId,
                            AiGenerationType.ENHANCE, prompt, generated, null);

                    return new GenerationResponse(
                            log.getId(),
                            chapterId,
                            generated,
                            AiGenerationType.ENHANCE,
                            llmClient.getModelName(),
                            llmClient.estimateTokens(generated),
                            null,
                            false,
                            List.of("知识库增强", "市场数据增强"),
                            null,
                            log.getCreatedAt()
                    );
                });
    }

    private String buildEnhancePrompt(Chapter chapter, EnhancementRequest request) {
        String content = chapter.getContent() != null ? chapter.getContent() : "";
        String context = content.length() > 1000 ? content.substring(content.length() - 1000) : content;

        EnhancementLevel level = request.getLevel();

        StringBuilder prompt = new StringBuilder();
        prompt.append("请结合以下增强信息，继续内容进行续写（强度：").append(level.name()).append("）：\n\n");
        prompt.append("【当前章节内容】\n").append(context).append("\n\n");

        prompt.append("【融合要求】\n");
        prompt.append("参考信息融合度：").append((int)(level.getFusionRate() * 100)).append("%\n");
        prompt.append(level.getDescription()).append("\n\n");

        if (request.enhancementType().contains("knowledge") || request.enhancementType().contains("both")) {
            prompt.append("【知识库参考】\n");
            prompt.append("(此处应整合世界观设定、角色关系等知识库内容)\n");
            prompt.append("建议引用数：").append(level.getKnowledgeRefCount()).append("条\n\n");
        }

        if (request.enhancementType().contains("market") || request.enhancementType().contains("both")) {
            prompt.append("【市场趋势参考】\n");
            prompt.append("(此处应整合热门题材、读者偏好等市场数据)\n");
            prompt.append("建议引用数：").append(level.getMarketRefCount()).append("条\n\n");
        }

        prompt.append("【续写要求】\n");
        prompt.append("1. 融合上述增强信息\n");
        prompt.append("2. 保持内容连贯性\n");
        prompt.append("3. 符合小说整体风格\n");
        prompt.append("4. 目标字数约").append(request.targetWordCount()).append("字\n\n");
        prompt.append("请开始续写：");

        return prompt.toString();
    }

    // ==================== 仿写 ====================

    @Transactional
    public CompletableFuture<GenerationResponse> imitateStyle(Long chapterId,
            ImitateRequest request, Long userId) {

        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        final ReferenceWork reference;
        if (request.referenceWorkId() != null) {
            reference = referenceWorkRepository.findById(request.referenceWorkId())
                    .orElseThrow(() -> new ResourceNotFoundException("参考作品不存在: " + request.referenceWorkId()));
        } else {
            reference = null;
        }

        final String referenceTitle = reference != null ? reference.getTitle() : "热门作品";
        String prompt = buildImitatePrompt(chapter, reference, request);

        return llmClient.generateAsync(prompt)
                .thenApply(generated -> {
                    AIGenerationLog log = saveGenerationLog(chapter.getNovel().getId(), chapterId, userId,
                            AiGenerationType.IMITATE, prompt, generated, null);

                    return new GenerationResponse(
                            log.getId(),
                            chapterId,
                            generated,
                            AiGenerationType.IMITATE,
                            llmClient.getModelName(),
                            llmClient.estimateTokens(generated),
                            null,
                            false,
                            null,
                            referenceTitle,
                            log.getCreatedAt()
                    );
                });
    }

    private String buildImitatePrompt(Chapter chapter, ReferenceWork reference, ImitateRequest request) {
        String content = chapter.getContent() != null ? chapter.getContent() : "";
        String context = content.length() > 500 ? content.substring(content.length() - 500) : content;

        StringBuilder prompt = new StringBuilder();
        prompt.append("请仿照参考作品的风格，继续内容进行续写（约").append(request.targetWordCount()).append("字）：\n\n");

        if (reference != null) {
            prompt.append("【参考作品】\n");
            prompt.append("标题：").append(reference.getTitle()).append("\n");
            if (reference.getAuthor() != null) {
                prompt.append("作者：").append(reference.getAuthor()).append("\n");
            }
            if (reference.getStyleTags() != null) {
                prompt.append("风格：").append(reference.getStyleTags()).append("\n");
            }
            if (reference.getSampleText() != null && !reference.getSampleText().isEmpty()) {
                String sample = reference.getSampleText().length() > 500
                        ? reference.getSampleText().substring(0, 500)
                        : reference.getSampleText();
                prompt.append("样例：\n").append(sample).append("\n");
            }
            prompt.append("\n");
        }

        prompt.append("【待续写内容】\n").append(context).append("\n\n");
        prompt.append("【续写要求】\n");
        prompt.append("1. 模仿参考作品的文风、句式和用词\n");
        prompt.append("2. 保持情节连贯性\n");
        prompt.append("3. 字数控制在").append(request.targetWordCount()).append("字左右\n\n");
        prompt.append("请开始仿写：");

        return prompt.toString();
    }

    // ==================== 多版本生成 ====================

    @Transactional
    public CompletableFuture<List<GenerationResponse>> generateVariations(Long chapterId,
            VariationsRequest request, Long userId) {

        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        // 生成默认参数
        final List<Map<String, Object>> params;
        if (request.variationParams() == null || request.variationParams().isEmpty()) {
            params = generateDefaultVariationParams(request.numVariations());
        } else {
            params = request.variationParams();
        }

        // 构建多个 prompt
        List<String> prompts = params.stream()
                .map(p -> buildVariationPrompt(chapter, p))
                .toList();

        // 并行生成
        return llmClient.generateMultipleAsync(prompts)
                .thenApply(results -> {
                    List<GenerationResponse> responses = new ArrayList<>();
                    for (int i = 0; i < results.size(); i++) {
                        String generated = results.get(i);
                        AIGenerationLog log = saveGenerationLog(chapter.getNovel().getId(), chapterId, userId,
                                AiGenerationType.VARIATION, prompts.get(i), generated,
                                serializeParams(params.get(i)));

                        responses.add(new GenerationResponse(
                                log.getId(),
                                chapterId,
                                generated,
                                AiGenerationType.VARIATION,
                                llmClient.getModelName(),
                                llmClient.estimateTokens(generated),
                                null,
                                false,
                                null,
                                "版本 " + (i + 1),
                                log.getCreatedAt()
                        ));
                    }
                    return responses;
                });
    }

    private List<Map<String, Object>> generateDefaultVariationParams(int num) {
        List<Map<String, Object>> params = new ArrayList<>();

        params.add(Map.of("focus", "情节发展", "description", "侧重情节推进"));
        params.add(Map.of("focus", "角色互动", "description", "侧重角色关系"));
        params.add(Map.of("focus", "环境描写", "description", "侧重场景氛围"));
        if (num >= 4) {
            params.add(Map.of("focus", "内心独白", "description", "侧重心理活动"));
        }
        if (num >= 5) {
            params.add(Map.of("focus", "对话交流", "description", "侧重对话互动"));
        }

        return params.subList(0, Math.min(num, params.size()));
    }

    private String buildVariationPrompt(Chapter chapter, Map<String, Object> params) {
        String content = chapter.getContent() != null ? chapter.getContent() : "";
        String context = content.length() > 500 ? content.substring(content.length() - 500) : content;

        String focus = (String) params.getOrDefault("focus", "情节发展");
        String description = (String) params.getOrDefault("description", "保持原文风格");

        StringBuilder prompt = new StringBuilder();
        prompt.append("请基于以下内容生成新版本（焦点：").append(focus).append("）：\n\n");
        prompt.append("【原文】\n").append(context).append("\n\n");
        prompt.append("【变化要求】\n");
        prompt.append("- 焦点：").append(focus).append("\n");
        prompt.append("- 说明：").append(description).append("\n");
        prompt.append("- 目标：生成与原文不同但合理的发展\n\n");
        prompt.append("请生成新版本：");

        return prompt.toString();
    }

    // ==================== 角色对话 ====================

    @Transactional
    public CompletableFuture<ChatResponse> chatWithCharacter(Long novelId, Long characterId,
            ChatRequest request, Long userId) {

        Character character = characterRepository.findById(characterId)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在: " + characterId));

        // 获取对话历史
        List<CharacterChatHistory> history = chatHistoryRepository
                .findByNovelIdAndCharacterIdOrderByCreatedAtDesc(novelId, characterId);

        String prompt = buildChatPrompt(character, history, request);

        return llmClient.generateAsync(prompt)
                .thenApply(response -> {
                    // 保存对话历史
                    CharacterChatHistory chatHistory = CharacterChatHistory.builder()
                            .novelId(novelId)
                            .characterId(characterId)
                            .userMessage(request.message())
                            .characterResponse(response)
                            .build();
                    chatHistoryRepository.save(chatHistory);

                    return new ChatResponse(
                            characterId,
                            character.getName(),
                            response,
                            null,
                            Instant.now()
                    );
                });
    }

    private String buildChatPrompt(Character character, List<CharacterChatHistory> history, ChatRequest request) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你现在是以下角色：\n");
        prompt.append("姓名：").append(character.getName()).append("\n");

        if (character.getPersonality() != null) {
            prompt.append("性格：").append(character.getPersonality()).append("\n");
        }
        if (character.getBackground() != null) {
            prompt.append("背景：").append(character.getBackground()).append("\n");
        }

        prompt.append("\n");

        // 添加对话历史
        if (!history.isEmpty()) {
            prompt.append("【最近的对话】\n");
            int limit = Math.min(5, history.size());
            for (int i = limit - 1; i >= 0; i--) {
                CharacterChatHistory h = history.get(i);
                prompt.append("用户：").append(h.getUserMessage()).append("\n");
                prompt.append("你：").append(h.getCharacterResponse()).append("\n");
            }
            prompt.append("\n");
        }

        if (request.context() != null && !request.context().isEmpty()) {
            prompt.append("【额外上下文】\n").append(request.context()).append("\n\n");
        }

        prompt.append("用户：").append(request.message()).append("\n");
        prompt.append("请以角色身份回复：");

        return prompt.toString();
    }

    // ==================== 质量评估 ====================

    @Transactional
    public QualityEvaluationResponse evaluateQuality(Long chapterId, Long userId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("章节不存在: " + chapterId));

        String prompt = buildEvaluationPrompt(chapter);

        String result = llmClient.generate(prompt, LlmClient.GenerationOptions.jsonOutput());

        QualityEvaluationData data = parseEvaluationResult(result);

        // 计算综合分数
        BigDecimal overall = calculateOverallScore(data);

        QualityEvaluation evaluation = QualityEvaluation.builder()
                .chapter(chapter)
                .userId(userId)
                .overallScore(overall)
                .plotScore(data.plotScore)
                .characterScore(data.characterScore)
                .writingScore(data.writingScore)
                .consistencyScore(data.consistencyScore)
                .plotFeedback(data.plotFeedback)
                .characterFeedback(data.characterFeedback)
                .writingFeedback(data.writingFeedback)
                .consistencyFeedback(data.consistencyFeedback)
                .suggestions(data.suggestions)
                .modelName(llmClient.getModelName())
                .tokensUsed(llmClient.estimateTokens(prompt + result))
                .build();

        QualityEvaluation saved = qualityEvaluationRepository.save(evaluation);
        log.info("Quality evaluation saved for chapter {}: score {}", chapterId, overall);

        return QualityEvaluationResponse.fromEntity(saved);
    }

    private String buildEvaluationPrompt(Chapter chapter) {
        String content = chapter.getContent() != null ? chapter.getContent() : "";
        String contentLimited = content.length() > 3000 ? content.substring(0, 3000) : content;

        StringBuilder prompt = new StringBuilder();
        prompt.append("请对以下小说章节进行多维度质量评估：\n\n");
        prompt.append("【章节内容】\n").append(contentLimited).append("\n\n");
        prompt.append("【评估维度】\n");
        prompt.append("1. 情节 (plot): 情节发展是否合理、有吸引力\n");
        prompt.append("2. 角色 (character): 角色塑造是否立体、行为是否符合设定\n");
        prompt.append("3. 文笔 (writing): 语言表达是否流畅、优美\n");
        prompt.append("4. 一致性 (consistency): 与前后文、世界观设定是否一致\n\n");
        prompt.append("【输出格式】\n");
        prompt.append("请严格按照以下 JSON 格式返回评估结果：\n");
        prompt.append("{\n");
        prompt.append("  \"scores\": { \"plot\": 0-100, \"character\": 0-100, \"writing\": 0-100, \"consistency\": 0-100 },\n");
        prompt.append("  \"feedback\": {\n");
        prompt.append("    \"plot\": \"情节方面的详细反馈\",\n");
        prompt.append("    \"character\": \"角色方面的详细反馈\",\n");
        prompt.append("    \"writing\": \"文笔方面的详细反馈\",\n");
        prompt.append("    \"consistency\": \"一致性方面的详细反馈\",\n");
        prompt.append("    \"suggestions\": \"改进建议\"\n");
        prompt.append("  }\n");
        prompt.append("}\n\n");
        prompt.append("请开始评估：");

        return prompt.toString();
    }

    private QualityEvaluationData parseEvaluationResult(String result) {
        try {
            String json = extractJson(result);
            JsonNode data = objectMapper.readTree(json);

            JsonNode scores = data.get("scores");
            JsonNode feedback = data.get("feedback");

            return new QualityEvaluationData(
                    getScore(scores, "plot"),
                    getScore(scores, "character"),
                    getScore(scores, "writing"),
                    getScore(scores, "consistency"),
                    getFeedback(feedback, "plot"),
                    getFeedback(feedback, "character"),
                    getFeedback(feedback, "writing"),
                    getFeedback(feedback, "consistency"),
                    getFeedback(feedback, "suggestions")
            );
        } catch (Exception e) {
            log.warn("Failed to parse evaluation result: {}", e.getMessage());
            return new QualityEvaluationData(
                    new BigDecimal("50.00"),
                    new BigDecimal("50.00"),
                    new BigDecimal("50.00"),
                    new BigDecimal("50.00"),
                    "解析失败",
                    "解析失败",
                    "解析失败",
                    "解析失败",
                    "无法解析 AI 评估结果"
            );
        }
    }

    private BigDecimal getScore(JsonNode scores, String field) {
        if (scores == null || scores.get(field) == null) {
            return new BigDecimal("50.00");
        }
        return BigDecimal.valueOf(scores.get(field).asDouble()).setScale(2, RoundingMode.HALF_UP);
    }

    private String getFeedback(JsonNode feedback, String field) {
        if (feedback == null || feedback.get(field) == null) {
            return "";
        }
        return feedback.get(field).asText("");
    }

    private String extractJson(String result) {
        int start = result.indexOf('{');
        int end = result.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return result.substring(start, end + 1);
        }
        return result;
    }

    private BigDecimal calculateOverallScore(QualityEvaluationData data) {
        // 情节 30%, 角色 25%, 文笔 25%, 一致性 20%
        BigDecimal overall = data.plotScore.multiply(new BigDecimal("0.30"))
                .add(data.characterScore.multiply(new BigDecimal("0.25")))
                .add(data.writingScore.multiply(new BigDecimal("0.25")))
                .add(data.consistencyScore.multiply(new BigDecimal("0.20")));
        return overall.setScale(2, RoundingMode.HALF_UP);
    }

    // ==================== 参考作品管理 ====================

    @Transactional
    public ReferenceWorkResponse createReferenceWork(Long userId, ReferenceWorkCreateRequest request) {
        String styleTagsJson = serializeStyleTags(request.styleTags());

        ReferenceWork work = ReferenceWork.builder()
                .userId(userId)
                .title(request.title())
                .author(request.author())
                .genre(request.genre())
                .description(request.description())
                .styleTags(styleTagsJson)
                .sampleText(request.sampleText())
                .isPublic(request.isPublic() != null ? request.isPublic() : false)
                .build();

        ReferenceWork saved = referenceWorkRepository.save(work);
        log.info("Reference work created: {}", saved.getTitle());

        return ReferenceWorkResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<ReferenceWorkResponse> listReferenceWorks(Long userId) {
        return referenceWorkRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(ReferenceWorkResponse::fromEntity)
                .toList();
    }

    public void deleteReferenceWork(Long workId) {
        referenceWorkRepository.deleteById(workId);
        log.info("Reference work deleted: {}", workId);
    }

    // ==================== 辅助方法 ====================

    private AIGenerationLog saveGenerationLog(Long novelId, Long chapterId, Long userId,
            AiGenerationType type, String prompt, String generated, String params) {

        AIGenerationLog log = AIGenerationLog.builder()
                .userId(userId)
                .novelId(novelId)
                .chapterId(chapterId)
                .generationType(type)
                .promptText(prompt.length() > 5000 ? prompt.substring(0, 5000) : prompt)
                .generatedContent(generated)
                .modelName(llmClient.getModelName())
                .tokensUsed(llmClient.estimateTokens(generated))
                .generationParams(params)
                .isAccepted(false)
                .build();

        return generationLogRepository.save(log);
    }

    private String serializeStyleTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) return null;
        try {
            return objectMapper.writeValueAsString(tags);
        } catch (Exception e) {
            return null;
        }
    }

    private String serializeParams(Map<String, Object> params) {
        if (params == null || params.isEmpty()) return null;
        try {
            return objectMapper.writeValueAsString(params);
        } catch (Exception e) {
            return null;
        }
    }

    private record QualityEvaluationData(
        BigDecimal plotScore,
        BigDecimal characterScore,
        BigDecimal writingScore,
        BigDecimal consistencyScore,
        String plotFeedback,
        String characterFeedback,
        String writingFeedback,
        String consistencyFeedback,
        String suggestions
    ) {}
}