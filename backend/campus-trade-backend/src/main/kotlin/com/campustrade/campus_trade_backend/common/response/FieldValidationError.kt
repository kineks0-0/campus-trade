package com.campustrade.campus_trade_backend.common.response

data class FieldValidationError(
	val field: String,
	val message: String,
)
