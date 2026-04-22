<template>
  <div class="market-page">
    <header class="page-header">
      <h1>📈 市场洞察</h1>
      <p>了解市场趋势，把握热门题材</p>
      <div class="header-actions">
        <button class="btn refresh" :disabled="refreshing" @click="refreshData">
          {{ refreshing ? '刷新中...' : '刷新数据' }}
        </button>
      </div>
    </header>

    <!-- 市场概览 -->
    <div v-if="marketSummary" class="summary-section">
      <div class="summary-card">
        <span class="summary-label">热门题材</span>
        <span class="summary-value">{{ marketSummary.hottestGenre }}</span>
      </div>
      <div class="summary-card">
        <span class="summary-label">题材数量</span>
        <span class="summary-value">{{ marketSummary.totalGenres }}</span>
      </div>
      <div class="summary-card">
        <span class="summary-label">平均增长率</span>
        <span class="summary-value" :class="marketSummary.avgGrowthRate >= 0 ? 'positive' : 'negative'">
          {{ marketSummary.avgGrowthRate >= 0 ? '+' : '' }}{{ marketSummary.avgGrowthRate?.toFixed(1) }}%
        </span>
      </div>
      <div class="summary-card">
        <span class="summary-label">更新时间</span>
        <span class="summary-value">{{ formatDate(marketSummary.updatedAt) }}</span>
      </div>
    </div>

    <!-- 导航标签 -->
    <div class="market-tabs">
      <button :class="{ active: activeTab === 'trends' }" @click="activeTab = 'trends'">
        📊 题材趋势
      </button>
      <button :class="{ active: activeTab === 'works' }" @click="activeTab = 'works'">
        📚 热门作品
      </button>
      <button :class="{ active: activeTab === 'keywords' }" @click="activeTab = 'keywords'">
        ☁️ 关键词云
      </button>
      <button :class="{ active: activeTab === 'tropes' }" @click="activeTab = 'tropes'">
        🎭 热门套路
      </button>
      <button :class="{ active: activeTab === 'readers' }" @click="activeTab = 'readers'">
        👥 读者画像
      </button>
      <button :class="{ active: activeTab === 'compare' }" @click="activeTab = 'compare'">
        ⚖️ 作品对比
      </button>
    </div>

    <!-- 题材趋势 -->
    <div v-show="activeTab === 'trends'" class="tab-content">
      <div class="content-toolbar">
        <select v-model="trendGenre" class="filter-select" @change="loadTrends">
          <option value="">全部题材</option>
          <option value="玄幻">玄幻</option>
          <option value="都市">都市</option>
          <option value="言情">言情</option>
          <option value="科幻">科幻</option>
          <option value="历史">历史</option>
          <option value="悬疑">悬疑</option>
        </select>
      </div>

      <div v-if="trendsLoading" class="loading-state">
        <div class="progress-spinner"></div>
      </div>

      <div v-else class="trends-grid">
        <div v-for="trend in trends" :key="trend.genre" class="trend-card">
          <div class="trend-header">
            <h3 class="trend-genre">{{ trend.genre }}</h3>
            <span class="trend-badge" :class="getTrendClass(trend.trend)">
              {{ getTrendText(trend.trend) }}
            </span>
          </div>
          <div class="trend-stats">
            <div class="stat-item">
              <span class="stat-label">热度</span>
              <span class="stat-value">{{ trend.popularity }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">增长率</span>
              <span class="stat-value" :class="trend.growthRate >= 0 ? 'positive' : 'negative'">
                {{ trend.growthRate >= 0 ? '+' : '' }}{{ trend.growthRate?.toFixed(1) }}%
              </span>
            </div>
          </div>
          <div class="trend-keywords">
            <span class="keywords-label">热门关键词：</span>
            <span v-for="kw in trend.keywords?.slice(0, 5)" :key="kw" class="keyword-tag">{{ kw }}</span>
          </div>
          <div v-if="trend.topWorks?.length" class="trend-works">
            <span class="works-label">代表作品：</span>
            <ul>
              <li v-for="work in trend.topWorks.slice(0, 3)" :key="work.title">
                {{ work.title }} - {{ work.author }}
              </li>
            </ul>
          </div>
        </div>
      </div>
    </div>

    <!-- 热门作品 -->
    <div v-show="activeTab === 'works'" class="tab-content">
      <div class="content-toolbar">
        <select v-model="worksGenre" class="filter-select" @change="loadHotWorks">
          <option value="">全部题材</option>
          <option value="玄幻">玄幻</option>
          <option value="都市">都市</option>
          <option value="言情">言情</option>
          <option value="科幻">科幻</option>
        </select>
      </div>

      <div v-if="worksLoading" class="loading-state">
        <div class="progress-spinner"></div>
      </div>

      <div v-else class="works-table">
        <div class="table-header">
          <span class="col-rank">排名</span>
          <span class="col-title">作品</span>
          <span class="col-author">作者</span>
          <span class="col-genre">题材</span>
          <span class="col-words">字数</span>
          <span class="col-readers">读者</span>
          <span class="col-rating">评分</span>
        </div>
        <div v-for="(work, idx) in hotWorks" :key="work.id" class="table-row">
          <span class="col-rank">
            <span class="rank-badge" :class="getRankClass(idx)">{{ idx + 1 }}</span>
          </span>
          <span class="col-title">
            <span class="work-title">{{ work.title }}</span>
            <span v-if="work.trending" class="trending-tag">🔥 热门</span>
          </span>
          <span class="col-author">{{ work.author }}</span>
          <span class="col-genre">{{ work.genre }}</span>
          <span class="col-words">{{ formatNumber(work.wordCount) }}</span>
          <span class="col-readers">{{ formatNumber(work.readers) }}</span>
          <span class="col-rating">⭐ {{ work.rating?.toFixed(1) }}</span>
        </div>
      </div>
    </div>

    <!-- 关键词云 -->
    <div v-show="activeTab === 'keywords'" class="tab-content">
      <div class="content-toolbar">
        <select v-model="keywordGenre" class="filter-select" @change="loadKeywords">
          <option value="">全部题材</option>
          <option value="玄幻">玄幻</option>
          <option value="都市">都市</option>
          <option value="言情">言情</option>
          <option value="科幻">科幻</option>
        </select>
      </div>

      <div v-if="keywordsLoading" class="loading-state">
        <div class="progress-spinner"></div>
      </div>

      <div v-else-if="keywordCloud" class="keyword-cloud-container">
        <div class="keyword-cloud">
          <span
            v-for="kw in keywordCloud.keywords"
            :key="kw.keyword"
            class="cloud-keyword"
            :class="getKeywordTrendClass(kw.trend)"
            :style="{ fontSize: getFontSize(kw.frequency) + 'px' }"
          >
            {{ kw.keyword }}
            <span class="keyword-freq">{{ kw.frequency }}</span>
          </span>
        </div>
      </div>
    </div>

    <!-- 热门套路 -->
    <div v-show="activeTab === 'tropes'" class="tab-content">
      <div class="content-toolbar">
        <select v-model="tropeGenre" class="filter-select" @change="loadTropes">
          <option value="">全部题材</option>
          <option value="玄幻">玄幻</option>
          <option value="都市">都市</option>
          <option value="言情">言情</option>
          <option value="科幻">科幻</option>
        </select>
      </div>

      <div v-if="tropesLoading" class="loading-state">
        <div class="progress-spinner"></div>
      </div>

      <div v-else class="tropes-grid">
        <div v-for="trope in tropes" :key="trope.id" class="trope-card">
          <div class="trope-header">
            <h3 class="trope-name">{{ trope.name }}</h3>
            <span class="trope-genre">{{ trope.genre }}</span>
          </div>
          <p class="trope-desc">{{ trope.description }}</p>
          <div class="trope-stats">
            <div class="stat-item">
              <span class="stat-label">热度</span>
              <span class="stat-value">{{ trope.popularity }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">使用次数</span>
              <span class="stat-value">{{ trope.usageCount }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">效果评分</span>
              <span class="stat-value">⭐ {{ trope.effectivenessRating?.toFixed(1) }}</span>
            </div>
          </div>
          <div v-if="trope.examples?.length" class="trope-examples">
            <span class="examples-label">示例：</span>
            <ul>
              <li v-for="ex in trope.examples.slice(0, 2)" :key="ex">{{ ex }}</li>
            </ul>
          </div>
        </div>
      </div>
    </div>

    <!-- 读者画像 -->
    <div v-show="activeTab === 'readers'" class="tab-content">
      <div class="content-toolbar">
        <select v-model="readerGenre" class="filter-select" @change="loadReaders">
          <option value="">全部题材</option>
          <option value="玄幻">玄幻</option>
          <option value="都市">都市</option>
          <option value="言情">言情</option>
          <option value="科幻">科幻</option>
        </select>
      </div>

      <div v-if="readersLoading" class="loading-state">
        <div class="progress-spinner"></div>
      </div>

      <div v-else class="readers-section">
        <!-- 读者画像卡片 -->
        <div class="profile-cards">
          <div v-for="profile in readerProfiles" :key="profile.id" class="profile-card" @click="viewReaderInsights(profile.genre)">
            <h3 class="profile-genre">{{ profile.genre }}</h3>
            <div class="profile-stats">
              <div class="stat-row">
                <span class="stat-label">主要年龄段</span>
                <span class="stat-value">{{ getTopAgeGroup(profile.ageDistribution) }}</span>
              </div>
              <div class="stat-row">
                <span class="stat-label">性别分布</span>
                <div class="gender-bar">
                  <div class="male-bar" :style="{ width: getGenderPercent(profile.genderDistribution, '男') + '%' }"></div>
                  <div class="female-bar" :style="{ width: getGenderPercent(profile.genderDistribution, '女') + '%' }"></div>
                </div>
                <span class="stat-value">{{ getGenderPercent(profile.genderDistribution, '男') }}% / {{ getGenderPercent(profile.genderDistribution, '女') }}%</span>
              </div>
              <div class="stat-row">
                <span class="stat-label">平均完读率</span>
                <span class="stat-value">{{ (profile.averageCompletionRate * 100).toFixed(0) }}%</span>
              </div>
              <div class="stat-row">
                <span class="stat-label">偏好字数</span>
                <span class="stat-value">{{ profile.preferredLength }}</span>
              </div>
            </div>
            <div class="profile-themes">
              <span class="themes-label">偏好主题：</span>
              <span v-for="theme in profile.preferredThemes?.slice(0, 3)" :key="theme" class="theme-tag">{{ theme }}</span>
            </div>
          </div>
        </div>

        <!-- 读者洞察详情 -->
        <el-dialog v-model="showReaderInsights" title="读者洞察" width="700px">
          <div v-if="readerInsights" class="insights-detail">
            <h3 class="insights-genre">{{ readerInsights.genre }} 读者洞察</h3>

            <div class="insight-section">
              <h4>人口统计</h4>
              <div class="insight-stats">
                <div class="stat-item">
                  <span class="stat-label">主要年龄层</span>
                  <span class="stat-value">{{ readerInsights.demographics?.primaryAgeGroup }}</span>
                </div>
                <div class="stat-item">
                  <span class="stat-label">主要性别</span>
                  <span class="stat-value">{{ readerInsights.demographics?.primaryGender }}</span>
                </div>
                <div class="stat-item">
                  <span class="stat-label">主要地区</span>
                  <span class="stat-value">{{ readerInsights.demographics?.topRegions?.join(', ') }}</span>
                </div>
              </div>
            </div>

            <div class="insight-section">
              <h4>阅读偏好</h4>
              <div class="preference-list">
                <div class="pref-item">
                  <span class="pref-label">热门主题</span>
                  <span class="pref-value">{{ readerInsights.preferences?.topThemes?.join(', ') }}</span>
                </div>
                <div class="pref-item">
                  <span class="pref-label">热门套路</span>
                  <span class="pref-value">{{ readerInsights.preferences?.topTropes?.join(', ') }}</span>
                </div>
                <div class="pref-item">
                  <span class="pref-label">不喜欢元素</span>
                  <span class="pref-value negative">{{ readerInsights.preferences?.dislikedElements?.join(', ') }}</span>
                </div>
                <div class="pref-item">
                  <span class="pref-label">偏好节奏</span>
                  <span class="pref-value">{{ readerInsights.preferences?.preferredPacing }}</span>
                </div>
              </div>
            </div>

            <div class="insight-section">
              <h4>行为特征</h4>
              <div class="insight-stats">
                <div class="stat-item">
                  <span class="stat-label">日均阅读时长</span>
                  <span class="stat-value">{{ readerInsights.behavior?.avgReadingTimePerDay }}分钟</span>
                </div>
                <div class="stat-item">
                  <span class="stat-label">偏好设备</span>
                  <span class="stat-value">{{ readerInsights.behavior?.preferredDevice }}</span>
                </div>
              </div>
            </div>

            <div v-if="readerInsights.recommendations?.length" class="insight-section">
              <h4>创作建议</h4>
              <ul class="recommendations">
                <li v-for="rec in readerInsights.recommendations" :key="rec">{{ rec }}</li>
              </ul>
            </div>
          </div>
        </el-dialog>
      </div>
    </div>

    <!-- 作品对比 -->
    <div v-show="activeTab === 'compare'" class="tab-content">
      <div class="compare-panel">
        <div class="compare-form">
          <div class="form-item">
            <label>作品 A ID</label>
            <input v-model.number="compareWork1" type="number" class="form-input" placeholder="输入作品ID" />
          </div>
          <div class="vs-divider">VS</div>
          <div class="form-item">
            <label>作品 B ID</label>
            <input v-model.number="compareWork2" type="number" class="form-input" placeholder="输入作品ID" />
          </div>
        </div>
        <button class="btn primary" :disabled="!compareWork1 || !compareWork2 || comparing" @click="compareWorks">
          {{ comparing ? '对比中...' : '开始对比' }}
        </button>

        <div v-if="comparisonResult" class="compare-result">
          <div class="result-header">
            <div class="work-info">
              <h3>{{ comparisonResult.work1.title }}</h3>
              <p>{{ comparisonResult.work1.author }} · {{ comparisonResult.work1.genre }}</p>
            </div>
            <div class="similarity-score">
              <span class="score-label">相似度</span>
              <span class="score-value">{{ (comparisonResult.overallSimilarityScore * 100).toFixed(1) }}%</span>
            </div>
            <div class="work-info">
              <h3>{{ comparisonResult.work2.title }}</h3>
              <p>{{ comparisonResult.work2.author }} · {{ comparisonResult.work2.genre }}</p>
            </div>
          </div>

          <div v-if="comparisonResult.similarities?.length" class="similarities-section">
            <h4>相似之处</h4>
            <div v-for="sim in comparisonResult.similarities" :key="sim.aspect" class="sim-item">
              <span class="sim-aspect">{{ sim.aspect }}</span>
              <div class="sim-bar-container">
                <div class="sim-bar" :style="{ width: (sim.score * 100) + '%' }"></div>
              </div>
              <span class="sim-score">{{ (sim.score * 100).toFixed(0) }}%</span>
              <p class="sim-desc">{{ sim.description }}</p>
            </div>
          </div>

          <div v-if="comparisonResult.differences?.length" class="differences-section">
            <h4>不同之处</h4>
            <div v-for="diff in comparisonResult.differences" :key="diff.aspect" class="diff-item">
              <span class="diff-aspect">{{ diff.aspect }}</span>
              <div class="diff-values">
                <span class="work1-value">{{ diff.work1Value }}</span>
                <span class="diff-impact">{{ diff.impact }}</span>
                <span class="work2-value">{{ diff.work2Value }}</span>
              </div>
            </div>
          </div>

          <div v-if="comparisonResult.recommendations?.length" class="recommendations-section">
            <h4>建议</h4>
            <ul>
              <li v-for="rec in comparisonResult.recommendations" :key="rec">{{ rec }}</li>
            </ul>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { marketApi } from '@/api'
import type {
  MarketTrendResponse,
  MarketTrendSummary,
  HotWorkResponse,
  KeywordCloudResponse,
  StoryTropeResponse,
  ReaderProfileResponse,
  ReaderInsightResponse,
  WorkComparisonResult,
} from '@/types'

// 导航
const activeTab = ref('trends')
const refreshing = ref(false)

// 市场概览
const marketSummary = ref<MarketTrendSummary | null>(null)

// 题材趋势
const trends = ref<MarketTrendResponse[]>([])
const trendsLoading = ref(false)
const trendGenre = ref('')

// 热门作品
const hotWorks = ref<HotWorkResponse[]>([])
const worksLoading = ref(false)
const worksGenre = ref('')

// 关键词云
const keywordCloud = ref<KeywordCloudResponse | null>(null)
const keywordsLoading = ref(false)
const keywordGenre = ref('')

// 热门套路
const tropes = ref<StoryTropeResponse[]>([])
const tropesLoading = ref(false)
const tropeGenre = ref('')

// 读者画像
const readerProfiles = ref<ReaderProfileResponse[]>([])
const readersLoading = ref(false)
const readerGenre = ref('')
const showReaderInsights = ref(false)
const readerInsights = ref<ReaderInsightResponse | null>(null)

// 作品对比
const compareWork1 = ref<number | null>(null)
const compareWork2 = ref<number | null>(null)
const comparing = ref(false)
const comparisonResult = ref<WorkComparisonResult | null>(null)

onMounted(() => {
  loadSummary()
  loadTrends()
  loadHotWorks()
  loadKeywords()
  loadTropes()
  loadReaders()
})

const refreshData = async () => {
  refreshing.value = true
  try {
    await marketApi.seedMockData()
    ElMessage.success('数据已刷新')
    await Promise.all([
      loadSummary(),
      loadTrends(),
      loadHotWorks(),
      loadKeywords(),
      loadTropes(),
      loadReaders(),
    ])
  } catch (error) {
    ElMessage.error('刷新失败')
  } finally {
    refreshing.value = false
  }
}

const loadSummary = async () => {
  try {
    marketSummary.value = await marketApi.getMarketSummary()
  } catch (error) {
    marketSummary.value = null
  }
}

const loadTrends = async () => {
  trendsLoading.value = true
  try {
    trends.value = await marketApi.getMarketTrends(trendGenre.value || undefined)
  } catch (error) {
    trends.value = []
  } finally {
    trendsLoading.value = false
  }
}

const loadHotWorks = async () => {
  worksLoading.value = true
  try {
    hotWorks.value = await marketApi.getHotWorks(worksGenre.value || undefined)
  } catch (error) {
    hotWorks.value = []
  } finally {
    worksLoading.value = false
  }
}

const loadKeywords = async () => {
  keywordsLoading.value = true
  try {
    keywordCloud.value = await marketApi.getKeywordCloud(keywordGenre.value || undefined)
  } catch (error) {
    keywordCloud.value = null
  } finally {
    keywordsLoading.value = false
  }
}

const loadTropes = async () => {
  tropesLoading.value = true
  try {
    tropes.value = await marketApi.getPopularTropes(tropeGenre.value || undefined)
  } catch (error) {
    tropes.value = []
  } finally {
    tropesLoading.value = false
  }
}

const loadReaders = async () => {
  readersLoading.value = true
  try {
    readerProfiles.value = await marketApi.getReaderProfiles(readerGenre.value || undefined)
  } catch (error) {
    readerProfiles.value = []
  } finally {
    readersLoading.value = false
  }
}

const viewReaderInsights = async (genre: string) => {
  try {
    readerInsights.value = await marketApi.getReaderInsights(genre)
    showReaderInsights.value = true
  } catch (error) {
    ElMessage.error('加载失败')
  }
}

const compareWorks = async () => {
  if (!compareWork1.value || !compareWork2.value) return
  comparing.value = true
  try {
    comparisonResult.value = await marketApi.compareWorks(compareWork1.value, compareWork2.value)
  } catch (error) {
    ElMessage.error('对比失败')
  } finally {
    comparing.value = false
  }
}

// 工具函数
const getTrendClass = (trend: string) => {
  const classes: Record<string, string> = {
    RISING: 'rising',
    STABLE: 'stable',
    DECLINING: 'declining',
  }
  return classes[trend] || 'stable'
}

const getTrendText = (trend: string) => {
  const texts: Record<string, string> = {
    RISING: '📈 上升',
    STABLE: '➡️ 稳定',
    DECLINING: '📉 下降',
  }
  return texts[trend] || trend
}

const getRankClass = (idx: number) => {
  if (idx === 0) return 'gold'
  if (idx === 1) return 'silver'
  if (idx === 2) return 'bronze'
  return ''
}

const formatNumber = (num: number) => {
  if (num >= 10000) return (num / 10000).toFixed(1) + '万'
  return num?.toLocaleString() || '0'
}

const getFontSize = (frequency: number) => {
  return Math.min(12 + frequency / 10, 28)
}

const getKeywordTrendClass = (trend: string) => {
  const classes: Record<string, string> = {
    RISING: 'keyword-rising',
    STABLE: 'keyword-stable',
    DECLINING: 'keyword-declining',
  }
  return classes[trend] || 'keyword-stable'
}

const getTopAgeGroup = (distribution: { range: string; percentage: number }[]) => {
  if (!distribution?.length) return '-'
  const top = distribution.reduce((a, b) => a.percentage > b.percentage ? a : b)
  return top.range
}

const getGenderPercent = (distribution: { gender: string; percentage: number }[], gender: string) => {
  const item = distribution?.find(d => d.gender === gender)
  return item?.percentage?.toFixed(0) || 0
}

const formatDate = (date: string) => {
  if (!date) return '-'
  return new Date(date).toLocaleDateString('zh-CN')
}
</script>

<style scoped>
.market-page {
  padding: 30px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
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

.header-actions {
  display: flex;
  gap: 10px;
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

.btn.refresh {
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.4);
  color: #8fd0ff;
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 市场概览 */
.summary-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 15px;
  margin-bottom: 25px;
}

.summary-card {
  padding: 15px 20px;
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 10px;
  text-align: center;
}

.summary-label {
  display: block;
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
  margin-bottom: 8px;
}

.summary-value {
  display: block;
  color: #8fd0ff;
  font-size: 20px;
  font-weight: 600;
}

.summary-value.positive { color: #90ffaa; }
.summary-value.negative { color: #ff8888; }

/* 导航标签 */
.market-tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 25px;
  flex-wrap: wrap;
}

.market-tabs button {
  padding: 12px 20px;
  background: transparent;
  border: 1px solid rgba(100, 180, 255, 0.3);
  border-radius: 8px;
  color: rgba(100, 180, 255, 0.7);
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
}

.market-tabs button:hover {
  border-color: rgba(100, 180, 255, 0.5);
  background: rgba(100, 180, 255, 0.1);
}

.market-tabs button.active {
  background: rgba(100, 180, 255, 0.2);
  border-color: rgba(100, 180, 255, 0.5);
  color: #8fd0ff;
}

.tab-content {
  min-height: 400px;
}

/* 工具栏 */
.content-toolbar {
  margin-bottom: 20px;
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

/* 加载状态 */
.loading-state {
  text-align: center;
  padding: 60px;
}

.progress-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid rgba(100, 180, 255, 0.2);
  border-top-color: #8fd0ff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 题材趋势 */
.trends-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.trend-card {
  padding: 20px;
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 10px;
}

.trend-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.trend-genre {
  color: #8fd0ff;
  font-size: 18px;
  margin: 0;
}

.trend-badge {
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
}

.trend-badge.rising { background: rgba(100, 255, 150, 0.2); color: #90ffaa; }
.trend-badge.stable { background: rgba(255, 200, 100, 0.2); color: #ffc864; }
.trend-badge.declining { background: rgba(255, 100, 100, 0.2); color: #ff8888; }

.trend-stats {
  display: flex;
  gap: 20px;
  margin-bottom: 15px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.stat-label {
  color: rgba(100, 180, 255, 0.6);
  font-size: 12px;
}

.stat-value {
  color: #8fd0ff;
  font-size: 16px;
  font-weight: 500;
}

.stat-value.positive { color: #90ffaa; }
.stat-value.negative { color: #ff8888; }

.trend-keywords {
  margin-bottom: 10px;
}

.keywords-label {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
}

.keyword-tag {
  display: inline-block;
  margin: 3px;
  padding: 3px 8px;
  background: rgba(100, 180, 255, 0.15);
  border-radius: 4px;
  font-size: 12px;
  color: rgba(100, 180, 255, 0.8);
}

.trend-works {
  font-size: 13px;
}

.works-label {
  color: rgba(100, 180, 255, 0.6);
}

.trend-works ul {
  margin: 5px 0 0 0;
  padding-left: 20px;
  color: rgba(100, 180, 255, 0.7);
}

/* 热门作品 */
.works-table {
  background: rgba(100, 180, 255, 0.05);
  border-radius: 10px;
  overflow: hidden;
}

.table-header, .table-row {
  display: grid;
  grid-template-columns: 60px 1fr 100px 80px 80px 80px 70px;
  padding: 12px 15px;
  align-items: center;
}

.table-header {
  background: rgba(100, 180, 255, 0.1);
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
}

.table-row {
  border-bottom: 1px solid rgba(100, 180, 255, 0.1);
  transition: background 0.2s;
}

.table-row:hover {
  background: rgba(100, 180, 255, 0.05);
}

.table-row:last-child {
  border-bottom: none;
}

.col-rank, .col-genre, .col-words, .col-readers, .col-rating {
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
}

.work-title {
  color: #8fd0ff;
}

.trending-tag {
  margin-left: 8px;
  font-size: 11px;
}

.rank-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: rgba(100, 180, 255, 0.15);
  color: rgba(100, 180, 255, 0.7);
  font-size: 12px;
}

.rank-badge.gold { background: linear-gradient(135deg, #ffd700, #ffaa00); color: #000; }
.rank-badge.silver { background: linear-gradient(135deg, #c0c0c0, #a0a0a0); color: #000; }
.rank-badge.bronze { background: linear-gradient(135deg, #cd7f32, #b87333); color: #000; }

/* 关键词云 */
.keyword-cloud-container {
  padding: 40px;
  background: rgba(100, 180, 255, 0.05);
  border-radius: 10px;
}

.keyword-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  justify-content: center;
  align-items: center;
}

.cloud-keyword {
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  padding: 8px 12px;
  background: rgba(100, 180, 255, 0.1);
  border-radius: 8px;
  color: #8fd0ff;
  cursor: pointer;
  transition: all 0.2s;
}

.cloud-keyword:hover {
  background: rgba(100, 180, 255, 0.2);
  transform: scale(1.1);
}

.keyword-freq {
  font-size: 11px;
  color: rgba(100, 180, 255, 0.5);
}

.keyword-rising { color: #90ffaa; }
.keyword-stable { color: #8fd0ff; }
.keyword-declining { color: #ffc864; }

/* 热门套路 */
.tropes-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.trope-card {
  padding: 20px;
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 10px;
}

.trope-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.trope-name {
  color: #8fd0ff;
  font-size: 16px;
  margin: 0;
}

.trope-genre {
  padding: 3px 8px;
  background: rgba(100, 180, 255, 0.15);
  border-radius: 4px;
  color: rgba(100, 180, 255, 0.7);
  font-size: 12px;
}

.trope-desc {
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
  line-height: 1.5;
  margin: 0 0 15px 0;
}

.trope-stats {
  display: flex;
  gap: 15px;
  margin-bottom: 15px;
}

.trope-examples {
  font-size: 13px;
}

.examples-label {
  color: rgba(100, 180, 255, 0.6);
}

.trope-examples ul {
  margin: 5px 0 0 0;
  padding-left: 20px;
  color: rgba(100, 180, 255, 0.7);
}

/* 读者画像 */
.profile-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.profile-card {
  padding: 20px;
  background: rgba(100, 180, 255, 0.08);
  border: 1px solid rgba(100, 180, 255, 0.2);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
}

.profile-card:hover {
  border-color: rgba(100, 180, 255, 0.4);
}

.profile-genre {
  color: #8fd0ff;
  font-size: 18px;
  margin: 0 0 15px 0;
}

.profile-stats {
  margin-bottom: 15px;
}

.stat-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  font-size: 13px;
}

.gender-bar {
  display: flex;
  width: 60px;
  height: 6px;
  border-radius: 3px;
  overflow: hidden;
  background: rgba(100, 180, 255, 0.1);
}

.male-bar { background: rgba(100, 180, 255, 0.6); }
.female-bar { background: rgba(255, 150, 200, 0.6); }

.profile-themes {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  align-items: center;
}

.themes-label {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
}

.theme-tag {
  padding: 3px 8px;
  background: rgba(100, 255, 150, 0.15);
  border-radius: 4px;
  color: rgba(100, 255, 150, 0.8);
  font-size: 12px;
}

/* 读者洞察详情 */
.insights-detail {
  color: rgba(100, 180, 255, 0.85);
}

.insights-genre {
  color: #8fd0ff;
  font-size: 20px;
  margin: 0 0 20px 0;
}

.insight-section {
  margin-bottom: 20px;
  padding: 15px;
  background: rgba(100, 180, 255, 0.05);
  border-radius: 8px;
}

.insight-section h4 {
  color: #8fd0ff;
  font-size: 15px;
  margin: 0 0 15px 0;
}

.insight-stats {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.preference-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.pref-item {
  display: flex;
  gap: 10px;
}

.pref-label {
  color: rgba(100, 180, 255, 0.6);
  min-width: 80px;
}

.pref-value {
  color: rgba(100, 180, 255, 0.85);
}

.pref-value.negative {
  color: #ff8888;
}

.recommendations {
  margin: 0;
  padding-left: 20px;
}

.recommendations li {
  margin-bottom: 8px;
}

/* 作品对比 */
.compare-panel {
  padding: 20px;
  background: rgba(100, 180, 255, 0.05);
  border-radius: 10px;
}

.compare-form {
  display: flex;
  align-items: flex-end;
  gap: 20px;
  margin-bottom: 20px;
}

.form-item {
  flex: 1;
}

.form-item label {
  display: block;
  color: rgba(100, 180, 255, 0.7);
  font-size: 13px;
  margin-bottom: 8px;
}

.form-input {
  width: 100%;
  padding: 10px;
  background: rgba(100, 180, 255, 0.1);
  border: 1px solid rgba(100, 180, 255, 0.3);
  border-radius: 6px;
  color: #8fd0ff;
  font-size: 14px;
}

.vs-divider {
  padding: 10px 15px;
  background: rgba(100, 180, 255, 0.15);
  border-radius: 6px;
  color: #8fd0ff;
  font-weight: 600;
}

.compare-result {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid rgba(100, 180, 255, 0.2);
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.work-info {
  text-align: center;
}

.work-info h3 {
  color: #8fd0ff;
  margin: 0 0 5px 0;
}

.work-info p {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
  margin: 0;
}

.similarity-score {
  text-align: center;
}

.score-label {
  display: block;
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
}

.score-value {
  display: block;
  color: #90ffaa;
  font-size: 32px;
  font-weight: 600;
}

.similarities-section, .differences-section, .recommendations-section {
  margin-bottom: 25px;
}

.similarities-section h4, .differences-section h4, .recommendations-section h4 {
  color: #8fd0ff;
  font-size: 16px;
  margin: 0 0 15px 0;
}

.sim-item {
  margin-bottom: 15px;
}

.sim-aspect {
  color: rgba(100, 180, 255, 0.8);
  font-size: 14px;
}

.sim-bar-container {
  display: inline-block;
  width: 150px;
  height: 8px;
  background: rgba(100, 180, 255, 0.1);
  border-radius: 4px;
  margin: 0 10px;
}

.sim-bar {
  height: 100%;
  background: linear-gradient(90deg, rgba(100, 180, 255, 0.4), rgba(100, 255, 150, 0.6));
  border-radius: 4px;
}

.sim-score {
  color: #90ffaa;
  font-size: 13px;
}

.sim-desc {
  color: rgba(100, 180, 255, 0.6);
  font-size: 13px;
  margin: 5px 0 0 0;
}

.diff-item {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 10px;
  padding: 10px;
  background: rgba(100, 180, 255, 0.05);
  border-radius: 6px;
}

.diff-aspect {
  color: rgba(100, 180, 255, 0.8);
  min-width: 80px;
}

.diff-values {
  display: flex;
  gap: 10px;
  align-items: center;
}

.work1-value, .work2-value {
  padding: 5px 10px;
  background: rgba(100, 180, 255, 0.1);
  border-radius: 4px;
  color: #8fd0ff;
  font-size: 13px;
}

.diff-impact {
  color: rgba(100, 180, 255, 0.5);
  font-size: 12px;
}

.recommendations-section ul {
  margin: 0;
  padding-left: 20px;
}

.recommendations-section li {
  color: rgba(100, 180, 255, 0.8);
  margin-bottom: 8px;
}
</style>