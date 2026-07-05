package com.campustrade.campus_trade_backend.admin.vo

data class DebugStatusResponse(
	val enabled: Boolean,
	val adminUsername: String?,
	val demoCategoryCount: Long,
	val demoUserCount: Long,
	val demoProductCount: Long,
)
