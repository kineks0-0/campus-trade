package com.campustrade.campus_trade_backend.product.domain

data class ProductPage(
	val records: List<Product>,
	val total: Long,
)
