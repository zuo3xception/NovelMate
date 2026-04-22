---
title: AI 生成核心功能模块设计
date: 2026-04-02
version: 2.0
status: approved (Java version)
---

# AI 生成核心功能模块设计文档

## 1. 模块概述

### 1.1 模块目标
实现 AI 续写、扩写、智能增强、仿写、多版本生成、角色对话等核心 AI 生成功能。

### 1.2 对应用户故事
| ID | 用户故事 | 优先级 |
|----|----------|--------|
| US-004 | 作为作者，我想要 AI 根据当前内容自动续写，以便快速推进情节发展 | 高 |
| US-005 | 作为作者，我想要 AI 扩写简略段落，以便丰富细节描写 | 高 |
| US-006 | 作为作者，我想要启用知识增强功能，让 AI 生成融合写作技巧 | 高 |
| US-007 | 作为作者，我想要启用市场增强功能，让 AI 生成融合市场热点 | 高 |
| US-008 | 作为作者，我想要仿照知识库或热点作品的风格进行续写，以便学习优秀作品的写法 | 中 |
| US-009 | 作为作者，我想要 AI 生成多个版本供我选择，以便比较不同创作方向 | 中 |
| US-010 | 作为作者，我想要与 AI 扮演的故事角色对话，以便构思情节和角色发展 | 中 |
| US-011 | 作为作者，我想要对 AI 生成内容进行质量评估，以便了解生成内容的质量 | 中 |

### 1.3 对应功能需求
- **AI 续写/扩写**: FR-027 ~ FR-030
- **智能增强**: FR-031 ~ FR-034
- **仿写功能**: FR-036 ~ FR-038
- **多版本生成**: FR-039 ~ FR-040
- **角色对话**: FR-041 ~ FR-042
- **质量评估**: FR-035

---

## 2. API 设计 (Java/Spring Boot)

### 2.1 AI 续写/扩写 API

```java
@RestController
@RequestMapping("/api/novels")
public class AIGenerationController {
    
    POST   /api/novels/{novelId}/chapters/{chapterId}/ai/continue     - AI 续写
    POST   /api/chapters/{chapterId}/ai/expand                        - AI 扩写
    POST   /api/chapters/{chapterId}/ai/regenerate                    - AI 重写
}
```

### 2.2 智能增强 API

```java
@RestController
@RequestMapping("/api/ai")
public class EnhancementController {
    
    POST   /api/chapters/{chapterId}/ai/enhance                       - 知识增强续写
    POST   /api/chapters/{chapterId}/ai/enhance-market                - 市场增强续写
    GET    /api/ai/enhancement/sources                                - 获取增强来源
}
```

### 2.3 仿写功能 API

```java
@RestController
@RequestMapping("/api/ai")
public class ImitationController {
    
    POST   /api/chapters/{chapterId}/ai/imitate                       - 仿照续写
    GET    /api/ai/reference-works                                    - 获取参考作品列表
    POST   /api/ai/reference-works                                    - 添加参考作品
}
```

### 2.4 多版本生成 API

```java
@RestController
@RequestMapping("/api/chapters")
public class VariationController {
    
    POST   /api/chapters/{chapterId}/ai/variations                    - 生成多个版本
    GET    /api/chapters/{chapterId}/ai/variations/{variationId}      - 获取版本详情
    POST   /api/chapters/{chapterId}/ai/variations/{variationId}/apply - 应用版本
}
```

### 2.5 角色对话 API

```java
@RestController
@RequestMapping("/api/novels")
public class CharacterChatController {
    
    POST   /api/novels/{novelId}/characters/{characterId}/ai/chat     - 角色对话
    GET    /api/novels/{novelId}/ai/chat-history                      - 获取对话历史
    DELETE /api/novels/{novelId}/ai/chat-history                      - 清空对话历史
}
```

### 2.6 质量评估 API

```java
@RestController
@RequestMapping("/api/ai")
public class QualityEvaluationController {
    
    POST   /api/chapters/{chapterId}/ai/evaluate                      - 质量评估
    GET    /api/ai/evaluation/criteria                                - 获取评估标准
}
```

---

## 3. Spring State Machine 工作流设计

### 3.1 续写工作流状态机

