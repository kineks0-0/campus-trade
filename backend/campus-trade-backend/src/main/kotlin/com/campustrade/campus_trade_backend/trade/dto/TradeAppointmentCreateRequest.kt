package com.campustrade.campus_trade_backend.trade.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class TradeAppointmentCreateRequest(
	@field:NotNull(message = "商品不能为空")
	val productId: Long?,

	@field:NotBlank(message = "交易时间不能为空")
	val appointmentTime: String?,

	@field:NotBlank(message = "交易地点不能为空")
	@field:Size(max = 100, message = "交易地点长度不能超过100")
	val appointmentPlace: String?,

	@field:Size(max = 255, message = "预约备注长度不能超过255")
	val remark: String?,
)
