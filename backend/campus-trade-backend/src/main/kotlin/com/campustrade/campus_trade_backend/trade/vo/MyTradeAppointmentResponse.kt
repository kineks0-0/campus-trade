package com.campustrade.campus_trade_backend.trade.vo

import com.campustrade.campus_trade_backend.trade.domain.TradeAppointment
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class MyTradeAppointmentResponse(
	val id: Long,
	val productId: Long,
	val productTitle: String,
	val buyerId: Long,
	val buyerNickname: String,
	val sellerId: Long,
	val sellerNickname: String,
	val status: String,
	val appointmentTime: String,
	val appointmentPlace: String,
	val remark: String?,
	val createdAt: String,
) {
	companion object {
		private val dateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

		fun from(
			appointment: TradeAppointment,
			productTitle: String,
			buyerNickname: String,
			sellerNickname: String,
		): MyTradeAppointmentResponse {
			return MyTradeAppointmentResponse(
				id = appointment.id,
				productId = appointment.productId,
				productTitle = productTitle,
				buyerId = appointment.buyerId,
				buyerNickname = buyerNickname,
				sellerId = appointment.sellerId,
				sellerNickname = sellerNickname,
				status = appointment.status.name,
				appointmentTime = formatDateTime(appointment.appointmentTime),
				appointmentPlace = appointment.appointmentPlace,
				remark = appointment.remark,
				createdAt = formatDateTime(appointment.createdAt),
			)
		}

		private fun formatDateTime(value: LocalDateTime): String {
			return value.format(dateTimeFormatter)
		}
	}
}
