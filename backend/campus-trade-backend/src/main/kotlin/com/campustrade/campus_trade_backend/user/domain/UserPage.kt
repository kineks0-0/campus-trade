package com.campustrade.campus_trade_backend.user.domain

data class UserPage(
	val records: List<UserAccount>,
	val total: Long,
)
