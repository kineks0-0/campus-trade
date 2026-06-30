package com.campustrade.campus_trade_backend.product.repository

import com.campustrade.campus_trade_backend.product.domain.ProductImage
import java.time.LocalDateTime

interface ProductImageRepository {
	fun saveAll(productId: Long, imageUrls: List<String>, now: LocalDateTime): List<ProductImage>

	fun findByProductIds(productIds: List<Long>): List<ProductImage>
}