```java
/**
 * 续写工作流状态枚举
 */
public enum ContinuationState {
    START,              // 开始状态
    ANALYZE_CONTEXT,    // 分析上下文
    RETRIEVE_KNOWLEDGE, // 检索知识库
    RETRIEVE_MARKET,    // 检索市场数据
    FUSE_ENHANCEMENT,   // 融合增强内容
    BUILD_PROMPT,       // 构建提示词
    LLM_GENERATE,       // LLM 生成
    QUALITY_EVAL,       // 质量评估
    COMPLETE            // 完成
}

/**
 * 续写工作流事件枚举
 */
public enum ContinuationEvent {
    SUBMIT,             // 提交请求
    CONTEXT_ANALYZED,   // 上下文分析完成
    KNOWLEDGE_RETRIEVED,// 知识检索完成
    MARKET_RETRIEVED,   // 市场检索完成
    ENHANCEMENT_FUSED,  // 增强内容融合完成
    PROMPT_BUILT,       // 提示词构建完成
    GENERATION_DONE,    // 生成完成
    EVALUATION_DONE,    // 评估完成
    ACCEPT,             // 接受结果
    REJECT              // 拒绝结果
}
```

### 3.2 状态机配置

```java
@Configuration
@EnableStateMachineFactory
public class ContinuationWorkflowConfig {

    @Bean
    public StateMachineFactory<ContinuationState, ContinuationEvent> 
            continuationStateMachineFactory(
            ContinuationWorkflowActions actions) {
        
        StateMachineBuilder<ContinuationState, ContinuationEvent> builder = 
                StateMachineBuilder.builder();
        
        builder.configureConfiguration()
                .machineId("continuationWorkflow")
                .autoStartup(true);
        
        builder.configureStates()
                .initial(ContinuationState.START)
                .states(EnumSet.allOf(ContinuationState.class))
                .end(ContinuationState.COMPLETE);
        
        builder.configureTransitions()
                // START -> ANALYZE_CONTEXT
                .from(ContinuationState.START)
                    .on(ContinuationEvent.SUBMIT)
                    .to(ContinuationState.ANALYZE_CONTEXT)
                    .action(actions.analyzeContextAction())
                
                // ANALYZE_CONTEXT -> RETRIEVE_KNOWLEDGE
                .from(ContinuationState.ANALYZE_CONTEXT)
                    .on(ContinuationEvent.CONTEXT_ANALYZED)
                    .to(ContinuationState.RETRIEVE_KNOWLEDGE)
                    .action(actions.retrieveKnowledgeAction())
                
                // RETRIEVE_KNOWLEDGE -> RETRIEVE_MARKET
                .from(ContinuationState.RETRIEVE_KNOWLEDGE)
                    .on(ContinuationEvent.KNOWLEDGE_RETRIEVED)
                    .to(ContinuationState.RETRIEVE_MARKET)
                    .action(actions.retrieveMarketAction())
                
                // RETRIEVE_MARKET -> FUSE_ENHANCEMENT
                .from(ContinuationState.RETRIEVE_MARKET)
                    .on(ContinuationEvent.MARKET_RETRIEVED)
                    .to(ContinuationState.FUSE_ENHANCEMENT)
                    .action(actions.fuseEnhancementAction())
                
                // FUSE_ENHANCEMENT -> BUILD_PROMPT
                .from(ContinuationState.FUSE_ENHANCEMENT)
                    .on(ContinuationEvent.ENHANCEMENT_FUSED)
                    .to(ContinuationState.BUILD_PROMPT)
                    .action(actions.buildPromptAction())
                
                // BUILD_PROMPT -> LLM_GENERATE
                .from(ContinuationState.BUILD_PROMPT)
                    .on(ContinuationEvent.PROMPT_BUILT)
                    .to(ContinuationState.LLM_GENERATE)
                    .action(actions.llmGenerateAction())
                
                // LLM_GENERATE -> QUALITY_EVAL
                .from(ContinuationState.LLM_GENERATE)
                    .on(ContinuationEvent.GENERATION_DONE)
                    .to(ContinuationState.QUALITY_EVAL)
                    .action(actions.qualityEvalAction())
                
                // QUALITY_EVAL -> COMPLETE
                .from(ContinuationState.QUALITY_EVAL)
                    .on(ContinuationEvent.EVALUATION_DONE)
                    .to(ContinuationState.COMPLETE)
                ;
        
        return builder.build();
    }
}
```

### 3.3 智能增强工作流

```java
/**
 * 智能增强工作流状态
 */
public enum EnhancementState {
    START,
    ANALYZE_REQUEST,      // 分析请求类型
    RETRIEVE_KNOWLEDGE,   // 检索知识库
    RETRIEVE_MARKET,      // 检索市场数据
    FUSE_CONTENT,         // 融合内容
    BUILD_PROMPT,         // 构建提示词
    LLM_GENERATE,         // LLM 生成
    COMPLETE
}

/**
 * 智能增强工作流事件
 */
public enum EnhancementEvent {
    SUBMIT,
    REQUEST_ANALYZED,
    KNOWLEDGE_RETRIEVED,
    MARKET_RETRIEVED,
    CONTENT_FUSED,
    PROMPT_BUILT,
    GENERATION_DONE,
    ACCEPT,
    REJECT
}
```

