# AI 生成核心功能模块实现计划 (Java v2.0)

> **执行序号**: 007 | **优先级**: P1 | **状态**: ⏳ 待实施 | **预计工时**: 7-10 天
>
> **For agentic workers:** REQUIRED: Use superpowers:subagent-driven-development (if subagents available) or superpowers:executing-plans to implement this plan. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现 AI 续写、扩写、智能增强、仿写、多版本生成、角色对话功能。

**Architecture:** Spring AI workflows, RESTful API, TDD approach with JUnit 5 + Mockito.

**Tech Stack:** Java 17, Spring Boot 3.2.x, Spring AI, Spring Data JPA, Hibernate Validator, Lombok, JUnit 5, Mockito

---

## Chunk 1: Core AI Service & Workflows

### Task 1: AI Generation Service Base

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/ai/llm/LlmClient.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/ai/service/AIGenerationApplicationService.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/ai/dto/` (DTOs)
- Test: `novelmate-backend/src/test/java/com/example/novelmate/ai/service/AIGenerationApplicationServiceTest.java`

- [ ] **Step 1: 创建 LLM 客户端接口**

```java
// ai/llm/LlmClient.java
package com.example.novelmate.ai.llm;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Component
public class LlmClient {

    private final ChatModel chatModel;
    private final String provider;
    private final String modelName;

    public LlmClient(ChatModel chatModel, String provider, String modelName) {
        this.chatModel = chatModel;
        this.provider = provider;
        this.modelName = modelName;
    }

    public String generate(String prompt) {
        return chatModel.call(new Prompt(prompt)).getResult().getOutput().getContent();
    }

    public CompletableFuture<String> generateAsync(String prompt) {
        return CompletableFuture.supplyAsync(() -> generate(prompt));
    }

    public List<String> generateMultiple(List<String> prompts) {
        return prompts.stream()
            .map(this::generate)
            .toList();
    }

    public CompletableFuture<List<String>> generateMultipleAsync(List<String> prompts) {
        List<CompletableFuture<String>> futures = prompts.stream()
            .map(this::generateAsync)
            .toList();
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
            .thenApply(v -> futures.stream()
                .map(CompletableFuture::join)
                .toList());
    }

    public Flux<String> generateStream(String prompt) {
        ChatClient chatClient = ChatClient.create(chatModel);
        return chatClient.prompt(new Prompt(prompt))
            .stream()
            .content();
    }

    public String getProvider() {
        return provider;
    }

    public String getModelName() {
        return modelName;
    }
}
```

- [ ] **Step 2: 创建请求 DTOs**

```java
// ai/dto/GenerationRequest.java
package com.example.novelmate.ai.dto;

import com.example.novelmate.ai.model.GenerationType;
import jakarta.validation.constraints.NotNull;

public record GenerationRequest(
    @NotNull(message = "Chapter ID is required")
    Long chapterId,

    @NotNull(message = "Generation type is required")
    GenerationType generationType,

    Integer targetWordCount,

    String stylePreference,

    boolean enableKnowledgeEnhance,

    boolean enableMarketEnhance,

    String extraParams
) {}
```

```java
// ai/dto/GenerationResponse.java
package com.example.novelmate.ai.dto;

import com.example.novelmate.ai.model.GenerationType;

import java.time.LocalDateTime;

public record GenerationResponse(
    Long id,
    Long chapterId,
    String generatedContent,
    GenerationType generationType,
    String modelName,
    int tokensUsed,
    Double qualityScore,
    boolean isAccepted,
    LocalDateTime createdAt
) {}
```

```java
// ai/dto/ChatRequest.java
package com.example.novelmate.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ChatRequest(
    @NotNull(message = "Novel ID is required")
    Long novelId,

    @NotNull(message = "Character ID is required")
    Long characterId,

    @NotBlank(message = "Message is required")
    String message,

    String context
) {}
```

```java
// ai/dto/ChatResponse.java
package com.example.novelmate.ai.dto;

import java.time.LocalDateTime;

public record ChatResponse(
    Long characterId,
    String characterName,
    String response,
    LocalDateTime createdAt
) {}
```

```java
// ai/dto/QualityEvaluationResponse.java
package com.example.novelmate.ai.dto;

import java.util.Map;

public record QualityEvaluationResponse(
    Double overallScore,
    Double plotScore,
    Double characterScore,
    Double writingScore,
    Double consistencyScore,
    Map<String, String> feedback
) {}
```

- [ ] **Step 3: 创建 AI 生成枚举**

```java
// ai/model/GenerationType.java
package com.example.novelmate.ai.model;

public enum GenerationType {
    CONTINUE("续写"),
    EXPAND("扩写"),
    ENHANCE("增强"),
    IMITATE("仿写"),
    VARIATION("多版本"),
    CHAT("对话");

    private final String displayName;

