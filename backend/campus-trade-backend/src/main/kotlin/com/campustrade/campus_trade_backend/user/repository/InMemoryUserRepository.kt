package com.campustrade.campus_trade_backend.user.repository

import com.campustrade.campus_trade_backend.user.domain.UserAccount
import com.campustrade.campus_trade_backend.user.domain.UserPage
import com.campustrade.campus_trade_backend.user.enums.UserRole
import java.time.LocalDateTime
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

class InMemoryUserRepository : UserRepository {
	private val nextId = AtomicLong(1)
	private val usersById = ConcurrentHashMap<Long, UserAccount>()
	private val usersByUsername = ConcurrentHashMap<String, UserAccount>()

	override fun existsByUsername(username: String): Boolean {
		return usersByUsername.containsKey(username)
	}

	override fun findByUsername(username: String): UserAccount? {
		return usersByUsername[username]
	}

	override fun findById(id: Long): UserAccount? {
		return usersById[id]
	}

	override fun findByKeyword(keyword: String?, page: Int, size: Int): UserPage {
		val value = keyword?.trim()
		val filteredUsers = usersById.values
			.filter { user ->
				value.isNullOrEmpty() ||
					user.username.contains(value) ||
					user.nickname.contains(value)
			}
			.sortedWith(compareByDescending<UserAccount> { user -> user.createdAt }.thenByDescending { user -> user.id })
		val offset = (page - 1) * size
		val records = filteredUsers.drop(offset).take(size)

		return UserPage(
			records = records,
			total = filteredUsers.size.toLong(),
		)
	}

	override fun countAll(): Long {
		return usersById.size.toLong()
	}

	@Synchronized
	override fun saveNew(
		username: String,
		passwordHash: String,
		nickname: String,
		role: UserRole,
		now: LocalDateTime,
	): UserAccount {
		if (usersByUsername.containsKey(username)) {
			error("username already exists")
		}

		val user = UserAccount(
			id = nextId.getAndIncrement(),
			username = username,
			passwordHash = passwordHash,
			nickname = nickname,
			role = role,
			createdAt = now,
			updatedAt = now,
		)

		usersById[user.id] = user
		usersByUsername[user.username] = user
		return user
	}
}
