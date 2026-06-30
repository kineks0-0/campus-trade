package com.campustrade.campus_trade_backend.product.entity

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import com.campustrade.campus_trade_backend.product.domain.Product
import com.campustrade.campus_trade_backend.product.enums.ProductStatus
import java.math.BigDecimal
import java.time.LocalDateTime

@TableName("products")
class ProductEntity {
	@TableId(value = "id", type = IdType.AUTO)
	var id: Long? = null

	@TableField("seller_id")
	var sellerId: Long = 0

	@TableField("category_id")
	var categoryId: Long = 0

	var title: String = ""

	var description: String = ""

	var price: BigDecimal = BigDecimal.ZERO

	var status: String = ""

	@TableField("created_at")
	var createdAt: LocalDateTime = LocalDateTime.MIN

	@TableField("updated_at")
	var updatedAt: LocalDateTime = LocalDateTime.MIN

	fun toDomain(): Product {
		return Product(
			id = requireNotNull(id),
			sellerId = sellerId,
			categoryId = categoryId,
			title = title,
			description = description,
			price = price,
			status = ProductStatus.valueOf(status),
			createdAt = createdAt,
			updatedAt = updatedAt,
		)
	}

	companion object {
		fun newProduct(
			sellerId: Long,
			categoryId: Long,
			title: String,
			description: String,
			price: BigDecimal,
			status: ProductStatus,
			now: LocalDateTime,
		): ProductEntity {
			return ProductEntity().apply {
				this.sellerId = sellerId
				this.categoryId = categoryId
				this.title = title
				this.description = description
				this.price = price
				this.status = status.name
				this.createdAt = now
				this.updatedAt = now
			}
		}

		fun fromDomain(product: Product): ProductEntity {
			return ProductEntity().apply {
				this.id = product.id
				this.sellerId = product.sellerId
				this.categoryId = product.categoryId
				this.title = product.title
				this.description = product.description
				this.price = product.price
				this.status = product.status.name
				this.createdAt = product.createdAt
				this.updatedAt = product.updatedAt
			}
		}
	}
}