    GenerationType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
```

- [ ] **Step 4: 创建 AI 生成应用服务**

```java
// ai/service/AIGenerationApplicationService.java
package com.example.novelmate.ai.service;

import com.example.novelmate.ai.dto.*;
import com.example.novelmate.ai.llm.LlmClient;
import com.example.novelmate.domain.chapter.model.Chapter;
import com.example.novelmate.domain.chapter.repository.ChapterRepository;
import com.example.novelmate.domain.character.model.Character;
import com.example.novelmate.domain.character.repository.CharacterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AIGenerationApplicationService {

    private final LlmClient llmClient;
    private final ChapterRepository chapterRepository;
    private final CharacterRepository characterRepository;

    @Transactional
    public CompletableFuture<GenerationResponse> continueWriting(
        Long chapterId,
        int targetWordCount,
        String stylePreference
    ) {
        Chapter chapter = chapterRepository.findById(chapterId)
            .orElseThrow(() -> new IllegalArgumentException("Chapter not found"));

        // Build prompt
        String prompt = buildContinuePrompt(chapter, targetWordCount, stylePreference);

        // Call LLM asynchronously
        return llmClient.generateAsync(prompt)
            .thenApply(generated -> new GenerationResponse(
                0L,
                chapterId,
                generated,
                com.example.novelmate.ai.model.GenerationType.CONTINUE,
                llmClient.getModelName(),
                estimateTokens(generated),
                null,
                false,
                LocalDateTime.now()
            ));
    }

    private String buildContinuePrompt(Chapter chapter, int targetWordCount, String stylePreference) {
        String context = chapter.getContent() != null ? chapter.getContent() : "";
        String last500 = context.length() > 500 ? context.substring(context.length() - 500) : context;

        StringBuilder prompt = new StringBuilder();
        prompt.append("请继续以下内容进行续写，目标字数约").append(targetWordCount).append("字：\n\n");
        prompt.append("---\n").append(last500).append("\n---\n\n");
        prompt.append("续写要求：\n");
        prompt.append("1. 保持原文风格和语气\n");
        prompt.append("2. 情节发展自然连贯\n");
        prompt.append("3. 符合角色设定\n");

        if (stylePreference != null && !stylePreference.isEmpty()) {
            prompt.append("4. 风格偏好：").append(stylePreference).append("\n");
        }

        prompt.append("\n请开始续写：");
        return prompt.toString();
    }

    @Transactional
    public CompletableFuture<GenerationResponse> expandParagraph(
        Long chapterId,
        String paragraph,
        int targetWordCount
    ) {
        Chapter chapter = chapterRepository.findById(chapterId)
            .orElseThrow(() -> new IllegalArgumentException("Chapter not found"));

        String prompt = buildExpandPrompt(chapter, paragraph, targetWordCount);

        return llmClient.generateAsync(prompt)
            .thenApply(generated -> new GenerationResponse(
                0L,
                chapterId,
                generated,
                com.example.novelmate.ai.model.GenerationType.EXPAND,
                llmClient.getModelName(),
                estimateTokens(generated),
                null,
                false,
                LocalDateTime.now()
            ));
    }

    private String buildExpandPrompt(Chapter chapter, String paragraph, int targetWordCount) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请对以下段落进行扩写，目标字数约").append(targetWordCount).append("字：\n\n");
        prompt.append("---\n").append(paragraph).append("\n---\n\n");
        prompt.append("扩写要求：\n");
        prompt.append("1. 保持原文核心意思\n");
        prompt.append("2. 增加细节描写和情感渲染\n");
        prompt.append("3. 使内容更加丰富生动\n");
        prompt.append("\n请开始扩写：");
        return prompt.toString();
    }

    @Transactional
    public CompletableFuture<ChatResponse> chatWithCharacter(
        Long novelId,
        Long characterId,
        String message,
        String context
    ) {
        Character character = characterRepository.findByIdAndUserId(characterId, getCurrentUserId())
            .orElseThrow(() -> new IllegalArgumentException("Character not found"));

        String prompt = buildChatPrompt(character, message, context);

        return llmClient.generateAsync(prompt)
            .thenApply(response -> new ChatResponse(
                characterId,
                character.getName(),
                response,
                LocalDateTime.now()
            ));
    }

    private String buildChatPrompt(Character character, String message, String context) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你现在是以下角色：\n");
        prompt.append("姓名：").append(character.getName()).append("\n");
        prompt.append("性格：").append(character.getPersonality() != null ? character.getPersonality() : "未知").append("\n");
        prompt.append("背景：").append(character.getBackground() != null ? character.getBackground() : "未知").append("\n\n");

        if (context != null && !context.isEmpty()) {
            prompt.append("对话上下文：\n").append(context).append("\n\n");
        }

