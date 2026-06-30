package com.campustrade.campus_trade_backend.product.repository

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper
import com.campustrade.campus_trade_backend.product.domain.ProductImage
import com.campustrade.campus_trade_backend.product.entity.ProductImageEntity
import com.campustrade.campus_trade_backend.product.mapper.ProductImageMapper
import java.time.LocalDateTime
import org.springframework.stereotype.Repository

@Repository
class MyBatisProductImageRepository(
	private val productImageMapper: ProductImageMapper,
) : ProductImageRepository {
	override fun saveAll(productId: Long, imageUrls: List<String>, now: LocalDateTime): List<ProductImage> {
		return imageUrls.mapIndexed { index, imageUrl ->
			val entity = ProductImageEntity.newImage(
				productId = productId,
				imageUrl = imageUrl,
				sortOrder = index,
				now = now,
			)
			productImageMapper.insert(entity)
			entity.toDomain()
		}
	}

	override fun findByProductIds(productIds: List<Long>): List<ProductImage> {
		if (productIds.isEmpty()) {
			return emptyList()
		}

		val query = QueryWrapper<ProductImageEntity>()
			.`in`(ProductImageColumns.PRODUCT_ID, productIds)
			.orderByAsc(ProductImageColumns.PRODUCT_ID, ProductImageColumns.SORT_ORDER)

		return productImageMapper.selectList(query).map(ProductImageEntity::toDomain)
	}
}

private object ProductImageColumns {
	const val PRODUCT_ID: String = "product_id"
	const val SORT_ORDER: String = "sort_order"
}
