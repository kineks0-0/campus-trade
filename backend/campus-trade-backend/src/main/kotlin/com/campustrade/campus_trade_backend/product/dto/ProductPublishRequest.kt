package com.campustrade.campus_trade_backend.product.dto

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Digits
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.math.BigDecimal

data class ProductPublishRequest(
	@field:NotNull(message = "商品分类不能为空")
	val categoryId: Long?,

	@field:NotBlank(message = "商品标题不能为空")
	@field:Size(max = 80, message = "商品标题长度不能超过80")
	val title: String,

	@field:NotBlank(message = "商品描述不能为空")
	val description: String,

	@field:NotNull(message = "商品价格不能为空")
	@field:DecimalMin(value = "0.01", message = "商品价格必须大于0")
	@field:Digits(integer = 8, fraction = 2, message = "商品价格格式不合法")
	val price: BigDecimal?,

	@field:NotEmpty(message = "商品图片不能为空")
	val imageUrls: List<
		@NotBlank(message = "商品图片地址不能为空")
		@Size(max = 500, message = "商品图片地址长度不能超过500")
		String,
	>,
)