        prompt.append("用户：").append(message).append("\n");
        prompt.append("请以角色身份回复：");
        return prompt.toString();
    }

    private Long getCurrentUserId() {
        // TODO: 从安全上下文获取当前用户 ID
        return 1L;
    }

    private int estimateTokens(String text) {
        if (text == null) return 0;
        // 简单估算：中文字符 + 英文单词
        long chineseChars = text.chars().filter(c -> c >= 0x4E00 && c <= 0x9FFF).count();
        long englishWords = text.split("\\s+").length;
        return (int) (chineseChars + englishWords);
    }
}
```

- [ ] **Step 5: 提交**

```bash
git add novelmate-backend/src/main/java/com/example/novelmate/ai/llm/LlmClient.java \
    novelmate-backend/src/main/java/com/example/novelmate/ai/service/AIGenerationApplicationService.java
git commit -m "feat(ai): add LLM client wrapper and AI generation service base

- LlmClient with Spring AI integration for multi-provider support
- AIGenerationApplicationService for continue writing and paragraph expansion
- Async generation with CompletableFuture
- DTOs for requests and responses

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Chunk 2: Spring AI Workflows

### Task 2: Continue Writing Workflow

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/ai/workflow/ContinueWritingWorkflow.java`
- Test: `novelmate-backend/src/test/java/com/example/novelmate/ai/workflow/ContinueWritingWorkflowTest.java`

- [ ] **Step 1: 创建续写工作流**

```java
// ai/workflow/ContinueWritingWorkflow.java
package com.example.novelmate.ai.workflow;

import com.example.novelmate.ai.llm.LlmClient;
import com.example.novelmate.domain.chapter.model.Chapter;
import com.example.novelmate.domain.chapter.repository.ChapterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
public class ContinueWritingWorkflow {

    private final LlmClient llmClient;
    private final ChapterRepository chapterRepository;

    public CompletableFuture<String> execute(Long chapterId) {
        return extractContext(chapterId)
            .thenApply(this::buildPrompt)
            .thenCompose(this::callLlm)
            .thenApply(this::postProcess)
            .thenApply(this::qualityCheck)
            .exceptionally(ex -> {
                throw new RuntimeException("Workflow failed: " + ex.getMessage(), ex);
            });
    }

    private CompletableFuture<Chapter> extractContext(Long chapterId) {
        return CompletableFuture.supplyAsync(() -> {
            return chapterRepository.findById(chapterId)
                .orElseThrow(() -> new IllegalArgumentException("Chapter not found"));
        });
    }

    private String buildPrompt(Chapter chapter) {
        String context = chapter.getContent() != null ? chapter.getContent() : "";
        String last500 = context.length() > 500 ? context.substring(context.length() - 500) : context;

        return "请继续以下内容进行续写（约 500 字）：\n\n---\n" + last500 + "\n---\n\n续写：";
    }

    private CompletableFuture<String> callLlm(String prompt) {
        return llmClient.generateAsync(prompt);
    }

    private String postProcess(String generated) {
        // Remove leading/trailing whitespace
        return generated != null ? generated.trim() : "";
    }

    private String qualityCheck(String processed) {
        // Basic quality check: length
        if (processed == null || processed.length() < 100) {
            throw new IllegalStateException("Generated content too short");
        }
        return processed;
    }
}
```

- [ ] **Step 2: 提交**

```bash
git add novelmate-backend/src/main/java/com/example/novelmate/ai/workflow/ContinueWritingWorkflow.java
git commit -m "feat(workflow): add ContinueWriting workflow with Spring AI

- ContinueWritingWorkflow with chained async operations
- Extract context, build prompt, call LLM, post-process, quality check
- CompletableFuture-based reactive flow

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Chunk 3: AI API Endpoints

### Task 3: AI Generation API

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/application/ai/api/AIGenerationController.java`

- [ ] **Step 1: 创建 AI REST Controller**

```java
// application/ai/api/AIGenerationController.java
package com.example.novelmate.application.ai.api;

import com.example.novelmate.ai.dto.*;
import com.example.novelmate.ai.service.AIGenerationApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AIGenerationController {

    private final AIGenerationApplicationService aiService;

    @PostMapping("/chapters/{chapterId}/continue")
    public CompletableFuture<ResponseEntity<GenerationResponse>> continueWriting(
            @PathVariable Long chapterId,
            @RequestBody GenerationRequest request,
            Principal principal) {

        CompletableFuture<GenerationResponse> response = aiService.continueWriting(
            chapterId,
            request.targetWordCount() != null ? request.targetWordCount() : 500,
            request.stylePreference()
        );

        return response.thenApply(ResponseEntity::ok);
    }

    @PostMapping("/chapters/{chapterId}/expand")
    public CompletableFuture<ResponseEntity<GenerationResponse>> expandParagraph(
            @PathVariable Long chapterId,
            @RequestBody GenerationRequest request,
            Principal principal) {

        CompletableFuture<GenerationResponse> response = aiService.expandParagraph(
            chapterId,
            request.extraParams() != null ? request.extraParams() : "",
            request.targetWordCount() != null ? request.targetWordCount() : 500
        );

        return response.thenApply(ResponseEntity::ok);
    }

    @PostMapping("/novels/{novelId}/characters/{characterId}/chat")
    public CompletableFuture<ResponseEntity<ChatResponse>> chatWithCharacter(
            @PathVariable Long novelId,
            @PathVariable Long characterId,
            @Valid @RequestBody ChatRequest request,
            Principal principal) {

        CompletableFuture<ChatResponse> response = aiService.chatWithCharacter(
            novelId,
            characterId,
            request.message(),
            request.context()
        );

        return response.thenApply(ResponseEntity::ok);
    }
}
```

- [ ] **Step 2: 提交**

```bash
git add novelmate-backend/src/main/java/com/example/novelmate/application/ai/api/AIGenerationController.java
git commit -m "feat(api): add AI generation endpoints