### 3.4 多版本生成工作流

```java
/**
 * 多版本生成工作流状态
 */
public enum VariationState {
    START,
    CONFIGURE_VARIATIONS,  // 配置变体参数
    PARALLEL_GENERATE,     // 并行生成
    COLLECT_RESULTS,       // 收集结果
    COMPLETE
}

/**
 * 多版本生成工作流事件
 */
public enum VariationEvent {
    SUBMIT,
    VARIATIONS_CONFIGURED,
    GENERATION_STARTED,
    RESULTS_COLLECTED,
    COMPLETE
}
```

---

## 4. 数据模型设计

### 4.1 MySQL 表结构

```sql
-- AI 生成历史记录表
CREATE TABLE ai_generation_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    novel_id BIGINT,
    chapter_id BIGINT,
    generation_type ENUM('CONTINUE', 'EXPAND', 'ENHANCE', 'IMITATE', 'VARIATION', 'CHAT') NOT NULL,
    prompt_text LONGTEXT,
    generated_content LONGTEXT,
    model_name VARCHAR(100),
    tokens_used INT,
    generation_params JSON,
    quality_score DECIMAL(3,2),
    is_accepted BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_chapter_id (chapter_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE SET NULL,
    FOREIGN KEY (chapter_id) REFERENCES chapters(id) ON DELETE SET NULL
);

-- 参考作品表
CREATE TABLE reference_works (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    author VARCHAR(100),
    genre VARCHAR(50),
    description TEXT,
    style_tags JSON,
    sample_text TEXT,
    is_public BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 角色对话历史表
CREATE TABLE character_chat_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    novel_id BIGINT NOT NULL,
    character_id BIGINT NOT NULL,
    user_message TEXT NOT NULL,
    character_response TEXT NOT NULL,
    context_summary TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_novel_id (novel_id),
    INDEX idx_character_id (character_id),
    FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE,
    FOREIGN KEY (character_id) REFERENCES characters(id) ON DELETE CASCADE
);

-- 质量评估记录表
CREATE TABLE quality_evaluations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    chapter_id BIGINT NOT NULL,
    overall_score DECIMAL(3,2),
    plot_score DECIMAL(3,2),
    character_score DECIMAL(3,2),
    writing_score DECIMAL(3,2),
    consistency_score DECIMAL(3,2),
    feedback JSON,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_chapter_id (chapter_id),
    FOREIGN KEY (chapter_id) REFERENCES chapters(id) ON DELETE CASCADE
);

-- AI 生成变体表
CREATE TABLE ai_generation_variations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    chapter_id BIGINT NOT NULL,
    variation_name VARCHAR(100),
    variation_params JSON,
    generated_content LONGTEXT,
    quality_score DECIMAL(3,2),
    is_applied BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_chapter_id (chapter_id),
    FOREIGN KEY (chapter_id) REFERENCES chapters(id) ON DELETE CASCADE
);
```

---

## 5. 服务层设计

### 5.1 AIGenerationApplicationService

