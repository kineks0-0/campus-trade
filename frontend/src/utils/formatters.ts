import type { ProductStatus, TradeAppointmentRole, TradeAppointmentStatus, UserRole } from '@/types/api'

const productStatusLabels: Record<ProductStatus, string> = {
  PENDING_REVIEW: '待审核',
  ON_SHELF: '已上架',
  REJECTED: '已驳回',
  OFF_SHELF: '已下架',
  SOLD: '已交易',
}

const tradeStatusLabels: Record<TradeAppointmentStatus, string> = {
  PENDING_SELLER_CONFIRMATION: '待卖家确认',
  CONFIRMED: '已确认',
  CANCELLED: '已取消',
  COMPLETED: '已完成',
}

const tradeRoleLabels: Record<TradeAppointmentRole, string> = {
  BUYER: '我是买家',
  SELLER: '我是卖家',
}

const userRoleLabels: Record<UserRole, string> = {
  USER: '普通用户',
  ADMIN: '管理员',
}

export function formatCurrency(value: number): string {
  return new Intl.NumberFormat('zh-CN', {
    style: 'currency',
    currency: 'CNY',
    minimumFractionDigits: 2,
  }).format(value)
}

export function productStatusLabel(status: ProductStatus): string {
  return productStatusLabels[status]
}

export function tradeStatusLabel(status: TradeAppointmentStatus): string {
  return tradeStatusLabels[status]
}

export function tradeRoleLabel(role: TradeAppointmentRole): string {
  return tradeRoleLabels[role]
}

export function userRoleLabel(role: UserRole): string {
  return userRoleLabels[role]
}
