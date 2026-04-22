# NovelMate 剩余模块执行计划大纲

> 本文档包含剩余模块的执行计划大纲，每个模块可按需扩展为完整的实现计划文档。

---

## 模块 1: 情节工具模块

**Spec 文件:** `docs/superpowers/specs/2026-04-02-plot-tools-design.md`

### 功能范围
- 情节冲突管理 (FR-165 ~ FR-171)
- 伏笔管理 (FR-172 ~ FR-179)
- 时间线管理 (FR-180 ~ FR-186)
- 角色信息边界 (FR-187 ~ FR-193)
- 角色利益链条 (FR-194 ~ FR-199)

### 核心数据模型
```
- PlotConflict (冲突)
- Foreshadowing (伏笔)
- Timeline (时间线)
- CharacterInfoBoundary (信息边界)
- CharacterInterest (利益链)
```

### API 端点概览
```
POST   /api/novels/{id}/conflicts          - 创建冲突
GET    /api/novels/{id}/conflicts/graph    - 冲突图谱
POST   /api/novels/{id}/foreshadowings     - 创建伏笔
GET    /api/novels/{id}/foreshadowings/matrix - 伏笔矩阵
POST   /api/novels/{id}/timelines          - 创建时间线
GET    /api/novels/{id}/timelines/validate - 时间线校验
POST   /api/characters/{id}/info-boundary  - 设置信息边界
POST   /api/characters/{id}/interests      - 创建利益关系
```

### 实现优先级
1. 时间线管理 (基础)
2. 伏笔管理 (高需求)
3. 情节冲突管理
4. 角色信息边界
5. 角色利益链条

---

## 模块 2: 内容分析模块

**Spec 文件:** `docs/superpowers/specs/2026-04-02-content-analysis-design.md`

### 功能范围
- 小说导入 (FR-107 ~ FR-110)
- 结构分析 (FR-111 ~ FR-112)
- 角色分析 (FR-113 ~ FR-115)
- 情节分析 (FR-116 ~ FR-117)
- 风格分析 (FR-118)
- 情感曲线 (FR-119 ~ FR-120)
- 一致性检查 (FR-121 ~ FR-123)

### 核心数据模型
```
- ImportedNovel (导入小说)
- AnalysisResult (分析结果)
- EmotionalCurve (情感曲线)
- ConsistencyReport (一致性报告)
```

### API 端点概览
```
POST   /api/analysis/import                - 导入小说
GET    /api/analysis/{id}/structure        - 结构分析
GET    /api/analysis/{id}/characters       - 角色分析
GET    /api/analysis/{id}/emotions         - 情感曲线
GET    /api/analysis/{id}/consistency      - 一致性检查
```

### 技术要点
- 文件解析：TXT/EPUB/DOCX
- NLP 处理：分词、情感分析
- 可视化：ECharts 情感曲线

---

## 模块 3: 市场洞察模块

**Spec 文件:** `docs/superpowers/specs/2026-04-02-market-insight-design.md`

### 功能范围
- 题材趋势 (FR-124 ~ FR-127)
- 热门作品 (FR-128 ~ FR-129)
- 关键词云 (FR-130)
- 热门套路 (FR-131 ~ FR-132)
- 作品对比 (FR-133)
- 读者画像 (FR-134 ~ FR-135)
- 市场报告 (FR-136 ~ FR-137)

### 核心数据模型
```
- MarketTrend (市场趋势)
- HotWork (热门作品)
- KeywordCloud (关键词云)
- ReaderProfile (读者画像)
- MarketReport (市场报告)
```

### API 端点概览
```
GET    /api/market/trends                  - 题材趋势
GET    /api/market/hot-works              - 热门作品
GET    /api/market/keywords               - 关键词云
GET    /api/market/patterns               - 热门套路
POST   /api/market/compare                - 作品对比
GET    /api/market/readers                - 读者画像
POST   /api/market/report                 - 生成报告
```

### 数据源
- 公开数据爬虫 (合规)
- AI 推断标注

---

## 模块 4: 知识中心模块

**Spec 文件:** `docs/superpowers/specs/2026-04-02-knowledge-hub-design.md`

### 功能范围
- 写作技巧库 (FR-138 ~ FR-140)
- 案例研究 (FR-141 ~ FR-142)
- 模板库 (FR-143 ~ FR-144)
- 术语词典 (FR-145)
- AI 问答 (FR-146 ~ FR-147)
- 学习路径 (FR-148)

### 核心数据模型
```
- WritingTechnique (写作技巧)
- CaseStudy (案例研究)
- WritingTemplate (模板)
- TermDefinition (术语)
- QARecord (问答记录)
```

### API 端点概览
```
GET    /api/knowledge/techniques          - 技巧列表
GET    /api/knowledge/cases               - 案例列表
GET    /api/knowledge/templates           - 模板列表
GET    /api/knowledge/terms               - 术语词典
POST   /api/knowledge/qa                  - AI 问答
GET    /api/knowledge/learning-paths      - 学习路径
```

### AI 问答实现
- RAG 检索增强生成
- 知识库向量检索
- 引用来源标注

---

## 模块 5: 情节工具模块详细计划

### Chunk 1: 情节冲突管理
- Models: PlotConflict, ConflictPhase
- Service: ConflictService
- API: CRUD + Graph visualization
- Tests: Unit + Integration

### Chunk 2: 伏笔管理
- Models: Foreshadowing, ForeshadowingType
- Service: ForeshadowingService
- API: CRUD + Matrix + AI detection
- Tests: Unit + Integration

### Chunk 3: 时间线管理
- Models: Timeline, TimelineEvent
- Service: TimelineService
- API: CRUD + Validation + Comparison
- Tests: Unit + Integration

---

## 模块 6: 体系设定模块详细计划

### Chunk 1: 数值系统
- Models: SystemAttribute, CharacterStat
- Service: AttributeService
- API: CRUD + Calculate + Panel
- Tests: Calculation accuracy tests

### Chunk 2: 战斗体系
- Models: CombatSystem, Skill, CharacterSkill
- Service: CombatService
- API: CRUD + AI generation
- Tests: Unit + Integration

### Chunk 3: 修炼体系
- Models: CultivationSystem, Realm, CharacterCultivation
- Service: CultivationService
- API: CRUD + Breakthrough + AI generation
- Tests: Unit + Integration

### Chunk 4: 法宝体系
- Models: TreasureSystem, MagicalTreasure
- Service: TreasureService
- API: CRUD + Assignment
- Tests: Unit + Integration

### Chunk 5: 天道规则
- Models: WorldRule
- Service: RuleService
- API: CRUD + Validation
- Tests: Validation tests

---

## 实施建议

### 优先级排序
1. **P0** - 体系设定模块 (数值/战斗/修炼)
2. **P1** - 情节工具模块 (时间线/伏笔/冲突)
3. **P1** - AI 生成核心功能完善
4. **P2** - 内容分析模块
5. **P2** - 市场洞察模块
6. **P3** - 知识中心模块

### 依赖关系
- 情节工具 依赖于 角色管理 (已完成)
- 体系校验 依赖于 AI 生成 (部分完成)
- 内容分析 依赖于 小说导入功能
- 市场洞察 依赖于 外部数据源

### 预计工作量
- 每个模块：约 5-10 个工作日
- 总计：约 30-50 个工作日

---

## 下一步行动

1. 选择优先级最高的模块开始实施
2. 为选定模块创建完整的 Spec 文档 (如需要细化)
3. 为选定模块创建详细的 Plan 文档
4. 按 TDD 流程实施
