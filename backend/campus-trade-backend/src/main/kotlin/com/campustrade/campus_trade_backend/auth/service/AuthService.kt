package com.campustrade.campus_trade_backend.auth.service

import com.campustrade.campus_trade_backend.auth.dto.LoginRequest
import com.campustrade.campus_trade_backend.auth.dto.RegisterRequest
import com.campustrade.campus_trade_backend.auth.vo.AuthUserResponse
import com.campustrade.campus_trade_backend.auth.vo.LoginResponse
import com.campustrade.campus_trade_backend.common.error.BusinessException
import com.campustrade.campus_trade_backend.common.error.ErrorCode
import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
import com.campustrade.campus_trade_backend.user.domain.UserAccount
import com.campustrade.campus_trade_backend.user.enums.UserRole
import com.campustrade.campus_trade_backend.user.repository.UserRepository
import java.time.LocalDateTime
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class AuthService(
	private val userRepository: UserRepository,
	private val passwordEncoder: PasswordEncoder,
	private val jwtTokenService: JwtTokenService,
) {
	fun register(request: RegisterRequest): AuthUserResponse {
		if (userRepository.existsByUsername(request.username)) {
			throw BusinessException(ErrorCode.USERNAME_ALREADY_EXISTS)
		}

		val now = LocalDateTime.now()
		val passwordHash = passwordEncoder.encode(request.password)
			?: throw IllegalStateException("Password encoder returned null")
		val user = userRepository.saveNew(
			username = request.username,
			passwordHash = passwordHash,
			nickname = request.nickname,
			role = UserRole.USER,
			now = now,
		)

		return AuthUserResponse.from(user)
	}

	fun login(request: LoginRequest): LoginResponse {
		val user = userRepository.findByUsername(request.username)
			?: throw BusinessException(ErrorCode.USERNAME_OR_PASSWORD_ERROR)

		if (!passwordEncoder.matches(request.password, user.passwordHash)) {
			throw BusinessException(ErrorCode.USERNAME_OR_PASSWORD_ERROR)
		}

		return LoginResponse(
			token = jwtTokenService.generateToken(user),
			user = AuthUserResponse.from(user),
		)
	}

	fun getCurrentUser(principal: AuthenticatedUserPrincipal?): AuthUserResponse {
		if (principal == null) {
			throw BusinessException(ErrorCode.UNAUTHENTICATED)
		}

		val user = findCurrentUser(principal.id)
		return AuthUserResponse.from(user)
	}

	private fun findCurrentUser(userId: Long): UserAccount {
		return userRepository.findById(userId)
			?: throw BusinessException(ErrorCode.UNAUTHENTICATED)
	}
}
