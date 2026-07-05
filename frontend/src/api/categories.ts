import { request } from '@/api/http'
import type { Category, CategoryEnabledResult, CategoryMutationResult } from '@/types/api'

export interface CategorySaveRequest {
  name: string
  sortOrder: number
}

export function listPublicCategories(): Promise<Category[]> {
  return request<Category[]>({
    url: '/api/categories',
    method: 'GET',
  })
}

export function listAdminCategories(): Promise<Category[]> {
  return request<Category[]>({
    url: '/api/admin/categories',
    method: 'GET',
  })
}

export function createCategory(data: CategorySaveRequest): Promise<CategoryMutationResult> {
  return request<CategoryMutationResult>({
    url: '/api/admin/categories',
    method: 'POST',
    data,
  })
}

export function updateCategory(categoryId: number, data: CategorySaveRequest): Promise<CategoryMutationResult> {
  return request<CategoryMutationResult>({
    url: `/api/admin/categories/${categoryId}`,
    method: 'PUT',
    data,
  })
}

export function updateCategoryEnabled(categoryId: number, enabled: boolean): Promise<CategoryEnabledResult> {
  return request<CategoryEnabledResult>({
    url: `/api/admin/categories/${categoryId}/enabled`,
    method: 'PATCH',
    data: { enabled },
  })
}
