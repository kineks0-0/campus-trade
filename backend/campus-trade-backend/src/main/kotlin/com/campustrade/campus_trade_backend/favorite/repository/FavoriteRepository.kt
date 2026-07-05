package com.campustrade.campus_trade_backend.favorite.repository

import com.campustrade.campus_trade_backend.favorite.domain.Favorite
import com.campustrade.campus_trade_backend.favorite.domain.FavoritePage
import java.time.LocalDateTime

interface FavoriteRepository {
	fun existsByUserIdAndProductId(userId: Long, productId: Long): Boolean

	fun save(userId: Long, productId: Long, now: LocalDateTime): Favorite

	fun deleteByUserIdAndProductId(userId: Long, productId: Long): Boolean

	fun findByUserId(userId: Long, page: Int, size: Int): FavoritePage
}
