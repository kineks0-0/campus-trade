package com.campustrade.campus_trade_backend.product.vo

import com.campustrade.campus_trade_backend.product.domain.Product

data class ProductPublishResponse(
	val id: Long,
	val status: String,
) {
	companion object {
		fun from(product: Product): ProductPublishResponse {
			return ProductPublishResponse(
				id = product.id,
				status = product.status.name,
			)
		}
	}
}