```java
@Service
@RequiredArgsConstructor
@Transactional
public class AIGenerationApplicationService {

    private final AIGenerationService generationService;
    private final ContinuationWorkflowFactory continuationWorkflowFactory;
    private final EnhancementWorkflowFactory enhancementWorkflowFactory;
    private final VariationWorkflowFactory variationWorkflowFactory;
    private final AIGenerationLogRepository generationLogRepository;
    private final CharacterChatHistoryRepository chatHistoryRepository;
    private final QualityEvaluationRepository evaluationRepository;

    /**
     * AI 续写
     */
    public GenerationResult continueWriting(Long novelId, Long chapterId, 
            ContinueWritingRequest request) {
        
        StateMachine<ContinuationState, ContinuationEvent> machine = 
                continuationWorkflowFactory.getStateMachine();
        
        // 设置初始状态
        Message<ContinuationContext> message = MessageBuilder
                .withPayload(ContinuationContext.builder()
                    .novelId(novelId)
                    .chapterId(chapterId)
                    .targetWordCount(request.getTargetWordCount())
                    .stylePreference(request.getStylePreference())
                    .enableKnowledgeEnhance(request.isEnableKnowledgeEnhance())
                    .enableMarketEnhance(request.isEnableMarketEnhance())
                    .build())
                .build();
        
        machine.start();
        machine.sendEvent(MessageBuilder.withPayload(ContinuationEvent.SUBMIT)
                .setPayload(request)
                .build());
        
        // 等待完成
        machine.sendEvent(MessageBuilder.withPayload(ContinuationEvent.ACCEPT).build());
        
        GenerationResult result = machine.getExtendedState()
                .getVariables()
                .get("result", GenerationResult.class);
        
        // 保存日志
        saveGenerationLog(novelId, chapterId, "CONTINUE", result);
        
        return result;
    }

    /**
     * AI 扩写
     */
    public GenerationResult expandParagraph(Long chapterId, ExpandRequest request) {
        return generationService.expandParagraph(chapterId, request);
    }

    /**
     * 知识增强续写
     */
    public GenerationResult enhanceWithKnowledge(Long chapterId, 
            EnhancementRequest request) {
        return generationService.enhanceGeneration(chapterId, request, "KNOWLEDGE");
    }

    /**
     * 市场增强续写
     */
    public GenerationResult enhanceWithMarket(Long chapterId, 
            EnhancementRequest request) {
        return generationService.enhanceGeneration(chapterId, request, "MARKET");
    }

    /**
     * 仿照续写
     */
    public GenerationResult imitateStyle(Long chapterId, ImitateRequest request) {
        return generationService.imitateStyle(chapterId, request);
    }

    /**
     * 生成多个版本
     */
    public List<GenerationResult> generateVariiations(Long chapterId, 
            VariationsRequest request) {
        return generationService.generateVariiations(chapterId, request);
    }

    /**
     * 角色对话
     */
    public ChatResponse chatWithCharacter(Long novelId, Long characterId, 
            ChatRequest request) {
        ChatResponse response = generationService.chatWithCharacter(
                novelId, characterId, request);
        
        // 保存对话历史
        CharacterChatHistory history = CharacterChatHistory.builder()
                .novelId(novelId)
                .characterId(characterId)
                .userMessage(request.getMessage())
                .characterResponse(response.getResponse())
                .contextSummary(response.getContextSummary())
                .build();
        chatHistoryRepository.save(history);
        
        return response;
    }

    /**
     * 质量评估
     */
    public QualityEvaluation evaluateQuality(Long chapterId) {
        QualityEvaluation evaluation = generationService.evaluateQuality(chapterId);
        evaluationRepository.save(evaluation);
        return evaluation;
    }

    private void saveGenerationLog(Long novelId, Long chapterId, 
            String generationType, GenerationResult result) {
        AIGenerationLog log = AIGenerationLog.builder()
                .novelId(novelId)
                .chapterId(chapterId)
                .generationType(generationType)
                .generatedContent(result.getContent())
                .modelName(result.getModelName())
                .tokensUsed(result.getTokensUsed())
                .qualityScore(result.getQualityScore())
                .build();
        generationLogRepository.save(log);
    }
}
```

### 5.2 核心服务类

