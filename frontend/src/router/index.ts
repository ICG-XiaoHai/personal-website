import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { getToken } from '@/utils/storage'

const routes: RouteRecordRaw[] = [
  // ========== 前台路由 ==========
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/front/HomePage.vue'),
  },
  {
    path: '/article/:id',
    name: 'ArticleDetail',
    component: () => import('@/views/front/ArticleDetail.vue'),
  },

  // ========== 后台路由 ==========
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('@/views/admin/Login.vue'),
  },
  {
    path: '/admin',
    name: 'AdminLayout',
    component: () => import('@/views/admin/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
      },
      {
        path: 'articles',
        name: 'ArticleManage',
        component: () => import('@/views/admin/ArticleManage.vue'),
      },
      {
        path: 'articles/edit/:id?',
        name: 'ArticleEdit',
        component: () => import('@/views/admin/ArticleEdit.vue'),
      },
      {
        path: 'categories',
        name: 'CategoryManage',
        component: () => import('@/views/admin/CategoryManage.vue'),
      },
      {
        path: 'projects',
        name: 'ProjectManage',
        component: () => import('@/views/admin/ProjectManage.vue'),
      },
      {
        path: 'modules',
        name: 'ModuleConfig',
        component: () => import('@/views/admin/ModuleConfig.vue'),
      },
      {
        path: 'music',
        name: 'MusicManage',
        component: () => import('@/views/admin/MusicManage.vue'),
      },
      {
        path: 'settings',
        name: 'Settings',
        component: () => import('@/views/admin/Settings.vue'),
      },
      {
        path: 'messages',
        name: 'MessageManage',
        component: () => import('@/views/admin/MessageManage.vue'),
      },
      {
        path: 'logs',
        name: 'OperationLog',
        component: () => import('@/views/admin/OperationLog.vue'),
      },
      {
        path: 'friends',
        name: 'FriendManage',
        component: () => import('@/views/admin/FriendManage.vue'),
      },
      {
        path: 'account',
        name: 'AccountSettings',
        component: () => import('@/views/admin/AccountSettings.vue'),
      },
    ],
  },

  // ========== 404 ==========
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/front/NotFound.vue'),
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    }
    return { top: 0 }
  },
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 后台页面需要认证
  if (to.meta.requiresAuth) {
    const token = getToken()
    if (!token) {
      next({ name: 'AdminLogin', query: { redirect: to.fullPath } })
      return
    }
  }

  // 已登录时访问登录页，直接跳转后台首页
  if (to.name === 'AdminLogin') {
    const token = getToken()
    if (token) {
      next({ name: 'Dashboard' })
      return
    }
  }

  next()
})

export default router
