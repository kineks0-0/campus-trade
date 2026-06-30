package com.campustrade.campus_trade_backend.category.dto

import jakarta.validation.constraints.NotNull

data class CategoryEnabledRequest(
	@field:NotNull(message = "商品分类启用状态不能为空")
	val enabled: Boolean?,
)
