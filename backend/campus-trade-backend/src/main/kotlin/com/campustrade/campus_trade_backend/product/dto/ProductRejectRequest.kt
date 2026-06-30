package com.campustrade.campus_trade_backend.product.dto

import jakarta.validation.constraints.Size

data class ProductRejectRequest(
	@field:Size(max = 255, message = "驳回原因长度不能超过255")
	val reason: String? = null,
)
