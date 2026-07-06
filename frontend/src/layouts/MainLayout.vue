<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { RouterLink, RouterView, useRoute, useRouter } from 'vue-router'
import {
  Collection,
  DataAnalysis,
  Goods,
  House,
  List,
  Plus,
  Setting,
  Star,
  Tickets,
  User,
} from '@element-plus/icons-vue'
import { getDebugStatus } from '@/api/admin'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const debugEnabled = ref(false)

const title = computed<string>(() => route.meta.title ?? 'CampusTrade')
const userLabel = computed<string>(() => authStore.user?.nickname ?? authStore.user?.username ?? '')

async function loadDebugStatus(): Promise<void> {
  if (!authStore.isAdmin) {
    debugEnabled.value = false
    return
  }

  try {
    const status = await getDebugStatus()
    debugEnabled.value = status.enabled
  } catch {
    debugEnabled.value = false
  }
}

onMounted(async () => {
  if (authStore.token && !authStore.user) {
    await authStore.loadCurrentUser()
  }
  await loadDebugStatus()
})

watch(
  () => authStore.user?.role,
  () => {
    void loadDebugStatus()
  },
)

watch(
  () => authStore.token,
  () => {
    void loadDebugStatus()
  },
)

function logout(): void {
  debugEnabled.value = false
  authStore.logout()
  void router.push('/products')
}
</script>

<template>
  <div class="app-shell">
    <header class="app-header">
      <RouterLink class="brand" to="/products">
        <el-icon><House /></el-icon>
        <span>CampusTrade</span>
      </RouterLink>

      <nav class="top-nav" aria-label="主导航">
        <RouterLink to="/products">
          <el-icon><Goods /></el-icon>
          <span>商品</span>
        </RouterLink>
        <RouterLink v-if="authStore.isUser" to="/user/products/new">
          <el-icon><Plus /></el-icon>
          <span>发布</span>
        </RouterLink>
        <RouterLink v-if="authStore.isUser" to="/user/products">
          <el-icon><Collection /></el-icon>
          <span>我的发布</span>
        </RouterLink>
        <RouterLink v-if="authStore.isUser" to="/user/favorites">
          <el-icon><Star /></el-icon>
          <span>收藏</span>
        </RouterLink>
        <RouterLink v-if="authStore.isUser" to="/user/trades">
          <el-icon><Tickets /></el-icon>
          <span>交易</span>
        </RouterLink>
        <RouterLink v-if="authStore.isAdmin" to="/admin">
          <el-icon><DataAnalysis /></el-icon>
          <span>概览</span>
        </RouterLink>
        <RouterLink v-if="authStore.isAdmin" to="/admin/products">
          <el-icon><List /></el-icon>
          <span>审核</span>
        </RouterLink>
        <RouterLink v-if="authStore.isAdmin" to="/admin/categories">
          <el-icon><Setting /></el-icon>
          <span>分类</span>
        </RouterLink>
        <RouterLink v-if="authStore.isAdmin" to="/admin/users">
          <el-icon><User /></el-icon>
          <span>用户</span>
        </RouterLink>
        <RouterLink v-if="authStore.isAdmin" to="/admin/settings">
          <el-icon><Setting /></el-icon>
          <span>设置</span>
        </RouterLink>
        <RouterLink v-if="authStore.isAdmin && debugEnabled" to="/admin/debug">
          <el-icon><Setting /></el-icon>
          <span>调试</span>
        </RouterLink>
      </nav>

      <div class="header-actions">
        <span v-if="authStore.user" class="user-pill">{{ userLabel }}</span>
        <el-button v-if="authStore.user" plain @click="logout">退出</el-button>
        <RouterLink v-else to="/login">
          <el-button type="primary">登录</el-button>
        </RouterLink>
      </div>
    </header>

    <main class="app-main">
      <div class="page-title">
        <h1>{{ title }}</h1>
      </div>
      <RouterView />
    </main>
  </div>
</template>
