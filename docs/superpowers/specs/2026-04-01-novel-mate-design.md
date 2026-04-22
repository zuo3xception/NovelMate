---
title: NovelMate 小说协作助手系统设计
date: 2026-04-02
version: 2.0
status: revised (Java version)
---

# NovelMate 小说协作助手系统设计文档

## 1. 项目概述

### 1.1 项目名称
NovelMate（小说协作助手）

### 1.2 项目愿景
为个人小说作者打造一个 AI 驱动的全流程创作助手，集创作辅助、内容分析、市场洞察、写作学习于一体，帮助作者提升创作效率和作品质量。

### 1.3 目标用户
个人小说作者，需要 AI 辅助创作、灵感激发、情节规划、作品分析、市场洞察、写作学习等功能。

### 1.4 核心价值
- **智能创作辅助**：AI 续写、扩写、仿写、角色对话、多版本生成
- **知识与市场融合**：生成内容融合知识库技巧和市场热点
- **全方位分析**：内容分析、横向对比、一致性校验
- **学习成长**：写作技巧库、案例研究、AI 问答

---

## 2. 用户故事

（用户故事 US-A01~US-A06, US-001~US-104 保持不变，与业务需求无关技术栈）

---

## 3. 需求规格

（功能需求 FR-001~FR-199 保持不变，与业务需求无关技术栈）

---

## 4. 需求优先级统计

| 优先级 | 说明 | 数量 |
|--------|------|------|
| P0 | 必须实现，核心功能 | 72 |
| P1 | 应该实现，重要功能 | 92 |
| P2 | 可以实现，增强功能 | 31 |
| **总计** | | **195** |

---

## 5. 系统架构

### 5.1 技术栈

| 层次 | 技术选型 | 说明 |
|------|---------|------|
| **后端框架** | Spring Boot 3.2.x | Java 17 主流框架 |
| **AI 适配层** | Spring AI + Spring State Machine | LLM 集成 + 工作流编排 |
| **ORM** | Spring Data JPA + MyBatis-Plus | 标准 CRUD + 复杂查询 |
| **数据库** | MySQL 8.0 | 关系型数据存储 |
| **向量数据库** | ChromaDB (独立部署 + Java 客户端) | 向量检索 |
| **缓存** | Redis 7.x | 缓存 + 限流 |
| **认证** | Spring Security 6.x + JWT | 标准化认证授权 |
| **前端** | Vue 3 + TypeScript + Vite + Pinia + Element Plus | 保持不变 |
| **部署** | Docker + Jenkins | 保持不变 |

### 5.2 后端模块结构

```
novelmate-backend/
│
├── novelmate-common/                    # 公共模块
│   ├── constant/                        # 常量定义
│   ├── exception/                       # 全局异常
│   ├── response/                        # 统一响应
│   ├── validation/                      # 校验注解
│   └── util/                            # 工具类 (Hutool)
│
├── novelmate-domain/                    # 领域模型层
│   ├── user/                            # 用户领域
│   ├── novel/                           # 小说领域
│   ├── character/                       # 角色领域
│   ├── outline/                         # 大纲领域
│   ├── system/                          # 体系设定领域
│   ├── plot/                            # 情节工具领域
│   ├── ai/                              # AI 生成领域
│   ├── analysis/                        # 内容分析领域
│   ├── market/                          # 市场洞察领域
│   └── knowledge/                       # 知识中心领域
│
├── novelmate-infrastructure/            # 基础设施层
│   ├── persistence/                     # 持久化
│   │   ├── repository/                  # JPA Repository
│   │   ├── mapper/                      # MyBatis Mapper
│   │   └── entity/                      # JPA Entity
│   ├── vector/                          # 向量数据库
│   │   └── chromadb/                    # ChromaDB 客户端
│   ├── cache/                           # Redis 缓存
│   │   └── RedisConfig.java
│   └── storage/                         # 文件存储 (MinIO)
│
├── novelmate-application/               # 应用服务层
│   ├── user/                            # 用户服务
│   ├── novel/                           # 小说服务
│   ├── character/                       # 角色服务
│   ├── outline/                         # 大纲服务
│   ├── system/                          # 体系设定服务
│   ├── plot/                            # 情节工具服务
│   ├── ai/                              # AI 生成服务
│   ├── analysis/                        # 内容分析服务
│   ├── market/                          # 市场洞察服务
│   └── knowledge/                       # 知识中心服务
│
├── novelmate-ai-workflow/               # AI 工作流模块
│   ├── config/                          # Spring AI 配置
│   ├── service/                         # AI 服务封装
│   ├── workflow/                        # 工作流定义
│   │   ├── continuation/                # 续写工作流
│   │   ├── expansion/                   # 扩写工作流
│   │   ├── imitation/                   # 仿写工作流
│   │   ├── multi-version/               # 多版本生成工作流
│   │   ├── roleplay/                    # 角色对话工作流
│   │   └── quality-eval/                # 质量评估工作流
│   ├── statemachine/                    # State Machine 配置
│   └── adapter/                         # LLM 适配器
│       ├── OpenAiAdapter.java
│       ├── ClaudeAdapter.java
│       └── LlmRouter.java
│
├── novelmate-interfaces/                # 接口层
│   ├── api/                             # REST Controller
│   ├── dto/                             # 数据传输对象
│   │   ├── request/                     # 请求 DTO
│   │   └── response/                    # 响应 DTO
│   └── config/                          # 接口配置
│       ├── WebConfig.java
│       ├── SecurityConfig.java
│       └── SwaggerConfig.java
│
└── novelmate-start/                     # 启动模块
    ├── NovelMateApplication.java
    └── application.yml
```

