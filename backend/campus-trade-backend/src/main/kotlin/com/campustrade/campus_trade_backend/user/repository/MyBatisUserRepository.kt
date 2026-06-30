package com.campustrade.campus_trade_backend.user.repository

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper
import com.campustrade.campus_trade_backend.user.domain.UserAccount
import com.campustrade.campus_trade_backend.user.entity.UserEntity
import com.campustrade.campus_trade_backend.user.enums.UserRole
import com.campustrade.campus_trade_backend.user.mapper.UserMapper
import java.time.LocalDateTime
import org.springframework.stereotype.Repository

@Repository
class MyBatisUserRepository(
	private val userMapper: UserMapper,
) : UserRepository {
	override fun existsByUsername(username: String): Boolean {
		return selectByUsername(username) != null
	}

	override fun findByUsername(username: String): UserAccount? {
		return selectByUsername(username)?.toDomain()
	}

	override fun findById(id: Long): UserAccount? {
		return userMapper.selectById(id)?.toDomain()
	}

	override fun saveNew(
		username: String,
		passwordHash: String,
		nickname: String,
		role: UserRole,
		now: LocalDateTime,
	): UserAccount {
		val entity = UserEntity.newUser(
			username = username,
			passwordHash = passwordHash,
			nickname = nickname,
			role = role,
			now = now,
		)

		userMapper.insert(entity)
		return entity.toDomain()
	}

	private fun selectByUsername(username: String): UserEntity? {
		val query = QueryWrapper<UserEntity>()
			.eq(UserColumns.USERNAME, username)
			.last("LIMIT 1")

		return userMapper.selectOne(query)
	}
}

private object UserColumns {
	const val USERNAME: String = "username"
}
