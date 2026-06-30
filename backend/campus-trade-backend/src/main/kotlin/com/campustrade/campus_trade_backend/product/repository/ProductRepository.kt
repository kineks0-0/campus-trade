package com.campustrade.campus_trade_backend.product.repository

import com.campustrade.campus_trade_backend.product.domain.Product
import com.campustrade.campus_trade_backend.product.domain.ProductPage
import com.campustrade.campus_trade_backend.product.enums.ProductStatus
import java.math.BigDecimal
import java.time.LocalDateTime

interface ProductRepository {
	fun saveNew(
		sellerId: Long,
		categoryId: Long,
		title: String,
		description: String,
		price: BigDecimal,
		status: ProductStatus,
		now: LocalDateTime,
	): Product

	fun findById(id: Long): Product?

	fun findByStatus(
		status: ProductStatus,
		page: Int,
		size: Int,
	): ProductPage

	fun findBySellerId(
		sellerId: Long,
		status: ProductStatus?,
		page: Int,
		size: Int,
	): ProductPage

	fun update(product: Product): Product
}
