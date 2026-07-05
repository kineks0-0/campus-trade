import { request } from '@/api/http'
import type { FavoriteProduct, PageResponse } from '@/types/api'

export function addFavorite(productId: number): Promise<{ productId: number; favorited: boolean }> {
  return request<{ productId: number; favorited: boolean }>({
    url: `/api/user/favorites/${productId}`,
    method: 'POST',
  })
}

export function removeFavorite(productId: number): Promise<{ productId: number; favorited: boolean }> {
  return request<{ productId: number; favorited: boolean }>({
    url: `/api/user/favorites/${productId}`,
    method: 'DELETE',
  })
}

export function listMyFavorites(params: { page?: number; size?: number }): Promise<PageResponse<FavoriteProduct>> {
  return request<PageResponse<FavoriteProduct>>({
    url: '/api/user/favorites',
    method: 'GET',
    params,
  })
}
