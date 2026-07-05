import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { getCurrentUser, login, registerAccount, type LoginRequest, type RegisterRequest } from '@/api/auth'
import type { AuthUser } from '@/types/api'
import { clearToken, readToken, writeToken } from '@/utils/authToken'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(readToken())
  const user = ref<AuthUser | null>(null)
  const loading = ref(false)

  const isAuthenticated = computed<boolean>(() => token.value !== null)
  const isAdmin = computed<boolean>(() => user.value?.role === 'ADMIN')
  const isUser = computed<boolean>(() => user.value?.role === 'USER')

  async function loginWithPassword(data: LoginRequest): Promise<void> {
    loading.value = true
    try {
      const response = await login(data)
      writeToken(response.token)
      token.value = response.token
      user.value = response.user
    } finally {
      loading.value = false
    }
  }

  async function register(data: RegisterRequest): Promise<AuthUser> {
    return registerAccount(data)
  }

  async function loadCurrentUser(): Promise<AuthUser | null> {
    if (!token.value) {
      user.value = null
      return null
    }

    loading.value = true
    try {
      user.value = await getCurrentUser()
      return user.value
    } finally {
      loading.value = false
    }
  }

  function logout(): void {
    clearToken()
    token.value = null
    user.value = null
  }

  return {
    token,
    user,
    loading,
    isAuthenticated,
    isAdmin,
    isUser,
    loginWithPassword,
    register,
    loadCurrentUser,
    logout,
  }
})
