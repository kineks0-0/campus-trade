package com.campustrade.campus_trade_backend.product.entity

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import com.campustrade.campus_trade_backend.product.domain.ProductImage
import java.time.LocalDateTime

@TableName("product_images")
class ProductImageEntity {
	@TableId(value = "id", type = IdType.AUTO)
	var id: Long? = null

	@TableField("product_id")
	var productId: Long = 0

	@TableField("image_url")
	var imageUrl: String = ""

	@TableField("sort_order")
	var sortOrder: Int = 0

	@TableField("created_at")
	var createdAt: LocalDateTime = LocalDateTime.MIN

	fun toDomain(): ProductImage {
		return ProductImage(
			id = requireNotNull(id),
			productId = productId,
			imageUrl = imageUrl,
			sortOrder = sortOrder,
			createdAt = createdAt,
		)
	}

	companion object {
		fun newImage(
			productId: Long,
			imageUrl: String,
			sortOrder: Int,
			now: LocalDateTime,
		): ProductImageEntity {
			return ProductImageEntity().apply {
				this.productId = productId
				this.imageUrl = imageUrl
				this.sortOrder = sortOrder
				this.createdAt = now
			}
		}
	}
}
