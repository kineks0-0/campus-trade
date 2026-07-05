import { request } from '@/api/http'
import type { AuthUser, LoginResponse } from '@/types/api'

export interface RegisterRequest {
  username: string
  password: string
  nickname: string
}

export interface LoginRequest {
  username: string
  password: string
}

export function registerAccount(data: RegisterRequest): Promise<AuthUser> {
  return request<AuthUser>({
    url: '/api/auth/register',
    method: 'POST',
    data,
  })
}

export function login(data: LoginRequest): Promise<LoginResponse> {
  return request<LoginResponse>({
    url: '/api/auth/login',
    method: 'POST',
    data,
  })
}

export function getCurrentUser(): Promise<AuthUser> {
  return request<AuthUser>({
    url: '/api/auth/me',
    method: 'GET',
  })
}