### 5.3 架构分层图

```
┌─────────────────────────────────────────────────────────────────┐
│                      前端层 (Frontend)                           │
│        Vue 3 + TypeScript + Vite + Pinia + Element Plus         │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                    网关/反向代理 (Nginx)                          │
│              SSL 终止 / 静态资源缓存 / 请求路由                   │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                   接口层 (Interfaces Layer)                      │
│  ┌─────────────────┬─────────────┬─────────────────────────┐   │
│  │ REST Controller │  GraphQL    │      WebSocket          │   │
│  │   @RestController│            │   @MessageMapping       │   │
│  └─────────────────┴─────────────┴─────────────────────────┘   │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │              DTO / Request / Response / Validation       │   │
│  │   @Validated / @RequestBody / @ResponseBody / Record     │   │
│  └─────────────────────────────────────────────────────────┘   │
├─────────────────────────────────────────────────────────────────┤
│               认证层 (Spring Security + JWT)                     │
│   ┌──────────────┬──────────────┬─────────────────────────┐    │
│   │ JwtAuthFilter│ UserDetailsService│  SecurityContext    │    │
│   └──────────────┴──────────────┴─────────────────────────┘    │
├─────────────────────────────────────────────────────────────────┤
│                  应用层 (Application Layer)                      │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │        Application Service (@Service @Transactional)      │  │
│  │   事务管理 / 业务编排 / 跨模块协调 / 事件发布              │  │
│  └──────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │     Workflow Coordinator (Spring State Machine)          │  │
│  │   续写工作流 / 扩写工作流 / 仿写工作流 / 多版本生成        │  │
│  └──────────────────────────────────────────────────────────┘  │
├─────────────────────────────────────────────────────────────────┤
│                    领域层 (Domain Layer)                         │
│  ┌─────────────────┬─────────────┬─────────────────────────┐   │
│  │    Entity       │ Value Object│   Domain Service        │   │
│  │  (@Entity)      │  (Record)   │   (@Service)            │   │
│  └─────────────────┴─────────────┴─────────────────────────┘   │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │         Repository Interface (Spring Data JPA)            │  │
│  │    extends JpaRepository<T, ID> + @Query 方法             │  │
│  └──────────────────────────────────────────────────────────┘  │
├─────────────────────────────────────────────────────────────────┤
│                基础设施层 (Infrastructure Layer)                 │
│  ┌─────────────┬──────────────┬──────────────┬─────────────┐  │
│  │  JPA/Hibernate│  MyBatis-Plus│  Redis      │   MinIO     │  │
│  │  Repository   │  Mapper     │  Template   │  Storage    │  │
│  └─────────────┴──────────────┴──────────────┴─────────────┘  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │          VectorDB (ChromaDB Java Client)                  │  │
│  │                向量存储 / 语义检索                          │  │
│  └──────────────────────────────────────────────────────────┘  │
├─────────────────────────────────────────────────────────────────┤
│                  AI 工作流层 (AI Workflow Layer)                 │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │            Spring AI ChatClient                           │  │
│  │   Prompt 模板 / 消息管理 / 流式响应 / 函数调用              │  │
│  └──────────────────────────────────────────────────────────┘  │
│  ┌─────────────┬──────────────┬──────────────┬─────────────┐  │
│  │ OpenAI      │ Anthropic    │ 通义千问     │  DeepSeek   │  │
│  │ Adapter     │ Claude       │ Qwen Adapter │  Adapter    │  │
│  └─────────────┴──────────────┴──────────────┴─────────────┘  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │        LLM Router (智能路由 / 负载均衡 / 降级)             │  │
│  └──────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      数据层 (Data Layer)                         │
│  ┌─────────────┬──────────────┬──────────────┬─────────────┐  │
│  │   MySQL 8.0 │   Redis 7    │  ChromaDB    │             │  │
│  │  关系型数据  │  缓存/会话    │  向量数据库   │             │  │
│  └─────────────┴──────────────┴──────────────┴─────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

### 5.4 核心依赖

```xml
<properties>
    <java.version>17</java.version>
    <spring-boot.version>3.2.4</spring-boot.version>
    <spring-ai.version>1.0.0-M1</spring-ai.version>
    <mybatis-plus.version>3.5.5</mybatis-plus.version>
