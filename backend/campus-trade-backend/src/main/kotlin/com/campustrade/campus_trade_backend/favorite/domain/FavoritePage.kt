package com.campustrade.campus_trade_backend.favorite.domain

data class FavoritePage(
	val records: List<Favorite>,
	val total: Long,
)
