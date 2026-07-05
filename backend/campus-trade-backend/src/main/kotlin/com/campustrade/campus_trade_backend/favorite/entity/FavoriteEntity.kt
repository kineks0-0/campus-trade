package com.campustrade.campus_trade_backend.favorite.entity

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import com.campustrade.campus_trade_backend.favorite.domain.Favorite
import java.time.LocalDateTime

@TableName("favorites")
class FavoriteEntity {
	@TableId(value = "id", type = IdType.AUTO)
	var id: Long? = null

	@TableField("user_id")
	var userId: Long = 0

	@TableField("product_id")
	var productId: Long = 0

	@TableField("created_at")
	var createdAt: LocalDateTime = LocalDateTime.MIN

	fun toDomain(): Favorite {
		return Favorite(
			id = requireNotNull(id),
			userId = userId,
			productId = productId,
			createdAt = createdAt,
		)
	}

	companion object {
		fun newFavorite(
			userId: Long,
			productId: Long,
			now: LocalDateTime,
		): FavoriteEntity {
			return FavoriteEntity().apply {
				this.userId = userId
				this.productId = productId
				this.createdAt = now
			}
		}
	}
}