```java
@Service
@RequiredArgsConstructor
public class AIGenerationService {

    private final LlmAdapter llmAdapter;
    private final KnowledgeRetriever knowledgeRetriever;
    private final MarketDataRetriever marketDataRetriever;
    private final ChapterRepository chapterRepository;
    private final CharacterRepository characterRepository;

    /**
     * AI 续写
     */
    @Transactional(readOnly = true)
    public GenerationResult continueWriting(ContinuationContext context) {
        // 1. 获取章节内容
        Chapter chapter = chapterRepository.findById(context.getChapterId())
                .orElseThrow(() -> new ResourceNotFoundException("Chapter not found"));
        
        // 2. 获取相关角色设定
        List<Character> characters = characterRepository
                .findByNovelId(chapter.getNovelId());
        
        // 3. 构建基础 Prompt
        String prompt = buildContinuationPrompt(chapter, characters, context);
        
        // 4. 调用 LLM 生成
        String generated = llmAdapter.generate(prompt, GenerationOptions.builder()
                .temperature(0.7)
                .maxTokens(context.getTargetWordCount())
                .stream(false)
                .build());
        
        return GenerationResult.builder()
                .content(generated)
                .modelName(llmAdapter.getModelName())
                .tokensUsed(estimateTokens(generated))
                .build();
    }

    /**
     * AI 扩写
     */
    @Transactional(readOnly = true)
    public GenerationResult expandParagraph(Long chapterId, ExpandRequest request) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("Chapter not found"));
        
        String prompt = buildExpansionPrompt(chapter, request);
        
        String generated = llmAdapter.generate(prompt, GenerationOptions.builder()
                .temperature(0.8)
                .maxTokens(request.getTargetWordCount())
                .build());
        
        return GenerationResult.builder()
                .content(generated)
                .modelName(llmAdapter.getModelName())
                .tokensUsed(estimateTokens(generated))
                .build();
    }

    /**
     * 智能增强生成
     */
    @Transactional(readOnly = true)
    public GenerationResult enhanceGeneration(Long chapterId, 
            EnhancementRequest request, String enhancementType) {
        
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("Chapter not found"));
        
        List<Character> characters = characterRepository
                .findByNovelId(chapter.getNovelId());
        
        // 1. 根据增强类型检索
        List<String> enhancedContents = new ArrayList<>();
        if ("KNOWLEDGE".equals(enhancementType) || "BOTH".equals(enhancementType)) {
            enhancedContents.addAll(knowledgeRetriever.search(
                    chapter.getContent(), request.getIntensity().getTopK()));
        }
        if ("MARKET".equals(enhancementType) || "BOTH".equals(enhancementType)) {
            enhancedContents.addAll(marketDataRetriever.search(
                    chapter.getGenre(), request.getIntensity().getTopK()));
        }
        
        // 2. 融合增强内容
        String fusedPrompt = fuseEnhancement(chapter, characters, enhancedContents, request);
        
        // 3. 调用 LLM 生成
        String generated = llmAdapter.generate(fusedPrompt, GenerationOptions.builder()
                .temperature(0.75)
                .maxTokens(request.getTargetWordCount())
                .build());
        
        return GenerationResult.builder()
                .content(generated)
                .modelName(llmAdapter.getModelName())
                .tokensUsed(estimateTokens(generated))
                .enhancementSources(enhancedContents)
                .build();
    }

    /**
     * 仿照续写
     */
    @Transactional(readOnly = true)
    public GenerationResult imitateStyle(Long chapterId, ImitateRequest request) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("Chapter not found"));
        
        // 获取参考作品
        ReferenceWork referenceWork = request.getReferenceWorkId() != null
                ? getReferenceWork(request.getReferenceWorkId())
                : getHotWork(request.getGenre());
        
        String prompt = buildImitationPrompt(chapter, referenceWork, request);
        
        String generated = llmAdapter.generate(prompt, GenerationOptions.builder()
                .temperature(0.65)
                .maxTokens(request.getTargetWordCount())
                .build());
        
        return GenerationResult.builder()
                .content(generated)
                .modelName(llmAdapter.getModelName())
                .tokensUsed(estimateTokens(generated))
                .referenceWorkTitle(referenceWork.getTitle())
                .build();
    }

    /**
     * 生成多个版本
     */
    @Transactional(readOnly = true)
    public List<GenerationResult> generateVariiations(Long chapterId, 
            VariationsRequest request) {
        
        List<GenerationResult> results = new ArrayList<>();
        
        for (VariationParam param : request.getVariations()) {
            GenerationResult result = continueWriting(ContinuationContext.builder()
                    .chapterId(chapterId)
                    .targetWordCount(param.getTargetWordCount())
                    .stylePreference(param.getStylePreference())
                    .temperature(param.getTemperature())
                    .build());
            
            results.add(result);
        }
        
        return results;
    }

    /**
     * 角色对话
     */
    @Transactional
    public ChatResponse chatWithCharacter(Long novelId, Long characterId, 
            ChatRequest request) {
        
        Character character = characterRepository.findById(characterId)
                .orElseThrow(() -> new ResourceNotFoundException("Character not found"));
        
        // 获取对话历史
        List<CharacterChatHistory> history = chatHistoryRepository
                .findByNovelIdAndCharacterId(novelId, characterId);
        
        // 构建角色对话 Prompt
        String prompt = buildCharacterChatPrompt(character, history, request);
        
        String response = llmAdapter.chat(List.of(
                new ChatMessage("system", buildCharacterSystemPrompt(character)),
                new ChatMessage("user", request.getMessage())
        ), ChatOptions.builder()
                .temperature(0.8)
                .maxTokens(500)
                .build());
        
        return ChatResponse.builder()
                .response(response)
                .characterName(character.getName())
                .characterId(characterId)
                .contextSummary(generateContextSummary(history, request.getMessage(), response))
                .build();
    }

    /**
     * 质量评估
     */
    @Transactional
    public QualityEvaluation evaluateQuality(Long chapterId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResourceNotFoundException("Chapter not found"));
        
        String prompt = buildEvaluationPrompt(chapter);
        
        String evalJson = llmAdapter.generate(prompt, GenerationOptions.builder()
                .temperature(0.3)
                .responseFormat("json")
                .build());
        
        QualityEvaluation evaluation = parseEvaluation(evalJson, chapterId);
        return evaluation;
    }
}
```

### 5.3 工作流动作类

