package com.campustrade.campus_trade_backend.common.response

data class ValidationErrorResponse(
	val fieldErrors: List<FieldValidationError>,
)
