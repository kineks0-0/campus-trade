package com.campustrade.campus_trade_backend.user.vo

import com.campustrade.campus_trade_backend.user.domain.UserAccount
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class AdminUserResponse(
	val id: Long,
	val username: String,
	val nickname: String,
	val role: String,
	val productCount: Long,
	val createdAt: String,
) {
	companion object {
		private val dateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

		fun from(user: UserAccount, productCount: Long): AdminUserResponse {
			return AdminUserResponse(
				id = user.id,
				username = user.username,
				nickname = user.nickname,
				role = user.role.name,
				productCount = productCount,
				createdAt = formatDateTime(user.createdAt),
			)
		}

		private fun formatDateTime(value: LocalDateTime): String {
			return value.format(dateTimeFormatter)
		}
	}
}