```java
@Component
public class ContinuationWorkflowActions {

    private final AIGenerationService generationService;
    private final KnowledgeRetriever knowledgeRetriever;
    private final MarketDataRetriever marketDataRetriever;
    private final LlmAdapter llmAdapter;

    /**
     * 分析上下文动作
     */
    public Action<ContinuationState, ContinuationEvent> analyzeContextAction() {
        return context -> {
            ContinuationContext ctx = getContinuationContext(context);
            // 分析请求类型、当前情境
            // 识别情节阶段、情感基调
            context.getExtendedState().getVariables().put("context", ctx);
        };
    }

    /**
     * 检索知识库动作
     */
    public Action<ContinuationState, ContinuationEvent> retrieveKnowledgeAction() {
        return context -> {
            ContinuationContext ctx = getContinuationContext(context);
            if (ctx.isEnableKnowledgeEnhance()) {
                List<String> knowledge = knowledgeRetriever.search(
                        ctx.getCurrentContent(), 5);
                context.getExtendedState().getVariables()
                        .put("knowledge", knowledge);
            }
        };
    }

    /**
     * 检索市场数据动作
     */
    public Action<ContinuationState, ContinuationEvent> retrieveMarketAction() {
        return context -> {
            ContinuationContext ctx = getContinuationContext(context);
            if (ctx.isEnableMarketEnhance()) {
                List<String> market = marketDataRetriever.search(
                        ctx.getGenre(), 5);
                context.getExtendedState().getVariables()
                        .put("market", market);
            }
        };
    }

    /**
     * 融合增强内容动作
     */
    public Action<ContinuationState, ContinuationEvent> fuseEnhancementAction() {
        return context -> {
            List<String> knowledge = getFromContext(context, "knowledge");
            List<String> market = getFromContext(context, "market");
            String fused = fuseKnowledgeAndMarket(knowledge, market);
            context.getExtendedState().getVariables().put("fused", fused);
        };
    }

    /**
     * 构建提示词动作
     */
    public Action<ContinuationState, ContinuationEvent> buildPromptAction() {
        return context -> {
            ContinuationContext ctx = getContinuationContext(context);
            String fused = getFromContext(context, "fused");
            String prompt = buildFinalPrompt(ctx, fused);
            context.getExtendedState().getVariables().put("prompt", prompt);
        };
    }

    /**
     * LLM 生成动作
     */
    public Action<ContinuationState, ContinuationEvent> llmGenerateAction() {
        return context -> {
            String prompt = getFromContext(context, "prompt");
            String generated = llmAdapter.generate(prompt, 
                    GenerationOptions.builder().temperature(0.7).build());
            context.getExtendedState().getVariables().put("generated", generated);
        };
    }

    /**
     * 质量评估动作
     */
    public Action<ContinuationState, ContinuationEvent> qualityEvalAction() {
        return context -> {
            String generated = getFromContext(context, "generated");
            QualityScore score = evaluateQuality(generated);
            context.getExtendedState().getVariables().put("quality", score);
            context.getExtendedState().getVariables().put("result", 
                    GenerationResult.builder().content(generated).qualityScore(score).build());
        };
    }
}
```

### 5.4 DTO 设计

```java
/**
 * AI 续写请求 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContinueWritingRequest {
    
    @Min(value = 100, message = "目标字数至少为 100")
    @Max(value = 5000, message = "目标字数最多为 5000")
    private Integer targetWordCount;
    
    private String stylePreference;
    
    @Builder.Default
    private boolean enableKnowledgeEnhance = false;
    
    @Builder.Default
    private boolean enableMarketEnhance = false;
    
    private Double temperature;
}

/**
 * AI 扩写请求 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpandRequest {
    
    @NotBlank(message = "段落内容不能为空")
    private String paragraphText;
    
    @NotBlank(message = "扩写方向不能为空")
    private String expansionDirection; // dialogue/description/psychology
    
    @Min(value = 50, message = "目标字数至少为 50")
    @Max(value = 2000, message = "目标字数最多为 2000")
    private Integer targetWordCount;
}

/**
 * 智能增强请求 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnhancementRequest {
    
    @NotBlank(message = "增强类型不能为空")
    private String enhancementType; // knowledge/market/both
    
    @Builder.Default
    private String intensity = "MEDIUM"; // LOW/MEDIUM/HIGH
    
    @Min(value = 100, message = "目标字数至少为 100")
    private Integer targetWordCount;
}

/**
 * 仿照续写请求 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImitateRequest {
    
    private Long referenceWorkId;
    
    private String genre;
    
    @Min(value = 100, message = "目标字数至少为 100")
    private Integer targetWordCount;
}

/**
 * 多版本生成请求 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VariationsRequest {
    
    @Min(value = 2, message = "至少生成 2 个版本")
    @Max(value = 5, message = "最多生成 5 个版本")
    private Integer numVariations;
    
    private List<VariationParam> variations;
}

@Data
@Builder
public class VariationParam {
    private Integer targetWordCount;
    private String stylePreference;
    private Double temperature;
}

/**
 * 角色对话请求 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {
    
    @NotBlank(message = "消息内容不能为空")
    private String message;
    
    private String contextOverride;
}

/**
 * 生成结果 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerationResult {
    private String content;
    private String modelName;
    private Integer tokensUsed;
    private BigDecimal qualityScore;
    private List<String> enhancementSources;
    private String referenceWorkTitle;
    private Long generationId;
}

/**
 * 对话响应 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {
    private String response;
    private String characterName;
    private Long characterId;
    private String contextSummary;
}

/**
 * 质量评估 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityEvaluation {
    private BigDecimal overallScore;
    private BigDecimal plotScore;
    private BigDecimal characterScore;
    private BigDecimal writingScore;
    private BigDecimal consistencyScore;
    private Map<String, String> feedback;
}
```

