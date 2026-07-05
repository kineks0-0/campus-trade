package com.campustrade.campus_trade_backend.product.vo

import com.campustrade.campus_trade_backend.product.domain.Product
import java.math.BigDecimal
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class PublicProductListItemResponse(
	val id: Long,
	val title: String,
	val price: BigDecimal,
	val categoryId: Long,
	val categoryName: String,
	val coverImageUrl: String?,
	val sellerNickname: String,
	val status: String,
	val createdAt: String,
) {
	companion object {
		private val dateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

		fun from(
			product: Product,
			categoryName: String,
			coverImageUrl: String?,
			sellerNickname: String,
		): PublicProductListItemResponse {
			return PublicProductListItemResponse(
				id = product.id,
				title = product.title,
				price = product.price,
				categoryId = product.categoryId,
				categoryName = categoryName,
				coverImageUrl = coverImageUrl,
				sellerNickname = sellerNickname,
				status = product.status.name,
				createdAt = formatDateTime(product.createdAt),
			)
		}

		private fun formatDateTime(value: LocalDateTime): String {
			return value.format(dateTimeFormatter)
		}
	}
}
