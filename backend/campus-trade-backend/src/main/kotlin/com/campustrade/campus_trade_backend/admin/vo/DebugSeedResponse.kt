package com.campustrade.campus_trade_backend.admin.vo

data class DebugSeedResponse(
	val createdCategoryCount: Int,
	val createdUserCount: Int,
	val createdProductCount: Int,
	val status: DebugStatusResponse,
)
