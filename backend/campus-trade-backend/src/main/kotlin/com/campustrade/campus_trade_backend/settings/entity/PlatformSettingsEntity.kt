package com.campustrade.campus_trade_backend.settings.entity

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import com.campustrade.campus_trade_backend.settings.domain.PlatformSettings
import java.time.LocalDateTime

@TableName("platform_settings")
class PlatformSettingsEntity {
	@TableId(value = "id", type = IdType.INPUT)
	var id: Long = DEFAULT_ID

	@TableField("auto_approve_product_review")
	var autoApproveProductReview: Boolean = false

	@TableField("product_review_updated_by")
	var productReviewUpdatedBy: Long? = null

	@TableField("created_at")
	var createdAt: LocalDateTime = LocalDateTime.MIN

	@TableField("updated_at")
	var updatedAt: LocalDateTime = LocalDateTime.MIN

	fun toDomain(): PlatformSettings {
		return PlatformSettings(
			id = id,
			autoApproveProductReview = autoApproveProductReview,
			productReviewUpdatedBy = productReviewUpdatedBy,
			createdAt = createdAt,
			updatedAt = updatedAt,
		)
	}

	companion object {
		const val DEFAULT_ID: Long = 1

		fun fromDomain(settings: PlatformSettings): PlatformSettingsEntity {
			return PlatformSettingsEntity().apply {
				this.id = settings.id
				this.autoApproveProductReview = settings.autoApproveProductReview
				this.productReviewUpdatedBy = settings.productReviewUpdatedBy
				this.createdAt = settings.createdAt
				this.updatedAt = settings.updatedAt
			}
		}
	}
}