</properties>

<dependencies>
    <!-- Spring Boot Core -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- Spring Security + JWT -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>0.12.3</version>
    </dependency>
    
    <!-- Spring Data JPA -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    
    <!-- MyBatis Plus -->
    <dependency>
        <groupId>com.baomidou</groupId>
        <artifactId>mybatis-plus-spring-3</artifactId>
        <version>${mybatis-plus.version}</version>
    </dependency>
    
    <!-- Spring AI -->
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter</artifactId>
        <version>${spring-ai.version}</version>
    </dependency>
    
    <!-- Spring State Machine -->
    <dependency>
        <groupId>org.springframework.statemachine</groupId>
        <artifactId>spring-statemachine-starter</artifactId>
        <version>4.0.0</version>
    </dependency>
    
    <!-- Spring Data Redis -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-redis</artifactId>
    </dependency>
    
    <!-- ChromaDB Client -->
    <dependency>
        <groupId>io.github.cdimascio</groupId>
        <artifactId>chromadb-java-client</artifactId>
        <version>1.0.0</version>
    </dependency>
    
    <!-- MySQL Driver -->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
    </dependency>
    
    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
    
    <!-- MapStruct -->
    <dependency>
        <groupId>org.mapstruct</groupId>
        <artifactId>mapstruct</artifactId>
        <version>1.5.5.Final</version>
    </dependency>
    
    <!-- Hutool -->
    <dependency>
        <groupId>cn.hutool</groupId>
        <artifactId>hutool-all</artifactId>
        <version>5.8.26</version>
    </dependency>
    
    <!-- SpringDoc OpenAPI 3 -->
    <dependency>
        <groupId>org.springdoc</groupId>
        <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
        <version>2.3.0</version>
    </dependency>
    
    <!-- Bucket4j (限流) -->
    <dependency>
        <groupId>com.bucket4j</groupId>
        <artifactId>bucket4j-core</artifactId>
        <version>8.9.0</version>
    </dependency>
    
    <!-- MinIO SDK (文件存储) -->
    <dependency>
        <groupId>io.minio</groupId>
        <artifactId>minio</artifactId>
        <version>8.5.9</version>
    </dependency>
</dependencies>
```

---

## 6. 数据模型设计

### 6.1 JPA Entity 示例

```java
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String username;

    @Column(unique = true, nullable = false, length = 100)
    private String email;

    @Column(nullable = false, length = 255)
    private String passwordHash;

    @Column(length = 20)
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private UserRole role;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Novel> novels;
}
```

### 6.2 Repository 示例

```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
```

### 6.3 DTO 示例

```java
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse {

    private Long id;

    private String username;

    private String email;

    private UserRole role;

    private LocalDateTime createdAt;
}

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserCreateRequest {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度必须在 3-50 之间")
    private String username;

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在 6-20 之间")
    private String password;
}
```

---

## 7. API 接口设计

### 7.1 REST Controller 示例

```java
@RestController
@RequestMapping("/api/v1/novels")
@RequiredArgsConstructor
public class NovelController {

    private final NovelApplicationService novelService;