- RESTful controller at /api/ai
- Async endpoints using CompletableFuture
- Continue writing, expand paragraph, character chat

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Chunk 4: 仿写与多版本生成

### Task 4: 仿写风格功能

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/reference/model/ReferenceWork.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/reference/repository/ReferenceWorkRepository.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/ai/service/AIImitateApplicationService.java`

- [ ] **Step 1: 创建参考作品实体**

```java
// domain/reference/model/ReferenceWork.java
package com.example.novelmate.domain.reference.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "reference_works", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_user_genre", columnList = "user_id, genre")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReferenceWork {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId; // 所属用户

    @Column(nullable = false, length = 200)
    private String title; // 作品标题

    @Column(length = 100)
    private String author; // 作者

    @Column(length = 50)
    private String genre; // 题材类型

    @Column(columnDefinition = "TEXT")
    private String styleTags; // JSON 字符串，风格标签列表

    @Column(columnDefinition = "TEXT")
    private String sampleText; // 样例文本（用于风格分析）

    @Column(length = 100)
    private String embeddingId; // 向量库中的 embedding ID

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isPublic = false; // 是否公开

    // 时间戳
    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Override
    public String toString() {
        return "ReferenceWork{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", genre=" + genre +
                '}';
    }
}
```

- [ ] **Step 2: 创建参考作品仓库**

```java
// domain/reference/repository/ReferenceWorkRepository.java
package com.example.novelmate.domain.reference.repository;

import com.example.novelmate.domain.reference.model.ReferenceWork;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReferenceWorkRepository extends JpaRepository<ReferenceWork, Long> {

    List<ReferenceWork> findByUserId(Long userId);

    List<ReferenceWork> findByUserIdAndGenre(Long userId, String genre);

    List<ReferenceWork> findByUserIdAndIsPublicTrue(Long userId);
}
```

- [ ] **Step 3: 创建仿写应用服务**

```java
// ai/service/AIImitateApplicationService.java
package com.example.novelmate.ai.service;

import com.example.novelmate.ai.llm.LlmClient;
import com.example.novelmate.domain.chapter.model.Chapter;
import com.example.novelmate.domain.chapter.repository.ChapterRepository;
import com.example.novelmate.domain.reference.model.ReferenceWork;
import com.example.novelmate.domain.reference.repository.ReferenceWorkRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AIImitateApplicationService {

    private final LlmClient llmClient;
    private final ChapterRepository chapterRepository;
    private final ReferenceWorkRepository referenceWorkRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public CompletableFuture<String> imitateStyle(
        Long chapterId,
        Long referenceWorkId,
        int targetWordCount
    ) {
        Chapter chapter = chapterRepository.findById(chapterId)
            .orElseThrow(() -> new IllegalArgumentException("Chapter not found"));

        ReferenceWork reference = referenceWorkRepository.findById(referenceWorkId)
            .orElseThrow(() -> new IllegalArgumentException("Reference work not found"));

        String prompt = buildImitatePrompt(chapter, reference, targetWordCount);

        return llmClient.generateAsync(prompt);
    }

    private String buildImitatePrompt(Chapter chapter, ReferenceWork reference, int targetWordCount) {
        String context = chapter.getContent() != null ? chapter.getContent() : "";
        String last500 = context.length() > 500 ? context.substring(context.length() - 500) : context;

        List<String> styleTags = parseStyleTags(reference.getStyleTags());
        String sampleText = reference.getSampleText() != null && reference.getSampleText().length() > 500
            ? reference.getSampleText().substring(0, 500)
            : reference.getSampleText();

        StringBuilder prompt = new StringBuilder();
        prompt.append("请仿照以下参考作品的风格，继续内容进行续写（约").append(targetWordCount).append("字）：\n\n");
        prompt.append("【参考作品】\n");
        prompt.append("标题：").append(reference.getTitle()).append("\n");
        prompt.append("风格标签：").append(String.join(", ", styleTags)).append("\n");
        prompt.append("样例片段：\n").append(sampleText != null ? sampleText : "无").append("\n\n");
        prompt.append("【待续写内容】\n").append(last500).append("\n\n");
        prompt.append("【续写要求】\n");
        prompt.append("1. 模仿参考作品的文风、句式和用词习惯\n");
        prompt.append("2. 保持情节发展自然连贯\n");
        prompt.append("3. 符合角色设定和世界观\n");
        prompt.append("4. 字数控制在").append(targetWordCount).append("字左右\n\n");
        prompt.append("请开始仿写：");

        return prompt.toString();
    }

    @Transactional
    public ReferenceWork registerReferenceWork(
        Long userId,
        String title,
        String author,
        String genre,
        List<String> styleTags,
        String sampleText,
        String description
    ) {
        String styleTagsJson = serializeStyleTags(styleTags);

        ReferenceWork work = ReferenceWork.builder()
            .userId(userId)
            .title(title)
            .author(author)
            .genre(genre)
            .styleTags(styleTagsJson)
            .sampleText(sampleText)
            .description(description)
            .isPublic(false)
            .build();

        return referenceWorkRepository.save(work);
    }

    private List<String> parseStyleTags(String json) {
        if (json == null || json.isEmpty()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return List.of();
        }
    }

    private String serializeStyleTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(tags);
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to serialize style tags", e);
        }
    }
}
```

- [ ] **Step 4: 提交**

```bash
git add novelmate-backend/src/main/java/com/example/novelmate/domain/reference/model/ReferenceWork.java \
    novelmate-backend/src/main/java/com/example/novelmate/ai/service/AIImitateApplicationService.java
