package com.campustrade.campus_trade_backend.product.vo

import com.campustrade.campus_trade_backend.product.domain.Product
import java.math.BigDecimal
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class MyProductListItemResponse(
	val id: Long,
	val title: String,
	val price: BigDecimal,
	val status: String,
	val coverImageUrl: String?,
	val createdAt: String,
) {
	companion object {
		private val dateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

		fun from(product: Product, coverImageUrl: String?): MyProductListItemResponse {
			return MyProductListItemResponse(
				id = product.id,
				title = product.title,
				price = product.price,
				status = product.status.name,
				coverImageUrl = coverImageUrl,
				createdAt = formatDateTime(product.createdAt),
			)
		}

		private fun formatDateTime(value: LocalDateTime): String {
			return value.format(dateTimeFormatter)
		}
	}
}
