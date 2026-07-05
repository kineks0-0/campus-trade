package com.campustrade.campus_trade_backend.trade.vo

import com.campustrade.campus_trade_backend.product.domain.Product
import com.campustrade.campus_trade_backend.trade.domain.TradeAppointment

data class TradeAppointmentCompleteResponse(
	val id: Long,
	val status: String,
	val productId: Long,
	val productStatus: String,
) {
	companion object {
		fun from(appointment: TradeAppointment, product: Product): TradeAppointmentCompleteResponse {
			return TradeAppointmentCompleteResponse(
				id = appointment.id,
				status = appointment.status.name,
				productId = product.id,
				productStatus = product.status.name,
			)
		}
	}
}