    @PostMapping
    public ResponseEntity<NovelResponse> createNovel(
            @Valid @RequestBody NovelCreateRequest request,
            @CurrentUser UserDetail currentUser) {
        NovelResponse novel = novelService.createNovel(request, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(novel);
    }

    @GetMapping("/{novelId}")
    public ResponseEntity<NovelResponse> getNovel(
            @PathVariable Long novelId,
            @CurrentUser UserDetail currentUser) {
        NovelResponse novel = novelService.getNovelById(novelId, currentUser.getId());
        return ResponseEntity.ok(novel);
    }

    @PutMapping("/{novelId}")
    public ResponseEntity<NovelResponse> updateNovel(
            @PathVariable Long novelId,
            @Valid @RequestBody NovelUpdateRequest request,
            @CurrentUser UserDetail currentUser) {
        NovelResponse novel = novelService.updateNovel(novelId, request, currentUser.getId());
        return ResponseEntity.ok(novel);
    }

    @DeleteMapping("/{novelId}")
    public ResponseEntity<Void> deleteNovel(
            @PathVariable Long novelId,
            @CurrentUser UserDetail currentUser) {
        novelService.deleteNovel(novelId, currentUser.getId());
        return ResponseEntity.noContent().build();
    }
}
```

### 7.2 API 端点总览

| 模块 | 基础路径 | 说明 |
|------|---------|------|
| 用户认证 | `/api/v1/auth` | 注册、登录、登出、密码管理 |
| 小说管理 | `/api/v1/novels` | 小说 CRUD |
| 章节管理 | `/api/v1/novels/{novelId}/chapters` | 章节 CRUD |
| 角色管理 | `/api/v1/novels/{novelId}/characters` | 角色档案、关系图谱 |
| 大纲管理 | `/api/v1/novels/{novelId}/outline` | 多级大纲 |
| 体系设定 | `/api/v1/novels/{novelId}/systems` | 数值、修炼、战斗、法宝体系 |
| 情节工具 | `/api/v1/novels/{novelId}/plot` | 冲突、伏笔、时间线管理 |
| AI 生成 | `/api/v1/novels/{novelId}/ai` | 续写、扩写、仿写、多版本生成 |
| 内容分析 | `/api/v1/novels/{novelId}/analysis` | 结构、角色、情节分析 |
| 市场洞察 | `/api/v1/market` | 题材趋势、热门作品、关键词云 |
| 知识中心 | `/api/v1/knowledge` | 写作技巧、案例研究、模板库 |
| 个人中心 | `/api/v1/user` | 写作统计、目标、备份、导出 |

---

## 8. AI 工作流设计

### 8.1 Spring State Machine 工作流

#### 8.1.1 状态与事件定义

```java
// 续写工作流状态
public enum ContinuationState {
    START,              // 开始
    ANALYZE_CONTEXT,    // 上下文分析
    RETRIEVE_KNOWLEDGE, // 知识库检索
    RETRIEVE_MARKET,    // 热点检索
    ASSEMBLE_PROMPT,    // Prompt 组装
    LLM_GENERATE,       // LLM 生成
    QUALITY_EVAL,       // 质量评估
    COMPLETE            // 完成
}

// 续写工作流事件
public enum ContinuationEvent {
    SUBMIT,             // 提交
    ANALYSIS_DONE,      // 分析完成
    RETRIEVAL_DONE,     // 检索完成
    PROMPT_READY,       // Prompt 就绪
    GENERATION_DONE,    // 生成完成
    EVAL_DONE,          // 评估完成
    ERROR               // 错误
}
```

#### 8.1.2 State Machine 配置

```java
@Configuration
public class ContinuationStateMachineConfig {

