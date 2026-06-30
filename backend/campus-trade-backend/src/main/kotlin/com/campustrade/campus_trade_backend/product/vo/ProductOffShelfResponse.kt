package com.campustrade.campus_trade_backend.product.vo

import com.campustrade.campus_trade_backend.product.domain.Product

data class ProductOffShelfResponse(
	val id: Long,
	val status: String,
) {
	companion object {
		fun from(product: Product): ProductOffShelfResponse {
			return ProductOffShelfResponse(
				id = product.id,
				status = product.status.name,
			)
		}
	}
}
