package com.campustrade.campus_trade_backend.product.domain

import com.campustrade.campus_trade_backend.product.enums.ProductStatus
import java.math.BigDecimal
import java.time.LocalDateTime

data class Product(
	val id: Long,
	val sellerId: Long,
	val categoryId: Long,
	val title: String,
	val description: String,
	val price: BigDecimal,
	val status: ProductStatus,
	val createdAt: LocalDateTime,
	val updatedAt: LocalDateTime,
)