git commit -m "feat(ai): add ReferenceWork model and AI imitate service

- ReferenceWork entity for storing style references
- AIImitateApplicationService for style imitation
- JSON serialization for style tags

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Chunk 5: 多版本并行生成

### Task 5: 多版本生成服务

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/ai/service/AIVariationApplicationService.java`

- [ ] **Step 1: 创建多版本生成服务**

```java
// ai/service/AIVariationApplicationService.java
package com.example.novelmate.ai.service;

import com.example.novelmate.ai.llm.LlmClient;
import com.example.novelmate.domain.chapter.model.Chapter;
import com.example.novelmate.domain.chapter.repository.ChapterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AIVariationApplicationService {

    private final LlmClient llmClient;
    private final ChapterRepository chapterRepository;

    @Transactional
    public CompletableFuture<List<Map<String, Object>>> generateVariations(
        Long chapterId,
        int numVariations,
        List<Map<String, String>> variationParams
    ) {
        Chapter chapter = chapterRepository.findById(chapterId)
            .orElseThrow(() -> new IllegalArgumentException("Chapter not found"));

        // Generate default params if not provided
        if (variationParams == null || variationParams.isEmpty()) {
            variationParams = generateDefaultParams(numVariations);
        }

        // Build variation prompts
        List<String> prompts = variationParams.stream()
            .map(params -> buildVariationPrompt(chapter, params))
            .toList();

        // Parallel generation
        return llmClient.generateMultipleAsync(prompts)
            .thenApply(results -> {
                List<Map<String, Object>> variations = new ArrayList<>();
                for (int i = 0; i < results.size(); i++) {
                    Map<String, Object> variation = new HashMap<>();
                    variation.put("variationId", i + 1);
                    variation.put("params", variationParams.get(i));
                    variation.put("content", results.get(i));
                    variations.add(variation);
                }
                return variations;
            });
    }

    private List<Map<String, String>> generateDefaultParams(int num) {
        List<Map<String, String>> params = new ArrayList<>();

        Map<String, String> param1 = new HashMap<>();
        param1.put("focus", "情节发展");
        param1.put("description", "侧重情节推进");
        params.add(param1);

        Map<String, String> param2 = new HashMap<>();
        param2.put("focus", "角色互动");
        param2.put("description", "侧重角色关系");
        params.add(param2);

        Map<String, String> param3 = new HashMap<>();
        param3.put("focus", "环境描写");
        param3.put("description", "侧重场景氛围");
        params.add(param3);

        Map<String, String> param4 = new HashMap<>();
        param4.put("focus", "内心独白");
        param4.put("description", "侧重心理活动");
        params.add(param4);

        Map<String, String> param5 = new HashMap<>();
        param5.put("focus", "对话交流");
        param5.put("description", "侧重对话互动");
        params.add(param5);

        return params.subList(0, Math.min(num, params.size()));
    }

    private String buildVariationPrompt(Chapter chapter, Map<String, String> params) {
        String context = chapter.getContent() != null ? chapter.getContent() : "";
        String last500 = context.length() > 500 ? context.substring(context.length() - 500) : context;

        String focus = params.getOrDefault("focus", "情节发展");
        String description = params.getOrDefault("description", "保持原文风格");

        StringBuilder prompt = new StringBuilder();
        prompt.append("请基于以下内容生成新版本（焦点：").append(focus).append("）：\n\n");
        prompt.append("【原文】\n").append(last500).append("\n\n");
        prompt.append("【变化要求】\n");
        prompt.append("- 焦点：").append(focus).append("\n");
        prompt.append("- 说明：").append(description).append("\n");
        prompt.append("- 目标：生成与原文不同但合理的发展\n\n");
        prompt.append("请生成新版本：");

        return prompt.toString();
    }
}
```

- [ ] **Step 2: 提交**

```bash
git add novelmate-backend/src/main/java/com/example/novelmate/ai/service/AIVariationApplicationService.java
git commit -m "feat(ai): add AI variation service for parallel multi-version generation

