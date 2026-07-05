package com.campustrade.campus_trade_backend.admin.service

import com.campustrade.campus_trade_backend.admin.vo.AdminStatisticsOverviewResponse
import com.campustrade.campus_trade_backend.common.error.BusinessException
import com.campustrade.campus_trade_backend.common.error.ErrorCode
import com.campustrade.campus_trade_backend.product.enums.ProductStatus
import com.campustrade.campus_trade_backend.product.repository.ProductRepository
import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
import com.campustrade.campus_trade_backend.user.enums.UserRole
import com.campustrade.campus_trade_backend.user.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AdminStatisticsService(
	private val productRepository: ProductRepository,
	private val userRepository: UserRepository,
) {
	@Transactional(readOnly = true)
	fun getOverview(principal: AuthenticatedUserPrincipal?): AdminStatisticsOverviewResponse {
		requireAdmin(principal)

		return AdminStatisticsOverviewResponse(
			productTotal = productRepository.countAll(),
			onShelfProductTotal = productRepository.countByStatus(ProductStatus.ON_SHELF),
			soldProductTotal = productRepository.countByStatus(ProductStatus.SOLD),
			userTotal = userRepository.countAll(),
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
}
