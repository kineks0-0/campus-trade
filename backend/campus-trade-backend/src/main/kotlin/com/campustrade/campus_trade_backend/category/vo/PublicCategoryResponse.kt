package com.campustrade.campus_trade_backend.category.vo

import com.campustrade.campus_trade_backend.category.domain.ProductCategory

data class PublicCategoryResponse(
	val id: Long,
	val name: String,
	val sortOrder: Int,
	val enabled: Boolean,
) {
	companion object {
		fun from(category: ProductCategory): PublicCategoryResponse {
			return PublicCategoryResponse(
				id = category.id,
				name = category.name,
				sortOrder = category.sortOrder,
				enabled = category.enabled,
			)
		}
	}
}
