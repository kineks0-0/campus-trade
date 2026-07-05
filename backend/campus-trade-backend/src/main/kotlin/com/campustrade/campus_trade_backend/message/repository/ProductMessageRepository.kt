package com.campustrade.campus_trade_backend.message.repository

import com.campustrade.campus_trade_backend.message.domain.ProductMessage
import com.campustrade.campus_trade_backend.message.domain.ProductMessagePage
import java.time.LocalDateTime

interface ProductMessageRepository {
	fun save(productId: Long, userId: Long, content: String, now: LocalDateTime): ProductMessage

	fun findByProductId(productId: Long, page: Int, size: Int): ProductMessagePage
}
