<template>
  <div class="knowledge-page">
    <header class="page-header">
      <h1>📚 知识中心</h1>
      <p>写作技巧、案例研究、模板库、术语词典、AI问答</p>
    </header>

    <!-- 导航标签 -->
    <div class="knowledge-tabs">
      <button :class="{ active: activeTab === 'articles' }" @click="activeTab = 'articles'">
        📝 写作技巧
      </button>
      <button :class="{ active: activeTab === 'terms' }" @click="activeTab = 'terms'">
        📖 术语词典
      </button>
      <button :class="{ active: activeTab === 'cases' }" @click="activeTab = 'cases'">
        🔍 案例研究
      </button>
      <button :class="{ active: activeTab === 'templates' }" @click="activeTab = 'templates'">
        📋 写作模板
      </button>
      <button :class="{ active: activeTab === 'paths' }" @click="activeTab = 'paths'">
        🎯 学习路径
      </button>
      <button :class="{ active: activeTab === 'qa' }" @click="activeTab = 'qa'">
        💬 AI问答
      </button>
    </div>

    <!-- 写作技巧 -->
    <div v-show="activeTab === 'articles'" class="tab-content">
      <div class="content-toolbar">
        <div class="filter-group">
          <select v-model="articleFilter.type" class="filter-select" @change="loadArticles">
            <option value="">全部类型</option>
            <option value="TECHNIQUE">写作技巧</option>
            <option value="THEORY">理论知识</option>
            <option value="GENRE_GUIDE">题材指南</option>
          </select>
          <select v-model="articleFilter.level" class="filter-select" @change="loadArticles">
            <option value="">全部难度</option>
            <option value="BEGINNER">入门</option>
            <option value="INTERMEDIATE">中级</option>
            <option value="ADVANCED">高级</option>
          </select>
        </div>
      </div>

      <div v-if="articlesLoading" class="loading-state">
        <div class="progress-spinner"></div>
        <p>加载中...</p>
      </div>

      <div v-else-if="articles.length === 0" class="empty-state">
        <p>暂无文章</p>
      </div>

      <div v-else class="articles-grid">
        <div v-for="article in articles" :key="article.id" class="article-card" @click="viewArticle(article)">
          <div class="article-type" :class="article.type.toLowerCase()">
            {{ getTypeText(article.type) }}
          </div>
          <h3 class="article-title">{{ article.title }}</h3>
          <p class="article-summary">{{ article.summary }}</p>
          <div class="article-meta">
            <span class="article-level" :class="article.level.toLowerCase()">
              {{ getLevelText(article.level) }}
            </span>
            <span class="article-views">{{ article.viewCount }} 次阅读</span>
          </div>
        </div>
      </div>

      <!-- 文章详情弹窗 -->
      <el-dialog v-model="showArticleDetail" title="文章详情" width="700px">
        <div v-if="currentArticle" class="article-detail">
          <h2 class="detail-title">{{ currentArticle.title }}</h2>
          <div class="detail-meta">
            <span :class="currentArticle.type.toLowerCase()">{{ getTypeText(currentArticle.type) }}</span>
            <span :class="currentArticle.level.toLowerCase()">{{ getLevelText(currentArticle.level) }}</span>
            <span>{{ currentArticle.viewCount }} 次阅读</span>
          </div>
          <div class="detail-content" v-html="currentArticle.content"></div>
          <div v-if="currentArticle.tags?.length" class="detail-tags">
            <span v-for="tag in currentArticle.tags" :key="tag" class="tag">{{ tag }}</span>
          </div>
        </div>
      </el-dialog>
    </div>

    <!-- 术语词典 -->
    <div v-show="activeTab === 'terms'" class="tab-content">
      <div class="content-toolbar">
        <div class="search-group">
          <input v-model="termSearch" class="search-input" placeholder="搜索术语..." @input="searchTerms" />
        </div>
        <div class="filter-group">
          <select v-model="termCategory" class="filter-select" @change="loadTerms">
            <option value="">全部分类</option>
            <option v-for="cat in termCategories" :key="cat" :value="cat">{{ cat }}</option>
          </select>
        </div>
      </div>

      <div v-if="termsLoading" class="loading-state">
        <div class="progress-spinner"></div>
      </div>

      <div v-else class="terms-list">
        <div v-for="term in terms" :key="term.term" class="term-item">
          <h4 class="term-word">{{ term.term }}</h4>
          <p class="term-definition">{{ term.definition }}</p>
          <div v-if="term.examples?.length" class="term-examples">
            <p class="example-label">示例：</p>
            <ul>
              <li v-for="ex in term.examples" :key="ex">{{ ex }}</li>
            </ul>
          </div>
          <div class="term-meta">
            <span class="term-category">{{ term.category }}</span>
            <span v-if="term.relatedTerms?.length" class="term-related">
              相关: {{ term.relatedTerms.join(', ') }}
            </span>
          </div>
        </div>
      </div>
    </div>

    <!-- 案例研究 -->
    <div v-show="activeTab === 'cases'" class="tab-content">
      <div class="content-toolbar">
        <div class="filter-group">
          <select v-model="caseFilter.genre" class="filter-select" @change="loadCases">
            <option value="">全部题材</option>
            <option value="玄幻">玄幻</option>
            <option value="都市">都市</option>
            <option value="言情">言情</option>
            <option value="科幻">科幻</option>
          </select>
          <select v-model="caseFilter.analysisType" class="filter-select" @change="loadCases">
            <option value="">全部类型</option>
            <option value="STRUCTURE">结构分析</option>
            <option value="CHARACTER">角色分析</option>
            <option value="PLOT">情节分析</option>
            <option value="STYLE">风格分析</option>
          </select>
          <select v-model="caseFilter.difficulty" class="filter-select" @change="loadCases">
            <option value="">全部难度</option>
            <option value="EASY">简单</option>
            <option value="MEDIUM">中等</option>
            <option value="HARD">困难</option>
          </select>
        </div>
      </div>

      <div v-if="casesLoading" class="loading-state">
        <div class="progress-spinner"></div>
      </div>

      <div v-else-if="cases.length === 0" class="empty-state">
        <p>暂无案例</p>
      </div>

      <div v-else class="cases-grid">
        <div v-for="caseItem in cases" :key="caseItem.id" class="case-card" @click="viewCase(caseItem)">
          <h3 class="case-title">{{ caseItem.title }}</h3>
          <p class="case-work">作品: {{ caseItem.workTitle }}</p>
          <div class="case-tags">
            <span class="tag">{{ caseItem.genre }}</span>
            <span class="tag">{{ getAnalysisTypeText(caseItem.analysisType) }}</span>
          </div>
          <div class="case-meta">
            <span class="case-rating">⭐ {{ caseItem.avgRating?.toFixed(1) || '-' }}</span>
            <span class="case-comments">{{ caseItem.commentCount || 0 }} 评论</span>
          </div>
        </div>
      </div>

      <!-- 案例详情弹窗 -->
      <el-dialog v-model="showCaseDetail" title="案例研究" width="800px">
        <div v-if="currentCase" class="case-detail">
          <h2 class="detail-title">{{ currentCase.title }}</h2>
          <div class="detail-meta">
            <span>作品: {{ currentCase.workTitle }}</span>
            <span>{{ currentCase.genre }}</span>
            <span>{{ getDifficultyText(currentCase.difficulty) }}</span>
          </div>
          <div class="case-analysis">
            <h4>分析内容</h4>
            <div class="analysis-content" v-html="currentCase.analysisContent"></div>
          </div>
          <div v-if="currentCase.keyPoints?.length" class="case-points">
            <h4>关键要点</h4>
            <ul>
              <li v-for="point in currentCase.keyPoints" :key="point">{{ point }}</li>
            </ul>
          </div>
          <div v-if="currentCase.exercises?.length" class="case-exercises">
            <h4>练习建议</h4>
            <ul>
              <li v-for="ex in currentCase.exercises" :key="ex">{{ ex }}</li>
            </ul>
          </div>

          <!-- 评论区域 -->
          <div class="case-comments-section">
            <h4>评论</h4>
            <div v-if="caseComments.length" class="comments-list">
              <div v-for="comment in caseComments" :key="comment.id" class="comment-item">
                <span class="comment-user">{{ comment.username }}</span>
                <span class="comment-rating">⭐ {{ comment.rating }}</span>
                <p class="comment-content">{{ comment.content }}</p>
                <span class="comment-date">{{ formatDate(comment.createdAt) }}</span>
              </div>
            </div>
            <div v-else class="no-comments">暂无评论</div>
            <div class="add-comment">
              <div class="comment-rating-input">
                <span>评分：</span>
                <button v-for="n in 5" :key="n" :class="{ active: newCommentRating >= n }" @click="newCommentRating = n">
                  ⭐
                </button>
              </div>
              <textarea v-model="newCommentContent" class="comment-input" placeholder="写下你的看法..."></textarea>
              <button class="btn primary" :disabled="!newCommentContent || newCommentRating === 0" @click="addComment">
                发表评论
              </button>
            </div>
          </div>
        </div>
      </el-dialog>
    </div>

    <!-- 写作模板 -->
    <div v-show="activeTab === 'templates'" class="tab-content">
      <div class="content-toolbar">
        <div class="search-group">
          <input v-model="templateSearch" class="search-input" placeholder="搜索模板..." @input="searchTemplatesDebounced" />
        </div>
        <div class="filter-group">
          <select v-model="templateFilter.category" class="filter-select" @change="loadTemplates">
            <option value="">全部分类</option>
            <option value="CHARACTER">角色模板</option>
            <option value="PLOT">情节模板</option>
            <option value="SCENE">场景模板</option>
            <option value="DIALOGUE">对话模板</option>
          </select>
          <select v-model="templateFilter.genre" class="filter-select" @change="loadTemplates">
            <option value="">全部题材</option>
            <option value="玄幻">玄幻</option>
            <option value="都市">都市</option>
            <option value="言情">言情</option>
            <option value="科幻">科幻</option>
          </select>
        </div>
        <div class="action-group">
          <button class="btn small" @click="showMyCollections = !showMyCollections">
            {{ showMyCollections ? '浏览全部' : '我的收藏' }}
          </button>
        </div>
      </div>

      <div v-if="templatesLoading" class="loading-state">
        <div class="progress-spinner"></div>
      </div>

      <div v-else-if="templates.length === 0" class="empty-state">
        <p>暂无模板</p>
      </div>

      <div v-else class="templates-grid">
        <div v-for="template in templates" :key="template.id" class="template-card">
          <div class="template-header">
            <h3 class="template-title">{{ template.name }}</h3>
            <span class="template-category">{{ template.category }}</span>
          </div>
          <p class="template-desc">{{ template.description }}</p>
          <div class="template-tags">
            <span v-for="tag in template.tags?.slice(0, 3)" :key="tag" class="tag">{{ tag }}</span>
          </div>
          <div class="template-meta">
            <span class="template-uses">{{ template.usageCount || 0 }} 次使用</span>
            <span class="template-difficulty" :class="template.difficulty?.toLowerCase()">
              {{ getDifficultyText(template.difficulty) }}
            </span>
          </div>
          <div class="template-actions">
            <button class="btn-small" @click="viewTemplate(template)">查看</button>
            <button class="btn-small" :class="{ collected: template.isCollected }" @click="toggleCollect(template)">
              {{ template.isCollected ? '已收藏' : '收藏' }}
            </button>
          </div>
        </div>
      </div>

      <!-- 模板详情弹窗 -->
      <el-dialog v-model="showTemplateDetail" title="模板详情" width="700px">
        <div v-if="currentTemplate" class="template-detail">
          <h2 class="detail-title">{{ currentTemplate.name }}</h2>
          <div class="detail-meta">
            <span>{{ currentTemplate.category }}</span>
            <span>{{ currentTemplate.genre || '通用' }}</span>
            <span :class="currentTemplate.difficulty?.toLowerCase()">{{ getDifficultyText(currentTemplate.difficulty) }}</span>
          </div>
          <p class="detail-desc">{{ currentTemplate.description }}</p>
          <div class="template-content">
            <h4>模板内容</h4>
            <pre class="content-code">{{ currentTemplate.content }}</pre>
          </div>
          <div v-if="currentTemplate.examples?.length" class="template-examples">
            <h4>使用示例</h4>
            <div v-for="ex in currentTemplate.examples" :key="ex" class="example-block">{{ ex }}</div>
          </div>
          <div v-if="currentTemplate.notes" class="template-notes">
            <h4>使用说明</h4>
            <p>{{ currentTemplate.notes }}</p>
          </div>
        </div>
      </el-dialog>
    </div>

    <!-- 学习路径 -->
    <div v-show="activeTab === 'paths'" class="tab-content">
      <div v-if="pathsLoading" class="loading-state">
        <div class="progress-spinner"></div>
      </div>

      <div v-else-if="learningPaths.length === 0" class="empty-state">
        <p>暂无学习路径</p>
      </div>

      <div v-else class="paths-list">
        <div v-for="path in learningPaths" :key="path.id" class="path-card" @click="viewPath(path)">
          <h3 class="path-title">{{ path.name }}</h3>
          <p class="path-desc">{{ path.description }}</p>
          <div class="path-meta">
            <span class="path-duration">{{ path.totalDuration }}</span>
            <span class="path-steps">{{ path.steps?.length || 0 }} 个步骤</span>
            <span class="path-level" :class="path.level?.toLowerCase()">{{ getLevelText(path.level) }}</span>
          </div>
          <div class="path-progress" v-if="path.progress">
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: `${path.progress}%` }"></div>
            </div>
            <span class="progress-text">{{ path.progress }}%</span>
          </div>
        </div>
      </div>

      <!-- 学习路径详情 -->
      <el-dialog v-model="showPathDetail" title="学习路径" width="600px">
        <div v-if="currentPath" class="path-detail">
          <h2 class="detail-title">{{ currentPath.name }}</h2>
          <p class="detail-desc">{{ currentPath.description }}</p>
          <div class="path-steps-list">
            <div v-for="(step, idx) in currentPath.steps" :key="idx" class="step-item">
              <div class="step-number">{{ idx + 1 }}</div>
              <div class="step-content">
                <h4 class="step-title">{{ step.title }}</h4>
                <p class="step-desc">{{ step.description }}</p>
                <span class="step-duration">预计 {{ step.duration }}</span>
              </div>
            </div>
          </div>
        </div>
      </el-dialog>
    </div>

    <!-- AI问答 -->
    <div v-show="activeTab === 'qa'" class="tab-content">
      <div class="qa-panel">
        <div class="qa-input-section">
          <textarea v-model="qaQuestion" class="qa-input" placeholder="输入你的问题，例如：如何描写一个紧张的对峙场景？"></textarea>
          <div class="qa-actions">
            <select v-model="qaContext" class="context-select">
              <option value="">无上下文</option>
              <option value="structure">结构相关</option>
              <option value="character">角色相关</option>
              <option value="plot">情节相关</option>
              <option value="style">风格相关</option>
            </select>
            <button class="btn primary" :disabled="qaLoading || !qaQuestion" @click="askQuestion">
              {{ qaLoading ? '思考中...' : '提问' }}
            </button>
          </div>
        </div>

        <div v-if="qaAnswer" class="qa-result">
          <div class="answer-header">
            <span class="answer-label">AI 回答</span>
          </div>
          <div class="answer-content">{{ qaAnswer.answer }}</div>
          <div v-if="qaAnswer.sources?.length" class="answer-sources">
            <span class="sources-label">参考来源：</span>
            <span v-for="src in qaAnswer.sources" :key="src.title" class="source-item">{{ src.title }}</span>
          </div>
          <div class="answer-rating">
            <span>这个回答对你有帮助吗？</span>
            <button class="rating-btn" @click="rateAnswer(5)">非常有帮助</button>
            <button class="rating-btn" @click="rateAnswer(3)">一般</button>
            <button class="rating-btn" @click="rateAnswer(1)">没帮助</button>
          </div>
        </div>

        <!-- 历史记录 -->
        <div class="qa-history">
          <h3>历史记录</h3>
          <div v-if="qaHistory.length === 0" class="empty-state">
            <p>暂无历史记录</p>
          </div>
          <div v-else class="history-list">
            <div v-for="record in qaHistory" :key="record.id" class="history-item" @click="loadQARecord(record)">
              <p class="history-question">{{ record.question }}</p>
              <span class="history-date">{{ formatDate(record.createdAt) }}</span>
              <span v-if="record.rating" class="history-rating">⭐ {{ record.rating }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { knowledgeApi } from '@/api'
import type {
  KnowledgeArticleResponse,
  KnowledgeType,
  KnowledgeLevel,
  TermDefinitionResponse,
  CaseStudyResponse,
  WritingTemplateResponse,
  UserTemplateCollectionResponse,
  LearningPathResponse,
  QAResponse,
  QARecordResponse,
} from '@/types'

// 导航
const activeTab = ref('articles')

// 写作技巧
const articles = ref<KnowledgeArticleResponse[]>([])
const articlesLoading = ref(false)
const articleFilter = reactive({ type: '' as KnowledgeType | '', level: '' as KnowledgeLevel | '' })
const showArticleDetail = ref(false)
const currentArticle = ref<KnowledgeArticleResponse | null>(null)

// 术语词典
const terms = ref<TermDefinitionResponse[]>([])
const termsLoading = ref(false)
const termSearch = ref('')
const termCategory = ref('')
const termCategories = ref<string[]>([])

// 案例研究
const cases = ref<CaseStudyResponse[]>([])
const casesLoading = ref(false)
const caseFilter = reactive({ genre: '', analysisType: '', difficulty: '' })
const showCaseDetail = ref(false)
const currentCase = ref<CaseStudyResponse | null>(null)
const caseComments = ref<any[]>([])
const newCommentContent = ref('')
const newCommentRating = ref(0)

// 写作模板
const templates = ref<WritingTemplateResponse[]>([])
const templatesLoading = ref(false)
const templateSearch = ref('')
const templateFilter = reactive({ category: '', genre: '' })
const showTemplateDetail = ref(false)
const currentTemplate = ref<WritingTemplateResponse | null>(null)
const showMyCollections = ref(false)
const myCollections = ref<UserTemplateCollectionResponse[]>([])

// 学习路径
const learningPaths = ref<LearningPathResponse[]>([])
const pathsLoading = ref(false)
const showPathDetail = ref(false)
const currentPath = ref<LearningPathResponse | null>(null)

// AI问答
const qaQuestion = ref('')
const qaContext = ref('')
const qaLoading = ref(false)
const qaAnswer = ref<QAResponse | null>(null)
const qaHistory = ref<QARecordResponse[]>([])
const currentQARecordId = ref<number | null>(null)

onMounted(() => {
  loadArticles()
  loadTermCategories()
  loadCases()
  loadTemplates()
  loadLearningPaths()
  loadQAHistory()
})

// 写作技巧
const loadArticles = async () => {
  articlesLoading.value = true
  try {
    const params: any = { page: 0, size: 20 }
    if (articleFilter.type) params.type = articleFilter.type
    if (articleFilter.level) params.level = articleFilter.level
    const res = await knowledgeApi.getArticles(params)
    articles.value = res.content || []
  } catch (error) {
    articles.value = []
  } finally {
    articlesLoading.value = false
  }
}

const viewArticle = async (article: KnowledgeArticleResponse) => {
  try {
    currentArticle.value = await knowledgeApi.getArticle(article.id)
    showArticleDetail.value = true
  } catch (error) {
    ElMessage.error('加载文章失败')
  }
}

const getTypeText = (type: string) => {
  const map: Record<string, string> = {
    TECHNIQUE: '写作技巧',
    THEORY: '理论知识',
    GENRE_GUIDE: '题材指南',
  }
  return map[type] || type
}

const getLevelText = (level: string) => {
  const map: Record<string, string> = {
    BEGINNER: '入门',
    INTERMEDIATE: '中级',
    ADVANCED: '高级',
  }
  return map[level] || level
}

// 术语词典
const loadTermCategories = async () => {
  try {
    termCategories.value = await knowledgeApi.getTermCategories()
  } catch (error) {
    termCategories.value = []
  }
}

const loadTerms = async () => {
  termsLoading.value = true
  try {
    const params: any = {}
    if (termSearch.value) params.q = termSearch.value
    if (termCategory.value) params.category = termCategory.value
    terms.value = await knowledgeApi.getTerms(params)
  } catch (error) {
    terms.value = []
  } finally {
    termsLoading.value = false
  }
}

let searchTimer: number
const searchTerms = () => {
  clearTimeout(searchTimer)
  searchTimer = window.setTimeout(loadTerms, 300)
}

// 案例研究
const loadCases = async () => {
  casesLoading.value = true
  try {
    const params: any = { page: 0, size: 20 }
    if (caseFilter.genre) params.genre = caseFilter.genre
    if (caseFilter.analysisType) params.analysisType = caseFilter.analysisType
    if (caseFilter.difficulty) params.difficulty = caseFilter.difficulty
    const res = await knowledgeApi.getCaseStudies(params)
    cases.value = res.content || []
  } catch (error) {
    cases.value = []
  } finally {
    casesLoading.value = false
  }
}

const viewCase = async (caseItem: CaseStudyResponse) => {
  try {
    currentCase.value = await knowledgeApi.getCaseStudy(caseItem.id)
    caseComments.value = await knowledgeApi.getCaseStudyComments(caseItem.id)
    showCaseDetail.value = true
  } catch (error) {
    ElMessage.error('加载案例失败')
  }
}

const addComment = async () => {
  if (!currentCase.value || !newCommentContent.value) return
  try {
    const comment = await knowledgeApi.addCaseStudyComment(currentCase.value.id, {
      content: newCommentContent.value,
      rating: newCommentRating.value,
    })
    caseComments.value.push(comment)
    newCommentContent.value = ''
    newCommentRating.value = 0
    ElMessage.success('评论成功')
  } catch (error) {
    ElMessage.error('评论失败')
  }
}

const getAnalysisTypeText = (type: string) => {
  const map: Record<string, string> = {
    STRUCTURE: '结构分析',
    CHARACTER: '角色分析',
    PLOT: '情节分析',
    STYLE: '风格分析',
  }
  return map[type] || type
}

const getDifficultyText = (difficulty: string) => {
  const map: Record<string, string> = {
    EASY: '简单',
    MEDIUM: '中等',
    HARD: '困难',
    BEGINNER: '入门',
    INTERMEDIATE: '中级',
    ADVANCED: '高级',
  }
  return map[difficulty] || difficulty
}

// 写作模板
const loadTemplates = async () => {
  templatesLoading.value = true
  try {
    if (showMyCollections.value) {
      myCollections.value = await knowledgeApi.getUserCollections()
      templates.value = myCollections.value.map(c => ({
        ...c.template,
        isCollected: true,
      }))
    } else {
      const params: any = { page: 0, size: 20 }
      if (templateFilter.category) params.category = templateFilter.category
      if (templateFilter.genre) params.genre = templateFilter.genre
      const res = await knowledgeApi.getTemplates(params)
      templates.value = res.content || []
    }
  } catch (error) {
    templates.value = []
  } finally {
    templatesLoading.value = false
  }
}

watch(showMyCollections, loadTemplates)

let templateSearchTimer: number
const searchTemplatesDebounced = () => {
  clearTimeout(templateSearchTimer)
  templateSearchTimer = window.setTimeout(async () => {
    if (!templateSearch.value) {
      loadTemplates()
      return
    }
    templatesLoading.value = true
    try {
      templates.value = await knowledgeApi.searchTemplates(templateSearch.value)
    } catch (error) {
      templates.value = []
    } finally {
      templatesLoading.value = false
    }
  }, 300)
}

const viewTemplate = async (template: WritingTemplateResponse) => {
  try {
    currentTemplate.value = await knowledgeApi.getTemplate(template.id)
    showTemplateDetail.value = true
  } catch (error) {
    ElMessage.error('加载模板失败')
  }
}

const toggleCollect = async (template: WritingTemplateResponse) => {
  try {
    if (template.isCollected) {
      await knowledgeApi.uncollectTemplate(template.id)
      template.isCollected = false
      ElMessage.success('已取消收藏')
    } else {
      await knowledgeApi.collectTemplate(template.id)
      template.isCollected = true
      ElMessage.success('已收藏')
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 学习路径
const loadLearningPaths = async () => {
  pathsLoading.value = true
  try {
    learningPaths.value = await knowledgeApi.getLearningPaths()
  } catch (error) {
    learningPaths.value = []
  } finally {
    pathsLoading.value = false
  }
}

const viewPath = async (path: LearningPathResponse) => {
  try {
    currentPath.value = await knowledgeApi.getLearningPath(path.id)
    showPathDetail.value = true
  } catch (error) {
    ElMessage.error('加载失败')
  }
}

// AI问答
const askQuestion = async () => {
  if (!qaQuestion.value) return
  qaLoading.value = true
  try {
    qaAnswer.value = await knowledgeApi.askQuestion({
      question: qaQuestion.value,
      context: qaContext.value || undefined,
    })
    qaQuestion.value = ''
    await loadQAHistory()
  } catch (error) {
    ElMessage.error('问答失败')
  } finally {
    qaLoading.value = false
  }
}

const loadQAHistory = async () => {
  try {
    const res = await knowledgeApi.getQAHistory({ page: 0, size: 10 })
    qaHistory.value = res.content || []
  } catch (error) {
    qaHistory.value = []
  }
}

const loadQARecord = (record: QARecordResponse) => {
  qaQuestion.value = record.question
  // TODO: load answer from record
}

const rateAnswer = async (rating: number) => {
  if (!currentQARecordId.value) return
  try {
    await knowledgeApi.rateQARecord(currentQARecordId.value, { rating })
    ElMessage.success('感谢反馈')
  } catch (error) {
    // ignore
  }
}

const formatDate = (date: string) => {
  return new Date(date).toLocaleDateString('zh-CN')
}
</script>

<style scoped>
.knowledge-page {
  padding: 30px;
}

.page-header {
  margin-bottom: 30px;
}

.page-header h1 {
  color: #8fd0ff;
  font-size: 28px;
  margin: 0 0 10px 0;
}

.page-header p {
  color: rgba(100, 180, 255, 0.6);
  margin: 0;
}

/* 导航标签 */
.knowledge-tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 25px;
  flex-wrap: wrap;
}

.knowledge-tabs button {
  padding: 12px 20px;
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.3);
  border-radius: 8px;
  color: rgba(100, 180, 255, 0.7);
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
}

.knowledge-tabs button:hover {
  border-color: rgba(100, 180, 255, 0.5);
  background: rgba(100, 180, 255, 0.1);
}

.knowledge-tabs button.active {
  background: rgba(100, 180, 255, 0.2);
  border-color: rgba(100, 180, 255, 0.5);
  color: #8fd0ff;
}

.tab-content {
  min-height: 400px;
}

/* 工具栏 */
.content-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 15px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.search-group {
  flex: 1;
  min-width: 200px;
}

.search-input {
  width: 100%;
  padding: 10px 15px;
  background: rgba(100, 180, 255, 0.1);
  border: 1px solid rgba(100, 180, 255, 0.3);
  border-radius: 8px;
  color: #8fd0ff;
  font-size: 14px;
}

.filter-group {
  display: flex;
  gap: 10px;
}

.filter-select {
  padding: 8px 12px;
  background: rgba(100, 180, 255, 0.1);
  border: 1px solid rgba(100, 180, 255, 0.3);
  border-radius: 6px;
  color: #8fd0ff;
  font-size: 13px;
  cursor: pointer;
}

.action-group {
  display: flex;
  gap: 8px;
}

/* 加载和空状态 */
.loading-state {
  text-align: center;
  padding: 60px;
  color: rgba(100, 180, 255, 0.7);
}

.progress-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid rgba(100, 180, 255, 0.2);
  border-top-color: #8fd0ff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 15px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.empty-state {
  text-align: center;
  padding: 40px;
  color: rgba(100, 180, 255, 0.5);
}

/* 写作技巧 */
.articles-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.article-card {
  padding: 20px;
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
}

.article-card:hover {
  border-color: rgba(100, 180, 255, 0.4);
  background: rgba(100, 180, 255, 0.12);
}

.article-type {
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
  margin-bottom: 10px;
}

.article-type.technique { background: rgba(100, 255, 150, 0.2); color: #90ffaa; }
.article-type.theory { background: rgba(255, 200, 100, 0.2); color: #ffc864; }
.article-type.genre_guide { background: rgba(100, 180, 255, 0.2); }

.article-title {
  color: #8fd0ff;
  font-size: 16px;
  margin: 0 0 10px 0;
}

.article-summary {
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
  margin: 0 0 15px 0;
  line-height: 1.5;
}

.article-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
}

.article-level {
  padding: 2px 6px;
  border-radius: 3px;
}

.article-level.beginner { background: rgba(100, 255, 150, 0.15); color: #90ffaa; }
.article-level.intermediate { background: rgba(255, 200, 100, 0.15); color: #ffc864; }
.article-level.advanced { background: rgba(100, 180, 255, 0.15); }

.article-views {
  color: rgba(100, 180, 255, 0.5);
}

/* 文章详情 */
.article-detail {
  color: rgba(100, 180, 255, 0.85);
}

.detail-title {
  color: #8fd0ff;
  font-size: 22px;
  margin: 0 0 15px 0;
}

.detail-meta {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
  font-size: 13px;
}

.detail-meta span {
  padding: 3px 8px;
  border-radius: 4px;
  background: rgba(100, 180, 255, 0.15);
}

.detail-content {
  line-height: 1.8;
  margin-bottom: 20px;
}

.detail-tags {
  display: flex;
  gap: 8px;
}

.tag {
  padding: 4px 10px;
  background: rgba(100, 180, 255, 0.15);
  border-radius: 6px;
  color: rgba(100, 180, 255, 0.7);
  font-size: 12px;
}

/* 术语词典 */
.terms-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.term-item {
  padding: 20px;
  background: rgba(100, 180, 255, 0.08);
  border-radius: 10px;
}

.term-word {
  color: #8fd0ff;
  font-size: 18px;
  margin: 0 0 10px 0;
}

.term-definition {
  color: rgba(100, 180, 255, 0.85);
  line-height: 1.6;
  margin: 0 0 15px 0;
}

.term-examples {
  margin-bottom: 15px;
}

.example-label {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
  margin: 0 0 8px 0;
}

.term-examples ul {
  margin: 0;
  padding-left: 20px;
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
}

.term-meta {
  display: flex;
  gap: 15px;
  font-size: 12px;
  color: rgba(100, 180, 255, 0.5);
}

/* 案例研究 */
.cases-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
}

.case-card {
  padding: 20px;
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
}

.case-card:hover {
  border-color: rgba(100, 180, 255, 0.4);
}

.case-title {
  color: #8fd0ff;
  font-size: 16px;
  margin: 0 0 8px 0;
}

.case-work {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
  margin: 0 0 10px 0;
}

.case-tags {
  display: flex;
  gap: 6px;
  margin-bottom: 15px;
}

.case-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: rgba(100, 180, 255, 0.5);
}

/* 案例详情 */
.case-detail {
  color: rgba(100, 180, 255, 0.85);
}

.case-analysis, .case-points, .case-exercises {
  margin-bottom: 20px;
}

.case-analysis h4, .case-points h4, .case-exercises h4 {
  color: #8fd0ff;
  font-size: 15px;
  margin: 0 0 10px 0;
}

.analysis-content {
  line-height: 1.8;
}

.case-points ul, .case-exercises ul {
  margin: 0;
  padding-left: 20px;
}

.case-comments-section {
  border-top: 1px solid rgba(100, 180, 255, 0.2);
  padding-top: 20px;
  margin-top: 20px;
}

.case-comments-section h4 {
  color: #8fd0ff;
  margin: 0 0 15px 0;
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 20px;
}

.comment-item {
  padding: 10px;
  background: rgba(100, 180, 255, 0.05);
  border-radius: 6px;
}

.comment-user {
  color: #8fd0ff;
  font-weight: 500;
}

.comment-rating {
  color: #ffc864;
  margin-left: 10px;
}

.comment-content {
  color: rgba(100, 180, 255, 0.7);
  margin: 8px 0;
  font-size: 13px;
}

.comment-date {
  color: rgba(100, 180, 255, 0.5);
  font-size: 12px;
}

.no-comments {
  color: rgba(100, 180, 255, 0.5);
  font-size: 13px;
  margin-bottom: 20px;
}

.add-comment {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.comment-rating-input {
  display: flex;
  align-items: center;
  gap: 5px;
}

.comment-rating-input button {
  background: transparent;
  border: none;
  cursor: pointer;
  opacity: 0.4;
  font-size: 16px;
}

.comment-rating-input button.active {
  opacity: 1;
}

.comment-input {
  padding: 10px;
  background: rgba(100, 180, 255, 0.1);
  border: 1px solid rgba(100, 180, 255, 0.3);
  border-radius: 6px;
  color: #8fd0ff;
  min-height: 80px;
  resize: vertical;
}

/* 写作模板 */
.templates-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
}

.template-card {
  padding: 20px;
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 10px;
}

.template-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.template-title {
  color: #8fd0ff;
  font-size: 16px;
  margin: 0;
}

.template-category {
  padding: 3px 8px;
  background: rgba(100, 180, 255, 0.15);
  border-radius: 4px;
  color: rgba(100, 180, 255, 0.7);
  font-size: 12px;
}

.template-desc {
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
  margin: 0 0 10px 0;
  line-height: 1.5;
}

.template-tags {
  display: flex;
  gap: 6px;
  margin-bottom: 15px;
}

.template-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  margin-bottom: 15px;
}

.template-uses {
  color: rgba(100, 180, 255, 0.5);
}

.template-difficulty {
  padding: 2px 6px;
  border-radius: 3px;
}

.template-difficulty.easy, .template-difficulty.beginner {
  background: rgba(100, 255, 150, 0.15);
  color: #90ffaa;
}

.template-difficulty.medium, .template-difficulty.intermediate {
  background: rgba(255, 200, 100, 0.15);
  color: #ffc864;
}

.template-difficulty.hard, .template-difficulty.advanced {
  background: rgba(100, 180, 255, 0.15);
}

.template-actions {
  display: flex;
  gap: 8px;
}

.btn-small {
  padding: 6px 12px;
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.4);
  border-radius: 4px;
  color: #8fd0ff;
  cursor: pointer;
  font-size: 12px;
}

