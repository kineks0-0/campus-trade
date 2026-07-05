package com.campustrade.campus_trade_backend.message.dto

import jakarta.validation.constraints.Size

data class ProductMessageCreateRequest(
	@field:Size(max = 500, message = "留言内容长度不能超过500")
	val content: String?,
)
