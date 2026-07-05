package com.campustrade.campus_trade_backend.admin.vo

data class AdminStatisticsOverviewResponse(
	val productTotal: Long,
	val onShelfProductTotal: Long,
	val soldProductTotal: Long,
	val userTotal: Long,
)
