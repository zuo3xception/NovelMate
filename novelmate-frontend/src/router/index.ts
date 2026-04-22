import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { guest: true },
  },
  {
    path: '/forgot-password',
    name: 'ForgotPassword',
    component: () => import('@/views/User/ForgotPassword.vue'),
    meta: { guest: true },
  },
  {
    path: '/verify-email',
    name: 'EmailVerify',
    component: () => import('@/views/User/EmailVerify.vue'),
    meta: { guest: true },
  },
  {
    path: '/creation',
    name: 'Creation',
    component: () => import('@/views/Creation/index.vue'),
    meta: { requiresAuth: true },
    children: [
      // 小说管理
      {
        path: 'novels',
        name: 'NovelList',
        component: () => import('@/views/Creation/NovelList.vue'),
        meta: { requiresAuth: true },
      },
      {
        path: 'novels/:id',
        name: 'NovelDetail',
        component: () => import('@/views/Creation/NovelDetail.vue'),
        meta: { requiresAuth: true },
      },
      // 章节编辑
      {
        path: 'novels/:novelId/chapters/:chapterId',
        name: 'ChapterEditor',
        component: () => import('@/views/Creation/ChapterEditor.vue'),
        meta: { requiresAuth: true },
      },
      // 角色管理
      {
        path: 'novels/:novelId/characters',
        name: 'CharacterList',
        component: () => import('@/views/Creation/Character/index.vue'),
        meta: { requiresAuth: true },
      },
      {
        path: 'novels/:novelId/characters/:characterId',
        name: 'CharacterDetail',
        component: () => import('@/views/Creation/Character/CharacterDetail.vue'),
        meta: { requiresAuth: true },
      },
      // 大纲管理
      {
        path: 'novels/:novelId/outline',
        name: 'Outline',
        component: () => import('@/views/Creation/Outline/index.vue'),
        meta: { requiresAuth: true },
      },
      // 世界观
      {
        path: 'novels/:novelId/world',
        name: 'WorldElements',
        component: () => import('@/views/Creation/World/index.vue'),
        meta: { requiresAuth: true },
      },
      // 体系设定
      {
        path: 'novels/:novelId/systems',
        name: 'SystemSettings',
        component: () => import('@/views/Creation/System/index.vue'),
        meta: { requiresAuth: true },
      },
      // 情节工具
      {
        path: 'novels/:novelId/plot',
        name: 'PlotTools',
        component: () => import('@/views/Creation/Plot/index.vue'),
        meta: { requiresAuth: true },
        children: [
          {
            path: 'conflicts',
            name: 'PlotConflicts',
            component: () => import('@/views/Creation/Plot/Conflict.vue'),
          },
          {
            path: 'foreshadowing',
            name: 'Foreshadowing',
            component: () => import('@/views/Creation/Plot/Foreshadowing.vue'),
          },
          {
            path: 'timeline',
            name: 'Timeline',
            component: () => import('@/views/Creation/Plot/Timeline.vue'),
          },
        ],
      },
      // 灵感收集
      {
        path: 'novels/:novelId/inspiration',
        name: 'Inspiration',
        component: () => import('@/views/Creation/Inspiration/index.vue'),
        meta: { requiresAuth: true },
      },
    ],
  },
  // 内容分析
  {
    path: '/analysis',
    name: 'Analysis',
    component: () => import('@/views/Analysis/index.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/analysis/novels/:novelId',
    name: 'NovelAnalysis',
    component: () => import('@/views/Analysis/NovelAnalysis.vue'),
    meta: { requiresAuth: true },
  },
  // 市场洞察
  {
    path: '/market',
    name: 'Market',
    component: () => import('@/views/Market/index.vue'),
    meta: { requiresAuth: true },
  },
  // 知识中心
  {
    path: '/knowledge',
    name: 'Knowledge',
    component: () => import('@/views/Knowledge/index.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: 'articles/:articleId',
        name: 'KnowledgeArticle',
        component: () => import('@/views/Knowledge/ArticleDetail.vue'),
      },
      {
        path: 'case-studies/:caseId',
        name: 'CaseStudyDetail',
        component: () => import('@/views/Knowledge/CaseStudyDetail.vue'),
      },
      {
        path: 'templates/:templateId',
        name: 'TemplateDetail',
        component: () => import('@/views/Knowledge/TemplateDetail.vue'),
      },
    ],
  },
  // 用户设置
  {
    path: '/user/settings',
    name: 'UserSettings',
    component: () => import('@/views/User/Settings.vue'),
    meta: { requiresAuth: true },
  },
  // 404
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// 路由守卫
router.beforeEach((to, _from, next) => {
  const userStore = useUserStore()

  // 需要认证的页面
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next({
      name: 'Login',
      query: { redirect: to.fullPath },
    })
    return
  }

  // 已登录用户访问登录页，跳转到工作台
  if (to.meta.guest && userStore.isLoggedIn) {
    next({ name: 'NovelList' })
    return
  }

  next()
})

export default router