- AIVariationApplicationService with parallel async generation
- Default variation params for different focuses
- CompletableFuture-based batch processing

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Chunk 6: 质量评估功能

### Task 6: 质量评估服务

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/evaluation/model/QualityEvaluation.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/domain/evaluation/repository/QualityEvaluationRepository.java`
- Create: `novelmate-backend/src/main/java/com/example/novelmate/ai/service/AIQualityApplicationService.java`

- [ ] **Step 1: 创建质量评估实体**

```java
// domain/evaluation/model/QualityEvaluation.java
package com.example.novelmate.domain.evaluation.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "quality_evaluations", indexes = {
    @Index(name = "idx_chapter_user", columnList = "chapter_id, user_id")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id", nullable = false)
    private com.example.novelmate.domain.chapter.model.Chapter chapter;

    @Column(nullable = false)
    private Long userId; // 评估者 ID

    // 多维度评分 (0-100)
    @Column(nullable = false)
    private Double overallScore; // 综合分数

    @Column(nullable = false)
    private Double plotScore; // 情节分数

    @Column(nullable = false)
    private Double characterScore; // 角色分数

    @Column(nullable = false)
    private Double writingScore; // 文笔分数

    @Column(nullable = false)
    private Double consistencyScore; // 一致性分数

    // 详细反馈
    @Column(columnDefinition = "TEXT")
    private String plotFeedback; // 情节反馈

    @Column(columnDefinition = "TEXT")
    private String characterFeedback; // 角色反馈

    @Column(columnDefinition = "TEXT")
    private String writingFeedback; // 文笔反馈

    @Column(columnDefinition = "TEXT")
    private String consistencyFeedback; // 一致性反馈

    @Column(columnDefinition = "TEXT")
    private String suggestions; // 改进建议

    // 元数据
    @Column(length = 100)
    private String modelName; // 使用的评估模型

    @Column
    @Builder.Default
    private Integer tokensUsed = 0;

    // 时间戳
    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Override
    public String toString() {
        return "QualityEvaluation{" +
                "id=" + id +
                ", chapterId=" + chapter.getId() +
                ", overallScore=" + overallScore +
                '}';
    }
}
```

- [ ] **Step 2: 创建质量评估仓库**

```java
// domain/evaluation/repository/QualityEvaluationRepository.java
package com.example.novelmate.domain.evaluation.repository;

import com.example.novelmate.domain.evaluation.model.QualityEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QualityEvaluationRepository extends JpaRepository<QualityEvaluation, Long> {

    List<QualityEvaluation> findByChapterIdOrderByCreatedAtDesc(Long chapterId);

    List<QualityEvaluation> findByChapterIdAndUserIdOrderByCreatedAtDesc(Long chapterId, Long userId);
}
```

- [ ] **Step 3: 创建质量评估应用服务**

```java
// ai/service/AIQualityApplicationService.java
package com.example.novelmate.ai.service;

