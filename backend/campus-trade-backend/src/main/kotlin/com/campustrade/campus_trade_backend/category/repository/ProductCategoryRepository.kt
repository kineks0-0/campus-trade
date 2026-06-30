package com.campustrade.campus_trade_backend.category.repository

import com.campustrade.campus_trade_backend.category.domain.ProductCategory
import java.time.LocalDateTime

interface ProductCategoryRepository {
	fun findEnabledCategories(): List<ProductCategory>

	fun findAllCategories(): List<ProductCategory>

	fun findById(id: Long): ProductCategory?

	fun existsByName(name: String): Boolean

	fun existsByNameExcludingId(name: String, excludedId: Long): Boolean

	fun saveNew(
		name: String,
		sortOrder: Int,
		now: LocalDateTime,
	): ProductCategory

	fun update(category: ProductCategory): ProductCategory
}