    @Bean
    public StateMachine<ContinuationState, ContinuationEvent> continuationStateMachine(
            Action<ContinuationState, ContinuationEvent> contextAnalyzingAction,
            Action<ContinuationState, ContinuationEvent> knowledgeRetrievalAction,
            Action<ContinuationState, ContinuationEvent> promptAssemblyAction,
            Action<ContinuationState, ContinuationEvent> llmGenerationAction,
            Action<ContinuationState, ContinuationEvent> qualityEvalAction) {

        StateMachineBuilder<ContinuationState, ContinuationEvent> builder =
                StateMachineBuilder.builder();

        builder.configureConfiguration()
                .withConfiguration()
                .machineId("continuationWorkflow")
                .autoStartup(true);

        builder.configureStates()
                .withStates()
                .initial(ContinuationState.START)
                .states(EnumSet.allOf(ContinuationState.class))
                .end(ContinuationState.COMPLETE);

        builder.configureTransitions()
                .from(ContinuationState.START)
                    .on(ContinuationEvent.SUBMIT)
                    .to(ContinuationState.ANALYZE_CONTEXT)
                    .and().action(contextAnalyzingAction)
                .from(ContinuationState.ANALYZE_CONTEXT)
                    .on(ContinuationEvent.ANALYSIS_DONE)
                    .to(ContinuationState.RETRIEVE_KNOWLEDGE)
                    .and().action(knowledgeRetrievalAction)
                .from(ContinuationState.RETRIEVE_KNOWLEDGE)
                    .on(ContinuationEvent.RETRIEVAL_DONE)
                    .to(ContinuationState.ASSEMBLE_PROMPT)
                    .and().action(promptAssemblyAction)
                .from(ContinuationState.ASSEMBLE_PROMPT)
                    .on(ContinuationEvent.PROMPT_READY)
                    .to(ContinuationState.LLM_GENERATE)
                    .and().action(llmGenerationAction)
                .from(ContinuationState.LLM_GENERATE)
                    .on(ContinuationEvent.GENERATION_DONE)
                    .to(ContinuationState.QUALITY_EVAL)
                    .and().action(qualityEvalAction)
                .from(ContinuationState.QUALITY_EVAL)
                    .on(ContinuationEvent.EVAL_DONE)
                    .to(ContinuationState.COMPLETE);

        return builder.build();
    }
}
```

#### 8.1.3 Spring AI 服务

```java
@Service
@RequiredArgsConstructor
public class AiGenerationService {

    private final ChatClient chatClient;
    private final VectorStore chromaVectorStore;

    /**
     * AI 续写
     */
    public String continueWriting(ContinuationContext context) {
        // 1. 从 ChromaDB 检索相关知识
        List<Document> knowledge = chromaVectorStore.similaritySearch(
                context.getCurrentParagraph(),
                SearchQuery.builder().topK(5).build()
        );

        // 2. 组装 Prompt
        String prompt = buildPrompt(context, knowledge);

        // 3. 调用 LLM
        String response = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        return response;
    }

    /**
     * AI 扩写
     */
    public String expandWriting(ExpansionContext context) {
        String prompt = buildExpandPrompt(context);
        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }

    /**
     * 多版本生成
     */
    public List<String> generateMultipleVersions(GenerationContext context, int count) {
        return IntStream.range(0, count)
                .mapToObj(i -> {
                    String prompt = buildVariantPrompt(context, i);
                    return chatClient.prompt()
                            .user(prompt)
                            .call()
                            .content();
                })
                .toList();
    }

    /**
     * 质量评估
     */
    public QualityEvaluation evaluateQuality(String content, EvaluationCriteria criteria) {
        String prompt = buildEvalPrompt(content, criteria);
        String response = chatClient.prompt()
                .user(prompt)
                .call()
                .content();
        return parseEvaluation(response);
    }
}
```

### 8.2 工作流类型总览

| 工作流 | 状态数 | 说明 |
|--------|-------|------|
| 续写工作流 | 7 | 上下文分析 → 知识检索 → Prompt 组装 → LLM 生成 → 质量评估 |
| 扩写工作流 | 5 | 段落分析 → 方向选择 → Prompt 组装 → LLM 生成 → 输出 |
| 仿写工作流 | 6 | 风格分析 → 案例检索 → Prompt 组装 → LLM 生成 → 对比 → 输出 |
| 多版本生成 | 5 | 上下文分析 → 变体策略 → 并发调用 LLM → 汇总 → 输出 |
| 角色对话 | 4 | 角色设定加载 → Prompt 组装 → LLM 生成 → 输出 |
| 质量评估 | 4 | 内容分析 → 维度评分 → 建议生成 → 输出 |

---

## 9. 前端页面设计

（保持原内容，前端技术栈不变：Vue 3 + TypeScript + Vite + Pinia + Element Plus）

---

## 10. 部署架构

### 10.1 Docker Compose 配置

```yaml
version: '3.8'

services:
  # Spring Boot 后端
  backend:
    build:
      context: ./novelmate-backend
      dockerfile: Dockerfile
    image: novelmate-backend:latest
    ports:
      - "8080:8080"
    environment:
      SPRING_PROFILES_ACTIVE: prod
      DATABASE_URL: jdbc:mysql://mysql:3306/novelmate?useSSL=false&serverTimezone=UTC
      REDIS_HOST: redis
      CHROMA_DB_URL: http://chromadb:8000
    depends_on:
      - mysql
      - redis
      - chromadb
    volumes:
      - ./logs:/app/logs
      - ./backups:/app/backups

