import { request } from '@/api/http'
import type {
  MyProductListItem,
  PageResponse,
  ProductDetail,
  ProductImageUploadResult,
  ProductListItem,
  ProductStatus,
  ProductStatusResult,
} from '@/types/api'

export interface ProductListParams {
  keyword?: string
  categoryId?: number
  minPrice?: number
  maxPrice?: number
  page?: number
  size?: number
}

export interface ProductPublishRequest {
  categoryId: number
  title: string
  description: string
  price: number
  imageUrls: string[]
}

export interface MyProductListParams {
  status?: ProductStatus
  page?: number
  size?: number
}

export function listProducts(params: ProductListParams): Promise<PageResponse<ProductListItem>> {
  return request<PageResponse<ProductListItem>>({
    url: '/api/products',
    method: 'GET',
    params,
  })
}

export function getProductDetail(productId: number): Promise<ProductDetail> {
  return request<ProductDetail>({
    url: `/api/products/${productId}`,
    method: 'GET',
  })
}

export function publishProduct(data: ProductPublishRequest): Promise<ProductStatusResult> {
  return request<ProductStatusResult>({
    url: '/api/user/products',
    method: 'POST',
    data,
  })
}

export function listMyProducts(params: MyProductListParams): Promise<PageResponse<MyProductListItem>> {
  return request<PageResponse<MyProductListItem>>({
    url: '/api/user/products',
    method: 'GET',
    params,
  })
}

export function offShelfMyProduct(productId: number): Promise<ProductStatusResult> {
  return request<ProductStatusResult>({
    url: `/api/user/products/${productId}/off-shelf`,
    method: 'PATCH',
  })
}

export function uploadProductImage(file: File): Promise<ProductImageUploadResult> {
  const formData = new FormData()
  formData.append('file', file)

  return request<ProductImageUploadResult>({
    url: '/api/files/product-images',
    method: 'POST',
    data: formData,
  })
}
