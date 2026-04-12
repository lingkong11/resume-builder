/**
 * 路由配置
 * 作者：Lion
 * 版本：V2.0
 */
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  // 首页（所有人可见）
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue'),
    meta: { guest: true }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { guest: true }
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('../views/Dashboard.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/editor/:id?',
    name: 'Editor',
    component: () => import('../views/Editor.vue'),
    meta: { requiresAuth: true }
  },
  {
    // 分享页无需登录
    path: '/share/:token',
    name: 'ShareView',
    component: () => import('../views/ShareView.vue'),
    meta: { guest: true }
  },
  {
    // 未匹配路由 → 首页
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else if (to.meta.guest && token && to.name === 'Home') {
    // 已登录用户访问首页 → 跳转 Dashboard
    next('/dashboard')
  } else {
    next()
  }
})

export default router
