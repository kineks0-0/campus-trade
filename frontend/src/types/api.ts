export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export interface PageResponse<T> {
  records: T[]
  total: number
  page: number
  size: number
  pages: number
}

export type UserRole = 'USER' | 'ADMIN'

export interface AuthUser {
  id: number
  username: string
  nickname: string
  role: UserRole
}

export interface LoginResponse {
  token: string
  user: AuthUser
}

export interface Category {
  id: number
  name: string
  sortOrder: number
  enabled: boolean
}

export interface CategoryMutationResult {
  id: number
}

export interface CategoryEnabledResult {
  id: number
  enabled: boolean
}

export type ProductStatus = 'PENDING_REVIEW' | 'ON_SHELF' | 'REJECTED' | 'OFF_SHELF' | 'SOLD'

export interface ProductListItem {
  id: number
  title: string
  price: number
  categoryId: number
  categoryName: string
  coverImageUrl: string | null
  sellerNickname: string
  status: ProductStatus
  createdAt: string
}

export interface ProductDetail {
  id: number
  sellerId: number
  sellerNickname: string
  categoryId: number
  categoryName: string
  title: string
  description: string
  price: number
  status: ProductStatus
  imageUrls: string[]
  createdAt: string
  updatedAt: string
}

export interface ProductStatusResult {
  id: number
  status: ProductStatus
}

export interface ProductImageUploadResult {
  imageUrl: string
}

export interface MyProductListItem {
  id: number
  title: string
  price: number
  status: ProductStatus
  coverImageUrl: string | null
  createdAt: string
}

export interface FavoriteProduct {
  productId: number
  title: string
  price: number
  status: ProductStatus
  coverImageUrl: string | null
  createdAt: string
}

export interface ProductMessage {
  id: number
  productId: number
  userId: number
  nickname: string
  content: string
  createdAt: string
}

export type TradeAppointmentStatus =
  | 'PENDING_SELLER_CONFIRMATION'
  | 'CONFIRMED'
  | 'CANCELLED'
  | 'COMPLETED'

export type TradeAppointmentRole = 'BUYER' | 'SELLER'

export interface TradeAppointment {
  id: number
  productId: number
  productTitle: string
  buyerId: number
  buyerNickname: string
  sellerId: number
  sellerNickname: string
  status: TradeAppointmentStatus
  appointmentTime: string
  appointmentPlace: string
  remark: string | null
  createdAt: string
}

export interface TradeAppointmentStatusResult {
  id: number
  status: TradeAppointmentStatus
}

export interface TradeAppointmentCompleteResult {
  id: number
  status: TradeAppointmentStatus
  productId: number
  productStatus: ProductStatus
}

export interface AdminPendingProduct {
  id: number
  sellerId: number
  sellerNickname: string
  title: string
  price: number
  status: ProductStatus
  createdAt: string
}

export interface AdminProductDetail {
  id: number
  sellerId: number
  sellerNickname: string
  categoryId: number
  categoryName: string
  title: string
  description: string
  price: number
  status: ProductStatus
  imageUrls: string[]
  createdAt: string
  updatedAt: string
}

export interface AdminUser {
  id: number
  username: string
  nickname: string
  role: UserRole
  productCount: number
  createdAt: string
}

export interface AdminStatisticsOverview {
  productTotal: number
  onShelfProductTotal: number
  soldProductTotal: number
  userTotal: number
}

export interface PlatformSettings {
  autoApproveProductReview: boolean
}

export interface DebugStatus {
  enabled: boolean
  adminUsername: string | null
  demoCategoryCount: number
  demoUserCount: number
  demoProductCount: number
}

export interface DebugSeedResult {
  createdCategoryCount: number
  createdUserCount: number
  createdProductCount: number
  status: DebugStatus
}
