package com.campustrade.campus_trade_backend.settings.domain

import java.time.LocalDateTime

data class PlatformSettings(
	val id: Long,
	val autoApproveProductReview: Boolean,
	val productReviewUpdatedBy: Long?,
	val createdAt: LocalDateTime,
	val updatedAt: LocalDateTime,
)