.btn-small.collected {
  border-color: rgba(100, 255, 150, 0.4);
  color: #90ffaa;
}

/* 模板详情 */
.template-detail {
  color: rgba(100, 180, 255, 0.85);
}

.detail-desc {
  color: rgba(100, 180, 255, 0.7);
  margin: 0 0 20px 0;
}

.template-content h4, .template-examples h4, .template-notes h4 {
  color: #8fd0ff;
  font-size: 15px;
  margin: 0 0 10px 0;
}

.content-code {
  padding: 15px;
  background: rgba(100, 180, 255, 0.1);
  border-radius: 8px;
  font-size: 13px;
  white-space: pre-wrap;
  line-height: 1.6;
}

.example-block {
  padding: 10px;
  background: rgba(100, 180, 255, 0.05);
  border-radius: 6px;
  margin-bottom: 10px;
  font-size: 13px;
}

.template-notes p {
  margin: 0;
  color: rgba(100, 180, 255, 0.7);
}

/* 学习路径 */
.paths-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.path-card {
  padding: 20px;
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
}

.path-card:hover {
  border-color: rgba(100, 180, 255, 0.4);
}

.path-title {
  color: #8fd0ff;
  font-size: 18px;
  margin: 0 0 8px 0;
}

.path-desc {
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
  margin: 0 0 15px 0;
}

