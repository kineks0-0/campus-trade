import { request } from '@/api/http'
import type {
  PageResponse,
  TradeAppointment,
  TradeAppointmentCompleteResult,
  TradeAppointmentRole,
  TradeAppointmentStatus,
  TradeAppointmentStatusResult,
} from '@/types/api'

export interface TradeAppointmentCreateRequest {
  productId: number
  appointmentTime: string
  appointmentPlace: string
  remark?: string
}

export interface TradeAppointmentListParams {
  role?: TradeAppointmentRole
  status?: TradeAppointmentStatus
  page?: number
  size?: number
}

export function createTradeAppointment(data: TradeAppointmentCreateRequest): Promise<TradeAppointmentStatusResult> {
  return request<TradeAppointmentStatusResult>({
    url: '/api/user/trade-appointments',
    method: 'POST',
    data,
  })
}

export function listMyTradeAppointments(
  params: TradeAppointmentListParams,
): Promise<PageResponse<TradeAppointment>> {
  return request<PageResponse<TradeAppointment>>({
    url: '/api/user/trade-appointments',
    method: 'GET',
    params,
  })
}

export function confirmTradeAppointment(appointmentId: number): Promise<TradeAppointmentStatusResult> {
  return request<TradeAppointmentStatusResult>({
    url: `/api/user/trade-appointments/${appointmentId}/confirm`,
    method: 'PATCH',
  })
}

export function cancelTradeAppointment(appointmentId: number): Promise<TradeAppointmentStatusResult> {
  return request<TradeAppointmentStatusResult>({
    url: `/api/user/trade-appointments/${appointmentId}/cancel`,
    method: 'PATCH',
  })
}

export function completeTradeAppointment(appointmentId: number): Promise<TradeAppointmentCompleteResult> {
  return request<TradeAppointmentCompleteResult>({
    url: `/api/user/trade-appointments/${appointmentId}/complete`,
    method: 'PATCH',
  })
}
