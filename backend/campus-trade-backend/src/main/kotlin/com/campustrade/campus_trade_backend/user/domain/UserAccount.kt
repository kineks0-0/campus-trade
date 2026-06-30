package com.campustrade.campus_trade_backend.user.domain

import com.campustrade.campus_trade_backend.user.enums.UserRole
import java.time.LocalDateTime

data class UserAccount(
	val id: Long,
	val username: String,
	val passwordHash: String,
	val nickname: String,
	val role: UserRole,
	val createdAt: LocalDateTime,
	val updatedAt: LocalDateTime,
)