.path-meta {
  display: flex;
  gap: 15px;
  font-size: 13px;
  margin-bottom: 15px;
}

.path-duration, .path-steps {
  color: rgba(100, 180, 255, 0.6);
}

.path-level {
  padding: 3px 8px;
  border-radius: 4px;
}

.path-progress {
  display: flex;
  align-items: center;
  gap: 10px;
}

.progress-bar {
  flex: 1;
  height: 6px;
  background: rgba(100, 180, 255, 0.1);
  border-radius: 3px;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, rgba(100, 180, 255, 0.4), rgba(100, 255, 150, 0.6));
  border-radius: 3px;
}

.progress-text {
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
}

/* 学习路径详情 */
.path-detail {
  color: rgba(100, 180, 255, 0.85);
}

.path-steps-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-top: 20px;
}

.step-item {
  display: flex;
  gap: 15px;
  padding: 15px;
  background: rgba(100, 180, 255, 0.05);
  border-radius: 8px;
}

.step-number {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: rgba(100, 180, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #8fd0ff;
  font-weight: 600;
}

.step-content {
  flex: 1;
}

.step-title {
  color: #8fd0ff;
  font-size: 15px;
  margin: 0 0 5px 0;
}

.step-desc {
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
  margin: 0 0 5px 0;
}

.step-duration {
  color: rgba(100, 180, 255, 0.5);
  font-size: 12px;
}

/* AI问答 */
.qa-panel {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.qa-input-section {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.qa-input {
  padding: 15px;
  background: rgba(100, 180, 255, 0.1);
  border: 1px solid rgba(100, 180, 255, 0.3);
  border-radius: 8px;
  color: #8fd0ff;
  min-height: 100px;
  resize: vertical;
  font-size: 14px;
}

.qa-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.context-select {
  padding: 8px 12px;
  background: rgba(100, 180, 255, 0.1);
  border: 1px solid rgba(100, 180, 255, 0.3);
  border-radius: 6px;
  color: #8fd0ff;
  font-size: 13px;
}

.btn {
  padding: 10px 20px;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.btn.primary {
  background: rgba(100, 180, 255, 0.25);
  border: 1px solid rgba(100, 180, 255, 0.6);
  color: #8fd0ff;
}

.btn.primary:hover:not(:disabled) {
  background: rgba(100, 180, 255, 0.35);
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn.small {
  padding: 8px 15px;
  font-size: 13px;
}

.qa-result {
  padding: 20px;
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 10px;
}

.answer-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.answer-label {
  color: #8fd0ff;
  font-weight: 500;
}

.answer-content {
  color: rgba(100, 180, 255, 0.85);
  line-height: 1.8;
  margin-bottom: 15px;
}

.answer-sources {
  padding: 10px;
  background: rgba(100, 180, 255, 0.05);
  border-radius: 6px;
  margin-bottom: 15px;
}

.sources-label {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
}

.source-item {
  margin-left: 10px;
  padding: 3px 8px;
  background: rgba(100, 180, 255, 0.15);
  border-radius: 4px;
  color: rgba(100, 180, 255, 0.7);
  font-size: 12px;
}

.answer-rating {
  display: flex;
  align-items: center;
  gap: 10px;
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
}

.rating-btn {
  padding: 5px 10px;
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.3);
  border-radius: 4px;
  color: rgba(100, 180, 255, 0.7);
  cursor: pointer;
  font-size: 12px;
}

.rating-btn:hover {
  background: rgba(100, 180, 255, 0.1);
}

.qa-history {
  border-top: 1px solid rgba(100, 180, 255, 0.2);
  padding-top: 20px;
}

.qa-history h3 {
  color: #8fd0ff;
  font-size: 16px;
  margin: 0 0 15px 0;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.history-item {
  padding: 10px;
  background: rgba(100, 180, 255, 0.05);
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
}

.history-item:hover {
  background: rgba(100, 180, 255, 0.1);
}

.history-question {
  color: rgba(100, 180, 255, 0.8);
  font-size: 13px;
  margin: 0 0 5px 0;
}

.history-date {
  color: rgba(100, 180, 255, 0.5);
  font-size: 12px;
}

.history-rating {
  margin-left: 10px;
  color: #ffc864;
}
</style>