  # MySQL 数据库
  mysql:
    image: mysql:8.0
    ports:
      - "3306:3306"
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD}
      MYSQL_DATABASE: novelmate
      MYSQL_USER: ${MYSQL_USER}
      MYSQL_PASSWORD: ${MYSQL_PASSWORD}
    volumes:
      - mysql-data:/var/lib/mysql
      - ./init-scripts:/docker-entrypoint-initdb.d

  # Redis 缓存
  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"
    volumes:
      - redis-data:/data
    command: redis-server --appendonly yes

  # ChromaDB 向量数据库
  chromadb:
    image: chromadb/chroma:latest
    ports:
      - "8000:8000"
    volumes:
      - chromadb-data:/chroma/chroma

  # 前端 Nginx
  frontend:
    build:
      context: ./novelmate-frontend
      dockerfile: Dockerfile
    image: novelmate-frontend:latest
    ports:
      - "80:80"
    depends_on:
      - backend

volumes:
  mysql-data:
  redis-data:
  chromadb-data:
```

### 10.2 后端 Dockerfile

```dockerfile
# 构建阶段
FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
COPY novelmate-common/pom.xml novelmate-common/
COPY novelmate-domain/pom.xml novelmate-domain/
COPY novelmate-infrastructure/pom.xml novelmate-infrastructure/
COPY novelmate-application/pom.xml novelmate-application/
COPY novelmate-ai-workflow/pom.xml novelmate-ai-workflow/
COPY novelmate-interfaces/pom.xml novelmate-interfaces/
COPY novelmate-start/pom.xml novelmate-start/
RUN mvn dependency:go-offline -B

COPY novelmate-common/src novelmate-common/src
COPY novelmate-domain/src novelmate-domain/src
COPY novelmate-infrastructure/src novelmate-infrastructure/src
COPY novelmate-application/src novelmate-application/src
COPY novelmate-ai-workflow/src novelmate-ai-workflow/src
COPY novelmate-interfaces/src novelmate-interfaces/src
COPY novelmate-start/src novelmate-start/src
RUN mvn clean package -DskipTests -B

# 运行阶段
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
EXPOSE 8080

COPY --from=builder /app/novelmate-start/target/novelmate-start.jar ./app.jar
COPY --from=builder /app/novelmate-start/target/lib/ ./lib/

ENTRYPOINT ["java", "-jar", "app.jar"]
```

### 10.3 健康检查

```yaml
healthcheck:
  test: ["CMD", "curl", "-f", "http://localhost:8080/actuator/health"]
  interval: 30s
  timeout: 10s
  retries: 3
  start_period: 60s
```

---

## 11. 附录

### 11.1 工具类推荐

| 用途 | Java 库 |
|------|--------|
| 字符串处理 | Hutool StrUtil |
| 集合操作 | Hutool CollectionUtil |
| 日期处理 | java.time (JDK 内置) |
| JSON 处理 | Jackson |
| Bean 拷贝 | MapStruct |
| 文件操作 | Hutool FileUtil |
| HTTP 客户端 | Spring RestTemplate / WebClient |

### 11.2 开发规范

1. **命名规范**：遵循阿里巴巴 Java 开发手册
2. **日志规范**：使用 SLF4J + Logback，禁止使用 System.out
3. **异常处理**：使用全局异常处理器，禁止吞掉异常
4. **事务管理**：使用 Spring @Transactional，注意传播行为
5. **代码格式**：使用 Checkstyle + Spotless 统一格式

### 11.3 测试规范

| 测试类型 | 框架 | 说明 |
|---------|------|------|
| 单元测试 | JUnit 5 + Mockito | 测试 Service 层逻辑 |
| 集成测试 | Spring Boot Test + Testcontainers | 测试 Repository + 数据库 |
| API 测试 | MockMvc | 测试 Controller 层 |
| 性能测试 | JMeter | 压测关键接口 |

---

*文档版本 2.0 - 2026-04-02 修订：技术栈从 Python/FastAPI 迁移到 Java/Spring Boot，AI 工作流从 LangGraph 迁移到 Spring AI + Spring State Machine*
