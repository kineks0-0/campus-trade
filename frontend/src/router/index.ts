import { createRouter, createWebHistory, type RouteLocationNormalized, type RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import type { UserRole } from '@/types/api'

declare module 'vue-router' {
  interface RouteMeta {
    requiresAuth?: boolean
    roles?: UserRole[]
    title?: string
  }
}

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: '/products',
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    children: [
      {
        path: 'products',
        name: 'products',
        component: () => import('@/views/public/ProductListView.vue'),
        meta: { title: '商品浏览' },
      },
      {
        path: 'products/:productId',
        name: 'product-detail',
        component: () => import('@/views/public/ProductDetailView.vue'),
        meta: { title: '商品详情' },
      },
      {
        path: 'login',
        name: 'login',
        component: () => import('@/views/public/LoginView.vue'),
        meta: { title: '登录' },
      },
      {
        path: 'register',
        name: 'register',
        component: () => import('@/views/public/RegisterView.vue'),
        meta: { title: '注册' },
      },
      {
        path: 'user/products/new',
        name: 'user-product-new',
        component: () => import('@/views/user/ProductPublishView.vue'),
        meta: { title: '发布商品', requiresAuth: true, roles: ['USER'] },
      },
      {
        path: 'user/products',
        name: 'user-products',
        component: () => import('@/views/user/MyProductsView.vue'),
        meta: { title: '我的发布', requiresAuth: true, roles: ['USER'] },
      },
      {
        path: 'user/favorites',
        name: 'user-favorites',
        component: () => import('@/views/user/MyFavoritesView.vue'),
        meta: { title: '我的收藏', requiresAuth: true, roles: ['USER'] },
      },
      {
        path: 'user/trades',
        name: 'user-trades',
        component: () => import('@/views/user/MyTradesView.vue'),
        meta: { title: '交易预约', requiresAuth: true, roles: ['USER'] },
      },
      {
        path: 'admin',
        name: 'admin-dashboard',
        component: () => import('@/views/admin/AdminDashboardView.vue'),
        meta: { title: '后台概览', requiresAuth: true, roles: ['ADMIN'] },
      },
      {
        path: 'admin/products',
        name: 'admin-products',
        component: () => import('@/views/admin/AdminProductsView.vue'),
        meta: { title: '商品审核', requiresAuth: true, roles: ['ADMIN'] },
      },
      {
        path: 'admin/categories',
        name: 'admin-categories',
        component: () => import('@/views/admin/AdminCategoriesView.vue'),
        meta: { title: '分类管理', requiresAuth: true, roles: ['ADMIN'] },
      },
      {
        path: 'admin/users',
        name: 'admin-users',
        component: () => import('@/views/admin/AdminUsersView.vue'),
        meta: { title: '用户管理', requiresAuth: true, roles: ['ADMIN'] },
      },
      {
        path: 'admin/settings',
        name: 'admin-settings',
        component: () => import('@/views/admin/AdminSettingsView.vue'),
        meta: { title: '平台设置', requiresAuth: true, roles: ['ADMIN'] },
      },
      {
        path: 'admin/debug',
        name: 'admin-debug',
        component: () => import('@/views/admin/AdminDebugView.vue'),
        meta: { title: '调试面板', requiresAuth: true, roles: ['ADMIN'] },
      },
    ],
  },
]

export const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

router.beforeEach(async (to: RouteLocationNormalized) => {
  const authStore = useAuthStore()

  if (to.meta.requiresAuth && !authStore.token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  if (authStore.token && !authStore.user) {
    try {
      await authStore.loadCurrentUser()
    } catch {
      authStore.logout()
      if (to.meta.requiresAuth) {
        return { path: '/login', query: { redirect: to.fullPath } }
      }
    }
  }

  if (to.meta.roles && authStore.user && !to.meta.roles.includes(authStore.user.role)) {
    return { path: '/products' }
  }

  if ((to.name === 'login' || to.name === 'register') && authStore.isAuthenticated) {
    return { path: authStore.isAdmin ? '/admin' : '/products' }
  }

  return true
})
