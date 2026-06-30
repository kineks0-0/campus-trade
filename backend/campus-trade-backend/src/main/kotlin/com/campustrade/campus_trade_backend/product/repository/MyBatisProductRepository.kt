package com.campustrade.campus_trade_backend.product.repository

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper
import com.campustrade.campus_trade_backend.product.domain.Product
import com.campustrade.campus_trade_backend.product.domain.ProductPage
import com.campustrade.campus_trade_backend.product.entity.ProductEntity
import com.campustrade.campus_trade_backend.product.enums.ProductStatus
import com.campustrade.campus_trade_backend.product.mapper.ProductMapper
import java.math.BigDecimal
import java.time.LocalDateTime
import org.springframework.stereotype.Repository

@Repository
class MyBatisProductRepository(
	private val productMapper: ProductMapper,
) : ProductRepository {
	override fun saveNew(
		sellerId: Long,
		categoryId: Long,
		title: String,
		description: String,
		price: BigDecimal,
		status: ProductStatus,
		now: LocalDateTime,
	): Product {
		val entity = ProductEntity.newProduct(
			sellerId = sellerId,
			categoryId = categoryId,
			title = title,
			description = description,
			price = price,
			status = status,
			now = now,
		)

		productMapper.insert(entity)
		return entity.toDomain()
	}

	override fun findById(id: Long): Product? {
		return productMapper.selectById(id)?.toDomain()
	}

	override fun findByStatus(
		status: ProductStatus,
		page: Int,
		size: Int,
	): ProductPage {
		val countQuery = statusQuery(status)
		val total = productMapper.selectCount(countQuery)
		val offset = (page - 1) * size
		val listQuery = statusQuery(status)
			.orderByDesc(ProductColumns.CREATED_AT, ProductColumns.ID)
			.last("LIMIT $offset, $size")
		val records = productMapper.selectList(listQuery).map(ProductEntity::toDomain)

		return ProductPage(
			records = records,
			total = total,
		)
	}

	override fun findBySellerId(
		sellerId: Long,
		status: ProductStatus?,
		page: Int,
		size: Int,
	): ProductPage {
		val countQuery = sellerQuery(sellerId = sellerId, status = status)
		val total = productMapper.selectCount(countQuery)
		val offset = (page - 1) * size
		val listQuery = sellerQuery(sellerId = sellerId, status = status)
			.orderByDesc(ProductColumns.CREATED_AT, ProductColumns.ID)
			.last("LIMIT $offset, $size")
		val records = productMapper.selectList(listQuery).map(ProductEntity::toDomain)

		return ProductPage(
			records = records,
			total = total,
		)
	}

	override fun update(product: Product): Product {
		val entity = ProductEntity.fromDomain(product)
		productMapper.updateById(entity)
		return product
	}

	private fun sellerQuery(sellerId: Long, status: ProductStatus?): QueryWrapper<ProductEntity> {
		val query = QueryWrapper<ProductEntity>()
			.eq(ProductColumns.SELLER_ID, sellerId)

		if (status != null) {
			query.eq(ProductColumns.STATUS, status.name)
		}

		return query
	}

	private fun statusQuery(status: ProductStatus): QueryWrapper<ProductEntity> {
		return QueryWrapper<ProductEntity>()
			.eq(ProductColumns.STATUS, status.name)
	}
}

private object ProductColumns {
	const val ID: String = "id"
	const val SELLER_ID: String = "seller_id"
	const val STATUS: String = "status"
	const val CREATED_AT: String = "created_at"
}
