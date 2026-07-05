<script setup lang="ts">
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Key, User } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()
const form = reactive({
  username: '',
  password: '',
  nickname: '',
})

async function submitRegister(): Promise<void> {
  await authStore.register(form)
  ElMessage.success('注册成功')
  void router.push('/login')
}
</script>

<template>
  <section class="auth-panel">
    <el-form class="stack-form" :model="form" label-position="top" @submit.prevent="submitRegister">
      <el-form-item label="账号">
        <el-input v-model="form.username" :prefix-icon="User" autocomplete="username" maxlength="50" />
      </el-form-item>
      <el-form-item label="昵称">
        <el-input v-model="form.nickname" maxlength="50" />
      </el-form-item>
      <el-form-item label="密码">
        <el-input v-model="form.password" :prefix-icon="Key" type="password" autocomplete="new-password" show-password />
      </el-form-item>
      <el-button type="primary" :loading="authStore.loading" @click="submitRegister">注册</el-button>
      <RouterLink to="/login">返回登录</RouterLink>
    </el-form>
  </section>
</template>
