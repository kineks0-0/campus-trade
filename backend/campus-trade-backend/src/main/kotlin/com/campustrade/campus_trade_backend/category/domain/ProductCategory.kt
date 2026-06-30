package com.campustrade.campus_trade_backend.category.domain

import java.time.LocalDateTime

data class ProductCategory(
	val id: Long,
	val name: String,
	val sortOrder: Int,
	val enabled: Boolean,
	val createdAt: LocalDateTime,
	val updatedAt: LocalDateTime,
)
