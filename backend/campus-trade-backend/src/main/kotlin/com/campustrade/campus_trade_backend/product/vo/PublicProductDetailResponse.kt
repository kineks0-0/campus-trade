package com.campustrade.campus_trade_backend.product.vo

import com.campustrade.campus_trade_backend.product.domain.Product
import java.math.BigDecimal
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class PublicProductDetailResponse(
	val id: Long,
	val sellerId: Long,
	val sellerNickname: String,
	val categoryId: Long,
	val categoryName: String,
	val title: String,
	val description: String,
	val price: BigDecimal,
	val status: String,
	val imageUrls: List<String>,
	val createdAt: String,
	val updatedAt: String,
) {
	companion object {
		private val dateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

		fun from(
			product: Product,
			sellerNickname: String,
			categoryName: String,
			imageUrls: List<String>,
		): PublicProductDetailResponse {
			return PublicProductDetailResponse(
				id = product.id,
				sellerId = product.sellerId,
				sellerNickname = sellerNickname,
				categoryId = product.categoryId,
				categoryName = categoryName,
				title = product.title,
				description = product.description,
				price = product.price,
				status = product.status.name,
				imageUrls = imageUrls,
				createdAt = formatDateTime(product.createdAt),
				updatedAt = formatDateTime(product.updatedAt),
			)
		}

		private fun formatDateTime(value: LocalDateTime): String {
			return value.format(dateTimeFormatter)
		}
	}
}
