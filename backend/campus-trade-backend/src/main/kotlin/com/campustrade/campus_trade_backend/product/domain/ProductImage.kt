package com.campustrade.campus_trade_backend.product.domain

import java.time.LocalDateTime

data class ProductImage(
	val id: Long,
	val productId: Long,
	val imageUrl: String,
	val sortOrder: Int,
	val createdAt: LocalDateTime,
)
