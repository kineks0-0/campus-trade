package com.campustrade.campus_trade_backend.message.entity

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import com.campustrade.campus_trade_backend.message.domain.ProductMessage
import java.time.LocalDateTime

@TableName("product_messages")
class ProductMessageEntity {
	@TableId(value = "id", type = IdType.AUTO)
	var id: Long? = null

	@TableField("product_id")
	var productId: Long = 0

	@TableField("user_id")
	var userId: Long = 0

	var content: String = ""

	@TableField("created_at")
	var createdAt: LocalDateTime = LocalDateTime.MIN

	fun toDomain(): ProductMessage {
		return ProductMessage(
			id = requireNotNull(id),
			productId = productId,
			userId = userId,
			content = content,
			createdAt = createdAt,
		)
	}

	companion object {
		fun newMessage(
			productId: Long,
			userId: Long,
			content: String,
			now: LocalDateTime,
		): ProductMessageEntity {
			return ProductMessageEntity().apply {
				this.productId = productId
				this.userId = userId
				this.content = content
				this.createdAt = now
			}
		}
	}
}
