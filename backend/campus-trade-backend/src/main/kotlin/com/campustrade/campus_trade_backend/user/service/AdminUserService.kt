package com.campustrade.campus_trade_backend.user.service

import com.campustrade.campus_trade_backend.common.error.BusinessException
import com.campustrade.campus_trade_backend.common.error.ErrorCode
import com.campustrade.campus_trade_backend.common.response.PageResponse
import com.campustrade.campus_trade_backend.product.repository.ProductRepository
import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
import com.campustrade.campus_trade_backend.user.domain.UserAccount
import com.campustrade.campus_trade_backend.user.enums.UserRole
import com.campustrade.campus_trade_backend.user.repository.UserRepository
import com.campustrade.campus_trade_backend.user.vo.AdminUserResponse
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AdminUserService(
	private val userRepository: UserRepository,
	private val productRepository: ProductRepository,
) {
	@Transactional(readOnly = true)
	fun listUsers(
		principal: AuthenticatedUserPrincipal?,
		keyword: String?,
		page: Int,
		size: Int,
	): PageResponse<AdminUserResponse> {
		requireAdmin(principal)
		validatePage(page = page, size = size)
		val userPage = userRepository.findByKeyword(
			keyword = keyword,
			page = page,
			size = size,
		)
		val productCountByUserId = productCountByUserId(userPage.records)
		val records = userPage.records.map { user ->
			AdminUserResponse.from(
				user = user,
				productCount = productCountByUserId[user.id] ?: 0L,
			)
		}

		return PageResponse.of(
			records = records,
			total = userPage.total,
			page = page,
			size = size,
		)
	}

	private fun requireAdmin(principal: AuthenticatedUserPrincipal?): AuthenticatedUserPrincipal {
		if (principal == null) {
			throw BusinessException(ErrorCode.UNAUTHENTICATED)
		}
		if (principal.role != UserRole.ADMIN) {
			throw BusinessException(ErrorCode.USER_ROLE_OPERATION_NOT_ALLOWED)
		}

		return principal
	}

	private fun validatePage(page: Int, size: Int): Unit {
		if (page <= 0 || size <= 0) {
			throw BusinessException(ErrorCode.PAGE_PARAM_INVALID)
		}
	}

	private fun productCountByUserId(users: List<UserAccount>): Map<Long, Long> {
		return productRepository.countBySellerIds(users.map(UserAccount::id))
	}
}
