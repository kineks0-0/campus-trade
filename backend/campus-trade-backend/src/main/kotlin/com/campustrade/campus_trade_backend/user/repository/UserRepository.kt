package com.campustrade.campus_trade_backend.user.repository

import com.campustrade.campus_trade_backend.user.domain.UserAccount
import com.campustrade.campus_trade_backend.user.domain.UserPage
import com.campustrade.campus_trade_backend.user.enums.UserRole
import java.time.LocalDateTime

interface UserRepository {
	fun existsByUsername(username: String): Boolean

	fun findByUsername(username: String): UserAccount?

	fun findById(id: Long): UserAccount?

	fun findByKeyword(keyword: String?, page: Int, size: Int): UserPage

	fun countAll(): Long

	fun saveNew(
		username: String,
		passwordHash: String,
		nickname: String,
		role: UserRole,
		now: LocalDateTime,
	): UserAccount
}