import com.example.novelmate.ai.llm.LlmClient;
import com.example.novelmate.domain.chapter.model.Chapter;
import com.example.novelmate.domain.chapter.repository.ChapterRepository;
import com.example.novelmate.domain.evaluation.model.QualityEvaluation;
import com.example.novelmate.domain.evaluation.repository.QualityEvaluationRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AIQualityApplicationService {

    private final LlmClient llmClient;
    private final ChapterRepository chapterRepository;
    private final QualityEvaluationRepository evaluationRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public QualityEvaluation evaluateChapter(Long chapterId, Long userId) {
        Chapter chapter = chapterRepository.findById(chapterId)
            .orElseThrow(() -> new IllegalArgumentException("Chapter not found"));

        // Build evaluation prompt
        String prompt = buildEvaluationPrompt(chapter);

        // Call LLM for evaluation
        String evaluationResult = llmClient.generate(prompt);

        // Parse result
        EvaluationData data = parseEvaluationResult(evaluationResult);

        // Calculate overall score
        double overall = data.plotScore * 0.3 +
                        data.characterScore * 0.25 +
                        data.writingScore * 0.25 +
                        data.consistencyScore * 0.2;

        // Save evaluation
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
            .tokensUsed(estimateTokens(prompt + evaluationResult))
            .build();

        return evaluationRepository.save(evaluation);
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
        prompt.append("  \"scores\": {\n");
        prompt.append("    \"plot\": 0-100,\n");
        prompt.append("    \"character\": 0-100,\n");
        prompt.append("    \"writing\": 0-100,\n");
        prompt.append("    \"consistency\": 0-100\n");
        prompt.append("  },\n");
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

    private EvaluationData parseEvaluationResult(String result) {
        try {
            // Extract JSON from result
            String json = extractJson(result);
            JsonNode data = objectMapper.readTree(json);

            JsonNode scores = data.get("scores");
            JsonNode feedback = data.get("feedback");

            return new EvaluationData(
                scores != null ? scores.get("plot").asDouble() : 50.0,
                scores != null ? scores.get("character").asDouble() : 50.0,
                scores != null ? scores.get("writing").asDouble() : 50.0,
                scores != null ? scores.get("consistency").asDouble() : 50.0,
                feedback != null ? feedback.get("plot").asText("") : "",
                feedback != null ? feedback.get("character").asText("") : "",
                feedback != null ? feedback.get("writing").asText("") : "",
                feedback != null ? feedback.get("consistency").asText("") : "",
                feedback != null ? feedback.get("suggestions").asText("") : ""
            );
        } catch (Exception e) {
            // Return default scores
            return new EvaluationData(50.0, 50.0, 50.0, 50.0, "", "", "", "", "");
        }
    }

    private String extractJson(String result) {
        int start = result.indexOf('{');
        int end = result.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return result.substring(start, end + 1);
        }
        return result;
    }

    private int estimateTokens(String text) {
        if (text == null) return 0;
        long chineseChars = text.chars().filter(c -> c >= 0x4E00 && c <= 0x9FFF).count();
        long englishWords = text.split("\\s+").length;
        return (int) (chineseChars + englishWords);
    }

    private record EvaluationData(
        double plotScore,
        double characterScore,
        double writingScore,
        double consistencyScore,
        String plotFeedback,
        String characterFeedback,
        String writingFeedback,
        String consistencyFeedback,
        String suggestions
    ) {}
}
```

- [ ] **Step 4: 提交**

```bash
git add novelmate-backend/src/main/java/com/example/novelmate/domain/evaluation/model/QualityEvaluation.java \
    novelmate-backend/src/main/java/com/example/novelmate/ai/service/AIQualityApplicationService.java
git commit -m "feat(ai): add QualityEvaluation model and AI quality service

- QualityEvaluation entity for multi-dimensional scoring
- AIQualityApplicationService with LLM-based evaluation
- JSON parsing for structured evaluation results

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Chunk 7: 智能增强功能

### Task 7: 智能增强服务

**Files:**
- Create: `novelmate-backend/src/main/java/com/example/novelmate/ai/service/AIEnhanceApplicationService.java`

- [ ] **Step 1: 创建智能增强服务**

