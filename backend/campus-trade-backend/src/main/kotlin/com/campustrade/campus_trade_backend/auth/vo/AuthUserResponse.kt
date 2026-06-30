package com.campustrade.campus_trade_backend.auth.vo

import com.campustrade.campus_trade_backend.user.domain.UserAccount

data class AuthUserResponse(
	val id: Long,
	val username: String,
	val nickname: String,
	val role: String,
) {
	companion object {
		fun from(user: UserAccount): AuthUserResponse {
			return AuthUserResponse(
				id = user.id,
				username = user.username,
				nickname = user.nickname,
				role = user.role.name,
			)
		}
	}
}
