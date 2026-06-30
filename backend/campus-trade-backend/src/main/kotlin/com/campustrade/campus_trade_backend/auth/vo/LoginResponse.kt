package com.campustrade.campus_trade_backend.auth.vo

data class LoginResponse(
	val token: String,
	val user: AuthUserResponse,
)
