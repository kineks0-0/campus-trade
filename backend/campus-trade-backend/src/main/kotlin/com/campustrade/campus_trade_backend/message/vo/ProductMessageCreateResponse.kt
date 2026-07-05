package com.campustrade.campus_trade_backend.message.vo

import com.campustrade.campus_trade_backend.message.domain.ProductMessage

data class ProductMessageCreateResponse(
	val id: Long,
	val productId: Long,
) {
	companion object {
		fun from(message: ProductMessage): ProductMessageCreateResponse {
			return ProductMessageCreateResponse(
				id = message.id,
				productId = message.productId,
			)
		}
	}
}
