package com.campustrade.campus_trade_backend.favorite.domain

import java.time.LocalDateTime

data class Favorite(
	val id: Long,
	val userId: Long,
	val productId: Long,
	val createdAt: LocalDateTime,
)
