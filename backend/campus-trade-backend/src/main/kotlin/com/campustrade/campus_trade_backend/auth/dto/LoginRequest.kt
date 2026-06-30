package com.campustrade.campus_trade_backend.auth.dto

import jakarta.validation.constraints.NotBlank

data class LoginRequest(
	@field:NotBlank(message = "登录账号不能为空")
	val username: String,

	@field:NotBlank(message = "登录密码不能为空")
	val password: String,
)
