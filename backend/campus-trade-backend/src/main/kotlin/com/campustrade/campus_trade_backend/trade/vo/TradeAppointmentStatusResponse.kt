package com.campustrade.campus_trade_backend.trade.vo

import com.campustrade.campus_trade_backend.trade.domain.TradeAppointment

data class TradeAppointmentStatusResponse(
	val id: Long,
	val status: String,
) {
	companion object {
		fun from(appointment: TradeAppointment): TradeAppointmentStatusResponse {
			return TradeAppointmentStatusResponse(
				id = appointment.id,
				status = appointment.status.name,
			)
		}
	}
}
