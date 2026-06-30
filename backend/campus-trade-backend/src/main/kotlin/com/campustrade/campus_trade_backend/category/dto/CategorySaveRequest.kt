package com.campustrade.campus_trade_backend.category.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class CategorySaveRequest(
	@field:NotBlank(message = "商品分类名称不能为空")
	@field:Size(max = 50, message = "商品分类名称长度不能超过50")
	val name: String,

	@field:NotNull(message = "商品分类排序值不能为空")
	val sortOrder: Int?,
)
