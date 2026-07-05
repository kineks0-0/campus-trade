package com.campustrade.campus_trade_backend.trade.domain

import com.campustrade.campus_trade_backend.trade.enums.TradeAppointmentStatus
import java.time.LocalDateTime

data class TradeAppointment(
	val id: Long,
	val productId: Long,
	val buyerId: Long,
	val sellerId: Long,
	val status: TradeAppointmentStatus,
	val appointmentTime: LocalDateTime,
	val appointmentPlace: String,
	val remark: String?,
	val confirmedAt: LocalDateTime?,
	val cancelledAt: LocalDateTime?,
	val completedAt: LocalDateTime?,
	val createdAt: LocalDateTime,
	val updatedAt: LocalDateTime,
)
