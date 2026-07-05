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

	override fun findByIds(ids: List<Long>): List<Product> {
		if (ids.isEmpty()) {
			return emptyList()
		}

		val query = QueryWrapper<ProductEntity>()
			.`in`(ProductColumns.ID, ids)

		return productMapper.selectList(query).map(ProductEntity::toDomain)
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

	override fun searchOnShelf(
		keyword: String?,
		categoryId: Long?,
		minPrice: BigDecimal?,
		maxPrice: BigDecimal?,
		page: Int,
		size: Int,
	): ProductPage {
		val countQuery = onShelfSearchQuery(
			keyword = keyword,
			categoryId = categoryId,
			minPrice = minPrice,
			maxPrice = maxPrice,
		)
		val total = productMapper.selectCount(countQuery)
		val offset = (page - 1) * size
		val listQuery = onShelfSearchQuery(
			keyword = keyword,
			categoryId = categoryId,
			minPrice = minPrice,
			maxPrice = maxPrice,
		)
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

	override fun countAll(): Long {
		return productMapper.selectCount(QueryWrapper())
	}

	override fun countByStatus(status: ProductStatus): Long {
		return productMapper.selectCount(statusQuery(status))
	}

	override fun countBySellerIds(sellerIds: List<Long>): Map<Long, Long> {
		if (sellerIds.isEmpty()) {
			return emptyMap()
		}

		val query = QueryWrapper<ProductEntity>()
			.select(ProductColumns.SELLER_ID)
			.`in`(ProductColumns.SELLER_ID, sellerIds)

		return productMapper.selectList(query)
			.groupingBy(ProductEntity::sellerId)
			.eachCount()
			.mapValues { entry -> entry.value.toLong() }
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

	private fun onShelfSearchQuery(
		keyword: String?,
		categoryId: Long?,
		minPrice: BigDecimal?,
		maxPrice: BigDecimal?,
	): QueryWrapper<ProductEntity> {
		val query = statusQuery(ProductStatus.ON_SHELF)
		val titleKeyword = keyword?.trim()
		if (!titleKeyword.isNullOrEmpty()) {
			query.like(ProductColumns.TITLE, titleKeyword)
		}
		if (categoryId != null) {
			query.eq(ProductColumns.CATEGORY_ID, categoryId)
		}
		if (minPrice != null) {
			query.ge(ProductColumns.PRICE, minPrice)
		}
		if (maxPrice != null) {
			query.le(ProductColumns.PRICE, maxPrice)
		}

		return query
	}
}

private object ProductColumns {
	const val ID: String = "id"
	const val SELLER_ID: String = "seller_id"
	const val CATEGORY_ID: String = "category_id"
	const val TITLE: String = "title"
	const val PRICE: String = "price"
	const val STATUS: String = "status"
	const val CREATED_AT: String = "created_at"
}