### 5.5 实体类设计

```java
/**
 * AI 生成日志实体
 */
@Entity
@Table(name = "ai_generation_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIGenerationLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long userId;
    
    private Long novelId;
    
    private Long chapterId;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GenerationType generationType;
    
    @Column(columnDefinition = "LONGTEXT")
    private String promptText;
    
    @Column(columnDefinition = "LONGTEXT")
    private String generatedContent;
    
    @Column(length = 100)
    private String modelName;
    
    private Integer tokensUsed;
    
    @Column(columnDefinition = "JSON")
    private String generationParams;
    
    @Column(precision = 3, scale = 2)
    private BigDecimal qualityScore;
    
    private Boolean isAccepted;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}

public enum GenerationType {
    CONTINUE, EXPAND, ENHANCE, IMITATE, VARIATION, CHAT
}

/**
 * 参考作品实体
 */
@Entity
@Table(name = "reference_works")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReferenceWork {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long userId;
    
    @Column(nullable = false, length = 200)
    private String title;
    
    @Column(length = 100)
    private String author;
    
    @Column(length = 50)
    private String genre;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(columnDefinition = "JSON")
    private String styleTags;
    
    @Column(columnDefinition = "TEXT")
    private String sampleText;
    
    @Builder.Default
    private Boolean isPublic = false;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}

/**
 * 角色对话历史实体
 */
@Entity
@Table(name = "character_chat_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CharacterChatHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long novelId;
    
    @Column(nullable = false)
    private Long characterId;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String userMessage;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String characterResponse;
    
    @Column(columnDefinition = "TEXT")
    private String contextSummary;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}

/**
 * 质量评估实体
 */
@Entity
@Table(name = "quality_evaluations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityEvaluation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long chapterId;
    
    @Column(precision = 3, scale = 2)
    private BigDecimal overallScore;
    
    @Column(precision = 3, scale = 2)
    private BigDecimal plotScore;
    
    @Column(precision = 3, scale = 2)
    private BigDecimal characterScore;
    
    @Column(precision = 3, scale = 2)
    private BigDecimal writingScore;
    
    @Column(precision = 3, scale = 2)
    private BigDecimal consistencyScore;
    
    @Column(columnDefinition = "JSON")
    private String feedback;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}

/**
 * AI 生成变体实体
 */
@Entity
@Table(name = "ai_generation_variations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIGenerationVariation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long chapterId;
    
    @Column(length = 100)
    private String variationName;
    
    @Column(columnDefinition = "JSON")
    private String variationParams;
    
    @Column(columnDefinition = "LONGTEXT")
    private String generatedContent;
    
    @Column(precision = 3, scale = 2)
    private BigDecimal qualityScore;
    
    @Builder.Default
    private Boolean isApplied = false;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
```

### 5.6 Repository 设计