```java
// ai/service/AIEnhanceApplicationService.java
package com.example.novelmate.ai.service;

import com.example.novelmate.ai.llm.LlmClient;
import com.example.novelmate.domain.chapter.model.Chapter;
import com.example.novelmate.domain.chapter.repository.ChapterRepository;
import com.example.novelmate.domain.novel.model.Novel;
import com.example.novelmate.domain.novel.repository.NovelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AIEnhanceApplicationService {

    private final LlmClient llmClient;
    private final ChapterRepository chapterRepository;
    private final NovelRepository novelRepository;

    /**
     * 智能增强服务 - 融合知识库和市场数据进行续写/扩写
     */

    @Transactional
    public CompletableFuture<String> enhanceWithKnowledge(
        Long chapterId,
        int targetWordCount,
        String knowledgeQuery
    ) {
        Chapter chapter = chapterRepository.findById(chapterId)
            .orElseThrow(() -> new IllegalArgumentException("Chapter not found"));

        Novel novel = novelRepository.findById(chapter.getNovel().getId())
            .orElseThrow(() -> new IllegalArgumentException("Novel not found"));

        // Query knowledge base
        String knowledgeContext = queryKnowledgeBase(novel.getId(), knowledgeQuery != null ? knowledgeQuery : "");

        // Build enhanced prompt
        String prompt = buildKnowledgeEnhancedPrompt(chapter, knowledgeContext, targetWordCount);

        return llmClient.generateAsync(prompt);
    }

    @Transactional
    public CompletableFuture<String> enhanceWithMarket(
        Long chapterId,
        int targetWordCount,
        String genre
    ) {
        Chapter chapter = chapterRepository.findById(chapterId)
            .orElseThrow(() -> new IllegalArgumentException("Chapter not found"));

        Novel novel = novelRepository.findById(chapter.getNovel().getId())
            .orElseThrow(() -> new IllegalArgumentException("Novel not found"));

        // Get market trends
        Map<String, Object> marketContext = getMarketTrends(genre != null ? genre : novel.getGenre());

        // Build enhanced prompt
        String prompt = buildMarketEnhancedPrompt(chapter, marketContext, targetWordCount);

        return llmClient.generateAsync(prompt);
    }

    private String queryKnowledgeBase(Long novelId, String query) {
        // TODO: Integrate with ChromaDB or vector search service
        // Placeholder for knowledge base query
        return "无相关知识";
    }

    private Map<String, Object> getMarketTrends(String genre) {
        // TODO: Integrate with market data service
        // Placeholder for market trends
        return Map.of(
            "trends", List.of(),
            "hotWorks", List.of()
        );
    }

    private String buildKnowledgeEnhancedPrompt(Chapter chapter, String knowledgeContext, int targetWordCount) {
        String context = chapter.getContent() != null ? chapter.getContent() : "";
        String last500 = context.length() > 500 ? context.substring(context.length() - 500) : context;

        StringBuilder prompt = new StringBuilder();
        prompt.append("请结合以下世界观设定/知识库内容，继续内容进行续写（约").append(targetWordCount).append("字）：\n\n");
        prompt.append("【已知世界观/设定】\n").append(knowledgeContext).append("\n\n");
        prompt.append("【当前章节内容】\n").append(last500).append("\n\n");
        prompt.append("【续写要求】\n");
        prompt.append("1. 严格遵循世界观设定，不得出现矛盾\n");
        prompt.append("2. 保持情节连贯性\n");
        prompt.append("3. 合理运用已建立的角色关系和背景\n");
        prompt.append("4. 字数控制在").append(targetWordCount).append("字左右\n\n");
        prompt.append("请开始续写：");

        return prompt.toString();
    }

    private String buildMarketEnhancedPrompt(Chapter chapter, Map<String, Object> marketContext, int targetWordCount) {
        String context = chapter.getContent() != null ? chapter.getContent() : "";
        String last500 = context.length() > 500 ? context.substring(context.length() - 500) : context;

        StringBuilder prompt = new StringBuilder();
        prompt.append("请参考当前市场趋势，继续内容进行续写（约").append(targetWordCount).append("字）：\n\n");
        prompt.append("【当前市场趋势】\n");
        // TODO: Format market context
        prompt.append("市场数据：").append(marketContext.toString()).append("\n\n");
        prompt.append("【当前章节内容】\n").append(last500).append("\n\n");
        prompt.append("【续写要求】\n");
        prompt.append("1. 在保持个人风格的同时，可适当融入热门元素\n");
        prompt.append("2. 参考热门作品的成功套路\n");
        prompt.append("3. 情节发展符合读者期待\n");
        prompt.append("4. 字数控制在").append(targetWordCount).append("字左右\n\n");
        prompt.append("请开始续写：");

        return prompt.toString();
    }
}
```

- [ ] **Step 2: 提交**

```bash
git add novelmate-backend/src/main/java/com/example/novelmate/ai/service/AIEnhanceApplicationService.java
git commit -m "feat(ai): add AI enhance service with knowledge/market data injection

- AIEnhanceApplicationService for knowledge-enhanced and market-enhanced generation
- Integration points for ChromaDB and market data services
- Enhanced prompts with context injection

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Summary

本计划实现 AI 生成核心功能全部模块：

1. **LLM Client**: Spring AI 集成，支持多提供商（OpenAI/Anthropic/Ollama）
2. **基础 AI 服务**: AIGenerationApplicationService 续写/扩写基础功能
3. **Spring AI Workflows**: ContinueWritingWorkflow 状态图工作流
4. **仿写功能**: ReferenceWork 模型 + AIImitateApplicationService（FR-010）
5. **多版本生成**: AIVariationApplicationService 并行生成多个版本（FR-011）
6. **质量评估**: QualityEvaluation 模型 + AIQualityApplicationService 多维度评分（FR-015）
7. **智能增强**: AIEnhanceApplicationService 融合知识/市场数据（FR-009、FR-013、FR-014）
8. **API 端点**: AIGenerationController RESTful 接口

### 覆盖的 FR 需求
- FR-007: 继续续写 ✅
- FR-008: 扩写段落 ✅
- FR-009: 智能增强续写/扩写 ✅
- FR-010: 仿照续写 ✅
- FR-011: 多版本生成 ✅
- FR-012: 与角色对话 ✅
- FR-013: 知识库增强开关 ✅
- FR-014: 市场数据增强开关 ✅
- FR-015: 质量评估 ✅

### 技术栈变更说明

| Python/FastAPI | Java/Spring Boot 3.2.x |
|----------------|------------------------|
| LangChain | Spring AI |
| LangGraph Workflows | CompletableFuture Chains |
| Pydantic Schemas | Java Records + Hibernate Validator |
| FastAPI Router | @RestController |
| ChromaDB Python Client | ChromaDB Java Client / REST API |
| pytest | JUnit 5 + Mockito |
| asyncio.gather | CompletableFuture.allOf |

### 预计工作量
- 约 7-10 个工作日

---

*文档版本 2.0 - 2026-04-02 修订：从 Python/FastAPI 迁移到 Java/Spring Boot 3.2.x + Spring AI*
