package com.campustrade.campus_trade_backend.category.entity

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import com.campustrade.campus_trade_backend.category.domain.ProductCategory
import java.time.LocalDateTime

@TableName("product_categories")
class ProductCategoryEntity {
	@TableId(value = "id", type = IdType.AUTO)
	var id: Long? = null

	var name: String = ""

	@TableField("sort_order")
	var sortOrder: Int = 0

	var enabled: Boolean = true

	@TableField("created_at")
	var createdAt: LocalDateTime = LocalDateTime.MIN

	@TableField("updated_at")
	var updatedAt: LocalDateTime = LocalDateTime.MIN

	fun toDomain(): ProductCategory {
		return ProductCategory(
			id = requireNotNull(id),
			name = name,
			sortOrder = sortOrder,
			enabled = enabled,
			createdAt = createdAt,
			updatedAt = updatedAt,
		)
	}

	companion object {
		fun newCategory(
			name: String,
			sortOrder: Int,
			now: LocalDateTime,
		): ProductCategoryEntity {
			return ProductCategoryEntity().apply {
				this.name = name
				this.sortOrder = sortOrder
				this.enabled = true
				this.createdAt = now
				this.updatedAt = now
			}
		}

		fun fromDomain(category: ProductCategory): ProductCategoryEntity {
			return ProductCategoryEntity().apply {
				this.id = category.id
				this.name = category.name
				this.sortOrder = category.sortOrder
				this.enabled = category.enabled
				this.createdAt = category.createdAt
				this.updatedAt = category.updatedAt
			}
		}
	}
}
