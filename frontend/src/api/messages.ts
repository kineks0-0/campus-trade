import { request } from '@/api/http'
import type { PageResponse, ProductMessage } from '@/types/api'

export function listProductMessages(
  productId: number,
  params: { page?: number; size?: number },
): Promise<PageResponse<ProductMessage>> {
  return request<PageResponse<ProductMessage>>({
    url: `/api/products/${productId}/messages`,
    method: 'GET',
    params,
  })
}

export function createProductMessage(productId: number, content: string): Promise<{ id: number; productId: number }> {
  return request<{ id: number; productId: number }>({
    url: `/api/products/${productId}/messages`,
    method: 'POST',
    data: { content },
  })
}
