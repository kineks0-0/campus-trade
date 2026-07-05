package com.campustrade.campus_trade_backend.user.repository

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper
import com.campustrade.campus_trade_backend.user.domain.UserAccount
import com.campustrade.campus_trade_backend.user.domain.UserPage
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

	override fun findByKeyword(keyword: String?, page: Int, size: Int): UserPage {
		val countQuery = keywordQuery(keyword)
		val total = userMapper.selectCount(countQuery)
		val offset = (page - 1) * size
		val listQuery = keywordQuery(keyword)
			.orderByDesc(UserColumns.CREATED_AT, UserColumns.ID)
			.last("LIMIT $offset, $size")
		val records = userMapper.selectList(listQuery).map(UserEntity::toDomain)

		return UserPage(
			records = records,
			total = total,
		)
	}

	override fun countAll(): Long {
		return userMapper.selectCount(QueryWrapper())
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

	private fun keywordQuery(keyword: String?): QueryWrapper<UserEntity> {
		val query = QueryWrapper<UserEntity>()
		val value = keyword?.trim()
		if (!value.isNullOrEmpty()) {
			query.and { nested ->
				nested.like(UserColumns.USERNAME, value)
					.or()
					.like(UserColumns.NICKNAME, value)
			}
		}

		return query
	}
}

private object UserColumns {
	const val ID: String = "id"
	const val USERNAME: String = "username"
	const val NICKNAME: String = "nickname"
	const val CREATED_AT: String = "created_at"
}
