package com.campustrade.campus_trade_backend.message.repository

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper
import com.campustrade.campus_trade_backend.message.domain.ProductMessage
import com.campustrade.campus_trade_backend.message.domain.ProductMessagePage
import com.campustrade.campus_trade_backend.message.entity.ProductMessageEntity
import com.campustrade.campus_trade_backend.message.mapper.ProductMessageMapper
import java.time.LocalDateTime
import org.springframework.stereotype.Repository

@Repository
class MyBatisProductMessageRepository(
	private val productMessageMapper: ProductMessageMapper,
) : ProductMessageRepository {
	override fun save(productId: Long, userId: Long, content: String, now: LocalDateTime): ProductMessage {
		val entity = ProductMessageEntity.newMessage(
			productId = productId,
			userId = userId,
			content = content,
			now = now,
		)

		productMessageMapper.insert(entity)
		return entity.toDomain()
	}

	override fun findByProductId(productId: Long, page: Int, size: Int): ProductMessagePage {
		val countQuery = productQuery(productId)
		val total = productMessageMapper.selectCount(countQuery)
		val offset = (page - 1) * size
		val listQuery = productQuery(productId)
			.orderByAsc(ProductMessageColumns.CREATED_AT, ProductMessageColumns.ID)
			.last("LIMIT $offset, $size")
		val records = productMessageMapper.selectList(listQuery).map(ProductMessageEntity::toDomain)

		return ProductMessagePage(
			records = records,
			total = total,
		)
	}

	private fun productQuery(productId: Long): QueryWrapper<ProductMessageEntity> {
		return QueryWrapper<ProductMessageEntity>()
			.eq(ProductMessageColumns.PRODUCT_ID, productId)
	}
}

private object ProductMessageColumns {
	const val ID: String = "id"
	const val PRODUCT_ID: String = "product_id"
	const val CREATED_AT: String = "created_at"
}
