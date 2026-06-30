package com.campustrade.campus_trade_backend.category.vo

import com.campustrade.campus_trade_backend.category.domain.ProductCategory
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class AdminCategoryResponse(
	val id: Long,
	val name: String,
	val sortOrder: Int,
	val enabled: Boolean,
	val createdAt: String,
	val updatedAt: String,
) {
	companion object {
		private val dateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

		fun from(category: ProductCategory): AdminCategoryResponse {
			return AdminCategoryResponse(
				id = category.id,
				name = category.name,
				sortOrder = category.sortOrder,
				enabled = category.enabled,
				createdAt = formatDateTime(category.createdAt),
				updatedAt = formatDateTime(category.updatedAt),
			)
		}

		private fun formatDateTime(value: LocalDateTime): String {
			return value.format(dateTimeFormatter)
		}
	}
}
