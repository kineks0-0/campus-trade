package com.campustrade.campus_trade_backend.message.domain

import java.time.LocalDateTime

data class ProductMessage(
	val id: Long,
	val productId: Long,
	val userId: Long,
	val content: String,
	val createdAt: LocalDateTime,
)
