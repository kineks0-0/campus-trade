import { request } from '@/api/http'
import type {
  AdminPendingProduct,
  AdminProductDetail,
  AdminStatisticsOverview,
  AdminUser,
  DebugSeedResult,
  DebugStatus,
  PageResponse,
  ProductStatus,
  ProductStatusResult,
} from '@/types/api'

export interface AdminPageParams {
  page?: number
  size?: number
}

export interface AdminUserListParams extends AdminPageParams {
  keyword?: string
}

export function getAdminStatisticsOverview(): Promise<AdminStatisticsOverview> {
  return request<AdminStatisticsOverview>({
    url: '/api/admin/statistics/overview',
    method: 'GET',
  })
}

export function getDebugStatus(): Promise<DebugStatus> {
  return request<DebugStatus>({
    url: '/api/admin/debug/status',
    method: 'GET',
  })
}

export function seedDebugData(): Promise<DebugSeedResult> {
  return request<DebugSeedResult>({
    url: '/api/admin/debug/seed',
    method: 'POST',
  })
}

export function listAdminUsers(params: AdminUserListParams): Promise<PageResponse<AdminUser>> {
  return request<PageResponse<AdminUser>>({
    url: '/api/admin/users',
    method: 'GET',
    params,
  })
}

export function listPendingReviewProducts(params: AdminPageParams): Promise<PageResponse<AdminPendingProduct>> {
  return request<PageResponse<AdminPendingProduct>>({
    url: '/api/admin/products/pending-review',
    method: 'GET',
    params,
  })
}

export function getAdminProductDetail(productId: number): Promise<AdminProductDetail> {
  return request<AdminProductDetail>({
    url: `/api/admin/products/${productId}`,
    method: 'GET',
  })
}

export function approveProduct(productId: number): Promise<ProductStatusResult> {
  return request<ProductStatusResult>({
    url: `/api/admin/products/${productId}/approve`,
    method: 'PATCH',
  })
}

export function rejectProduct(productId: number, reason: string): Promise<ProductStatusResult> {
  return request<ProductStatusResult>({
    url: `/api/admin/products/${productId}/reject`,
    method: 'PATCH',
    data: { reason },
  })
}

export function offShelfProduct(productId: number, reason: string): Promise<ProductStatusResult> {
  return request<ProductStatusResult>({
    url: `/api/admin/products/${productId}/off-shelf`,
    method: 'PATCH',
    data: { reason },
  })
}

export function isReviewableStatus(status: ProductStatus): boolean {
  return status === 'PENDING_REVIEW'
}
