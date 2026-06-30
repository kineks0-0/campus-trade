package com.campustrade.campus_trade_backend.product.vo

import com.campustrade.campus_trade_backend.product.domain.Product
import java.math.BigDecimal
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class AdminPendingProductResponse(
	val id: Long,
	val sellerId: Long,
	val sellerNickname: String,
	val title: String,
	val price: BigDecimal,
	val status: String,
	val createdAt: String,
) {
	companion object {
		private val dateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

		fun from(product: Product, sellerNickname: String): AdminPendingProductResponse {
			return AdminPendingProductResponse(
				id = product.id,
				sellerId = product.sellerId,
				sellerNickname = sellerNickname,
				title = product.title,
				price = product.price,
				status = product.status.name,
				createdAt = formatDateTime(product.createdAt),
			)
		}

		private fun formatDateTime(value: LocalDateTime): String {
			return value.format(dateTimeFormatter)
		}
	}
}
