package com.campustrade.campus_trade_backend.message.vo

import com.campustrade.campus_trade_backend.message.domain.ProductMessage
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class ProductMessageListItemResponse(
	val id: Long,
	val productId: Long,
	val userId: Long,
	val nickname: String,
	val content: String,
	val createdAt: String,
) {
	companion object {
		private val dateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

		fun from(message: ProductMessage, nickname: String): ProductMessageListItemResponse {
			return ProductMessageListItemResponse(
				id = message.id,
				productId = message.productId,
				userId = message.userId,
				nickname = nickname,
				content = message.content,
				createdAt = formatDateTime(message.createdAt),
			)
		}

		private fun formatDateTime(value: LocalDateTime): String {
			return value.format(dateTimeFormatter)
		}
	}
}
