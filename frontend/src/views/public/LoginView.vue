<script setup lang="ts">
import { reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Key, User } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const form = reactive({
  username: '',
  password: '',
})

async function submitLogin(): Promise<void> {
  await authStore.loginWithPassword(form)
  ElMessage.success('登录成功')
  const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : undefined
  void router.push(redirect ?? (authStore.isAdmin ? '/admin' : '/products'))
}
</script>

<template>
  <section class="auth-panel">
    <el-form class="stack-form" :model="form" label-position="top" @submit.prevent="submitLogin">
      <el-form-item label="账号">
        <el-input v-model="form.username" :prefix-icon="User" autocomplete="username" />
      </el-form-item>
      <el-form-item label="密码">
        <el-input v-model="form.password" :prefix-icon="Key" type="password" autocomplete="current-password" show-password />
      </el-form-item>
      <el-button type="primary" :loading="authStore.loading" @click="submitLogin">登录</el-button>
      <RouterLink to="/register">注册账号</RouterLink>
    </el-form>
  </section>
</template>
