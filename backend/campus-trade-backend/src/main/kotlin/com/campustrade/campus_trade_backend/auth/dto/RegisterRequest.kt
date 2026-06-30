package com.campustrade.campus_trade_backend.auth.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class RegisterRequest(
	@field:NotBlank(message = "登录账号不能为空")
	@field:Size(max = 50, message = "登录账号长度不能超过50")
	val username: String,

	@field:NotBlank(message = "登录密码不能为空")
	@field:Size(min = 6, max = 72, message = "登录密码长度必须在6到72之间")
	val password: String,

	@field:NotBlank(message = "用户昵称不能为空")
	@field:Size(max = 50, message = "用户昵称长度不能超过50")
	val nickname: String,
)
