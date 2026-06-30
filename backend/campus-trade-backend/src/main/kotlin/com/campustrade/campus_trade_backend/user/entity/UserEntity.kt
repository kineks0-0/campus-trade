package com.campustrade.campus_trade_backend.user.entity

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import com.campustrade.campus_trade_backend.user.domain.UserAccount
import com.campustrade.campus_trade_backend.user.enums.UserRole
import java.time.LocalDateTime

@TableName("users")
class UserEntity {
	@TableId(value = "id", type = IdType.AUTO)
	var id: Long? = null

	var username: String = ""

	@TableField("password_hash")
	var passwordHash: String = ""

	var nickname: String = ""

	var role: String = ""

	@TableField("created_at")
	var createdAt: LocalDateTime = LocalDateTime.MIN

	@TableField("updated_at")
	var updatedAt: LocalDateTime = LocalDateTime.MIN

	fun toDomain(): UserAccount {
		return UserAccount(
			id = requireNotNull(id),
			username = username,
			passwordHash = passwordHash,
			nickname = nickname,
			role = UserRole.valueOf(role),
			createdAt = createdAt,
			updatedAt = updatedAt,
		)
	}

	companion object {
		fun newUser(
			username: String,
			passwordHash: String,
			nickname: String,
			role: UserRole,
			now: LocalDateTime,
		): UserEntity {
			return UserEntity().apply {
				this.username = username
				this.passwordHash = passwordHash
				this.nickname = nickname
				this.role = role.name
				this.createdAt = now
				this.updatedAt = now
			}
		}
	}
}
