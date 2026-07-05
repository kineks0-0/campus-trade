package com.campustrade.campus_trade_backend.message.domain

data class ProductMessagePage(
	val records: List<ProductMessage>,
	val total: Long,
)