```java
/**
 * AI 生成日志 Repository
 */
public interface AIGenerationLogRepository extends JpaRepository<AIGenerationLog, Long> {
    
    List<AIGenerationLog> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    List<AIGenerationLog> findByChapterIdOrderByCreatedAtDesc(Long chapterId);
    
    List<AIGenerationLog> findByNovelIdOrderByCreatedAtDesc(Long novelId);
    
    @Query("SELECT g FROM AIGenerationLog g WHERE g.generationType = :type " +
           "AND g.createdAt >= :startDate ORDER BY g.createdAt DESC")
    List<AIGenerationLog> findByGenerationTypeAndDateRange(
            GenerationType type, LocalDateTime startDate);
}

/**
 * 角色对话历史 Repository
 */
public interface CharacterChatHistoryRepository 
        extends JpaRepository<CharacterChatHistory, Long> {
    
    List<CharacterChatHistory> findByNovelIdAndCharacterIdOrderByCreatedAtDesc(
            Long novelId, Long characterId);
    
    List<CharacterChatHistory> findByNovelIdOrderByCreatedAtDesc(Long novelId);
    
    @Modifying
    @Transactional
    @Query("DELETE FROM CharacterChatHistory h WHERE h.novelId = :novelId")
    void deleteByNovelId(Long novelId);
}

/**
 * 质量评估 Repository
 */
public interface QualityEvaluationRepository 
        extends JpaRepository<QualityEvaluation, Long> {
    
    Optional<QualityEvaluation> findByChapterIdOrderByCreatedAtDesc(Long chapterId);
    
    List<QualityEvaluation> findByChapterIdOrderByCreatedAtDesc(Long chapterId);
}

/**
 * 参考作品 Repository
 */
public interface ReferenceWorkRepository extends JpaRepository<ReferenceWork, Long> {
    
    List<ReferenceWork> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    List<ReferenceWork> findByUserIdAndIsPublicTrue(Long userId);
    
    List<ReferenceWork> findByGenre(String genre);
}

/**
 * AI 生成变体 Repository
 */
public interface AIGenerationVariationRepository 
        extends JpaRepository<AIGenerationVariation, Long> {
    
    List<AIGenerationVariation> findByChapterIdOrderByCreatedAtDesc(Long chapterId);
    
    List<AIGenerationVariation> findByChapterIdAndIsAppliedTrue(Long chapterId);
}
```

---

## 6. 错误处理

### 6.1 业务错误

```java
/**
 * AI 生成异常处理器
 */
@RestControllerAdvice
public class AIGenerationExceptionHandler {

    /**
     * LLM API 调用失败
     */
    @ExceptionHandler(LlmApiException.class)
    public ResponseEntity<ErrorResponse> handleLlmApiException(LlmApiException e) {
        // 实现重试机制
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(ErrorResponse.builder()
                        .code("LLM_API_ERROR")
                        .message("AI 服务暂时不可用，请稍后重试")
                        .details(e.getMessage())
                        .build());
    }

    /**
     * 生成内容质量不达标
     */
    @ExceptionHandler(PoorGenerationException.class)
    public ResponseEntity<ErrorResponse> handlePoorGenerationException(
            PoorGenerationException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.builder()
                        .code("POOR_GENERATION")
                        .message("生成内容质量不达标，请调整参数后重试")
                        .details(e.getMessage())
                        .build());
    }

    /**
     * 向量检索超时
     */
    @ExceptionHandler(VectorSearchTimeoutException.class)
    public ResponseEntity<ErrorResponse> handleVectorSearchTimeoutException(
            VectorSearchTimeoutException e) {
        return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT)
                .body(ErrorResponse.builder()
                        .code("VECTOR_SEARCH_TIMEOUT")
                        .message("知识检索超时，请稍后重试")
                        .build());
    }

    /**
     * Token 超出限制
     */
    @ExceptionHandler(TokenLimitExceededException.class)
    public ResponseEntity<ErrorResponse> handleTokenLimitExceededException(
            TokenLimitExceededException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.builder()
                        .code("TOKEN_LIMIT_EXCEEDED")
                        .message("内容过长，超出 Token 限制")
                        .build());
    }
}
```

### 6.2 技术错误

| 异常类型 | HTTP 状态码 | 错误码 | 说明 |
|----------|-----------|--------|------|
| LlmApiException | 503 | LLM_API_ERROR | LLM API 调用失败 |
| PoorGenerationException | 400 | POOR_GENERATION | 生成内容质量不达标 |
| VectorSearchTimeoutException | 504 | VECTOR_SEARCH_TIMEOUT | 向量检索超时 |
| MarketDataFetchException | 502 | MARKET_DATA_ERROR | 市场数据获取失败 |
| TokenLimitExceededException | 400 | TOKEN_LIMIT_EXCEEDED | Token 超出限制 |

---

## 7. 验收标准

### 7.1 功能验收
- [ ] AI 续写生成内容连贯
- [ ] AI 扩写可指定方向（对话/描写/心理）
- [ ] 知识增强功能正常融合写作技巧
- [ ] 市场增强功能正常融合热点元素
- [ ] 仿写功能可模仿指定作品风格
- [ ] 多版本生成产生差异化内容
- [ ] 角色对话符合角色设定
- [ ] 质量评估给出合理评分和建议

### 7.2 性能验收
- [ ] 普通续写响应 < 30 秒
- [ ] 增强续写响应 < 60 秒
- [ ] 向量检索响应 < 2 秒
- [ ] 多版本生成响应 < 90 秒

### 7.3 安全验收
- [ ] JWT 认证正常
- [ ] 生成内容过滤敏感词
- [ ] API 调用频率限制
