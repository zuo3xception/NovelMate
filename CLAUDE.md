# NovelMate 项目指南

## 项目概述

NovelMate 是一个AI驱动的小说创作全流程助手，为个人作者提供创作辅助、内容分析、市场洞察、写作学习等功能。

## 技术栈

- **后端**: FastAPI + LangChain + LangGraph + Python 3.11.9
- **前端**: Vue 3 + TypeScript + Vite + Pinia + Element Plus
- **数据库**: MySQL 8.0 + ChromaDB (向量) + Redis (缓存)
- **部署**: Docker + Jenkins + GitLab

## 项目结构

```
my-agent/
├── novelmate-backend/       # 后端服务
│   ├── app/
│   │   ├── api/             # API路由
│   │   ├── models/          # 数据模型
│   │   ├── services/        # 业务逻辑
│   │   ├── workflows/       # LangGraph工作流
│   │   ├── llm/             # LLM适配层
│   │   └── vectordb/        # ChromaDB操作
│   └── tests/
│
├── novelmate-frontend/      # 前端服务
│   ├── src/
│   │   ├── views/           # 页面组件
│   │   ├── components/      # 通用组件
│   │   ├── stores/          # Pinia状态
│   │   └── api/             # API封装
│   └── nginx.conf
│
├── scripts/                 # 构建脚本
│   ├── build-backend.sh
│   ├── build-frontend.sh
│   └── build-all.sh
│
├── docker-compose.yml       # 开发环境
├── docker-compose.prod.yml  # 生产环境
├── jenkins/Jenkinsfile      # CI/CD配置
│
└── docs/
    └── superpowers/
        └── specs/
            └── 2026-04-01-novel-mate-design.md  # 设计文档
```

## 开发指南

### 环境准备

1. 安装 Docker 和 Docker Compose
2. 安装 Python 3.11.9 (本地开发)
3. 安装 Node.js 20+ (本地开发)

### 本地开发启动

```bash
# 启动所有服务
docker-compose up -d

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

### 后端开发

```bash
cd novelmate-backend

# 创建虚拟环境
python -m venv venv
source venv/bin/activate  # Windows: venv\Scripts\activate

# 安装依赖
pip install -r requirements.txt

# 运行开发服务器
uvicorn app.main:app --reload --port 8000

# 数据库迁移
alembic upgrade head
```

### 前端开发

```bash
cd novelmate-frontend

# 安装依赖
npm install

# 运行开发服务器
npm run dev

# 构建生产版本
npm run build
```

## API文档

启动后端服务后访问:
- Swagger UI: http://localhost:8000/docs
- ReDoc: http://localhost:8000/redoc

## 核心功能模块

### 创作工作台
- 小说项目管理
- 章节编辑器 (富文本 + Markdown)
- AI续写/扩写/仿写
- 智能增强 (知识库 + 市场数据融合)
- 角色管理 + 关系图谱
- 大纲规划
- 世界观设定
- 灵感收集
- 校验 + 横向对比

### 内容分析
- 小说导入 (TXT/EPUB/DOCX)
- 结构/角色/情节/风格分析
- 情感曲线
- 一致性检查

### 市场洞察
- 题材趋势
- 热门关键词
- 热门套路解析
- 读者画像

### 知识中心
- 写作技巧库
- 案例研究
- 模板库
- AI问答

## LLM配置

支持多模型切换:
- OpenAI (GPT-4/GPT-4o)
- Claude (Anthropic)
- 通义千问 (阿里)
- DeepSeek
- Ollama (本地)

在 `.env` 文件中配置API密钥。

## 部署流程

1. GitLab推送代码
2. Jenkins自动触发构建
3. 构建Docker镜像
4. 推送到镜像仓库
5. 部署到生产环境
6. 健康检查

## 配置文件

- `.env`: 环境变量配置
- `docker-compose.yml`: 开发环境配置
- `docker-compose.prod.yml`: 生产环境配置

## 注意事项

- 所有API需要JWT认证 (除登录注册)
- 敏感配置需加密存储
- 数据每日自动备份
- 市场数据每7天刷新一次
- 读者画像数据基于AI推断，仅供参考