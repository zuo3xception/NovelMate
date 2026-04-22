# NovelMate 项目初始化指南

> 此文档为项目启动时的快速参考指南

## 项目简介

NovelMate 是一个 AI 驱动的小说创作全流程助手，帮助个人作者提升创作效率和作品质量。

## 快速开始

### 1. 环境要求
- Docker & Docker Compose
- Python 3.11.9（本地开发）
- Node.js 20+（本地开发）

### 2. 启动项目
```bash
# 克隆项目
git clone https://gitlab.example.com/novelmate.git
cd novelmate

# 启动所有服务
docker-compose up -d

# 查看日志
docker-compose logs -f
```

### 3. 访问服务
- 前端：http://localhost
- 后端API：http://localhost:8000
- API文档：http://localhost:8000/docs

## 项目结构

```
novelmate/
├── novelmate-backend/    # FastAPI后端
├── novelmate-frontend/   # Vue3前端
├── scripts/              # 构建脚本
├── jenkins/              # CI/CD配置
├── docker-compose.yml    # 开发环境
├── docker-compose.prod.yml # 生产环境
├── CLAUDE.md             # 项目指南
└── docs/                 # 文档目录
    ├── 用户故事.md
    ├── 需求文档.md
    ├── 系统设计.md
    ├── 技术架构.md
    ├── 项目设计.md
    └── superpowers/
        └── specs/
            └── 2026-04-01-novel-mate-design.md
```

## 核心功能

| 模块 | 功能 |
|------|------|
| 创作台 | 小说管理、章节编辑、AI续写/扩写、角色/大纲管理、校验对比 |
| 内容分析 | 导入、结构/角色/情节分析、一致性检查 |
| 市场洞察 | 趋势、热词、套路、对比、读者画像 |
| 知识中心 | 技巧库、案例、模板、AI问答 |
| 个人中心 | 统计、目标、LLM配置、备份 |

## 技术栈

- **后端**：FastAPI + LangChain + LangGraph + Python 3.11.9
- **前端**：Vue 3 + TypeScript + Vite + Pinia + Element Plus
- **数据库**：MySQL 8.0 + ChromaDB + Redis
- **部署**：Docker + Jenkins + GitLab

## 开发指南

### 后端开发
```bash
cd novelmate-backend
python -m venv venv
source venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload
```

### 前端开发
```bash
cd novelmate-frontend
npm install
npm run dev
```

## API密钥配置

在 `.env` 文件中配置：
```bash
OPENAI_API_KEY=your_key
ANTHROPIC_API_KEY=your_key
DEEPSEEK_API_KEY=your_key
QWEN_API_KEY=your_key
```

## 文档索引

| 文档 | 路径 | 内容 |
|------|------|------|
| 项目指南 | CLAUDE.md | 开发指南、结构说明 |
| 用户故事 | docs/用户故事.md | 50个用户故事及优先级 |
| 需求文档 | docs/需求文档.md | 功能需求和非功能需求 |
| 系统设计 | docs/系统设计.md | 架构、模块、工作流设计 |
| 技术架构 | docs/技术架构.md | 技术栈、代码结构、CI/CD |
| 项目设计 | docs/项目设计.md | 项目范围、里程碑、验收标准 |
| 完整设计 | docs/superpowers/specs/... | 综合设计文档 |

## 常用命令

```bash
# Docker操作
docker-compose up -d        # 启动服务
docker-compose down         # 停止服务
docker-compose logs -f      # 查看日志
docker-compose restart      # 重启服务

# 数据库迁移
alembic upgrade head        # 应用迁移
alembic downgrade -1        # 回退迁移

# 构建镜像
bash scripts/build-all.sh   # 构建所有镜像
```

## 注意事项

1. API密钥需自行配置，支持多模型切换
2. 市场数据采集仅限公开数据
3. 数据每日自动备份
4. 所有API需JWT认证