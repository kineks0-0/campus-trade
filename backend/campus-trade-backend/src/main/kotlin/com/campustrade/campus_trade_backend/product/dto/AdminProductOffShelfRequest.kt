package com.campustrade.campus_trade_backend.product.dto

import jakarta.validation.constraints.Size

data class AdminProductOffShelfRequest(
	@field:Size(max = 255, message = "下架原因长度不能超过255")
	val reason: String? = null,
)
