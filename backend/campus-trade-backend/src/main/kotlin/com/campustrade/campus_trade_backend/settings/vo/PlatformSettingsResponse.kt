package com.campustrade.campus_trade_backend.settings.vo

import com.campustrade.campus_trade_backend.settings.domain.PlatformSettings

data class PlatformSettingsResponse(
	val autoApproveProductReview: Boolean,
) {
	companion object {
		fun from(settings: PlatformSettings): PlatformSettingsResponse {
			return PlatformSettingsResponse(
				autoApproveProductReview = settings.autoApproveProductReview,
			)
		}
	}
}
