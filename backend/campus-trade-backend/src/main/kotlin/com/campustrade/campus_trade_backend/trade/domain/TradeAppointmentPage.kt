package com.campustrade.campus_trade_backend.trade.domain

data class TradeAppointmentPage(
	val records: List<TradeAppointment>,
	val total: Long,
)
