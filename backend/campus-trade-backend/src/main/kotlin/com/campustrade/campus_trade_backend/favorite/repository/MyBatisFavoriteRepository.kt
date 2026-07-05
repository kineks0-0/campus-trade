package com.campustrade.campus_trade_backend.favorite.repository

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper
import com.campustrade.campus_trade_backend.favorite.domain.Favorite
import com.campustrade.campus_trade_backend.favorite.domain.FavoritePage
import com.campustrade.campus_trade_backend.favorite.entity.FavoriteEntity
import com.campustrade.campus_trade_backend.favorite.mapper.FavoriteMapper
import java.time.LocalDateTime
import org.springframework.stereotype.Repository

@Repository
class MyBatisFavoriteRepository(
	private val favoriteMapper: FavoriteMapper,
) : FavoriteRepository {
	override fun existsByUserIdAndProductId(userId: Long, productId: Long): Boolean {
		return favoriteMapper.selectCount(userProductQuery(userId = userId, productId = productId)) > 0L
	}

	override fun save(userId: Long, productId: Long, now: LocalDateTime): Favorite {
		val entity = FavoriteEntity.newFavorite(
			userId = userId,
			productId = productId,
			now = now,
		)

		favoriteMapper.insert(entity)
		return entity.toDomain()
	}

	override fun deleteByUserIdAndProductId(userId: Long, productId: Long): Boolean {
		return favoriteMapper.delete(userProductQuery(userId = userId, productId = productId)) > 0
	}

	override fun findByUserId(userId: Long, page: Int, size: Int): FavoritePage {
		val countQuery = userQuery(userId)
		val total = favoriteMapper.selectCount(countQuery)
		val offset = (page - 1) * size
		val listQuery = userQuery(userId)
			.orderByDesc(FavoriteColumns.CREATED_AT, FavoriteColumns.ID)
			.last("LIMIT $offset, $size")
		val records = favoriteMapper.selectList(listQuery).map(FavoriteEntity::toDomain)

		return FavoritePage(
			records = records,
			total = total,
		)
	}

	private fun userProductQuery(userId: Long, productId: Long): QueryWrapper<FavoriteEntity> {
		return userQuery(userId)
			.eq(FavoriteColumns.PRODUCT_ID, productId)
	}

	private fun userQuery(userId: Long): QueryWrapper<FavoriteEntity> {
		return QueryWrapper<FavoriteEntity>()
			.eq(FavoriteColumns.USER_ID, userId)
	}
}

private object FavoriteColumns {
	const val ID: String = "id"
	const val USER_ID: String = "user_id"
	const val PRODUCT_ID: String = "product_id"
	const val CREATED_AT: String = "created_at"
}
