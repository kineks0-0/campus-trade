package com.campustrade.campus_trade_backend.trade.repository

import com.campustrade.campus_trade_backend.trade.domain.TradeAppointment
import com.campustrade.campus_trade_backend.trade.domain.TradeAppointmentPage
import com.campustrade.campus_trade_backend.trade.enums.TradeAppointmentRole
import com.campustrade.campus_trade_backend.trade.enums.TradeAppointmentStatus
import java.time.LocalDateTime

interface TradeAppointmentRepository {
	fun saveNew(
		productId: Long,
		buyerId: Long,
		sellerId: Long,
		appointmentTime: LocalDateTime,
		appointmentPlace: String,
		remark: String?,
		now: LocalDateTime,
	): TradeAppointment

	fun findById(id: Long): TradeAppointment?

	fun findByUserId(
		userId: Long,
		role: TradeAppointmentRole?,
		status: TradeAppointmentStatus?,
		page: Int,
		size: Int,
	): TradeAppointmentPage

	fun existsUnfinishedByBuyerIdAndProductId(buyerId: Long, productId: Long): Boolean

	fun update(appointment: TradeAppointment): TradeAppointment

	fun cancelUnfinishedByProductIdExcludingId(
		productId: Long,
		excludedAppointmentId: Long,
		now: LocalDateTime,
	): Int
}
