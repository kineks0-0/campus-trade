package com.campustrade.campus_trade_backend.settings.service

import com.campustrade.campus_trade_backend.common.error.BusinessException
import com.campustrade.campus_trade_backend.common.error.ErrorCode
import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
import com.campustrade.campus_trade_backend.settings.domain.PlatformSettings
import com.campustrade.campus_trade_backend.settings.dto.PlatformSettingsUpdateRequest
import com.campustrade.campus_trade_backend.settings.entity.PlatformSettingsEntity
import com.campustrade.campus_trade_backend.settings.repository.PlatformSettingsRepository
import com.campustrade.campus_trade_backend.settings.vo.PlatformSettingsResponse
import com.campustrade.campus_trade_backend.user.enums.UserRole
import java.time.LocalDateTime
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class PlatformSettingsService(
	private val platformSettingsRepository: PlatformSettingsRepository,
) {
	@Transactional(readOnly = true)
	fun getSettings(principal: AuthenticatedUserPrincipal?): PlatformSettingsResponse {
		requireAdmin(principal)
		return PlatformSettingsResponse.from(currentSettings())
	}

	@Transactional
	fun updateSettings(
		principal: AuthenticatedUserPrincipal?,
		request: PlatformSettingsUpdateRequest,
	): PlatformSettingsResponse {
		val admin = requireAdmin(principal)
		val currentSettings = currentSettings()
		val now = LocalDateTime.now()
		val updatedSettings = currentSettings.copy(
			autoApproveProductReview = request.autoApproveProductReview,
			productReviewUpdatedBy = if (request.autoApproveProductReview) admin.id else currentSettings.productReviewUpdatedBy,
			updatedAt = now,
		)

		return PlatformSettingsResponse.from(platformSettingsRepository.save(updatedSettings))
	}

	@Transactional(readOnly = true)
	fun currentSettings(): PlatformSettings {
		return platformSettingsRepository.find() ?: defaultSettings()
	}

	private fun defaultSettings(): PlatformSettings {
		val now = LocalDateTime.now()
		return PlatformSettings(
			id = PlatformSettingsEntity.DEFAULT_ID,
			autoApproveProductReview = false,
			productReviewUpdatedBy = null,
			createdAt = now,
			updatedAt = now,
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
