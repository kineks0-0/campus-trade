package com.campustrade.campus_trade_backend.category.repository

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper
import com.campustrade.campus_trade_backend.category.domain.ProductCategory
import com.campustrade.campus_trade_backend.category.entity.ProductCategoryEntity
import com.campustrade.campus_trade_backend.category.mapper.ProductCategoryMapper
import java.time.LocalDateTime
import org.springframework.stereotype.Repository

@Repository
class MyBatisProductCategoryRepository(
	private val productCategoryMapper: ProductCategoryMapper,
) : ProductCategoryRepository {
	override fun findEnabledCategories(): List<ProductCategory> {
		val query = sortedQuery()
			.eq(ProductCategoryColumns.ENABLED, true)

		return productCategoryMapper.selectList(query).map(ProductCategoryEntity::toDomain)
	}

	override fun findAllCategories(): List<ProductCategory> {
		return productCategoryMapper.selectList(sortedQuery()).map(ProductCategoryEntity::toDomain)
	}

	override fun findById(id: Long): ProductCategory? {
		return productCategoryMapper.selectById(id)?.toDomain()
	}

	override fun existsByName(name: String): Boolean {
		val query = QueryWrapper<ProductCategoryEntity>()
			.eq(ProductCategoryColumns.NAME, name)

		return productCategoryMapper.selectCount(query) > 0L
	}

	override fun existsByNameExcludingId(name: String, excludedId: Long): Boolean {
		val query = QueryWrapper<ProductCategoryEntity>()
			.eq(ProductCategoryColumns.NAME, name)
			.ne(ProductCategoryColumns.ID, excludedId)

		return productCategoryMapper.selectCount(query) > 0L
	}

	override fun saveNew(
		name: String,
		sortOrder: Int,
		now: LocalDateTime,
	): ProductCategory {
		val entity = ProductCategoryEntity.newCategory(
			name = name,
			sortOrder = sortOrder,
			now = now,
		)

		productCategoryMapper.insert(entity)
		return entity.toDomain()
	}

	override fun update(category: ProductCategory): ProductCategory {
		val entity = ProductCategoryEntity.fromDomain(category)
		productCategoryMapper.updateById(entity)
		return category
	}

	private fun sortedQuery(): QueryWrapper<ProductCategoryEntity> {
		return QueryWrapper<ProductCategoryEntity>()
			.orderByAsc(ProductCategoryColumns.SORT_ORDER, ProductCategoryColumns.ID)
	}
}

private object ProductCategoryColumns {
	const val ID: String = "id"
	const val NAME: String = "name"
	const val ENABLED: String = "enabled"
	const val SORT_ORDER: String = "sort_order"
}
